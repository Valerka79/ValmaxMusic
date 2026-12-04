package com.metrolist.android.widget

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.metrolist.android.R
import kotlin.math.roundToInt

@Composable
internal fun ValmaxMiniSettingsDialog(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var ringColor by remember {
        mutableStateOf(
            ValmaxMiniPreferences.ringColor(context)
        )
    }


    var btVolume by remember {
        mutableStateOf(
            ValmaxMiniPreferences.volume(context, ValmaxMiniMode.BT)
        )
    }

    var speakerVolume by remember {
        mutableStateOf(
            ValmaxMiniPreferences.volume(context, ValmaxMiniMode.SPEAKER)
        )
    }

    var selected by remember {
        mutableStateOf(
            ValmaxMiniPreferences.selectedHeadsets(context)
        )
    }

    var permitted by remember {
        mutableStateOf(
            ValmaxMiniPreferences.hasBluetoothPermission(context)
        )
    }

    var devices by remember {
        mutableStateOf(
            ValmaxMiniPreferences.pairedHeadsets(context)
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            permitted = ValmaxMiniPreferences.hasBluetoothPermission(context)
            devices = ValmaxMiniPreferences.pairedHeadsets(context)
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.valmax_mini_dialog_title))
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.valmax_mini_bt) +
                        ": " + btVolume + "%"
                )

                Slider(
                    value = btVolume.toFloat(),
                    onValueChange = {
                        btVolume = it.roundToInt()
                    },
                    valueRange = 0f..100f,
                )

                Text(
                    stringResource(R.string.valmax_mini_speaker) +
                        ": " + speakerVolume + "%"
                )

                Slider(
                    value = speakerVolume.toFloat(),
                    onValueChange = {
                        speakerVolume = it.roundToInt()
                    },
                    valueRange = 0f..100f,
                )

                Text(
                    stringResource(R.string.valmax_mini_ring_color),
                    style = MaterialTheme.typography.titleMedium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ValmaxMiniPreferences.ringColors.forEach { color ->
                        RadioButton(
                            selected = ringColor == color,
                            onClick = { ringColor = color },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(color),
                                unselectedColor = Color(color),
                            ),
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    stringResource(R.string.valmax_mini_headsets),
                    style = MaterialTheme.typography.titleMedium,
                )

                if (!permitted) {
                    Text(
                        stringResource(R.string.valmax_mini_permission_desc)
                    )

                    if (Build.VERSION.SDK_INT >= 31) {
                        TextButton(
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.BLUETOOTH_CONNECT
                                )
                            }
                        ) {
                            Text(
                                stringResource(R.string.valmax_mini_permission)
                            )
                        }
                    }
                } else {
                    if (devices.isEmpty()) {
                        Text(
                            stringResource(R.string.valmax_mini_no_devices)
                        )
                    }

                    devices.forEach { device ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Checkbox(
                                checked = device.address in selected,
                                onCheckedChange = { checked ->
                                    selected =
                                        if (checked)
                                            selected + device.address
                                        else
                                            selected - device.address
                                },
                            )
                            Text(
                                device.name,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    ValmaxMiniPreferences.setVolume(
                        context, ValmaxMiniMode.BT, btVolume
                    )
                    ValmaxMiniPreferences.setVolume(
                        context, ValmaxMiniMode.SPEAKER, speakerVolume
                    )
                    ValmaxMiniPreferences.setHeadsets(
                        context, selected
                    )
                    ValmaxMiniPreferences.setRingColor(
                        context, ringColor
                    )
                    ValmaxMiniViews.requestRefresh(context)
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.valmax_mini_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}
