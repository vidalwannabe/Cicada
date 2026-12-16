package org.akanework.gramophone.ui.components

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.BlendMode
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.media.AudioManager
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.PathInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.OptIn
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.view.isNotEmpty
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionManager
import coil3.dispose
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import com.google.android.material.bottomsheet.BottomSheetDragHandleView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.slider.OverlaySlider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.android.material.transition.MaterialContainerTransform
import kotlin.math.absoluteValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.akanework.gramophone.R
import org.akanework.gramophone.core.playback.SessionDetails
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.logic.GramophonePlaybackService
import org.akanework.gramophone.logic.dpToPx
import org.akanework.gramophone.logic.fadInAnimation
import org.akanework.gramophone.logic.fadOutAnimation
import org.akanework.gramophone.logic.playOrPause
import org.akanework.gramophone.logic.setTextAnimation
import org.akanework.gramophone.logic.setTimer
import org.akanework.gramophone.logic.ui.coolCrossfade
import org.akanework.gramophone.logic.updateMargin
import org.akanework.gramophone.logic.utils.DatabaseUtils
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.components.background.PlayerArtwork
import org.akanework.gramophone.ui.components.controls.FavoriteControls
import org.akanework.gramophone.ui.components.controls.PlaybackProgress
import org.akanework.gramophone.ui.components.controls.ProgressControls
import org.akanework.gramophone.ui.components.controls.showPlayerTrackMenu
import org.akanework.gramophone.ui.components.lyrics.LyricAdapter
import org.akanework.gramophone.ui.components.lyrics.LyricsScrollController
import org.akanework.gramophone.ui.components.queue.QueueAdapter
import org.akanework.gramophone.ui.components.queue.QueueMoveCallback
import org.akanework.gramophone.ui.components.queue.QueueSnapshot

