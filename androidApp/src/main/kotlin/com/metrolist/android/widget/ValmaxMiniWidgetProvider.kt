package com.metrolist.android.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.metrolist.android.App
import com.metrolist.android.playback.MusicService
import com.metrolist.android.utils.launchAsync
import kotlinx.coroutines.CancellationException
import org.koin.core.context.GlobalContext
import timber.log.Timber

abstract class ValmaxMiniWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        refresh(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(
            context, appWidgetManager, appWidgetId, newOptions
        )
        refresh(context)
    }

    override fun onDeleted(
        context: Context,
        appWidgetIds: IntArray,
    ) {
        refresh(context)
    }

    private fun refresh(context: Context) {
        launchAsync {
            try {
                val app = context.applicationContext as App
                app.startup.await()

                val manager = GlobalContext.get()
                    .get<MetrolistWidgetManager>()

                manager.refreshProgressDemand()

                if (MusicService.isRunning) {
                    context.startService(
                        Intent(context, MusicService::class.java)
                            .setAction(MusicWidgetReceiver.ACTION_UPDATE_WIDGET)
                    )
                } else {
                    manager.updateIdleValmaxMiniWidgets()

                    if (MusicService.isRunning) {
                        context.startService(
                            Intent(context, MusicService::class.java)
                                .setAction(MusicWidgetReceiver.ACTION_UPDATE_WIDGET)
                        )
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Timber.w(error, "Valmax mini widget refresh failed")
            }
        }
    }
}

class ValmaxMiniBtReceiver : ValmaxMiniWidgetProvider()

class ValmaxMiniSpeakerReceiver : ValmaxMiniWidgetProvider()
