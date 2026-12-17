package com.example.data.telemetry

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.model.CloudProvider

data class ProviderAvailability(
    val provider: CloudProvider,
    val isAppInstalled: Boolean,
)

object CloudLauncherHelper {

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getProviderAvailability(
        context: Context,
        providers: List<CloudProvider>,
    ): List<ProviderAvailability> =
        providers.map { provider ->
            ProviderAvailability(
                provider = provider,
                isAppInstalled = isPackageInstalled(context, provider.packageName),
            )
        }

    fun launchProviderOrWeb(
        context: Context,
        provider: CloudProvider,
        steamAppId: Int? = null,
    ): String {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(provider.packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            return "Launching ${provider.displayName}..."
        }

        val url = when {
            provider == CloudProvider.STEAM_LINK && steamAppId != null ->
                "https://store.steampowered.com/app/$steamAppId"
            else -> provider.webFallbackUrl
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(webIntent)
            "Opened ${provider.displayName} portal"
        } catch (_: Exception) {
            "No browser available to open ${provider.displayName}"
        }
    }

    fun triggerHapticPulse(context: Context, strong: Boolean = false) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() != true) return
        val duration = if (strong) 28L else 14L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amp = if (strong) 180 else 90
            vibrator.vibrate(VibrationEffect.createOneShot(duration, amp))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    }
}
