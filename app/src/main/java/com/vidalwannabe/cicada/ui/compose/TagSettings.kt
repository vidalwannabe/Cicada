package com.vidalwannabe.cicada.ui.compose

import android.content.SharedPreferences
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.TagSeparators

private val choices = listOf(",", ";", "/", "|", "&", "+")

@Composable
internal fun TagSettings(prefs: SharedPreferences, refresh: () -> Unit) {
    val genres = TagSeparators.GENRES
    val artists = TagSeparators.ARTISTS
    fun read(key: String): List<String> = prefs.getStringSet(key, null).orEmpty().toList()
    var originalGenres by rememberSaveable { mutableStateOf(read(genres)) }
    var originalArtists by rememberSaveable { mutableStateOf(read(artists)) }
    var genreValues by rememberSaveable { mutableStateOf(originalGenres) }
    var artistValues by rememberSaveable { mutableStateOf(originalArtists) }
    val changed = originalGenres.toSet() != genreValues.toSet() || originalArtists.toSet() != artistValues.toSet()
    val focus = LocalFocusManager.current
    Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SeparatorOptions(R.string.category_genres, R.string.tag_genre_example, genreValues) { genreValues = it }
        SeparatorOptions(R.string.category_artists, R.string.tag_artist_example, artistValues) { artistValues = it }
        Text(stringResource(R.string.tag_explanation), Modifier.padding(horizontal = 8.dp),
            fontSize = 14.sp, lineHeight = 19.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(14.dp))
            .background(if (changed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(.10f))
            .musicTap(enabled = changed) {
            focus.clearFocus()
            prefs.edit {
                putStringSet(genres, genreValues.toSet())
                putStringSet(artists, artistValues.toSet())
            }
            originalGenres = genreValues
            originalArtists = artistValues
            refresh()
        }, contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.tag_apply), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                color = if (changed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SeparatorOptions(title: Int, example: Int, values: List<String>, onChange: (List<String>) -> Unit) {
    val focus = LocalFocusManager.current
    val accent = MaterialTheme.colorScheme.primary
    val sample = stringResource(example)
    val custom = values.firstOrNull { it !in choices }.orEmpty()
    var input by rememberSaveable { mutableStateOf(custom) }
    // A typed delimiter such as ", " passes through "," while editing.
    // Only explicit taps should keep the shorter preset selected.
    var presets by rememberSaveable { mutableStateOf(values.filter { it in choices }) }
    fun update() {
        onChange(if (input.isBlank() || input in presets) presets else presets + input)
    }
    Column(Modifier.fillMaxWidth().background(colorResource(R.color.contrast_cardBackground),
        RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(title), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            choices.forEach { separator ->
                val selected = separator in values
                val fill by animateColorAsState(if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(.07f),
                    tween(160), label = "Separator selection")
                Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(10.dp))
                    .background(fill)
                    .toggleable(selected, role = Role.Checkbox) {
                        if (!it && input == separator) input = ""
                        presets = if (it) presets + separator else presets - separator
                        update()
                    }, contentAlignment = Alignment.Center) {
                    Text(separator, color = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface, fontSize = 21.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        MusicField(value = input, onValueChange = {
            input = it
            update()
        }, hint = stringResource(R.string.tag_custom), modifier = Modifier.fillMaxWidth(),
            onSubmit = { focus.clearFocus() })
        val preview = TagSeparators(values).split(listOf(sample))
        Text(preview.joinToString("   •   "), color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 15.sp, lineHeight = 20.sp)
    }
}
