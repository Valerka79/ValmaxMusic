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
                    "listenBrainzToken" to "preserved",
                )

            val settings = Settings(backing)

            assertFalse(backing.hasKey("lastfmUsername"))
            assertFalse(backing.hasKey("lastfmSession"))
            assertFalse(backing.hasKey("lastFmUsername"))
            assertFalse(backing.hasKey("lastFmSession"))
            assertEquals("preserved", settings.listenBrainzToken)
        }
    }

    @Test
    fun acceptsOldBackupWithoutRestoringLastFm() {
        val backing = MapSettings()
        val settings = Settings(backing)
        val retired =
            listOf(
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
                        "listenBrainzToken",
                        SettingType.STRING,
                        "preserved",
                    ),
            )

        settings.importBackupSettings(backup)

        retired.forEach { assertFalse(backing.hasKey(it.key)) }
        assertEquals("preserved", settings.listenBrainzToken)
        assertFalse(
            settings.exportBackupSettings().entries.any {
                it.key.startsWith("lastfm", ignoreCase = true)
            },
        )
    }
}
