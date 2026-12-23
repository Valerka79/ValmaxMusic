package com.metrolist.android.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {
    private fun release(version: String = "14.2.0+valmax.1", code: Int = 163): GitHubRelease {
        val filename = "ValmaxMusic-Slim-$version.apk"
        return GitHubRelease(
            tagName = "v$version", htmlUrl = "https://valmax.top/music-slim/",
            channel = "valmax-music-slim", versionCode = code,
            assets = listOf(GitHubReleaseAsset(filename, "uploaded", 16_500_000,
                digest = "sha256:" + "a".repeat(64), downloadUrl = "https://valmax.top/music-slim/$filename")),
        )
    }

    @Test
    fun apkSelectionAcceptsOnlyVerifiedSlimAssetFromValmax() {
        val r = release()
        val a = r.assets.single()
        assertEquals("ValmaxMusic-Slim-14.2.0+valmax.1.apk", r.apk?.name)
        assertTrue(r.isSlimRelease)
        listOf(
            a.copy(name = "ValmaxMusic.apk"), a.copy(name = "ValmaxMusic-Android-release.apk"),
            a.copy(name = "ValmaxMusic-Slim-14.2.0+valmax.1-test.apk"),
            a.copy(state = "new"), a.copy(digest = null), a.copy(digest = "md5:123"),
            a.copy(size = 0), a.copy(size = 50_000_000),
            a.copy(downloadUrl = "https://example.com/" + a.name),
            a.copy(downloadUrl = "https://valmax.top/keyboard/" + a.name),
            a.copy(downloadUrl = "http://valmax.top/music-slim/" + a.name),
            a.copy(downloadUrl = a.downloadUrl + "?redirect=1"),
        ).forEach { assertNull(r.copy(assets = listOf(it)).apk) }
        assertNull(r.copy(assets = listOf(a, a)).apk)
        assertFalse(r.copy(channel = null).isSlimRelease)
        assertFalse(r.copy(channel = "full").isSlimRelease)
        assertFalse(r.copy(versionCode = null).isSlimRelease)
        assertFalse(r.copy(draft = true).isSlimRelease)
        assertFalse(r.copy(prerelease = true).isSlimRelease)
        assertFalse(r.copy(htmlUrl = "https://github.com/Valerka79/ValmaxMusic").isSlimRelease)
        assertFalse(release("nightly").isSlimRelease)
        assertFalse(release("../../other").isSlimRelease)
    }

    @Test
    fun updateSelectionUsesVersionCodeAndRejectsAmbiguousFeeds() {
        val older = release("14.2.0+valmax.1", 163)
        val newer = release("14.2.0+valmax.2", 164)
        assertEquals(newer, latestSlimUpdate(listOf(older, newer), 162))
        assertEquals(newer, latestSlimUpdate(listOf(older, newer), 163))
        assertNull(latestSlimUpdate(listOf(older, newer), 164))
        assertNull(latestSlimUpdate(emptyList(), 162))
        assertTrue(runCatching { validateSlimFeed(listOf(older, older)) }.isFailure)
        assertTrue(runCatching { validateSlimFeed(listOf(older, newer.copy(versionCode = 163))) }.isFailure)
        assertTrue(runCatching { validateSlimFeed(listOf(older, older.copy(versionCode = 164))) }.isFailure)
        assertTrue(runCatching { validateSlimFeed(listOf(older, newer.copy(channel = "full"))) }.isFailure)
    }

    @Test
    fun archiveMustDeclareSlimAndMatchFeedVersionAndBeNewer() {
        val r = release()
        assertTrue(matchesSlimIdentity("valmax-music-slim", r.version, 163L, 162L, r))
        assertFalse(matchesSlimIdentity(null, r.version, 163L, 162L, r))
        assertFalse(matchesSlimIdentity("full", r.version, 163L, 162L, r))
        assertFalse(matchesSlimIdentity("valmax-music-slim", "14.2.1", 163L, 162L, r))
        assertFalse(matchesSlimIdentity("valmax-music-slim", r.version, 162L, 161L, r))
        assertFalse(matchesSlimIdentity("valmax-music-slim", r.version, 163L, 163L, r))
    }

    @Test
    fun apkSignerMustMatchCurrentSignerOrProveForwardRotation() {
        val old = "old".encodeToByteArray()
        val current = "current".encodeToByteArray()
        val next = "next".encodeToByteArray()

        assertTrue(AppUpdateManager.signerDigestsMatch(listOf(current), listOf(current), listOf(old, current)))
        assertTrue(AppUpdateManager.signerDigestsMatch(listOf(current), listOf(next), listOf(old, current, next)))
        assertFalse(AppUpdateManager.signerDigestsMatch(listOf(current), listOf(old), listOf(old)))
        assertFalse(AppUpdateManager.signerDigestsMatch(listOf(current), listOf(next), listOf(next)))
        assertTrue(AppUpdateManager.signerDigestsMatch(listOf(old, current), listOf(current, old), emptyList()))
        assertFalse(AppUpdateManager.signerDigestsMatch(listOf(old, current), listOf(current), listOf(old, current)))
        assertFalse(AppUpdateManager.signerDigestsMatch(emptyList(), listOf(current), listOf(current)))
        assertFalse(AppUpdateManager.signerDigestsMatch(listOf(current), emptyList(), listOf(current)))
        assertFalse(AppUpdateManager.signerDigestsMatch(emptyList(), emptyList(), listOf(current)))
    }
}
