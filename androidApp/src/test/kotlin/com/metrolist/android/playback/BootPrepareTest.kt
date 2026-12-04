package com.metrolist.android.playback

import android.app.Application
import android.content.Intent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, application = Application::class, sdk = [33])
class BootPrepareTest {
    @Test
    fun bootPrepareRequiresForegroundStart() {
        assertTrue(
            requiresPlaybackForegroundStart(
                Intent(ACTION_BOOT_PREPARE)
                    .putExtra(EXTRA_BOOT_TOKEN, BOOT_PREPARE_TOKEN)
            )
        )
    }

    @Test
    fun unauthorizedBootCommandIsRejected() {
        assertFalse(requiresPlaybackForegroundStart(Intent(ACTION_BOOT_PREPARE)))
    }

    @Test
    fun incorrectBootTokenIsRejected() {
        assertFalse(
            requiresPlaybackForegroundStart(
                Intent(ACTION_BOOT_PREPARE)
                    .putExtra(EXTRA_BOOT_TOKEN, "invalid")
            )
        )
    }

    @Test
    fun mediaButtonBehaviorIsPreserved() {
        assertTrue(requiresPlaybackForegroundStart(Intent(Intent.ACTION_MEDIA_BUTTON)))
    }

    @Test
    fun unrelatedActionDoesNotPromoteService() {
        assertFalse(requiresPlaybackForegroundStart(Intent("unrelated")))
    }

    @Test
    fun nullIntentDoesNotPromoteService() {
        assertFalse(requiresPlaybackForegroundStart(null))
    }

    @Test
    fun emptyPlayerRequiresNotificationReconciliation() {
        assertTrue(shouldReconcilePlaybackServiceStart(Intent(ACTION_BOOT_PREPARE), null))
    }
}
