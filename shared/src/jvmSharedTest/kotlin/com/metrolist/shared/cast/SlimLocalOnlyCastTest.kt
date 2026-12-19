package com.metrolist.shared.cast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SlimLocalOnlyCastTest {
    @Test
    fun castCompatibilityNeverConnectsOrDiscovers() = runTest {
        val cast = JvmCastManager()
        cast.startDiscovery()
        cast.showError(CastError.NO_MEDIA)
        cast.play()
        cast.pause()
        cast.seekTo(1200)
        cast.setVolume(0.5f)
        cast.stop()
        cast.disconnect()
        cast.stopDiscovery()
        cast.closeImmediately()
        assertEquals(CastConnectionStatus.DISCONNECTED, cast.state.value.status)
        assertFalse(cast.state.value.isConnected)
        assertTrue(cast.devices.value.isEmpty())
    }
}
