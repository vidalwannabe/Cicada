package org.akanework.gramophone.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.RenderEffect
import android.graphics.Shader
import android.net.Uri
import android.util.AttributeSet
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.ImageSwitcher
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.doOnLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.akanework.gramophone.R
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.ui.components.background.BlendArtwork
import org.akanework.gramophone.ui.components.background.loadBlendArtwork
import kotlin.math.ceil

class BlendView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr, defStyleRes) {

    private val imageViewTS: ImageSwitcher
    private val imageViewBE: ImageSwitcher
    private val imageViewBG: ImageSwitcher
    private val rotateFrame: ConstraintLayout

    private val overlayColor = ContextCompat.getColor(context, R.color.contrast_blendOverlayColor)
    private var artworkScope: CoroutineScope? = null
    private var artworkJob: Job? = null
    private var pendingUri: Uri? = null
    private var artwork: BlendArtwork? = null
    private var blurAnimator: ValueAnimator? = null
    private var rotationRequested = false

    private companion object {
        const val FULL_BLUR_RADIUS = 80f
        const val SHALLOW_BLUR_RADIUS = 60f
        const val CYCLE = 360
    }

    init {
        inflate(context, R.layout.blend_background, this)
        imageViewTS = findViewById(R.id.type1)
        imageViewBE = findViewById(R.id.type3)
        imageViewBG = findViewById(R.id.bg)
        rotateFrame = findViewById(R.id.rotate_frame)

        initializeImageSwitchers()

        this.setRenderEffect(
            RenderEffect.createBlurEffect(FULL_BLUR_RADIUS, FULL_BLUR_RADIUS, Shader.TileMode.MIRROR)
        )
    }

    private fun initializeImageSwitchers() {
        val animationIn = AnimationUtils.loadAnimation(context, android.R.anim.fade_in).apply {
            duration = CicadaMotion.BACKGROUND_FADE_MS
        }
        val animationOut = AnimationUtils.loadAnimation(context, android.R.anim.fade_out).apply {
            duration = CicadaMotion.BACKGROUND_FADE_MS
        }
        val factoryList = listOf(imageViewTS, imageViewBE, imageViewBG)

        factoryList.forEach { switcher ->
            switcher.setFactory {
                ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    setLayerType(LAYER_TYPE_SOFTWARE, null)
                }
            }
            switcher.inAnimation = animationIn
            switcher.outAnimation = animationOut
        }
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        canvas.drawColor(overlayColor)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        adjustViewScale()
        artworkScope = MainScope()
        pendingUri?.let(::setImageUri)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(rotationRunnable)
        blurAnimator?.end()
        blurAnimator = null
        artworkScope?.cancel()
        artworkScope = null
        artworkJob = null
        super.onDetachedFromWindow()
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        removeCallbacks(rotationRunnable)
        if (isVisible && rotationRequested) scheduleRotation()
    }

    private fun adjustViewScale() {
        doOnLayout {
            val windowMetrics = (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).currentWindowMetrics
            val screenHeight = windowMetrics.bounds.height()
            val screenWidth = windowMetrics.bounds.width()

            val viewWidth = width.toFloat()
            val viewHeight = height.toFloat()

            val finalScale = ceil((screenWidth / viewWidth).coerceAtLeast(screenHeight / viewHeight))

            this.scaleX = finalScale
            this.scaleY = finalScale
        }
    }

    fun setImageUri(uri: Uri?) {
        artworkJob?.cancel()
        pendingUri = uri
        if (uri == null) {
            renderArtwork(null)
            return
        }
        // The load resumes on reattachment if the view was detached during decoding.
        artworkJob = artworkScope?.launch {
            val result = context.contentResolver.loadBlendArtwork(uri, artwork)
            pendingUri = null
            renderArtwork(result)
        }
    }

    private fun renderArtwork(next: BlendArtwork?) {
        if (next === artwork) return
        artwork = next
        imageViewTS.setImageDrawable(next?.topLeft?.toDrawable(resources))
        imageViewBE.setImageDrawable(next?.bottomRight?.toDrawable(resources))
        imageViewBG.setImageDrawable(next?.background?.toDrawable(resources))
    }

    fun animateBlurRadius(enlarge: Boolean, duration: Long) {
        val fromVal = if (enlarge) SHALLOW_BLUR_RADIUS else FULL_BLUR_RADIUS
        val toVal = if (enlarge) FULL_BLUR_RADIUS else SHALLOW_BLUR_RADIUS
        blurAnimator?.cancel()
        blurAnimator = ValueAnimator.ofFloat(fromVal, toVal).apply {
            this.duration = duration
            addUpdateListener { animator ->
                val radius = animator.animatedValue as Float
                setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.MIRROR))
            }
            start()
        }
    }

    fun startRotationAnimation() {
        rotationRequested = true
        removeCallbacks(rotationRunnable)
        scheduleRotation()
    }

    fun stopRotationAnimation() {
        rotationRequested = false
        removeCallbacks(rotationRunnable)
    }

    private fun scheduleRotation() {
        if (isShown && windowVisibility == VISIBLE && alpha > 0f) {
            postDelayed(rotationRunnable, CicadaMotion.BACKGROUND_FRAME_MS)
        }
    }

    private val rotationRunnable = object : Runnable {
        override fun run() {
            imageViewTS.rotation = (imageViewTS.rotation + 1.2f) % CYCLE
            imageViewBE.rotation = (imageViewBE.rotation + .67f) % CYCLE
            rotateFrame.rotation = (rotateFrame.rotation - .6f) % CYCLE
            if (rotationRequested) scheduleRotation()
        }
    }
}
