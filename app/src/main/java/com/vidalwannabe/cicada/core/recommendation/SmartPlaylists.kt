package com.vidalwannabe.cicada.core.recommendation

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

internal enum class SmartRule { NEVER_PLAYED, MOST_PLAYED, RECENTLY_ADDED, REDISCOVER, FAVORITES, LOSSLESS }

internal data class SmartPlaylist(
    val name: String,
    val rule: SmartRule? = null,
    val genre: String? = null,
    val mood: Mood? = null,
    val decade: Int? = null,
    val limit: Int = 50
) {
    fun normalized() = copy(
        name = name.trim().take(100),
        genre = genre?.trim()?.takeIf { it.isNotEmpty() },
        limit = limit.coerceIn(1, 500)
    )

    fun toJson(): JSONObject = JSONObject().put("name", name).put("rule", rule?.name)
        .put("genre", genre).put("mood", mood?.name).put("decade", decade).put("limit", limit)

    companion object {
        fun read(json: String): List<SmartPlaylist> = try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val row = array.optJSONObject(i) ?: continue
                    val name = row.optString("name")
                    if (name.isBlank()) continue
                    val rule = if (row.has("rule"))
                        SmartRule.entries.find { it.name == row.optString("rule") } ?: continue else null
                    val mood = if (row.has("mood"))
                        Mood.entries.find { it.name == row.optString("mood") } ?: continue else null
                    val decade = row.optInt("decade").takeIf { it > 0 }
                    add(SmartPlaylist(name, rule, row.optString("genre"), mood, decade,
                        row.optInt("limit", 50)).normalized())
                }
            }
        } catch (_: JSONException) {
            emptyList()
        }
    }
}

/** Store only the rule. Contents always reflect the current library and listening history. */
internal class SmartPlaylists private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("smart_playlists", Context.MODE_PRIVATE)
    private val saved = MutableStateFlow(SmartPlaylist.read(prefs.getString("rules", null) ?: "[]"))
    val rules: StateFlow<List<SmartPlaylist>> = saved

    @Synchronized
    fun save(playlist: SmartPlaylist) {
        val rule = playlist.normalized()
        if (rule.name.isBlank()) return
        update(saved.value.filterNot { it.name.equals(rule.name, true) } + rule)
    }

    @Synchronized
    fun delete(name: String) = update(saved.value.filterNot { it.name.equals(name.trim(), true) })

    private fun update(value: List<SmartPlaylist>) {
        if (value == saved.value) return
        prefs.edit().putString("rules", JSONArray(value.map { it.toJson() }).toString()).apply()
        saved.value = value
    }

    companion object {
        @Volatile private var instance: SmartPlaylists? = null
        fun get(context: Context): SmartPlaylists = instance ?: synchronized(this) {
            instance ?: SmartPlaylists(context.applicationContext).also { instance = it }
        }
    }
}
