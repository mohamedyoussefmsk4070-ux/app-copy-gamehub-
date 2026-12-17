package com.example.data.telemetry

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.input.InputManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.view.Choreographer
import android.view.InputDevice
import com.example.data.model.ConnectedGamepad
import com.example.data.model.LiveTelemetry
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class SystemTelemetryMonitor(private val context: Context) {

    fun observeFrameRate(): Flow<Pair<Int, Float>> = callbackFlow {
        val mainHandler = Handler(Looper.getMainLooper())
        var frameCount = 0
        var windowStartNs = 0L
        var active = true

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!active) return
                if (windowStartNs == 0L) {
                    windowStartNs = frameTimeNanos
                }
                frameCount++
                val elapsedNs = frameTimeNanos - windowStartNs
                if (elapsedNs >= 500_000_000L) {
                    val fps = ((frameCount * 1_000_000_000.0) / elapsedNs).toInt().coerceIn(1, 240)
                    val avgFrameMs = (elapsedNs / 1_000_000f) / frameCount.coerceAtLeast(1)
                    trySend(fps to avgFrameMs)
                    frameCount = 0
                    windowStartNs = frameTimeNanos
                }
                Choreographer.getInstance().postFrameCallback(this)
            }
        }

        mainHandler.post {
            Choreographer.getInstance().postFrameCallback(callback)
        }

        awaitClose {
            active = false
            mainHandler.post {
                Choreographer.getInstance().removeFrameCallback(callback)
            }
        }
    }

    fun observeConnectedGamepads(): Flow<List<ConnectedGamepad>> = callbackFlow {
        val inputManager = context.getSystemService(Context.INPUT_SERVICE) as InputManager
        val handler = Handler(Looper.getMainLooper())

        fun emitCurrentDevices() {
            trySend(scanGamepads())
        }

        val listener = object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) = emitCurrentDevices()
            override fun onInputDeviceRemoved(deviceId: Int) = emitCurrentDevices()
            override fun onInputDeviceChanged(deviceId: Int) = emitCurrentDevices()
        }

        emitCurrentDevices()
        inputManager.registerInputDeviceListener(listener, handler)

        awaitClose {
            inputManager.unregisterInputDeviceListener(listener)
        }
    }

    fun scanGamepads(): List<ConnectedGamepad> {
        val ids = InputDevice.getDeviceIds()
        val result = mutableListOf<ConnectedGamepad>()
        for (id in ids) {
            val device = InputDevice.getDevice(id) ?: continue
            val sources = device.sources
            val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            if (isGamepad && !device.isVirtual) {
                val lower = device.name.lowercase()
                val isPs = lower.contains("dualsense") ||
                    lower.contains("dualshock") ||
                    lower.contains("wireless controller") ||
                    lower.contains("playstation") ||
                    device.vendorId == 0x054C
                val hasTriggers = device.motionRanges.any {
                    it.axis == android.view.MotionEvent.AXIS_LTRIGGER ||
                        it.axis == android.view.MotionEvent.AXIS_RTRIGGER
                }
                result.add(
                    ConnectedGamepad(
                        deviceId = id,
                        name = device.name.ifBlank { "External Gamepad" },
                        isPlayStationStyle = isPs,
                        hasAnalogTriggers = hasTriggers,
                    ),
                )
            }
        }
        return result
    }

    fun readSnapshotTelemetry(previous: LiveTelemetry): LiveTelemetry {
        val (networkType, linkSpeedMbps) = readNetworkSnapshot()
        val (batteryPct, batteryTempC, isCharging) = readBatterySnapshot()
        val (freeRamMb, totalRamMb) = readMemorySnapshot()
        return previous.copy(
            networkType = networkType,
            linkSpeedMbps = linkSpeedMbps,
            batteryPercent = batteryPct,
            batteryTempC = batteryTempC,
            isCharging = isCharging,
            freeRamMb = freeRamMb,
            totalRamMb = totalRamMb,
            connectedGamepads = scanGamepads(),
        )
    }

    private fun readNetworkSnapshot(): Pair<String, Int> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = cm.activeNetwork ?: return "Offline" to 0
        val caps = cm.getNetworkCapabilities(active) ?: return "Offline" to 0
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "5G / Cellular"
            else -> "Connected"
        }
        val downMbps = (caps.linkDownstreamBandwidthKbps / 1000).coerceAtLeast(0)
        return type to downMbps
    }

    private fun readBatterySnapshot(): Triple<Int, Float, Boolean> {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310) ?: 310
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return Triple(pct, tempTenths / 10f, charging)
    }

    private fun readMemorySnapshot(): Pair<Int, Int> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val freeMb = (info.availMem / (1024 * 1024)).toInt()
        val totalMb = (info.totalMem / (1024 * 1024)).toInt()
        return freeMb to totalMb
    }

    suspend fun probeTcpLatencyMs(host: String, port: Int = 443, timeoutMs: Int = 2000): Int? =
        withContext(Dispatchers.IO) {
            val cleanHost = host.trim()
            if (cleanHost.isEmpty()) return@withContext null
            val start = System.nanoTime()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(cleanHost, port), timeoutMs)
                }
                val elapsedMs = ((System.nanoTime() - start) / 1_000_000L).toInt()
                elapsedMs.coerceAtLeast(1)
            } catch (_: Exception) {
                null
            }
        }
}
