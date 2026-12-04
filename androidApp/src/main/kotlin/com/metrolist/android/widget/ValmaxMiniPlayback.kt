package com.metrolist.android.widget

import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.metrolist.android.R

internal object ValmaxMiniPlayback {

    fun beforePlay(
        context: Context,
        mode: ValmaxMiniMode,
    ): Boolean {
        if (mode == ValmaxMiniMode.BT &&
            !ValmaxMiniPreferences.isSelectedHeadsetConnected(context)
        ) {
            notify(context, R.string.valmax_mini_no_headset)
            return false
        }

        return try {
            val audio = context.getSystemService(AudioManager::class.java)
                ?: return false

            val maximum = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val percent = ValmaxMiniPreferences.volume(context, mode)
            val level = ((maximum * percent + 50) / 100)
                .coerceIn(0, maximum)

            audio.setStreamVolume(
                AudioManager.STREAM_MUSIC,
                level,
                0,
            )

            true
        } catch (_: RuntimeException) {
            notify(context, R.string.valmax_mini_volume_error)
            false
        }
    }

    private fun notify(context: Context, message: Int) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(
                context.applicationContext,
                message,
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}
