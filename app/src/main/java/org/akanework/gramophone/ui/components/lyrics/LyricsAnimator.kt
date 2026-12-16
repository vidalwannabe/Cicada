package org.akanework.gramophone.ui.components.lyrics

import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.PathInterpolator
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.logic.dpToPx

/** Stagger the return of following lines by their distance from the focused line. */
internal object LyricsAnimator {
    private val incoming = PathInterpolator(0.96f, 0.43f, 0.72f, 1f)
    private val lift = PathInterpolator(0.17f, 0f, -0.15f, 1f)

    fun bounce(distance: Int, views: Array<out View>): AnimatorSet {
        val depth = 15.dpToPx(views.first().context).toFloat()
        val scrollDuration = CicadaMotion.LYRIC_SCROLL_MS
        val step = (scrollDuration * 0.1).toLong()
        fun translation(from: Float, to: Float) = ValueAnimator.ofFloat(from, to).apply {
            addUpdateListener { frame ->
                val value = frame.animatedValue as Float
                views.forEach { it.translationY = value }
            }
        }

        val down = translation(0f, depth).apply {
            this.duration = (scrollDuration * 0.278).toLong()
            interpolator = incoming
        }
        val up = translation(depth, 0f).apply {
            this.duration = (scrollDuration * 0.722).toLong() + distance * step
            interpolator = lift
        }
        return AnimatorSet().apply { playSequentially(down, up) }
    }
}
