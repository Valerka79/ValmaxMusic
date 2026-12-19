@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metrolist.shared.cast.CastConnectionStatus
import com.metrolist.shared.cast.CastDevice
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.available_devices
import com.metrolist.shared.generated.resources.connected_devices
import com.metrolist.shared.generated.resources.disconnect_cast
import com.metrolist.shared.generated.resources.listen_together_connected
import com.metrolist.shared.generated.resources.no_compatible_devices
import com.metrolist.shared.generated.resources.no_device_connected
import com.metrolist.shared.generated.resources.no_device_found
import com.metrolist.shared.generated.resources.no_other_devices_nearby
import com.metrolist.shared.generated.resources.scrobble_connecting
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.utils.toPolygonShape
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConnectedDevicesContent(
    devices: List<CastDevice>,
    castState: CastState,
    onDeviceClick: (CastDevice) -> Unit,
    onDisconnectCast: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeButtonModifier: Modifier = Modifier,
) {
    val activeCast = castState.device.takeIf { Settings.shared.castEnabled && castState.status != CastConnectionStatus.DISCONNECTED }
    val availableCast = devices.filter { Settings.shared.castEnabled && it.id != activeCast?.id }
    val empty = activeCast == null && availableCast.isEmpty()
    val connectingLabel = stringResource(Res.string.scrobble_connecting)
    Column(
        modifier.fillMaxWidth().verticalScrollWithDrag(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SheetHeader(
            title = stringResource(Res.string.connected_devices),
            actions = { SheetCloseButton(onClick = onClose, modifier = closeButtonModifier) },
        )
        if (empty) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DeviceEmblem(large = true)
                Text(
                    stringResource(Res.string.no_device_found),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(Res.string.no_compatible_devices),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            DeviceSectionTitle(stringResource(Res.string.listen_together_connected))
            if (activeCast == null) {
                EmptyDeviceSection(stringResource(Res.string.no_device_connected))
            } else {
                val count = 1
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    activeCast?.let { device ->
                        ConnectedDeviceRow(
                            name = device.name,
                            subtitle =
                                if (castState.status ==
                                    CastConnectionStatus.CONNECTING
                                ) {
                                    connectingLabel
                                } else {
                                    protocolName(device.protocol)
                                },
                            icon = MetrolistIcons.Outlined.Cast,
                            index = 0,
                            count = count,
                            onClick = onDisconnectCast,
                            connected = true,
                            connecting = castState.status == CastConnectionStatus.CONNECTING,
                        )
                    }
                }
            }
            DeviceSectionTitle(stringResource(Res.string.available_devices))
            if (availableCast.isEmpty()) {
                Text(
                    stringResource(Res.string.no_other_devices_nearby),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    val count = availableCast.size
                    availableCast.forEachIndexed { index, device ->
                        ConnectedDeviceRow(
                            device.name,
                            protocolName(device.protocol),
                            MetrolistIcons.Outlined.Cast,
                            index,
                            count,
                            enabled = castState.status != CastConnectionStatus.CONNECTING,
                            onClick = { onDeviceClick(device) },
                        )
                    }
                }
            }
        }
        castState.error
            ?.takeIf {
                Settings.shared.castEnabled
            }?.let { Text(stringResource(it.stringResource), color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun DeviceSectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier.semantics {
                heading()
            },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DeviceEmblem(large: Boolean = false) {
    Box(
        Modifier
            .size(
                if (large) 136.dp else 56.dp,
            ).background(MaterialTheme.colorScheme.secondaryContainer, MaterialShapes.Cookie7Sided.toPolygonShape()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            MetrolistIcons.Outlined.Devices,
            null,
            Modifier.size(if (large) 40.dp else 20.dp),
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun EmptyDeviceSection(label: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DeviceEmblem()
        Text(label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f, fill = false))
    }
}

@Composable
private fun ConnectedDeviceRow(
    name: String,
    subtitle: String,
    icon: ImageVector,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    connected: Boolean = false,
    connecting: Boolean = false,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape =
            RoundedCornerShape(
                topStart = if (index == 0) 20.dp else 5.dp,
                topEnd = if (index == 0) 20.dp else 5.dp,
                bottomStart = if (index == count - 1) 20.dp else 5.dp,
                bottomEnd = if (index == count - 1) 20.dp else 5.dp,
            ),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (connecting) LoadingIndicator(Modifier.size(20.dp))
            if (connected) {
                IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
                    Icon(MetrolistIcons.Outlined.Close, stringResource(Res.string.disconnect_cast))
                }
            }
        }
    }
}
