package com.metrolist.android.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.metrolist.android.App
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class ValmaxBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        if (!ValmaxBootPreferences.isEnabled(context)) {
            Log.i(TAG, "Autostart disabled")
            return
        }

        if (Build.VERSION.SDK_INT >= 35) {
            Log.i(TAG, "Boot playback service restricted by Android")
            return
        }

        val app = context.applicationContext as? App ?: return
        val pending = goAsync()

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val ready = withTimeoutOrNull(7000L) {
                    app.startup.await()
                    true
                } ?: false

                if (!ready || !app.infrastructureReady ||
                    app.restoringBackup ||
                    !app.onboardingManager.isComplete
                ) {
                    Log.w(TAG, "Application not ready for boot preparation")
                    return@launch
                }

                if (!ValmaxBootPreferences.isEnabled(app)) {
                    return@launch
                }

                val serviceIntent = Intent(app, MusicService::class.java)
                    .setAction(ACTION_BOOT_PREPARE)
                    .putExtra(EXTRA_BOOT_TOKEN, BOOT_PREPARE_TOKEN)

                ContextCompat.startForegroundService(app, serviceIntent)

                Log.i(TAG, "Boot preparation requested")
            } catch (error: Exception) {
                Log.w(TAG, "Boot preparation failed", error)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val TAG = "ValmaxBoot"
    }
}
