package com.metrolist.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.metrolist.android.R

internal object ValmaxMiniViews {

    const val ACTION_BT = "top.valmax.music.widget.MINI_BT"
    const val ACTION_SPEAKER = "top.valmax.music.widget.MINI_SPEAKER"

    private fun ids(
        context: Context,
        manager: AppWidgetManager,
        mode: ValmaxMiniMode,
    ): IntArray {
        val receiver = when (mode) {
            ValmaxMiniMode.BT -> ValmaxMiniBtReceiver::class.java
            ValmaxMiniMode.SPEAKER -> ValmaxMiniSpeakerReceiver::class.java
        }
        return manager.getAppWidgetIds(ComponentName(context, receiver))
    }

    fun requestRefresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        if (!hasWidgets(context, manager)) return

        context.sendBroadcast(
            Intent(context, WidgetActionReceiver::class.java)
                .setAction(MusicWidgetReceiver.ACTION_UPDATE_WIDGET)
        )
    }

    fun hasWidgets(
        context: Context,
        manager: AppWidgetManager,
    ): Boolean =
        ValmaxMiniMode.values().any {
            ids(context, manager, it).isNotEmpty()
        }

    fun update(
        context: Context,
        manager: AppWidgetManager,
        isPlaying: Boolean,
        duration: Long,
        position: Long,
    ) {
        for (mode in ValmaxMiniMode.values()) {
            val widgetIds = ids(context, manager, mode)
            if (widgetIds.isEmpty()) continue

            val action = when (mode) {
                ValmaxMiniMode.BT -> ACTION_BT
                ValmaxMiniMode.SPEAKER -> ACTION_SPEAKER
            }

            val intent = Intent(context, WidgetActionReceiver::class.java)
                .setAction(action)

            val pending = PendingIntent.getBroadcast(
                context,
                mode.ordinal,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE,
            )

            val bitmap = ValmaxMiniRenderer.render(
                mode, isPlaying, duration, position,
                ValmaxMiniPreferences.ringColor(context),
            )

            val views = RemoteViews(
                context.packageName,
                R.layout.widget_valmax_mini,
            )

            views.setImageViewBitmap(
                R.id.valmax_mini_button, bitmap
            )

            views.setOnClickPendingIntent(
                R.id.valmax_mini_button, pending
            )

            manager.updateAppWidget(widgetIds, views)
        }
    }
}
