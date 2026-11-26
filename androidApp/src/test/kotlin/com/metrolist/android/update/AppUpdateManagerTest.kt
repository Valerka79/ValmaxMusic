package com.metrolist.android.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {
    @Test
    fun apkSelectionPicksTheUniversalApk() {
        assertEquals("ValmaxMusic.apk", releaseWithAssets("ValmaxMusic.apk", "valmaxmusic-android-14.0.0-arm64-v8a.apk").apk?.name)
        assertEquals(
            "ValmaxMusic.apk",
            releaseWithAssets("ValmaxMusic-izzy.apk", "ValmaxMusic-with-Google-Cast.apk", "ValmaxMusic.apk").apk?.name,
        )
        assertEquals("valmaxmusic-android-14.0.0.apk", releaseWithAssets("valmaxmusic-android-14.0.0.apk").apk?.name)
        assertEquals("valmaxmusic-android-14.0.0-universal.apk", releaseWithAssets("valmaxmusic-android-14.0.0-universal.apk").apk?.name)
    }

    @Test
    fun apkSelectionRejectsAbiSpecificIncompleteAndAmbiguousAssets() {
        assertNull(releaseWithAssets("valmaxmusic-android-14.0.0-arm64-v8a.apk").apk)
        assertNull(releaseWithAssets("valmaxmusic-android-14.0.0-debug.apk").apk)
        assertNull(releaseWithAssets("valmaxmusic-android-13.0.0.apk").apk)
        assertNull(releaseWithAssets("unknown.apk").apk)
        val incomplete = releaseWithAssets("ValmaxMusic.apk")
        assertNull(incomplete.copy(assets = incomplete.assets.map { it.copy(state = "new") }).apk)
        assertNull(releaseWithAssets("ValmaxMusic.apk", "VALMAXMUSIC.APK").apk)
    }

    private fun releaseWithAssets(vararg names: String) =
        GitHubRelease(
            tagName = "v14.0.0",
            htmlUrl = "https://github.com/Valerka79/ValmaxMusic/releases/tag/v14.0.0",
            assets = names.map { GitHubReleaseAsset(it, "uploaded", 100, downloadUrl = "https://example.com/$it") },
        )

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
