package com.metrolist.shared.settings

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class LegacyV13AccountSettingsTest {
    @Test
    fun removesRetiredLastFmAccounts() {
        for (version in listOf(0, 14)) {
            val backing =
                MapSettings(
                    "settingsMigrationVersion" to version,
                    "lastfmUsername" to "legacy",
                    "lastfmSession" to "legacy-session",
                    "lastFmUsername" to "current",
                    "lastFmSession" to "current-session",
                    "lyricsAiApiKey" to "preserved",
                    "listenBrainzToken" to "retired",
                )

            val settings = Settings(backing)

            assertFalse(backing.hasKey("lastfmUsername"))
            assertFalse(backing.hasKey("lastfmSession"))
            assertFalse(backing.hasKey("lastFmUsername"))
            assertFalse(backing.hasKey("lastFmSession"))
            assertFalse(backing.hasKey("listenBrainzToken"))
            assertEquals("preserved", settings.lyricsAiApiKey)
        }
    }

    @Test
    fun acceptsOldBackupWithoutRestoringLastFm() {
        val backing = MapSettings()
        val settings = Settings(backing)
        val retired =
            listOf(
                PortableSetting("listenBrainzToken", SettingType.STRING, "retired"),
                PortableSetting("listenBrainzUsername", SettingType.STRING, "retired"),
                PortableSetting("listenBrainzEnabled", SettingType.BOOLEAN, "false"),
                PortableSetting("listenBrainzUseNowPlaying", SettingType.BOOLEAN, "false"),
                PortableSetting("lastFmUsername", SettingType.STRING, "listener"),
                PortableSetting("lastFmSession", SettingType.STRING, "session"),
                PortableSetting("lastFmDelayPercent", SettingType.FLOAT, "0.5"),
                PortableSetting("lastFmMinDuration", SettingType.INT, "30"),
                PortableSetting("lastFmMaxDelay", SettingType.INT, "180"),
            )

        val backup =
            PortableSettings(
                entries =
                    retired + PortableSetting(
                        "lyricsAiApiKey",
                        SettingType.STRING,
                        "preserved",
                    ),
            )

        settings.importBackupSettings(backup)

        retired.forEach { assertFalse(backing.hasKey(it.key)) }
        assertEquals("preserved", settings.lyricsAiApiKey)
        assertFalse(
            settings.exportBackupSettings().entries.any {
                it.key.startsWith("lastfm", ignoreCase = true)
            },
        )
    }
}
