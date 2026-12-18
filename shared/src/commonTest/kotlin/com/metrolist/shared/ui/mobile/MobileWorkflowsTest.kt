package com.metrolist.shared.ui.mobile

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class MobileWorkflowsTest {
    @Test
    fun cancelledVideoLookupCannotOpenPlayerOrShowFailure() =
        runTest {
            val result = CompletableDeferred<Boolean>()
            var opened = false
            val lookup = MobileVideoLookup(backgroundScope, { withContext(NonCancellable) { result.await() } }, { opened = true })
            lookup.play("video")
            runCurrent()
            lookup.cancel()
            result.complete(true)
            runCurrent()
            assertFalse(opened)
            assertNull(lookup.failedVideoId)
        }
}
