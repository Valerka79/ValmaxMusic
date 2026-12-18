/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.listentogether.ListenTogetherManager
import com.metrolist.shared.remoteapi.remoteApiSupported
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.PopupContent
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.mobile.MobileListenTogetherScreen
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

data class SharedIntegrationsHost(
    val platform: SettingsPlatform,
    val onClose: () -> Unit,
    val bottomContentPadding: Dp = 0.dp,
    val initialPage: SettingsPageId? = null,
    val deviceConnect: DeviceConnectSettingsHost? = null,
    val listenTogetherManager: ListenTogetherManager? = null,
    val onOpenListenTogether: (() -> Unit)? = null,
    val onOpenUrl: (String) -> Unit = {},
    val onCopyText: (String, String) -> Unit = { _, _ -> },
    /** Copies a secret. Hosts that can mark clipboard content as sensitive do so; others copy it as normal text. */
    val onCopySensitiveText: (String, String) -> Unit = onCopyText,
    /** Asks for the permission other devices need to reach this one, then reports whether it was granted. Null when none is needed. */
    val onRequestLocalNetworkAccess: (((Boolean) -> Unit) -> Unit)? = null,
    val onShareText: ((String) -> Unit)? = null,
    val onMessage: (String) -> Unit = {},
    val carLightsSettings: List<SettingsGroupRegistration>? = null,
)


@Composable
fun SharedIntegrationsScreen(
    host: SharedIntegrationsHost,
    modifier: Modifier = Modifier,
) {

    var showListenTogether by remember { mutableStateOf(host.initialPage == SettingsPageId.LISTEN_TOGETHER) }
    if (showListenTogether && host.listenTogetherManager != null) {
        NavigationBackHandler(onBack = { showListenTogether = false })
        MobileListenTogetherScreen(
            manager = host.listenTogetherManager,
            onBack = { showListenTogether = false },
            onCopyText = host.onCopyText,
            onShareText = host.onShareText,
            onMessage = host.onMessage,
            bottomInset = host.bottomContentPadding,
            initialSettings = true,
        )
        return
    }

    val discordPresenceStrings = rememberDiscordPresenceStrings()
    val settingsHost =
        SharedSettingsHost(
            platform = host.platform,
            onClose = host.onClose,
            title = stringResource(Res.string.integrations),
            bottomContentPadding = host.bottomContentPadding,
            initialPage = host.initialPage?.takeUnless {
                it == SettingsPageId.LISTEN_TOGETHER ||
                    it == SettingsPageId.DISCORD ||
                    it == SettingsPageId.LAST_FM ||
                    it == SettingsPageId.LISTEN_BRAINZ
            },
            singlePane = true,
            externalPages = setOf(SettingsPageId.LISTEN_TOGETHER),
            onOpenPage = { page ->
                when (page) {
                    SettingsPageId.LISTEN_TOGETHER -> host.onOpenListenTogether?.invoke() ?: run { showListenTogether = true }
                    else -> Unit
                }
            },
            refreshablePages = setOf(SettingsPageId.DISCORD),
            onPageRefresh = { pageId ->
                if (pageId == SettingsPageId.DISCORD) {
                    refreshDiscordPresence(host, discordPresenceStrings)
                }
            },
        )

    SharedSettingsRegistryScreen(
        host = settingsHost,
        modifier = modifier,
    ) { settingsRevision ->
        buildIntegrationsRegistry(
            host = host,
            revision = settingsRevision,
        )
    }

}

@Composable
private fun buildIntegrationsRegistry(
    host: SharedIntegrationsHost,
    @Suppress("UNUSED_PARAMETER") revision: Int,
): SettingsUiRegistry {
    val settings = Settings.shared
    val builder = SettingsUiRegistryBuilder()
    host.deviceConnect?.let { builder.deviceConnectPage(it) }
    if (remoteApiSupported) {
        builder.remoteApiPage(host.onCopyText, host.onCopySensitiveText, host.onRequestLocalNetworkAccess, host.onMessage)
    }
    if (host.listenTogetherManager != null || host.onOpenListenTogether != null) {
        builder.customPage(
            SettingsPageId.LISTEN_TOGETHER,
            stringResource(Res.string.listen_together),
            settingsPageSubtitle(
                stringResource(Res.string.settings_listen_together_overview),
                integrationStatus(settings.listenTogetherEnabled, settings.listenTogetherUsername, requiresAccount = true),
            ),
            MetrolistIcons.Outlined.Headphones,
            SettingsTone.BLUE,
            searchTerms =
                listOf(
                    stringResource(Res.string.listen_together_description),
                    stringResource(Res.string.username),
                    stringResource(Res.string.listen_together_server),
                    stringResource(Res.string.listen_together_blocked_users),
                    stringResource(Res.string.listen_together_auto_approval_joins),
                    stringResource(Res.string.listen_together_auto_approval_suggestions),
                    stringResource(Res.string.listen_together_sync_volume),
                    stringResource(Res.string.server_logs),
                ),
        )
    }
    host.carLightsSettings?.let { carLightsGroups ->
        builder.page(
            SettingsPageId.CAR_LIGHTS,
            stringResource(Res.string.car_lights_title),
            stringResource(Res.string.settings_car_lights_overview),
            MetrolistIcons.Outlined.DirectionsCar,
            SettingsTone.ORANGE,
            searchTerms =
                listOf(
                    stringResource(Res.string.car_lights_enable),
                    stringResource(Res.string.car_lights_auto_connect),
                    stringResource(Res.string.car_lights_search),
                    stringResource(Res.string.car_lights_zone_central),
                    stringResource(Res.string.car_lights_zone_doors),
                    stringResource(Res.string.car_lights_zone_rear),
                    stringResource(Res.string.car_lights_vivid),
                ),
        ) {
            groups(carLightsGroups)
        }
    }
    builder.rootGroup(
        stringResource(Res.string.integrations),
        *listOfNotNull(
            SettingsPageId.DEVICE_CONNECT.takeIf { host.deviceConnect != null },
            SettingsPageId.REMOTE_API.takeIf { remoteApiSupported },
            SettingsPageId.LISTEN_TOGETHER.takeIf { host.listenTogetherManager != null || host.onOpenListenTogether != null },
            SettingsPageId.CAR_LIGHTS.takeIf { host.carLightsSettings != null },
        ).toTypedArray(),
    )
    return builder.build()
}

@Composable
internal fun integrationStatus(
    enabled: Boolean,
    account: String? = null,
    requiresAccount: Boolean = false,
): String =
    when {
        !enabled -> stringResource(Res.string.integration_off)
        !account.isNullOrBlank() -> stringResource(Res.string.integration_on_account, account)
        requiresAccount -> stringResource(Res.string.integration_on_signed_out)
        else -> stringResource(Res.string.integration_on)
    }
