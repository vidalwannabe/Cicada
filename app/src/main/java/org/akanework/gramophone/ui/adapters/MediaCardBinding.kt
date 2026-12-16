package org.akanework.gramophone.ui.adapters

import android.net.Uri
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.ui.coolCrossfade

/** The same content is presented in compact rows, album grids and home recommendations. */
internal class MediaCardBinding(
    private val cover: ImageView,
    private val titleView: TextView,
    private val subtitleView: TextView?
) {
    fun bind(
        title: CharSequence?,
        artwork: Uri?,
        @DrawableRes fallback: Int = R.drawable.ic_default_cover,
        subtitle: () -> CharSequence?
    ) {
        titleView.text = title
        // Some rows only have a title. Skip plural formatting for those layouts.
        subtitleView?.text = subtitle()
        cover.load(artwork) {
            coolCrossfade(true)
            placeholder(fallback)
            error(fallback)
        }
    }
}
