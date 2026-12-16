package org.akanework.gramophone.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import org.akanework.gramophone.R

class HeaderAdapter(
    @StringRes private val title: Int,
    visible: Boolean = true,
    private val customTitle: String? = null
) : RecyclerView.Adapter<HeaderAdapter.HeaderViewHolder>() {

    var visible = visible
        set(value) {
            if (field == value) return
            field = value
            if (value) notifyItemInserted(0) else notifyItemRemoved(0)
        }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.recently_added, parent, false)
        return HeaderViewHolder(view)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) {
        val view = holder.itemView as TextView
        if (customTitle == null) view.setText(title) else view.text = customTitle
    }

    override fun getItemCount(): Int = if (visible) 1 else 0
}
