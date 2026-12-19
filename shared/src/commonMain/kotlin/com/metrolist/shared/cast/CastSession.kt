package com.metrolist.shared.cast

import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playback.MusicQueueEntry
import com.metrolist.shared.youtube.playback.PlaybackResource

data class CastMedia(
    val title: String,
    val artworkUrl: String?,
    val resource: PlaybackResource,
    val durationMs: Long,
    val artist: String? = null,
    val album: String? = null,
    val queueEntry: MusicQueueEntry? = null,
) {
    constructor(
        song: SongItem,
        artworkUrl: String?,
        resource: PlaybackResource,
        durationMs: Long,
        queueEntry: MusicQueueEntry? = null,
    ) : this(
        song.title,
        artworkUrl,
        resource,
        // A song started while casting has no prepared local player, so the caller's duration can be 0.
        durationMs.takeIf { it > 0L }
            ?: resource.durationSeconds?.takeIf { it > 0L }?.times(1_000L)
            ?: song.duration?.takeIf { it > 0L }?.times(1_000L)
            ?: 0L,
        song.artists.joinToString(", ") { it.name }.takeIf(String::isNotBlank),
        song.album?.name,
        queueEntry,
    )
}
