package com.metrolist.android.widget

import android.app.Application
import android.content.Context
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, application = Application::class, sdk = [33])
class ValmaxMiniWidgetTest {

    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Before
    fun resetPreferences() {
        context.getSharedPreferences(
            "valmax_mini_widgets",
            Context.MODE_PRIVATE,
        ).edit().clear().commit()
    }

    @Test
    fun defaultVolumes() {
        assertEquals(14, ValmaxMiniPreferences.volume(context, ValmaxMiniMode.BT))
        assertEquals(14, ValmaxMiniPreferences.volume(context, ValmaxMiniMode.SPEAKER))
    }

    @Test
    fun independentVolumes() {
        ValmaxMiniPreferences.setVolume(context, ValmaxMiniMode.BT, 25)
        ValmaxMiniPreferences.setVolume(context, ValmaxMiniMode.SPEAKER, 60)

        assertEquals(25, ValmaxMiniPreferences.volume(context, ValmaxMiniMode.BT))
        assertEquals(60, ValmaxMiniPreferences.volume(context, ValmaxMiniMode.SPEAKER))
    }

    @Test
    fun volumeLimits() {
        ValmaxMiniPreferences.setVolume(context, ValmaxMiniMode.BT, -10)
        ValmaxMiniPreferences.setVolume(context, ValmaxMiniMode.SPEAKER, 150)

        assertEquals(0, ValmaxMiniPreferences.volume(context, ValmaxMiniMode.BT))
        assertEquals(100, ValmaxMiniPreferences.volume(context, ValmaxMiniMode.SPEAKER))
    }

    @Test
    fun multipleSelectedHeadsets() {
        val addresses = setOf(
            "00:11:22:33:44:55",
            "AA:BB:CC:DD:EE:FF",
        )

        ValmaxMiniPreferences.setHeadsets(context, addresses)

        assertEquals(addresses, ValmaxMiniPreferences.selectedHeadsets(context))
    }

    @Test
    fun emptySelectionBlocksBluetoothPlayback() {
        assertFalse(
            ValmaxMiniPreferences.isSelectedHeadsetConnected(context)
        )
    }

    @Test
    fun ringColorPersistence() {
        val color = ValmaxMiniPreferences.ringColors.last()

        ValmaxMiniPreferences.setRingColor(context, color)

        assertEquals(color, ValmaxMiniPreferences.ringColor(context))
    }

    @Test
    fun invalidColorIsIgnored() {
        val original = ValmaxMiniPreferences.ringColor(context)

        ValmaxMiniPreferences.setRingColor(context, 123)

        assertEquals(original, ValmaxMiniPreferences.ringColor(context))
    }

    @Test
    fun renderBothWidgetModes() {
        for (mode in ValmaxMiniMode.values()) {
            for (playing in listOf(false, true)) {
                val bitmap = ValmaxMiniRenderer.render(
                    mode, playing, 180000L, 90000L
                )

                assertEquals(192, bitmap.width)
                assertEquals(192, bitmap.height)

                bitmap.recycle()
            }
        }
    }

    @Test
    fun renderWithoutTrackDuration() {
        val bitmap = ValmaxMiniRenderer.render(
            ValmaxMiniMode.BT, false, 0L, 0L
        )

        assertEquals(192, bitmap.width)
        bitmap.recycle()
    }
}
