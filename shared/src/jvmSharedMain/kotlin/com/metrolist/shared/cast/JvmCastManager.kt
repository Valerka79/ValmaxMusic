package com.metrolist.shared.cast

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local-only playback compatibility for Slim. The snapshot never becomes
 * connected, and no browser, socket, discovery, or stream is opened.
 */
@Suppress("UNUSED_PARAMETER")
class JvmCastManager {
    val devices: StateFlow<List<CastDevice>> = MutableStateFlow(emptyList<CastDevice>()).asStateFlow()
    val state: StateFlow<CastState> = MutableStateFlow(CastState()).asStateFlow()

    fun startDiscovery() = Unit
    fun stopDiscovery() = Unit
    fun showError(error: CastError) = Unit
    suspend fun play() = Unit
    suspend fun pause() = Unit
    suspend fun stop() = Unit
    suspend fun seekTo(positionMs: Long) = Unit
    suspend fun setVolume(volume: Float) = Unit
    suspend fun disconnect(stopRemote: Boolean = true) = Unit
    fun closeImmediately() = Unit

    suspend fun replaceMedia(
        media: CastMedia,
        positionMs: Long,
        autoplay: Boolean,
        volume: Float,
        shouldCommit: () -> Boolean = { true },
    ): Boolean = false.also { media.resource.discardCastTemporaryFile() }
}
