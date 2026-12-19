package com.vidalwannabe.cicada.ui.compose.player

import android.media.AudioDeviceInfo
import com.vidalwannabe.cicada.R
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioOutputTest {
    @Test fun phoneUsesUnlabelledOutputButton() {
        assertEquals(AudioOutput(), audioOutput(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, "Phone"))
    }

    @Test fun headsetKeepsDeviceName() {
        val expected = AudioOutput(R.drawable.ic_headphones, "Galaxy Buds")
        assertEquals(expected, audioOutput(AudioDeviceInfo.TYPE_BLE_HEADSET, "Galaxy Buds"))
        assertEquals(expected, audioOutput(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, " Galaxy Buds "))
    }

    @Test fun explicitSpeakerTypeWinsOverName() {
        assertEquals(AudioOutput(R.drawable.ic_speaker_wave_3_24dp, "Sala"),
            audioOutput(AudioDeviceInfo.TYPE_BLE_SPEAKER, "Sala"))
    }

    @Test fun classicBluetoothUsesSpeakerNameWhenAvailable() {
        assertEquals(AudioOutput(R.drawable.ic_speaker_wave_3_24dp, "JBL Flip 6"),
            audioOutput(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, "JBL Flip 6"))
    }

    @Test fun wiredHeadphonesWithBlankNameKeepTheIcon() {
        assertEquals(AudioOutput(R.drawable.ic_headphones), audioOutput(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, " "))
    }
}
