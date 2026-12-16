package org.akanework.gramophone.ui.components.controls

import android.view.View
import android.widget.TextView
import com.google.android.material.slider.OverlaySlider
import org.akanework.gramophone.R

internal class ProgressControls(root: View, private val slider: OverlaySlider) {
    private val position = root.findViewById<TextView>(R.id.position)
    private val positionBack = root.findViewById<TextView>(R.id.position_back)
    private val remaining = root.findViewById<TextView>(R.id.duration)
    private val remainingBack = root.findViewById<TextView>(R.id.duration_back)
    private var lastElapsedSecond = -1L
    private var lastRemainingSecond = -1L

    init {
        slider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) PlaybackProgress.at(value.toLong(), slider.valueTo.toLong())?.let(::labels)
        }
    }

    fun render(progress: PlaybackProgress) {
        if (slider.valueTo != progress.duration.toFloat()) slider.valueTo = progress.duration.toFloat()
        slider.value = progress.position.toFloat()
        labels(progress)
    }

    private fun labels(progress: PlaybackProgress) {
        val elapsedSecond = progress.position / 1000
        val remainingSecond = (progress.duration - progress.position) / 1000
        if (lastElapsedSecond != elapsedSecond) {
            lastElapsedSecond = elapsedSecond
            position.text = progress.elapsed
            positionBack.text = position.text
        }
        if (lastRemainingSecond != remainingSecond) {
            lastRemainingSecond = remainingSecond
            remaining.text = progress.remaining
            remainingBack.text = remaining.text
        }
    }
}
