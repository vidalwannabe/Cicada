package com.vidalwannabe.cicada.ui.compose.player

import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaRouter
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.vidalwannabe.cicada.R

internal data class AudioOutput(val icon: Int = R.drawable.ic_audio_output, val name: String? = null)

// Classic A2DP reports a shared type for headphones and speakers.
private val speakerName = Regex(
    """\b(speaker|caixa|soundbar|boombox|partybox|soundlink|megaboom|wonderboom|homepod|echo dot|jbl (flip|go|clip|charge|xtreme|pulse))""",
    RegexOption.IGNORE_CASE
)

internal fun audioOutput(type: Int, product: String): AudioOutput {
    val name = product.trim().takeIf { it.isNotEmpty() }
    val icon = when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE, AudioDeviceInfo.TYPE_UNKNOWN -> return AudioOutput()
        AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_HEARING_AID -> R.drawable.ic_headphones
        AudioDeviceInfo.TYPE_BLE_SPEAKER -> R.drawable.ic_speaker_wave_3_24dp
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> if (speakerName.containsMatchIn(product))
            R.drawable.ic_speaker_wave_3_24dp else R.drawable.ic_headphones
        else -> R.drawable.ic_audio_output
    }
    return AudioOutput(icon, name)
}

private val musicAttributes by lazy {
    AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()
}

private fun AudioManager.musicOutput(router: MediaRouter): AudioOutput {
    val route = router.getSelectedRoute(MediaRouter.ROUTE_TYPE_LIVE_AUDIO)
    if (Build.VERSION.SDK_INT >= 33) {
        val device = getAudioDevicesForAttributes(musicAttributes).firstOrNull()
        if (device != null) {
            // Android may return the phone model for an unnamed peripheral.
            val product = device.productName.toString().takeUnless { it.isBlank() || it == Build.MODEL }
            val bluetooth = device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP &&
                route.deviceType == MediaRouter.RouteInfo.DEVICE_TYPE_BLUETOOTH
            val name = product ?: if (bluetooth) route.name.toString() else ""
            return audioOutput(device.type, name)
        }
    }
    // Android 12 exposes the selected Bluetooth route but groups wired outputs with the phone.
    if (route.deviceType == MediaRouter.RouteInfo.DEVICE_TYPE_BLUETOOTH) {
        return audioOutput(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, route.name.toString())
    }
    if (route != router.defaultRoute) return AudioOutput(name = route.name.toString())
    val wired = getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull {
        it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_USB_HEADSET
    }
    return if (wired != null) audioOutput(wired.type, wired.productName.toString().takeUnless { it == Build.MODEL }.orEmpty()) else AudioOutput()
}

@Composable
internal fun rememberAudioOutput(): AudioOutput {
    val context = LocalContext.current
    var output by remember(context) { mutableStateOf(AudioOutput()) }
    LifecycleResumeEffect(context) {
        val audio = context.getSystemService(AudioManager::class.java)
        val router = context.getSystemService(MediaRouter::class.java)
        fun refresh() {
            output = audio.musicOutput(router)
        }
        // Switching between connected devices need not add or remove an audio port.
        val routes = object : MediaRouter.SimpleCallback() {
            override fun onRouteSelected(router: MediaRouter, type: Int, info: MediaRouter.RouteInfo) = refresh()
            override fun onRouteChanged(router: MediaRouter, info: MediaRouter.RouteInfo) = refresh()
        }
        val devices = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = refresh()
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = refresh()
        }
        router.addCallback(MediaRouter.ROUTE_TYPE_LIVE_AUDIO, routes)
        audio.registerAudioDeviceCallback(devices, null)
        refresh()
        onPauseOrDispose {
            audio.unregisterAudioDeviceCallback(devices)
            router.removeCallback(routes)
        }
    }
    return output
}