@SuppressLint("SetTextI18n")
class FullBottomSheet @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr, defStyleRes),
    Player.Listener {

    private val activity
        get() = context as MainActivity
    private var instance: MediaController? = null
    private val favorites: FavoriteControls
    private val progress: ProgressControls
    var minimize: (() -> Unit)? = null

    private var wrappedContext: Context? = null
    private var isUserTracking = false
    private var runnableRunning = false
    private var firstTime = false

    val interpolator = PathInterpolator(0.4f, 0.2f, 0f, 1f)

    companion object {
        const val SLIDER_UPDATE_INTERVAL = 100L
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
    }

    private fun buildShrinkAnimator(
        isShrink: Boolean = true,
        shrinkValue: Float = CicadaMotion.ARTWORK_SCRUB_SCALE,
        completion: (() -> Unit)? = null
    ) {
        if (bottomSheetFullCoverFrame.isVisible) {
            val scaleX = PropertyValuesHolder.ofFloat(
                SCALE_X,
                if (isShrink) 1f else shrinkValue,
                if (isShrink) shrinkValue else 1f
            )
            val scaleY = PropertyValuesHolder.ofFloat(
                SCALE_Y,
                if (isShrink) 1f else shrinkValue,
                if (isShrink) shrinkValue else 1f
            )
            bottomSheetFullCoverFrame.apply {
                val animator = ObjectAnimator.ofPropertyValuesHolder(this, scaleX, scaleY)
                animator.duration = CicadaMotion.ARTWORK_SCALE_MS
                animator.interpolator = DecelerateInterpolator()
                animator.doOnEnd {
                    fullCoverFrameCoordinateX = bottomSheetFullCoverFrame.left +
                            if (isShrink) (bottomSheetFullCoverFrame.height * ((1f - shrinkValue) / 2)).toInt() else 0
                    fullCoverFrameCoordinateY = bottomSheetFullCoverFrame.top +
                            if (isShrink) (bottomSheetFullCoverFrame.height * ((1f - shrinkValue) / 2)).toInt() else 0
                    fullCoverFrameScale = bottomSheetFullCoverFrame.height *
                            (if (isShrink) shrinkValue else 1f) / 48.dpToPx(context).toFloat() - 1f
                    completion?.let {
                        it()
                    }
                }
                animator.start()
            }
        }
    }

    private val touchListener = object : OverlaySlider.OnSliderTouchListener {
        override fun onStartTrackingTouch(slider: OverlaySlider) {
            isUserTracking = true
            handler.postDelayed({
                if (isUserTracking && bottomSheetFullCoverFrame.scaleX == 1.0F) {
                    buildShrinkAnimator()
                }
            }, CicadaMotion.SCRUB_HOLD_MS)
        }

        override fun onStopTrackingTouch(slider: OverlaySlider) {
            val mediaId = instance?.currentMediaItem?.mediaId
            if (mediaId != null) {
                instance?.seekTo((slider.value.toLong()))
                updateLyric()
            }
            isUserTracking = false
            if (bottomSheetFullCoverFrame.scaleX >= CicadaMotion.ARTWORK_SCRUB_SCALE &&
                bottomSheetFullCoverFrame.scaleX < 1.0F
            ) {
                buildShrinkAnimator(false)
            }
        }
    }

    private val volumeChangeListener = OverlaySlider.OnChangeListener { _, value, fromUser ->
        if (fromUser) {
            if ((currentVolume - value.toInt()).absoluteValue >= 1) {
                currentVolume = value.toInt()
                activity.lifecycleScope.launch(Dispatchers.IO) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, value.toInt(), 0)
                }
            }
        }
    }

    private val volumeTouchListener = object : OverlaySlider.OnSliderTouchListener {
        override fun onStartTrackingTouch(slider: OverlaySlider) {
            volumeLock = true
        }

        override fun onStopTrackingTouch(slider: OverlaySlider) {
            volumeLock = false
        }

    }

    private val bottomSheetFullCover: ImageView
    private val bottomSheetFullTitle: TextView
    private val bottomSheetFullSubtitle: TextView
    private val bottomSheetFullSubtitleUnder: TextView
    private val bottomSheetFullControllerButton: MaterialButton
    private val bottomSheetFullNextButton: MaterialButton
    private val bottomSheetFullPreviousButton: MaterialButton
    private val bottomSheetFullDurationBack: TextView
    private val bottomSheetFullPositionBack: TextView
    private val bottomSheetShuffleButton: MaterialButton
    private val bottomSheetLoopButton: MaterialButton
    private val bottomSheetPlaylistButton: MaterialButton
    private val bottomSheetTimerButton: MaterialButton
    private val bottomSheetInfinityButton: MaterialButton
    private val bottomSheetFullLyricButton: MaterialButton
    private val bottomSheetFullLyricButtonUnder: MaterialButton
    private val bottomSheetPlaylistButtonUnder: MaterialButton
    private val bottomSheetFullSlider: OverlaySlider
    private val bottomSheetFullCoverFrame: MaterialCardView
    private val bottomSheetFullControllerFrame: ConstraintLayout
    private val bottomSheetFullLyricRecyclerView: RecyclerView
    private val bottomSheetFullLyricList: MutableList<MediaStoreUtils.Lyric> = mutableListOf()
    private val bottomSheetFullLyricAdapter = LyricAdapter(
        context, bottomSheetFullLyricList, interpolator, ::lyricPositionMs
    ) { timestamp ->
        instance?.apply {
            seekTo(timestamp)
            if (!isPlaying) play()
        }
    }
    private val bottomSheetFullLyricLinearLayoutManager = CustomLinearLayoutManager(context)
    private val bottomSheetFullDragHandle: BottomSheetDragHandleView
    private val bottomSheetFullTextLayout: View
    private val bottomSheetFullHeaderFrame: ConstraintLayout
    private val bottomSheetFullPlaylistFrame: ConstraintLayout
    private val bottomSheetFullPlaylistCover: ImageView
    private val bottomSheetFullPlaylistTitle: TextView
    private val bottomSheetFullPlaylistSubtitle: TextView
    private val bottomSheetFullPlaylistSubtitleUnder: TextView
    private val bottomSheetFullPlaylistRecyclerView: RecyclerView
    private val bottomSheetFullPlaylistAdapter: QueueAdapter
    private val bottomSheetFullPlaylistCoverFrame: MaterialCardView
    private val bottomSheetQualityOverlay: View
    private val bottomSheetQualityFrame: View
    private val bottomSheetQualityCard: View
    private val bottomSheetStarButton: MaterialButton
    private val bottomSheetVolumeStartOverlayImageView: ImageView
    private val bottomSheetVolumeEndOverlayImageView: ImageView
    private val bottomSheetVolumeSlider: OverlaySlider
    private val bottomSheetVolumeSliderFrame: View
    private val bottomSheetStarButtonBackground: ImageView
    private val bottomSheetStarButtonPlaylist: MaterialButton
    private val bottomSheetStarButtonPlaylistBackground: ImageView
    private val bottomSheetMoreButtonBackground: ImageView
    private val bottomSheetMoreButtonPlaylistBackground: ImageView
    private val bottomSheetActionBar: LinearLayout
    private val bottomSheetFadingVerticalEdgeLayout: FadingVerticalEdgeLayout
    private var playlistNowPlaying: TextView? = null
    private var playlistNowPlayingCover: ImageView? = null
    private var triggerLock: Boolean = false
    var bottomSheetFullBlendView: BlendView? = null
    private val artwork: PlayerArtwork
    private var hideJob: Job? = null
    private var startY = 0f
    private var isScrollingDown = false
    private var animationBroadcastLock = false
    private val audioManager: AudioManager
    private var volumeChangeReceiver: VolumeChangeReceiver
    private val volumeChangeReceiverIntentFilter: IntentFilter
    private var volumeLock = false
    private var currentVolume: Int = 0
    private var hasScheduledShowJob = false
    var fullCoverFrameCoordinateX: Int = 0
    var fullCoverFrameCoordinateY: Int = 0
    var playlistCoverCoordinateX: Int = 0
    var playlistCoverCoordinateY: Int = 0
    var fullCoverFrameScale: Float = 0f
    var playlistCoverScale: Float = 0f
    var isPlaylistEnabled: Boolean = false
    private val lyricScroll = LyricsScrollController(
        context, bottomSheetFullLyricList, bottomSheetFullLyricAdapter,
        bottomSheetFullLyricLinearLayoutManager
    ) { alpha > 0f }

    private val overlayPaint = Paint().apply {
        blendMode = BlendMode.OVERLAY
        xfermode = PorterDuffXfermode(PorterDuff.Mode.OVERLAY)
    }

    init {
        inflate(context, R.layout.full_player, this)
        bottomSheetFullCoverFrame = findViewById(R.id.album_cover_frame)
        bottomSheetFullCover = findViewById(R.id.full_sheet_cover)
        bottomSheetFullTitle = findViewById(R.id.full_song_name)
        bottomSheetFullSubtitle = findViewById(R.id.full_song_artist)
        bottomSheetFullSubtitleUnder = findViewById(R.id.full_song_artist_under)
        bottomSheetFullPreviousButton = findViewById(R.id.sheet_previous_song)
        bottomSheetFullControllerButton = findViewById(R.id.sheet_mid_button)
        bottomSheetFullNextButton = findViewById(R.id.sheet_next_song)
        bottomSheetFullPositionBack = findViewById(R.id.position_back)
        bottomSheetFullDurationBack = findViewById(R.id.duration_back)
        bottomSheetFullSlider = findViewById(R.id.slider_vert)
        bottomSheetFullLyricButton = findViewById(R.id.lyric_btn)
        bottomSheetShuffleButton = findViewById(R.id.sheet_random)
        bottomSheetLoopButton = findViewById(R.id.sheet_loop)
        bottomSheetTimerButton = findViewById(R.id.timer)
        bottomSheetPlaylistButton = findViewById(R.id.playlist)
        bottomSheetFullLyricRecyclerView = findViewById(R.id.lyric_frame)
        bottomSheetFullDragHandle = findViewById(R.id.drag)
        bottomSheetFullTextLayout = findViewById(R.id.textLayout)
        bottomSheetFullHeaderFrame = findViewById(R.id.playlist_frame)
        bottomSheetFullPlaylistFrame = findViewById(R.id.playlist_content)
        bottomSheetFullPlaylistCover = findViewById(R.id.playlist_demo_cover)
        artwork = PlayerArtwork(bottomSheetFullCover, bottomSheetFullPlaylistCover)
        bottomSheetFullPlaylistCoverFrame = findViewById(R.id.playlist_cover_frame)
        bottomSheetFullControllerFrame = findViewById(R.id.controls)
        bottomSheetFullPlaylistTitle = findViewById(R.id.playlist_song_name)
        bottomSheetFullPlaylistSubtitle = findViewById(R.id.playlist_song_artist)
        bottomSheetFullPlaylistSubtitleUnder = findViewById(R.id.playlist_song_artist_under)
        bottomSheetFullPlaylistRecyclerView = findViewById(R.id.playlist_recyclerview)
        bottomSheetStarButton = findViewById(R.id.star_btn)
        bottomSheetVolumeStartOverlayImageView = findViewById(R.id.volume_icon_start_bottom)
        bottomSheetVolumeEndOverlayImageView = findViewById(R.id.volume_icon_end_bottom)
        bottomSheetVolumeSlider = findViewById(R.id.slider_volume)
        bottomSheetVolumeSliderFrame = findViewById(R.id.volume_frame)
        bottomSheetStarButtonBackground = findViewById(R.id.star_bg)
        bottomSheetStarButtonPlaylist = findViewById(R.id.star_btn_playlist)
        bottomSheetStarButtonPlaylistBackground = findViewById(R.id.star_btn_playlist_bg)
        bottomSheetMoreButtonBackground = findViewById(R.id.more_bg)
        bottomSheetMoreButtonPlaylistBackground = findViewById(R.id.more_btn_playlist_bg)
        bottomSheetInfinityButton = findViewById(R.id.sheet_infinity)
        bottomSheetActionBar = findViewById(R.id.actionBar)
        bottomSheetQualityOverlay = findViewById(R.id.quality_overlay)
        bottomSheetQualityFrame = findViewById(R.id.quality_frame)
        bottomSheetQualityCard = findViewById(R.id.quality_card)
        bottomSheetFadingVerticalEdgeLayout = findViewById(R.id.fadingEdgeLayout)
        bottomSheetFullLyricButtonUnder = findViewById(R.id.lyric_btn_under)
        bottomSheetPlaylistButtonUnder = findViewById(R.id.playlist_under)

        bottomSheetFullPlaylistAdapter = QueueAdapter(
            currentIndex = { instance?.currentMediaItemIndex ?: 0 },
            remove = { instance?.removeMediaItem(it) },
            select = { instance?.seekToDefaultPosition(it) },
            move = { from, to -> instance?.moveMediaItem(from, to) }
        )
        val callback: ItemTouchHelper.Callback =
            QueueMoveCallback(bottomSheetFullPlaylistAdapter::onRowMoved)
        val touchHelper = ItemTouchHelper(callback)
        bottomSheetFullPlaylistRecyclerView.layoutManager = LinearLayoutManager(context)
        bottomSheetFullPlaylistRecyclerView.adapter = bottomSheetFullPlaylistAdapter
        touchHelper.attachToRecyclerView(bottomSheetFullPlaylistRecyclerView)

        bottomSheetFullPlaylistSubtitleUnder.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetFullSubtitleUnder.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)

        bottomSheetFullDurationBack.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetFullPositionBack.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetQualityOverlay.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetQualityFrame.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)

        bottomSheetVolumeStartOverlayImageView.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetVolumeEndOverlayImageView.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetStarButtonBackground.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetStarButtonPlaylistBackground.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetMoreButtonBackground.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetMoreButtonPlaylistBackground.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetFullLyricButtonUnder.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)
        bottomSheetPlaylistButtonUnder.setLayerType(LAYER_TYPE_HARDWARE, overlayPaint)


        doOnLayout {
            fullCoverFrameCoordinateX = bottomSheetFullCoverFrame.left
            fullCoverFrameCoordinateY = bottomSheetFullCoverFrame.top
            fullCoverFrameScale = bottomSheetFullCoverFrame.height / 48.dpToPx(context).toFloat() - 1f
        }

        ViewCompat.setOnApplyWindowInsetsListener(bottomSheetFullLyricRecyclerView) { v, insets ->
            val myInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout()
            )
            v.updateMargin {
                left = -myInsets.left
                top = -myInsets.top
                right = -myInsets.right
                bottom = -myInsets.bottom
            }
            v.setPadding(myInsets.left, myInsets.top, myInsets.right, myInsets.bottom)
            return@setOnApplyWindowInsetsListener WindowInsetsCompat.Builder(insets)
                .setInsets(
                    WindowInsetsCompat.Type.systemBars()
                            or WindowInsetsCompat.Type.displayCutout(), Insets.NONE
                )
                .setInsetsIgnoringVisibility(
                    WindowInsetsCompat.Type.systemBars()
                            or WindowInsetsCompat.Type.displayCutout(), Insets.NONE
                )
                .build()
        }

        for (buttonId in listOf(R.id.more_btn, R.id.more_btn_playlist)) {
            val button = findViewById<View>(buttonId)
            button.contentDescription = context.getString(R.string.track_options)
            button.setOnClickListener { anchor ->
                val track = instance?.currentMediaItem ?: return@setOnClickListener
                activity.showPlayerTrackMenu(anchor, track) { minimize?.invoke() }
            }
        }

        bottomSheetTimerButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            details.openTimer(::showTimerPicker)
        }

        bottomSheetLoopButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            when (instance?.repeatMode) {
                Player.REPEAT_MODE_OFF -> {
                    bottomSheetInfinityButton.isChecked = false
                    bottomSheetInfinityButton.isEnabled = false
                    instance?.repeatMode = Player.REPEAT_MODE_ALL
                }

                Player.REPEAT_MODE_ALL -> {
                    instance?.repeatMode = Player.REPEAT_MODE_ONE
                }

                Player.REPEAT_MODE_ONE -> {
                    bottomSheetInfinityButton.isEnabled = true
                    instance?.repeatMode = Player.REPEAT_MODE_OFF
                }

                else -> throw IllegalStateException()
            }
        }

        favorites = FavoriteControls(this, ::setFavorite)
        activity.libraryViewModel.privatePlaylistList.observe(activity) { updateFavStatus() }

        bottomSheetInfinityButton.addOnCheckedChangeListener { it, isChecked ->
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            if (isChecked) {
                bottomSheetLoopButton.isChecked = false
                bottomSheetLoopButton.isEnabled = false
                instance?.repeatMode = Player.REPEAT_MODE_ONE
            } else {
                bottomSheetLoopButton.isEnabled = true
                instance?.repeatMode = Player.REPEAT_MODE_OFF
            }
        }

        bottomSheetFullPlaylistCoverFrame.setOnClickListener {
            if (bottomSheetFullLyricButton.isChecked) {
                bottomSheetFullLyricButton.isChecked = false
            }
            if (bottomSheetPlaylistButton.isChecked) {
                bottomSheetPlaylistButton.isChecked = false
            }
        }

        bottomSheetPlaylistButton.addOnCheckedChangeListener { _, isChecked ->
            bottomSheetPlaylistButtonUnder.isChecked = isChecked
            if (triggerLock) {
                triggerLock = false
                return@addOnCheckedChangeListener
            }
            if (isChecked && !bottomSheetFullLyricButton.isChecked) {
                changeMovableFrame(false)
                bottomSheetFullPlaylistAdapter.scrollToCurrent()
                isPlaylistEnabled = true
                bottomSheetFullHeaderFrame.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS) {
                    manipulateTopOverlayVisibility(VISIBLE)
                    playlistCoverCoordinateX =
                        bottomSheetFullPlaylistCoverFrame.left + bottomSheetFullHeaderFrame.left
                    playlistCoverCoordinateY =
                        bottomSheetFullPlaylistCoverFrame.top + bottomSheetFullHeaderFrame.top
                    playlistCoverScale =
                        bottomSheetFullPlaylistCoverFrame.height / 48.dpToPx(context).toFloat() - 1f
                }
                bottomSheetFullPlaylistFrame.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                bottomSheetFullBlendView?.animateBlurRadius(false, CicadaMotion.PANEL_TRANSITION_MS)
            } else if (bottomSheetFullLyricButton.isChecked) {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                triggerLock = true
                bottomSheetFullLyricButton.isChecked = false
                bottomSheetFadingVerticalEdgeLayout.changeOverlayVisibility(false)
                bottomSheetFadingVerticalEdgeLayout.fadOutAnimation(
                    interpolator,
                    CicadaMotion.PANEL_TRANSITION_MS
                )
                bottomSheetFullPlaylistFrame.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                hideJob?.cancel()
                if (bottomSheetFullControllerButton.isGone || bottomSheetFullControllerButton.isInvisible) {
                    showEveryController()
                }
            } else {
                changeMovableFrame(true)
                isPlaylistEnabled = false
                bottomSheetFullHeaderFrame.fadOutAnimation(
                    interpolator, CicadaMotion.PANEL_TRANSITION_MS, GONE
                )
                bottomSheetFullPlaylistFrame.fadOutAnimation(
                    interpolator, CicadaMotion.PANEL_TRANSITION_MS, GONE
                )
                bottomSheetFullBlendView?.animateBlurRadius(true, CicadaMotion.PANEL_TRANSITION_MS)
            }
        }

        bottomSheetFullLyricButton.addOnCheckedChangeListener { _, isChecked ->
            bottomSheetFullLyricButtonUnder.isChecked = isChecked
            if (triggerLock) {
                triggerLock = false
                return@addOnCheckedChangeListener
            }
            if (isChecked && !bottomSheetPlaylistButton.isChecked) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                changeMovableFrame(false)
                isPlaylistEnabled = true
                bottomSheetFullHeaderFrame.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS) {
                    manipulateTopOverlayVisibility(VISIBLE)
                    playlistCoverCoordinateX =
                        bottomSheetFullPlaylistCoverFrame.left + bottomSheetFullHeaderFrame.left
                    playlistCoverCoordinateY =
                        bottomSheetFullPlaylistCoverFrame.top + bottomSheetFullHeaderFrame.top
                    playlistCoverScale =
                        bottomSheetFullPlaylistCoverFrame.height / 48.dpToPx(context).toFloat() - 1f
                }
                bottomSheetFadingVerticalEdgeLayout.setPadding(
                    bottomSheetFadingVerticalEdgeLayout.paddingLeft,
                    bottomSheetFadingVerticalEdgeLayout.paddingTop,
                    bottomSheetFadingVerticalEdgeLayout.paddingRight,
                    if (context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT)
                        getDistanceToBottom(bottomSheetFullSlider)
                    else
                        0
                )
                bottomSheetFadingVerticalEdgeLayout.fadInAnimation(
                    interpolator, CicadaMotion.PANEL_TRANSITION_MS
                ) {
                    bottomSheetFadingVerticalEdgeLayout.changeOverlayVisibility(true)
                }
                hideControllerJob()
                bottomSheetFullBlendView?.animateBlurRadius(false, CicadaMotion.PANEL_TRANSITION_MS)
            } else if (bottomSheetPlaylistButton.isChecked) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                triggerLock = true
                bottomSheetPlaylistButton.isChecked = false
                bottomSheetFullPlaylistFrame.fadOutAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                bottomSheetFadingVerticalEdgeLayout.setPadding(
                    bottomSheetFadingVerticalEdgeLayout.paddingLeft,
                    bottomSheetFadingVerticalEdgeLayout.paddingTop,
                    bottomSheetFadingVerticalEdgeLayout.paddingRight,
                    if (context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT)
                        getDistanceToBottom(bottomSheetFullSlider)
                    else
                        0
                )
                bottomSheetFadingVerticalEdgeLayout.fadInAnimation(
                    interpolator, CicadaMotion.PANEL_TRANSITION_MS
                ) {
                    bottomSheetFadingVerticalEdgeLayout.changeOverlayVisibility(true)
                }
                hideControllerJob()
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                changeMovableFrame(true)
                isPlaylistEnabled = false
                bottomSheetFullHeaderFrame.fadOutAnimation(
                    interpolator, CicadaMotion.PANEL_TRANSITION_MS, GONE
                )
                bottomSheetFadingVerticalEdgeLayout.changeOverlayVisibility(false)
                bottomSheetFadingVerticalEdgeLayout.fadOutAnimation(
                    interpolator, CicadaMotion.PANEL_TRANSITION_MS, GONE
                )

                hideJob?.cancel()
                if (bottomSheetFullControllerButton.isGone || bottomSheetFullControllerButton.isInvisible) {
                    showEveryController()
                }
                bottomSheetFullBlendView?.animateBlurRadius(true, CicadaMotion.PANEL_TRANSITION_MS)
            }
        }

        bottomSheetFullControllerButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            if (instance?.isPlaying == true && bottomSheetFullCoverFrame.scaleX == 1.0F) {
                buildShrinkAnimator(shrinkValue = CicadaMotion.ARTWORK_PAUSED_SCALE)
            } else if (bottomSheetFullCoverFrame.scaleX == CicadaMotion.ARTWORK_PAUSED_SCALE) {
                buildShrinkAnimator(false, CicadaMotion.ARTWORK_PAUSED_SCALE)
            }
            instance?.playOrPause()
            if (instance?.isPlaying == true && instance?.currentMediaItem?.mediaMetadata?.extras?.getLong("Duration") != null) {
                updateLyric(resume = true)
            }
        }
        bottomSheetFullPreviousButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            instance?.seekToPreviousMediaItem()
        }
        bottomSheetFullNextButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            instance?.seekToNextMediaItem()
        }
        bottomSheetShuffleButton.addOnCheckedChangeListener { _, isChecked ->
            instance?.shuffleModeEnabled = isChecked
        }

        progress = ProgressControls(this, bottomSheetFullSlider)
        bottomSheetFullSlider.addOnSliderTouchListener(touchListener)

        bottomSheetShuffleButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }

        bottomSheetStarButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }

        bottomSheetStarButtonPlaylist.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }

        bottomSheetFullLyricButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }

        bottomSheetPlaylistButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }

        bottomSheetFullLyricRecyclerView.layoutManager = bottomSheetFullLyricLinearLayoutManager
        bottomSheetFullLyricRecyclerView.adapter = bottomSheetFullLyricAdapter
        bottomSheetFullLyricRecyclerView.addItemDecoration(LyricPaddingDecoration(context))
        bottomSheetFullLyricRecyclerView.addOnItemTouchListener(object :
            RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startY = e.y
                        if (!animationBroadcastLock && e.y >= rv.measuredHeight / 4 * 3 &&
                            bottomSheetFullControllerButton.visibility != VISIBLE
                        ) {
                            // Down
                            animationBroadcastLock = true
                            showEveryController()
                            val animator = ValueAnimator.ofInt(
                                0,
                                if (context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT)
                                    getDistanceToBottom(bottomSheetFullSlider)
                                else
                                    0
                            )
                            animator.addUpdateListener {
                                val value = it.animatedValue as Int
                                bottomSheetFadingVerticalEdgeLayout.setPadding(
                                    bottomSheetFadingVerticalEdgeLayout.paddingLeft,
                                    bottomSheetFadingVerticalEdgeLayout.paddingTop,
                                    bottomSheetFadingVerticalEdgeLayout.paddingRight,
                                    value
                                )
                            }
                            animator.doOnEnd {
                                animationBroadcastLock = false
                            }
                            animator.duration = CicadaMotion.CONTROLS_FADE_MS
                            animator.start()
                            hideControllerJob()
                            return true
                        } else {
                            lyricScroll.isFingerOnScreen = true
                            bottomSheetFullLyricAdapter.blurLock = true
                            clearBlur()
                        }
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        lyricScroll.isFingerOnScreen = false
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val currentY = e.y
                        isScrollingDown = currentY < startY
                        if (!animationBroadcastLock && !isScrollingDown && bottomSheetFullControllerButton.visibility != VISIBLE) {
                            // Down
                            animationBroadcastLock = true
                            showEveryController()
                            val animator = ValueAnimator.ofInt(
                                0,
                                if (context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT)
                                    getDistanceToBottom(bottomSheetFullSlider)
                                else
                                    0
                            )
                            animator.addUpdateListener {
                                val value = it.animatedValue as Int
                                bottomSheetFadingVerticalEdgeLayout.setPadding(
                                    bottomSheetFadingVerticalEdgeLayout.paddingLeft,
                                    bottomSheetFadingVerticalEdgeLayout.paddingTop,
                                    bottomSheetFadingVerticalEdgeLayout.paddingRight,
                                    value
                                )
                            }
                            animator.doOnEnd {
                                animationBroadcastLock = false
                            }
                            animator.duration = CicadaMotion.CONTROLS_FADE_MS
                            animator.start()
                            hideControllerJob()
                        } else if (!animationBroadcastLock && isScrollingDown) {
                            animationBroadcastLock = true
                            hideJob?.cancel()
                            // Up
                            hideEveryController()
                            val animator = ValueAnimator.ofInt(
                                bottomSheetFadingVerticalEdgeLayout.paddingBottom, 0
                            )
                            animator.addUpdateListener {
                                val value = it.animatedValue as Int
                                bottomSheetFadingVerticalEdgeLayout.setPadding(
                                    bottomSheetFadingVerticalEdgeLayout.paddingLeft,
                                    bottomSheetFadingVerticalEdgeLayout.paddingTop,
                                    bottomSheetFadingVerticalEdgeLayout.paddingRight,
                                    value
                                )
                            }
                            animator.doOnEnd {
                                animationBroadcastLock = false
                            }
                            animator.duration = CicadaMotion.CONTROLS_FADE_MS
                            animator.start()
                        }
                    }
                }
                return false
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
            }

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
            }
        })

        audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        bottomSheetVolumeSlider.valueTo = maxVolume.toFloat()
        bottomSheetVolumeSlider.value = currentVolume.toFloat()
        bottomSheetVolumeSlider.addOnChangeListener(volumeChangeListener)
        bottomSheetVolumeSlider.addOnSliderTouchListener(volumeTouchListener)

        volumeChangeReceiver = VolumeChangeReceiver()
        volumeChangeReceiverIntentFilter = IntentFilter()
        volumeChangeReceiverIntentFilter.addAction(VOLUME_CHANGED_ACTION)
        volumeChangeReceiverIntentFilter.addAction(Intent.ACTION_HEADSET_PLUG)
        volumeChangeReceiverIntentFilter.addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        hideJob?.cancel()
        context.unregisterReceiver(volumeChangeReceiver)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        context.registerReceiver(volumeChangeReceiver, volumeChangeReceiverIntentFilter)
    }

    private fun getDistanceToBottom(view: View): Int {
        val windowMetrics = (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).currentWindowMetrics
        val windowHeight = windowMetrics.bounds.height()

        val location = IntArray(2)
        view.getLocationInWindow(location)

        return windowHeight - (location[1] + view.height)
    }

    private fun hideControllerJob() {
        hideJob?.cancel()
        hideJob = activity.lifecycleScope.launch {
            delay(5000)
            hideEveryController()
            val animator = ValueAnimator.ofInt(
                bottomSheetFadingVerticalEdgeLayout.paddingBottom, 0
            )
            animator.addUpdateListener {
                val value = it.animatedValue as Int
                bottomSheetFadingVerticalEdgeLayout.setPadding(
                    bottomSheetFadingVerticalEdgeLayout.paddingLeft,
                    bottomSheetFadingVerticalEdgeLayout.paddingTop,
                    bottomSheetFadingVerticalEdgeLayout.paddingRight,
                    value
                )
            }
            animator.doOnEnd {
                if (hasScheduledShowJob) {
                    showEveryController()
                    hasScheduledShowJob = false
                }
            }
            animator.duration = CicadaMotion.CONTROLS_FADE_MS
            animator.start()
        }
    }

    fun changeBottomCoverVisibility(visibility: Int) {
        if (isPlaylistEnabled) {
            bottomSheetFullPlaylistCoverFrame.visibility = visibility
        } else {
            bottomSheetFullCoverFrame.visibility = visibility
        }
    }

    private fun hideEveryController() {
        manipulateBottomOverlayVisibility(INVISIBLE)
        bottomSheetFullControllerFrame.fadOutAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetFullControllerButton.fadOutAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetVolumeSliderFrame.fadOutAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetFullNextButton.fadOutAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetFullPreviousButton.fadOutAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetActionBar.fadOutAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
    }

    private fun showEveryController() {
        bottomSheetFullControllerFrame.fadInAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS) {
            manipulateBottomOverlayVisibility(VISIBLE)
        }
        bottomSheetFullControllerButton.fadInAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetVolumeSliderFrame.fadInAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetFullNextButton.fadInAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetFullPreviousButton.fadInAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
        bottomSheetActionBar.fadInAnimation(interpolator, CicadaMotion.CONTROLS_FADE_MS)
    }

    private fun isHires(boolean: Boolean) {
        if (!bottomSheetQualityCard.isVisible && boolean) {
            bottomSheetQualityCard.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
        } else if (bottomSheetQualityCard.isVisible && !boolean) {
            bottomSheetQualityCard.fadOutAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
        }
    }

    fun isCoverFrameElevated(): Boolean =
        bottomSheetFullCoverFrame.elevation == resources.getDimensionPixelSize(
            R.dimen.full_cover_elevation
        ).toFloat()

    fun applyElevation(remove: Boolean) {
        val animator = ValueAnimator.ofFloat(
            if (remove) resources.getDimensionPixelSize(R.dimen.full_cover_elevation).toFloat()
            else 0f,
            if (remove) 0f
            else resources.getDimensionPixelSize(R.dimen.full_cover_elevation).toFloat()
        )
        animator.apply {
            addUpdateListener {
                val value = it.animatedValue as Float
                bottomSheetFullCoverFrame.elevation = value
            }
            duration = 200
        }
        animator.start()
    }

    private val transformIn = MaterialContainerTransform().apply {
        startView = bottomSheetFullCoverFrame
        endView = bottomSheetFullPlaylistCoverFrame
        addTarget(bottomSheetFullPlaylistCoverFrame)
        scrimColor = Color.TRANSPARENT
        duration = CicadaMotion.PANEL_TRANSITION_MS
    }

    private val transformOut = MaterialContainerTransform().apply {
        startView = bottomSheetFullPlaylistCoverFrame
        endView = bottomSheetFullCoverFrame
        addTarget(bottomSheetFullCoverFrame)
        scrimColor = Color.TRANSPARENT
        duration = CicadaMotion.PANEL_TRANSITION_MS
    }

    private fun changeMovableFrame(isVisible: Boolean) {
        if (isVisible) {
            manipulateTopOverlayVisibility(INVISIBLE)
            bottomSheetFullTextLayout.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS) {
                manipulateTopOverlayVisibility(VISIBLE)
            }
            bottomSheetFullDragHandle.fadInAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
            TransitionManager.beginDelayedTransition(this, transformOut)
            bottomSheetFullPlaylistCoverFrame.visibility = INVISIBLE
            bottomSheetFullCoverFrame.visibility = VISIBLE
        } else {
            if (bottomSheetFullCoverFrame.scaleX == 1.0f) {
                manipulateTopOverlayVisibility(INVISIBLE)
                bottomSheetFullTextLayout.fadOutAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                bottomSheetFullDragHandle.fadOutAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                TransitionManager.beginDelayedTransition(this, transformIn)
                bottomSheetFullPlaylistCoverFrame.visibility = VISIBLE
                bottomSheetFullCoverFrame.visibility = INVISIBLE
            } else {
                manipulateTopOverlayVisibility(INVISIBLE)
                bottomSheetFullTextLayout.fadOutAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                bottomSheetFullDragHandle.fadOutAnimation(interpolator, CicadaMotion.PANEL_TRANSITION_MS)
                buildShrinkAnimator(false, bottomSheetFullCoverFrame.scaleX) {
                    TransitionManager.beginDelayedTransition(this, transformIn)
                    bottomSheetFullPlaylistCoverFrame.visibility = VISIBLE
                    bottomSheetFullCoverFrame.visibility = INVISIBLE
                }
            }
        }
    }

    private val details by lazy {
        SessionDetails(activity.lifecycleScope, ::renderLyrics) { duration ->
            bottomSheetTimerButton.isChecked = duration > 0
        }
    }
    val sessionListener: MediaController.Listener get() = details

    @SuppressLint("NotifyDataSetChanged")
    private fun renderLyrics(lines: List<MediaStoreUtils.Lyric>) {
        if (bottomSheetFullLyricList == lines) return
        bottomSheetFullLyricList.clear()
        bottomSheetFullLyricList.addAll(lines)
        bottomSheetFullLyricAdapter.notifyDataSetChanged()
        lyricScroll.reset()
        updateLyric(resume = true)
    }

    private fun showTimerPicker(duration: Int) {
        val manager = activity.supportFragmentManager
        if (manager.isStateSaved || manager.findFragmentByTag("timer") != null) return
        val picker = MaterialTimePicker.Builder()
            .setHour(duration / 3_600_000)
            .setMinute(duration / 60_000 % 60)
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
            .build()
        picker.addOnPositiveButtonClickListener {
            instance?.setTimer((picker.hour * 60 + picker.minute) * 60_000)
        }
        picker.addOnDismissListener { details.refreshTimer() }
        picker.show(manager, "timer")
    }

    fun onStart(controller: MediaController) {
        if (instance === controller) return
        if (instance != null) onStop()
        instance = controller
        firstTime = true
        controller.addListener(this)
        details.attach(controller)
        onRepeatModeChanged(controller.repeatMode)
        bottomSheetShuffleButton.isChecked = controller.shuffleModeEnabled
        bottomSheetFullPlaylistAdapter.attachQueue(dumpPlaylist())
        onPlaybackStateChanged(controller.playbackState)
        onMediaItemTransition(controller.currentMediaItem, Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED)
        firstTime = false
    }

    fun onStop() {
        runnableRunning = false
        handler?.removeCallbacks(positionRunnable)
        artwork.cancel()
        details.detach()
        instance?.removeListener(this)
        instance = null
    }

    override fun dispatchApplyWindowInsets(platformInsets: WindowInsets): WindowInsets {
        val insets = WindowInsetsCompat.toWindowInsetsCompat(platformInsets)
        val myInsets = insets.getInsets(
            WindowInsetsCompat.Type.systemBars()
                    or WindowInsetsCompat.Type.displayCutout()
        )
        setPadding(myInsets.left, myInsets.top, myInsets.right, myInsets.bottom)
        return WindowInsetsCompat.Builder(insets)
            .setInsets(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout(), Insets.NONE
            )
            .setInsetsIgnoringVisibility(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout(), Insets.NONE
            )
            .build()
            .toWindowInsets()!!
    }

    @SuppressLint("NotifyDataSetChanged", "SetTextI18n")
    override fun onMediaItemTransition(
        mediaItem: MediaItem?,
        reason: Int
    ) {
        if (!firstTime) {
            renderLyrics(emptyList())
            details.refreshLyrics()
        }
        if ((instance?.mediaItemCount ?: 0) > 0) {
            artwork.load(mediaItem)
            bottomSheetFullTitle.setTextAnimation(
                mediaItem?.mediaMetadata?.title,
                interpolator = interpolator,
                skipAnimation = firstTime,
            )
            bottomSheetFullPlaylistTitle.setTextAnimation(
                mediaItem?.mediaMetadata?.title,
                interpolator = interpolator,
                skipAnimation = firstTime
            )
            bottomSheetFullSubtitle.setTextAnimation(
                mediaItem?.mediaMetadata?.artist ?: context.getString(R.string.unknown_artist),
                interpolator = interpolator,
                skipAnimation = firstTime
            )
            bottomSheetFullSubtitleUnder.setTextAnimation(
                mediaItem?.mediaMetadata?.artist ?: context.getString(R.string.unknown_artist),
                interpolator = interpolator,
                skipAnimation = firstTime
            )
            bottomSheetFullPlaylistSubtitle.setTextAnimation(
                mediaItem?.mediaMetadata?.artist ?: context.getString(R.string.unknown_artist),
                interpolator = interpolator,
                skipAnimation = firstTime
            )
            bottomSheetFullPlaylistSubtitleUnder.setTextAnimation(
                mediaItem?.mediaMetadata?.artist ?: context.getString(R.string.unknown_artist),
                interpolator = interpolator,
                skipAnimation = firstTime
            )
            isHires(mediaItem?.localConfiguration?.mimeType?.contains("flac") == true)
            updateFavStatus()
            if (playlistNowPlaying != null) {
                playlistNowPlaying!!.text = mediaItem?.mediaMetadata?.title
                playlistNowPlayingCover!!.load(mediaItem?.mediaMetadata?.artworkUri) {
                    coolCrossfade(true)
                    placeholder(R.drawable.ic_default_cover)
                    error(R.drawable.ic_default_cover)
                }
            }
            lyricScroll.updateBlur()
            lyricScroll.isFingerOnScreen = false
        } else {
            artwork.cancel()
            playlistNowPlayingCover?.dispose()
        }
        renderProgress()
    }

    override fun onTimelineChanged(timeline: Timeline, reason: Int) {
        if (reason == Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) {
            bottomSheetFullPlaylistAdapter.updatePlaylist(
                dumpPlaylist()
            )
        }
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        bottomSheetShuffleButton.isChecked = shuffleModeEnabled
        bottomSheetFullPlaylistAdapter.isShuffleEvent = true
        if (!shuffleModeEnabled) {
            bottomSheetFullPlaylistAdapter.updatePlaylist(
                dumpPlaylist()
            )
        }
    }

    private fun setFavorite(checked: Boolean) {
        val id = instance?.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        favorites.render(checked)
        activity.libraryViewModel.setFavorite(id, checked, context.applicationContext)
    }

    override fun onRepeatModeChanged(repeatMode: Int) {
        when (repeatMode) {
            Player.REPEAT_MODE_ALL -> {
                bottomSheetLoopButton.isChecked = true
                bottomSheetLoopButton.icon =
                    AppCompatResources.getDrawable(context, R.drawable.ic_repeat)
                bottomSheetInfinityButton.isChecked = false
                bottomSheetInfinityButton.isEnabled = false
            }

            Player.REPEAT_MODE_ONE -> {
                if (!bottomSheetInfinityButton.isChecked) {
                    bottomSheetLoopButton.isChecked = true
                    bottomSheetLoopButton.icon =
                        AppCompatResources.getDrawable(context, R.drawable.ic_repeat_one)
                }
            }

            Player.REPEAT_MODE_OFF -> {
                bottomSheetLoopButton.isChecked = false
                bottomSheetLoopButton.icon =
                    AppCompatResources.getDrawable(context, R.drawable.ic_repeat)
                bottomSheetInfinityButton.isChecked = false
                bottomSheetInfinityButton.isEnabled = true
            }
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        onPlaybackStateChanged(instance?.playbackState ?: Player.STATE_IDLE)
    }

    private fun updateFavStatus() {
        val id = instance?.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        favorites.render(DatabaseUtils.isFavourite(id, activity.libraryViewModel))
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        if (instance?.isPlaying == true) {
            if (bottomSheetFullControllerButton.getTag(R.id.play_next) as Int? != 1) {
                bottomSheetFullControllerButton.icon =
                    AppCompatResources.getDrawable(
                        if (wrappedContext != null) wrappedContext!! else context,
                        R.drawable.ic_apple_pause
                    )
                bottomSheetFullControllerButton.setTag(R.id.play_next, 1)
            }
            if (!runnableRunning) {
                handler.postDelayed(positionRunnable, SLIDER_UPDATE_INTERVAL)
                runnableRunning = true
            }
        } else if (playbackState != Player.STATE_BUFFERING) {
            if (bottomSheetFullControllerButton.getTag(R.id.play_next) as Int? != 2) {
                bottomSheetFullControllerButton.icon =
                    AppCompatResources.getDrawable(
                        if (wrappedContext != null) wrappedContext!! else context,
                        R.drawable.ic_apple_play
                    )
                bottomSheetFullControllerButton.setTag(R.id.play_next, 2)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_SPACE -> {
                instance?.playOrPause(); true
            }

            KeyEvent.KEYCODE_DPAD_LEFT -> {
                instance?.seekToPreviousMediaItem(); true
            }

            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                instance?.seekToNextMediaItem(); true
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun dumpPlaylist(): QueueSnapshot<MediaItem> {
        val player = instance ?: return QueueSnapshot()
        val items = MutableList(player.mediaItemCount) { player.getMediaItemAt(it) }
        val indices = ArrayList<Int>(items.size)
        val shuffle = player.shuffleModeEnabled
        val timeline = player.currentTimeline
        var i = timeline.getFirstWindowIndex(shuffle)
        while (i != C.INDEX_UNSET) {
            indices.add(i)
            i = timeline.getNextWindowIndex(i, Player.REPEAT_MODE_OFF, shuffle)
        }
        return QueueSnapshot(indices, items)
    }

    // https://github.com/androidx/media/issues/1578
    @OptIn(UnstableApi::class)
    private fun lyricPositionMs(): Long =
        GramophonePlaybackService.instanceForWidgetAndLyricsOnly
            ?.endedWorkaroundPlayer?.currentPosition ?: instance?.currentPosition ?: 0L

    fun updateLyric(resume: Boolean = false) {
        if (bottomSheetFullLyricList.isNotEmpty() && alpha > 0f) {
            lyricScroll.update(lyricPositionMs(), resume)
        }
    }

    fun clearBlur() = lyricScroll.updateBlur(clear = true)

    private fun renderProgress() {
        val player = instance ?: return
        val duration = player.currentMediaItem?.mediaMetadata?.extras?.getLong("Duration")
        if (!isUserTracking) PlaybackProgress.at(player.currentPosition, duration)?.let(progress::render)
        if (duration != null) updateLyric()
    }

    private val positionRunnable = object : Runnable {
        override fun run() {
            if (!runnableRunning) return
            renderProgress()
            if (instance?.isPlaying == true) handler.postDelayed(this, SLIDER_UPDATE_INTERVAL)
            else runnableRunning = false
        }
    }

    inner class VolumeChangeReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if ((intent.action == VOLUME_CHANGED_ACTION ||
                        intent.action == Intent.ACTION_HEADSET_PLUG ||
                        intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY)
                && !volumeLock
            ) {
                val targetProgress = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                val valueAnimator = ValueAnimator.ofFloat(bottomSheetVolumeSlider.value, targetProgress)
                valueAnimator.apply {
                    addUpdateListener {
                        val value = animatedValue as Float
                        bottomSheetVolumeSlider.value = value
                        currentVolume = value.toInt()
                    }
                    duration = 100
                    interpolator = this@FullBottomSheet.interpolator
                    start()
                }
            }
        }
    }

    private fun manipulateTopOverlayVisibility(visibility: Int) {
        val targetColorPrimary =
            if (visibility == VISIBLE)
                ContextCompat.getColor(
                    context,
                    R.color.contrast_primaryOverlayColor
                )
            else
                Color.TRANSPARENT
        // Note to self: Don't use visibility to textview because of sync
        bottomSheetFullSubtitleUnder.setTextColor(targetColorPrimary)
        bottomSheetStarButtonBackground.visibility = visibility
        bottomSheetMoreButtonBackground.visibility = visibility
        bottomSheetFullPlaylistSubtitleUnder.setTextColor(targetColorPrimary)
        bottomSheetStarButtonPlaylistBackground.visibility = visibility
        bottomSheetMoreButtonPlaylistBackground.visibility = visibility
    }

    private fun manipulateBottomOverlayVisibility(visibility: Int) {
        val targetColorPrimary =
            if (visibility == VISIBLE)
                ContextCompat.getColor(context, R.color.contrast_primaryOverlayColor)
            else
                Color.TRANSPARENT
        val targetColorSecondary =
            if (visibility == VISIBLE)
                ContextCompat.getColor(context, R.color.contrast_secondaryOverlayColor)
            else
                Color.TRANSPARENT
        bottomSheetVolumeSlider.setTrackColorActiveOverlay(targetColorPrimary)
        bottomSheetVolumeSlider.setTrackColorInactiveOverlay(targetColorSecondary)
        bottomSheetFullSlider.setTrackColorActiveOverlay(targetColorPrimary)
        bottomSheetFullSlider.setTrackColorInactiveOverlay(targetColorSecondary)
        // Note to self: Don't use visibility to textview because of sync
        bottomSheetFullDurationBack.setTextColor(targetColorSecondary)
        bottomSheetFullPositionBack.setTextColor(targetColorSecondary)
        bottomSheetVolumeStartOverlayImageView.visibility = visibility
        bottomSheetVolumeEndOverlayImageView.visibility = visibility
        bottomSheetQualityOverlay.visibility = visibility
        bottomSheetQualityFrame.visibility = visibility
        bottomSheetPlaylistButtonUnder.visibility = visibility
        bottomSheetFullLyricButtonUnder.visibility = visibility
    }
}
