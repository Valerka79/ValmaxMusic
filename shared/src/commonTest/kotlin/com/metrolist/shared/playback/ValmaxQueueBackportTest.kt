package com.metrolist.shared.playback

import com.metrolist.shared.model.SongItem
import kotlin.test.Test
import kotlin.test.assertEquals

class ValmaxQueueBackportTest {
    private fun song(id: String) = SongItem(id = id, title = id, thumbnail = null, artists = emptyList(), album = null)

    @Test
    fun newQueueShuffleStartsFromSelectedTrackAndRetainsAllSongs() {
        val queue = MusicQueue()
        queue.setQueue(listOf(song("a"), song("b"), song("c")), startIndex = 1)
        queue.toggleShuffle(preserveHistory = false)
        assertEquals(0, queue.currentIndex.value)
        assertEquals("b", queue.items.value.first().id)
        assertEquals(setOf("a", "b", "c"), queue.items.value.map { it.id }.toSet())
    }

    @Test
    fun playNextSurvivesTurningLegacyShuffleOff() {
        val queue = MusicQueue()
        queue.setQueue(listOf(song("a"), song("b"), song("c")), startIndex = 0)
        queue.toggleShuffle(preserveHistory = false, legacyShuffle = true)
        queue.playNext(song("next"))
        queue.toggleShuffle(legacyShuffle = true)
        assertEquals(listOf("a", "next", "b", "c"), queue.items.value.map { it.id })
    }
}
