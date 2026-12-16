package org.akanework.gramophone.ui.components.controls

import android.view.View
import android.widget.ImageView
import com.google.android.material.button.MaterialButton
import org.akanework.gramophone.R

/** Both copies of the star represent one choice. Rendering never writes to the database. */
internal class FavoriteControls(root: View, onToggle: (Boolean) -> Unit) {
    private val stars = listOf(
        root.findViewById<MaterialButton>(R.id.star_btn),
        root.findViewById<MaterialButton>(R.id.star_btn_playlist)
    )
    private val backgrounds = listOf(
        root.findViewById<ImageView>(R.id.star_bg),
        root.findViewById<ImageView>(R.id.star_btn_playlist_bg)
    )
    private var rendering = false

    init {
        stars.forEach { button ->
            button.addOnCheckedChangeListener { _, checked ->
                if (!rendering) onToggle(checked)
            }
        }
    }

    fun render(checked: Boolean) {
        rendering = true
        try {
            stars.forEach { it.isChecked = checked }
            val icon = if (checked) R.drawable.ic_nowplaying_favorited else R.drawable.ic_nowplaying_favorite
            backgrounds.forEach { it.setImageResource(icon) }
        } finally {
            rendering = false
        }
    }
}
