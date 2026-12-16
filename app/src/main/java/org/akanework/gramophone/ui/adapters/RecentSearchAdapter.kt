package org.akanework.gramophone.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.edit
import androidx.recyclerview.widget.RecyclerView
import org.akanework.gramophone.R
import org.json.JSONArray

internal class RecentSearchAdapter(
    context: Context,
    private val onSelect: (String) -> Unit
) : RecyclerView.Adapter<RecentSearchAdapter.Holder>() {
    private val preferences = context.getSharedPreferences("recent_searches", Context.MODE_PRIVATE)
    private val history = JSONArray(preferences.getString("queries", "[]")!!).let { array ->
        MutableList(array.length()) { array.getString(it) }
    }

    private fun save() {
        preferences.edit { putString("queries", JSONArray(history).toString()) }
    }

    // New searches are recorded while the results adapter is on screen.
    fun remember(query: String) {
        if (query.isBlank() || history.firstOrNull() == query) return
        history.removeAll { it.equals(query, ignoreCase = true) }
        history.add(0, query)
        if (history.size > 20) history.removeAt(history.lastIndex)
        save()
    }

    override fun getItemCount() = if (history.isEmpty()) 0 else history.size + 1

    override fun getItemViewType(position: Int) =
        if (position == 0) R.layout.search_history_header else R.layout.search_history_item

    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(viewType, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val view = holder.itemView
        if (position == 0) {
            view.findViewById<View>(R.id.clear_history).setOnClickListener {
                val count = itemCount
                history.clear()
                save()
                notifyItemRangeRemoved(0, count)
            }
            return
        }
        val query = history[position - 1]
        view.findViewById<TextView>(R.id.query_text).text = query
        view.setOnClickListener { onSelect(query) }
        val remove = view.findViewById<View>(R.id.remove_query)
        remove.contentDescription = view.context.getString(R.string.remove_query, query)
        remove.setOnClickListener {
            val index = history.indexOf(query)
            if (index < 0) return@setOnClickListener
            history.removeAt(index)
            save()
            if (history.isEmpty()) notifyItemRangeRemoved(0, 2) else notifyItemRemoved(index + 1)
        }
    }
}
