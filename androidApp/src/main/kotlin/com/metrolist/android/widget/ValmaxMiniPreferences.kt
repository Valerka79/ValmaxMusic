package com.metrolist.android.widget

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.core.content.ContextCompat

internal data class ValmaxHeadset(
    val name: String,
    val address: String,
)

internal object ValmaxMiniPreferences {

    val ringColors = listOf(
        0xFF00BCD4.toInt(),
        0xFF4CAF50.toInt(),
        0xFFFFD600.toInt(),
        0xFFF44336.toInt(),
        0xFFFFFFFF.toInt(),
    )

    fun ringColor(context: Context): Int =
        prefs(context).getInt("ring_color", ringColors.first())

    fun setRingColor(context: Context, color: Int) {
        if (color !in ringColors) return
        prefs(context).edit()
            .putInt("ring_color", color)
            .apply()
    }


    private fun prefs(context: Context) =
        context.getSharedPreferences(
            "valmax_mini_widgets",
            Context.MODE_PRIVATE,
        )

    fun volume(context: Context, mode: ValmaxMiniMode): Int =
        prefs(context).getInt(
            "volume_" + mode.name, 14
        ).coerceIn(0, 100)

    fun setVolume(
        context: Context,
        mode: ValmaxMiniMode,
        percent: Int,
    ) {
        prefs(context).edit()
            .putInt("volume_" + mode.name, percent.coerceIn(0, 100))
            .apply()
    }

    fun selectedHeadsets(context: Context): Set<String> =
        prefs(context)
            .getStringSet("headsets", emptySet())
            .orEmpty().toSet()

    fun setHeadsets(context: Context, addresses: Set<String>) {
        prefs(context).edit()
            .putStringSet("headsets", addresses.toSet())
            .apply()
    }

    fun hasBluetoothPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            if (Build.VERSION.SDK_INT >= 31)
                Manifest.permission.BLUETOOTH_CONNECT
            else
                Manifest.permission.BLUETOOTH,
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun pairedHeadsets(context: Context): List<ValmaxHeadset> {
        if (!hasBluetoothPermission(context)) return emptyList()

        return try {
            context.getSystemService(BluetoothManager::class.java)
                ?.adapter?.bondedDevices.orEmpty()
                .map {
                    ValmaxHeadset(
                        it.name ?: it.address,
                        it.address,
                    )
                }
                .sortedBy { it.name.lowercase() }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun isSelectedHeadsetConnected(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 28) return false
        if (!hasBluetoothPermission(context)) return false

        val selected = selectedHeadsets(context)
        if (selected.isEmpty()) return false

        val audio = context.getSystemService(AudioManager::class.java)
            ?: return false

        return try {
            audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                .any { device ->
                    val bluetooth =
                        device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                        device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER

                    bluetooth && selected.any {
                        it.equals(device.address, ignoreCase = true)
                    }
                }
        } catch (_: SecurityException) {
            false
        }
    }
}
