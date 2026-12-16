package org.akanework.gramophone.ui.components.lyrics

import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.RenderEffect
import android.graphics.Shader
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.view.animation.PathInterpolator
import android.widget.TextView
import androidx.constraintlayout.widget.Placeholder
import androidx.core.animation.doOnEnd
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.TypefaceCompat
import androidx.core.view.children
import androidx.core.view.isNotEmpty
import androidx.core.view.updatePaddingRelative
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.JustifyContent
import com.google.android.material.card.MaterialCardView
import org.akanework.gramophone.R
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.logic.animateText
import org.akanework.gramophone.logic.dpToPx
import org.akanework.gramophone.logic.getTextViews
import org.akanework.gramophone.logic.resetShader
import org.akanework.gramophone.logic.scaleText
import org.akanework.gramophone.logic.utils.LrcUtils
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.components.CustomTextView

internal class LyricAdapter(
    private val context: Context,
    private val lyricList: List<MediaStoreUtils.Lyric>,
    private val interpolator: PathInterpolator,
    private val positionMs: () -> Long,
    private val onSeek: (Long) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val resources get() = context.resources
    var animationLock = false
    var blurLock = false

    override fun getItemCount(): Int = lyricList.size

    private var defaultTextColor = ResourcesCompat.getColor(
        resources, R.color.contrast_lyric_defaultColor, null
    )

    private var highlightTranslationTextColor = ResourcesCompat.getColor(
        resources, R.color.contrast_lyric_highlightTranslationColor, null
    )

    private var highlightTextColor = ResourcesCompat.getColor(
        resources, R.color.contrast_lyric_highlightColor, null
    )

    private val sizeFactor = 1f

    private val lyricTextTypeface = TypefaceCompat.create(context, null, 700, false)

    private val extraLineHeight = resources.getDimensionPixelSize(
        R.dimen.lyric_extra_line_height
    )

    var currentHighlightLyricPositions: MutableList<Int> = mutableListOf()
    var currentFocusLyricPosition = -1
    var ignoredPositionAtMost = -1

    val isExtendedLRC: Boolean get() = lyricList.any { it.wordTimestamps.isNotEmpty() }
    var activeAnimatorPosition: MutableSet<Int> = mutableSetOf()

    override fun getItemViewType(position: Int): Int {
        val lyric = lyricList[position]
        val hasTranslationContent = lyric.translationContent.isNotEmpty()
        val hasWordTimestamps = lyric.wordTimestamps.isNotEmpty()
        val hasTimestamps = lyric.startTimestamp != null
        val hasContent = lyric.content.isNotEmpty()

        return when {
            hasTranslationContent && hasWordTimestamps && hasTimestamps -> LYRIC_SYLLABLE_TRANSLATION
            hasWordTimestamps && hasTimestamps -> LYRIC_SYLLABLE
            hasTranslationContent && hasTimestamps -> LYRIC_COMMON_TRANSLATION
            hasTimestamps -> LYRIC_COMMON
            hasContent -> LYRIC_CONTENT
            else -> LYRIC_EMPTY
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder = when (viewType) {
        LYRIC_SYLLABLE_TRANSLATION -> LyricSyllableWithTranslationViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.lyric_syllable_translation, parent, false)
        )
        LYRIC_SYLLABLE -> LyricSyllableViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.lyric_syllable, parent, false)
        )
        LYRIC_COMMON_TRANSLATION -> LyricCommonWithTranslationViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.lyric_common_translation, parent, false)
        )
        LYRIC_COMMON -> LyricCommonViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.lyric_common, parent, false)
        )
        LYRIC_CONTENT -> LyricContentViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.lyric_content, parent, false)
        )
        else -> LyricEmptyViewHolder(Placeholder(parent.context))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        onBindViewHolder(holder, position, mutableListOf())
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        val lyric = lyricList[position]

        val hasUpdateLyricPayload = payloads.contains(LYRIC_UPDATE_PROGRESS)
        val hasRemoveAnimatorPayload = payloads.contains(LYRIC_REMOVE_ANIMATOR)

        val hasSetBlurPayload = payloads.contains(LYRIC_SET_BLUR)
        val hasRemoveBlurPayload = payloads.contains(LYRIC_REMOVE_BLUR)
        val hasBlurPayload = hasSetBlurPayload || hasRemoveBlurPayload

        val hasSetHighlightPayload = payloads.contains(LYRIC_SET_HIGHLIGHT)
        val hasRemoveHighlightPayload = payloads.contains(LYRIC_REMOVE_HIGHLIGHT)
        val hasHighlightPayload = hasSetHighlightPayload || hasRemoveHighlightPayload

        val applyAnimationPayload = payloads.find { it is Double } as? Double

        when(holder) {
            is BaseLyricViewHolder -> {
                if (applyAnimationPayload != null) {
                    holder.applyAnimation(applyAnimationPayload.toInt())
                    if (payloads.size == 1) return
                }
                if (holder is LyricSyllableViewHolder) {
                    when {
                        hasUpdateLyricPayload -> holder.updateLyric(position, lyric)
                        hasRemoveAnimatorPayload -> holder.lyricProgressAnimator?.cancel()
                    }
                    if (payloads.size == 1) return
                }
                if (hasBlurPayload) {
                    holder.updateBlur(position)
                    if (!hasHighlightPayload) return
                }
                if (!holder.created(lyric)) {
                    holder.create(position, payloads, lyric)
                }
                holder.updateHighlight(position, payloads)
            }
            is LyricContentViewHolder -> {
                if (!holder.created(lyric)) {
                    holder.create(lyric)
                }
            }
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        when(holder) {
            is LyricSyllableWithTranslationViewHolder -> holder.recycle()
            is LyricSyllableViewHolder -> holder.recycle()
            is LyricCommonWithTranslationViewHolder -> holder.recycle()
            is LyricCommonViewHolder -> holder.recycle()
        }
        super.onViewRecycled(holder)
    }

    open inner class LyricSyllableViewHolder(
        view: View
    ) : BaseLyricViewHolder(view) {

        val lyricFlexboxLayout: FlexboxLayout = view.findViewById(R.id.lyric_flexbox)

        var lyricProgressAnimator: ValueAnimator? = null

        override fun create(
            position: Int,
            payloads: MutableList<Any>,
            lyric: MediaStoreUtils.Lyric
        ) {
            super.create(position, payloads, lyric)

            val alignEnd = alignsToEnd(position)
            val currentLyricIsBgSpeaker = lyric.label == LrcUtils.Label.Background

            with(lyricFlexboxLayout) {
                justifyContent =
                    if (alignEnd)
                        JustifyContent.FLEX_END
                    else
                        JustifyContent.FLEX_START
                pivotX = if (alignEnd) width.toFloat() else 0f
                pivotY = height / 2f

                val paddingBottom = if (lyric.translationContent.isNotEmpty()) 2 else 18
                val paddingEnd = speakerPadding()
                updatePaddingRelative(
                    end = paddingEnd.dpToPx(context).toInt(),
                    bottom = paddingBottom.dpToPx(context)
                )

                // Remove old views
                if (lyric.wordTimestamps.size != childCount) removeAllViews()
                if (/* ViewGroup. */isNotEmpty()) {
                    if ((children.first() as CustomTextView).contentHash != lyric.hashCode()) {
                        removeAllViews()
                    }
                }

                // Add new views after check
                var wordIndex = 0
                lyric.wordTimestamps.forEach {
                    if (lyric.wordTimestamps.size != childCount) {
                        val lyricContent = lyric.content.substring(wordIndex, it.first)
                        val lyricShaderColor =
                            if (currentLyricIsBgSpeaker)
                                intArrayOf(
                                    highlightTranslationTextColor,
                                    highlightTranslationTextColor,
                                    highlightTranslationTextColor,
                                    highlightTranslationTextColor,
                                    defaultTextColor
                                )
                            else
                                intArrayOf(
                                    highlightTextColor,
                                    highlightTextColor,
                                    highlightTextColor,
                                    highlightTextColor,
                                    defaultTextColor
                                )
                        val lyricTextView = CustomTextView(
                            context = context,
                            colors = lyricShaderColor,
                            durationStart = it.second,
                            durationEnd = it.third,
                            contentHash = lyric.hashCode()
                        ).apply {
                            text = lyricContent
                            typeface = lyricTextTypeface

                            val textSize = if (currentLyricIsBgSpeaker) 23f else 34f
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize)
                            setLineSpacing(0f, 1f)
                        }
                        addView(lyricTextView)
                    }
                    wordIndex = it.first
                }
            }
        }

        override fun created(lyric: MediaStoreUtils.Lyric): Boolean {
            return lyricFlexboxLayout.isNotEmpty() && (lyricFlexboxLayout.children.first() as CustomTextView).contentHash == lyric.hashCode()
        }

        override fun recycle() {
            super.recycle()
            lyricProgressAnimator?.cancel()
            with(lyricFlexboxLayout) {
                translationY = 0f
                scaleText(LYRIC_DEFAULT_SIZE)
            }
        }

        fun updateLyric(
            position: Int,
            lyric: MediaStoreUtils.Lyric
        ) {
            lyricProgressAnimator?.cancel()

            val animationDuration = (lyric.endTimestamp ?: 0) - positionMs()
            if (animationDuration > 0) {
                lyricProgressAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = animationDuration
                    interpolator = LinearInterpolator()
                    addUpdateListener {
                        if (!currentHighlightLyricPositions.contains(position)) lyricProgressAnimator?.cancel()
                        val currentPosition = positionMs()
                        lyricFlexboxLayout.children.getTextViews {
                            val percent: Float = ((currentPosition.toFloat() - it.durationStart.toFloat()) / (it.durationEnd.toFloat() - it.durationStart.toFloat()))
                            if (activeAnimatorPosition.contains(position)) {
                                it.setProgress(percent)
                            } else lyricProgressAnimator?.cancel()
                        }
                    }
                    doOnEnd {
                        if (activeAnimatorPosition.contains(position)) activeAnimatorPosition.remove(position)
                    }
                }
                activeAnimatorPosition.add(position)
                lyricProgressAnimator?.start()
            }
        }

        override fun updateHighlight(
            position: Int,
            payloads: MutableList<Any>
        ) {
            val hasSetHighlightPayload = payloads.contains(LYRIC_SET_HIGHLIGHT)
            val hasRemoveHighlightPayload = payloads.contains(LYRIC_REMOVE_HIGHLIGHT)
            val hasHighlightPayload = hasSetHighlightPayload || hasRemoveHighlightPayload

            // Highlight Stuffs for lyrics
            with(lyricFlexboxLayout) {
                when {
                    hasHighlightPayload -> {
                        val targetScale = if (hasSetHighlightPayload) sizeFactor else LYRIC_DEFAULT_SIZE
                        if (scaleX != targetScale && scaleY != targetScale)
                            scaleText(targetScale, interpolator)
                        children.getTextViews {
                            if (hasRemoveHighlightPayload) {
                                lyricProgressAnimator?.cancel()
                                it.resetShader(interpolator)
                            }
                        }
                    }
                    currentHighlightLyricPositions.contains(position) -> {
                        if (scaleX != sizeFactor && scaleY != sizeFactor)
                            scaleText(sizeFactor, interpolator)
                    }
                    else -> {
                        if (scaleX != LYRIC_DEFAULT_SIZE && scaleY != LYRIC_DEFAULT_SIZE)
                            scaleText(LYRIC_DEFAULT_SIZE, interpolator)
                    }
                }
            }
        }

        override fun applyAnimation(ii: Int) {
            super.applyAnimation(ii, lyricFlexboxLayout)
        }
    }

    private fun updateTextHighlight(
        text: TextView, activeColor: Int, position: Int, payloads: List<Any>
    ): Unit = with(text) {
        val activate = LYRIC_SET_HIGHLIGHT in payloads
        val animate = activate || LYRIC_REMOVE_HIGHLIGHT in payloads
        val active = if (animate) activate else position in currentHighlightLyricPositions
        val scale = if (active) sizeFactor else LYRIC_DEFAULT_SIZE
        val color = if (active) activeColor else defaultTextColor
        if (scaleX != scale && scaleY != scale) scaleText(scale, interpolator)
        if (animate) animateText(color, interpolator)
        else if (currentTextColor != color) setTextColor(color)
    }

    private fun bindTranslation(
        translation: TextView, position: Int, lyric: MediaStoreUtils.Lyric
    ) = with(translation) {
        val alignEnd = alignsToEnd(position)
        pivotX = if (alignEnd) width.toFloat() else 0f
        pivotY = height / 2f
        updatePaddingRelative(end = speakerPadding().dpToPx(context).toInt())
        gravity = if (alignEnd) Gravity.END else Gravity.START
        text = lyric.translationContent
        typeface = lyricTextTypeface
        setLineSpacing(0f, 1f)
    }

    private fun MediaStoreUtils.Lyric.otherSpeaker() =
        label == LrcUtils.Label.Voice2 || label == LrcUtils.Label.Female

    private fun alignsToEnd(position: Int): Boolean {
        val line = lyricList[position]
        return line.otherSpeaker() ||
            (line.label == LrcUtils.Label.Background && lyricList.getOrNull(position - 1)?.otherSpeaker() == true)
    }

    private fun speakerPadding() = if (lyricList.any { it.otherSpeaker() }) 66.5f else 12.5f

    inner class LyricSyllableWithTranslationViewHolder(
        view: View
    ) : LyricSyllableViewHolder(view) {

        val transitionTextView: TextView = view.findViewById(R.id.transition_text)

        override fun create(
            position: Int,
            payloads: MutableList<Any>,
            lyric: MediaStoreUtils.Lyric
        ) {
            super.create(position, payloads, lyric)

            bindTranslation(transitionTextView, position, lyric)
        }

        override fun created(lyric: MediaStoreUtils.Lyric): Boolean {
            return super.created(lyric) && transitionTextView.text == lyric.translationContent
        }

        override fun recycle() {
            super.recycle()
            with(transitionTextView) {
                translationY = 0f
                scaleText(LYRIC_DEFAULT_SIZE)
                setTextColor(defaultTextColor)
            }
        }

        override fun updateHighlight(position: Int, payloads: MutableList<Any>) {
            super.updateHighlight(position, payloads)

            updateTextHighlight(transitionTextView, highlightTranslationTextColor, position, payloads)
        }

        override fun applyAnimation(ii: Int) {
            super.applyAnimation(ii, lyricFlexboxLayout, transitionTextView)
        }
    }

    open inner class LyricCommonViewHolder(
        view: View
    ) : BaseLyricViewHolder(view) {

        val lyricTextView: TextView = view.findViewById(R.id.lyric_text)

        override fun create(
            position: Int,
            payloads: MutableList<Any>,
            lyric: MediaStoreUtils.Lyric
        ) {
            super.create(position, payloads, lyric)

            val alignEnd = alignsToEnd(position)
            val currentLyricIsBgSpeaker = lyric.label == LrcUtils.Label.Background

            with(lyricTextView) {
                pivotX = if (alignEnd) width / 1f else 0f
                pivotY = height / 2f

                val paddingBottom = if (lyric.translationContent.isNotEmpty()) 2 else 18
                val paddingEnd = speakerPadding()
                updatePaddingRelative(
                    end = paddingEnd.dpToPx(context).toInt(),
                    bottom = paddingBottom.dpToPx(context)
                )
                gravity =
                    if (alignEnd)
                        Gravity.END
                    else
                        Gravity.START

                text = lyric.content
                typeface = lyricTextTypeface
                val textSize = if (currentLyricIsBgSpeaker) 23f else 34f
                setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize)
                setLineSpacing(0f, 1f)
            }
        }

        override fun created(lyric: MediaStoreUtils.Lyric): Boolean {
            return lyricTextView.text == lyric.content
        }

        override fun recycle() {
            super.recycle()
            with(lyricTextView) {
                translationY = 0f
                scaleText(LYRIC_DEFAULT_SIZE)
                setTextColor(defaultTextColor)
            }
        }

        override fun updateHighlight(
            position: Int,
            payloads: MutableList<Any>
        ) {
            updateTextHighlight(lyricTextView, highlightTextColor, position, payloads)
        }

        override fun applyAnimation(ii: Int) {
            super.applyAnimation(ii, lyricTextView)
        }
    }

    inner class LyricCommonWithTranslationViewHolder(
        view: View
    ) : LyricCommonViewHolder(view) {

        val transitionTextView: TextView = view.findViewById(R.id.transition_text)

        override fun create(
            position: Int,
            payloads: MutableList<Any>,
            lyric: MediaStoreUtils.Lyric
        ) {
            super.create(position, payloads, lyric)

            bindTranslation(transitionTextView, position, lyric)
        }

        override fun created(lyric: MediaStoreUtils.Lyric): Boolean {
            return super.created(lyric) && transitionTextView.text == lyric.translationContent
        }

        override fun recycle() {
            super.recycle()
            with(transitionTextView) {
                translationY = 0f
                scaleText(LYRIC_DEFAULT_SIZE)
                setTextColor(defaultTextColor)
            }
        }

        override fun updateHighlight(
            position: Int,
            payloads: MutableList<Any>
        ) {
            super.updateHighlight(position, payloads)

            updateTextHighlight(transitionTextView, highlightTranslationTextColor, position, payloads)
        }

        override fun applyAnimation(ii: Int) {
            super.applyAnimation(ii, lyricTextView, transitionTextView)
        }
    }

    abstract inner class BaseLyricViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val lyricCard: MaterialCardView = view.findViewById(R.id.lyric_cardview)
        var blurRadius: Float = 0F

        open fun create(
            position: Int,
            payloads: MutableList<Any>,
            lyric: MediaStoreUtils.Lyric
        ) {
            // Setup blur for lyric card
            if (!blurLock) {
                blurRadius = getBlurRadius(position)
                lyricCard.setRenderEffect(
                    if (blurRadius != 0F) {
                        RenderEffect.createBlurEffect(
                            blurRadius,
                            blurRadius,
                            Shader.TileMode.MIRROR
                        )
                    } else {
                        null
                    }
                )
            } else {
                blurRadius = 0F
                lyricCard.setRenderEffect(null)
            }

            // Setup click listener for lyric card
            lyricCard.setOnClickListener { v ->
                v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                if (activeAnimatorPosition.isNotEmpty()) {
                    activeAnimatorPosition.clear()
                }
                val row = bindingAdapterPosition
                val selected = lyricList.getOrNull(row) ?: return@setOnClickListener
                val timestamp = selected.startTimestamp ?: return@setOnClickListener
                animationLock = true
                ignoredPositionAtMost = if (selected.label == LrcUtils.Label.Background) row - 1 else row
                onSeek(timestamp)
            }
        }

        abstract fun created(
            lyric: MediaStoreUtils.Lyric
        ): Boolean

        open fun recycle() {
            bounce?.cancel()
            bounce = null
            lyricCard.setRenderEffect(null)
            blurRadius = 0F
        }

        fun updateBlur(
            position: Int
        ) {
            if (lyricList.isNotEmpty() && !blurLock) {
                val value = getBlurRadius(position)
                val animator = ValueAnimator.ofFloat(blurRadius, value)
                animator.duration = CicadaMotion.LYRIC_SCROLL_MS
                animator.interpolator = interpolator
                animator.addUpdateListener { animation ->
                    val animatedValue = animation.animatedValue as Float
                    blurRadius = animatedValue
                    lyricCard.setRenderEffect(
                        if (blurRadius != 0F) {
                            RenderEffect.createBlurEffect(
                                blurRadius,
                                blurRadius,
                                Shader.TileMode.MIRROR
                            )
                        } else {
                            null
                        }
                    )
                }
                animator.start()
            }
        }

        abstract fun updateHighlight(
            position: Int,
            payloads: MutableList<Any>
        )

        private var bounce: AnimatorSet? = null

        fun applyAnimation(ii: Int, vararg view: View) {
            bounce?.cancel()
            bounce = LyricsAnimator.bounce(ii, view).also { it.start() }
        }

        abstract fun applyAnimation(ii: Int)
    }

    inner class LyricContentViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val lyricTextView: TextView = view.findViewById(R.id.lyric_text)

        fun create(
            lyric: MediaStoreUtils.Lyric
        ) = with(lyricTextView) {
            text = lyric.content
            typeface = lyricTextTypeface
            setLineSpacing(extraLineHeight.toFloat(), 1f)
        }

        fun created(
            lyric: MediaStoreUtils.Lyric
        ): Boolean = lyricTextView.text == lyric.content
    }

    // PlaceHolder for empty lyric line
    inner class LyricEmptyViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view)

    fun updateHighlight(
        position: Int,
        remove: Boolean
    ) {
        if (remove && !currentHighlightLyricPositions.contains(position)) return
        if (!remove && currentHighlightLyricPositions.contains(position)) return
        if (position >= 0) {
            if (remove) {
                currentHighlightLyricPositions.remove(position)
            } else {
                currentHighlightLyricPositions.add(position)
            }
            val payloads = if (remove) LYRIC_REMOVE_HIGHLIGHT else LYRIC_SET_HIGHLIGHT
            notifyItemChanged(position, payloads)
        } else {
            currentHighlightLyricPositions.clear()
        }
    }

    fun getBlurRadius(position: Int): Float = 0f
}
