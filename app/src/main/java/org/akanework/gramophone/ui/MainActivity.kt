/*
 *     Copyright (C) 2024 Akane Foundation
 *
 *     Gramophone is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Gramophone is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.akanework.gramophone.ui

import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Choreographer
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.DefaultMediaNotificationProvider
import coil3.imageLoader
import androidx.lifecycle.lifecycleScope
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.appPreferences
import org.akanework.gramophone.core.playback.PlaybackConnection
import org.akanework.gramophone.core.playback.PlaybackController
import org.akanework.gramophone.logic.enableEdgeToEdgeProperly
import org.akanework.gramophone.logic.getBooleanStrict
import org.akanework.gramophone.logic.postAtFrontOfQueueAsync
import org.akanework.gramophone.ui.compose.CicadaApp
import org.akanework.gramophone.ui.compose.player.PlayerSessionListener

/**
 * MainActivity:
 *   Core of gramophone, one and the only activity
 * used across the application.
 *
 * @author AkaneTan, nift4
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val PERMISSION_READ_MEDIA_AUDIO = 100
        const val PLAYBACK_AUTO_START_FOR_FGS = "AutoStartFgs"
    }

    // Import our viewModels.
    val libraryViewModel: LibraryViewModel by viewModels()
    val startingActivity = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {}

    private val handler = Handler(Looper.getMainLooper())
    private var ready = false
    private var autoPlay = false
    private lateinit var playbackConnection: PlaybackConnection
    val playback: PlaybackController get() = playbackConnection
    internal val playbackSession get() = playbackConnection.session
    internal val playerSessionListener by lazy { PlayerSessionListener(lifecycleScope) }

    fun updateLibrary(then: (() -> Unit)? = null) {
        if (libraryViewModel.mediaItemList.value == null) {
            libraryViewModel.indexInitially(this)
            return
        }
        libraryViewModel.refreshLibrary(applicationContext, then)
    }

    /**
     * onCreate - core of MainActivity.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeProperly()
        autoPlay = savedInstanceState == null && (
            intent?.extras?.getBoolean(PLAYBACK_AUTO_START_FOR_FGS, false) == true ||
                appPreferences().getBooleanStrict("autoplay", false)
            )
        window.decorView.setBackgroundColor(ContextCompat.getColor(this, R.color.contrast_colorBackground))
        playbackConnection = PlaybackConnection(this, playerSessionListener) {
            consumeAutoPlay()
        }
        lifecycle.addObserver(playbackConnection)
        libraryViewModel.indexing.observe(this) { percent ->
            if (percent == null && libraryViewModel.mediaItemList.value != null) reportFullyDrawn()
        }
        setContent { CicadaApp(this) }

        if (hasAudioAccess()) {
            if (libraryViewModel.mediaItemList.value == null) updateLibrary() else reportFullyDrawn()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(audioPermission), PERMISSION_READ_MEDIA_AUDIO)
        }
    }

    private val audioPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            android.Manifest.permission.READ_MEDIA_AUDIO else android.Manifest.permission.READ_EXTERNAL_STORAGE

    private fun hasAudioAccess() =
        ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED

    internal var needsAudioAccess by androidx.compose.runtime.mutableStateOf(false)
        private set

    override fun onResume() {
        super.onResume()
        if (needsAudioAccess && hasAudioAccess()) {
            needsAudioAccess = false
            updateLibrary()
        }
    }

    // https://twitter.com/Piwai/status/1529510076196630528
    override fun reportFullyDrawn() {
        if (ready) return
        ready = true
        Choreographer.getInstance().postFrameCallback {
            handler.postAtFrontOfQueueAsync {
                super.reportFullyDrawn()
            }
        }
    }

    /**
     * onRequestPermissionResult:
     *   Update library after permission is granted.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_READ_MEDIA_AUDIO) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                updateLibrary()
            } else {
                reportFullyDrawn()
                needsAudioAccess = true
            }
        }
    }

    @OptIn(UnstableApi::class)
    override fun onDestroy() {
        // https://github.com/androidx/media/issues/805
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.UPSIDE_DOWN_CAKE
            && (playbackSession.value?.playWhenReady != true || playbackSession.value?.mediaItemCount == 0)
        ) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(DefaultMediaNotificationProvider.DEFAULT_NOTIFICATION_ID)
        }
        super.onDestroy()
        // we don't ever want covers to be the cause of service being killed by too high mem usage
        // (this is placed after super.onDestroy() to make sure the composition is disposed)
        imageLoader.memoryCache?.clear()
    }

    private fun consumeAutoPlay(): Boolean {
        return autoPlay.also { autoPlay = false }
    }
}
