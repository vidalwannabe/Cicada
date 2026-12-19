package com.vidalwannabe.cicada.ui.compose

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.provider.DocumentsContract
import android.os.storage.StorageManager
import com.vidalwannabe.cicada.logic.utils.MusicFolders
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.vidalwannabe.cicada.ui.compose.library.Disclosure
import com.vidalwannabe.cicada.ui.compose.library.AUDIO_ANALYSIS
import com.vidalwannabe.cicada.core.catalog.BRAINZ_METADATA
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.vidalwannabe.cicada.BuildConfig
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.getBooleanStrict
import com.vidalwannabe.cicada.logic.getIntStrict
import com.vidalwannabe.cicada.logic.getStringSetStrict
import com.vidalwannabe.cicada.logic.getStringStrict
import com.vidalwannabe.cicada.logic.hasScopedStorageWithMediaTypes
import com.vidalwannabe.cicada.logic.utils.LocalLyrics
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.library.PageMargin
import com.vidalwannabe.cicada.ui.compose.library.SelectionMark
import kotlin.math.roundToInt

private enum class SettingsPage(@StringRes val title: Int) {
    Main(R.string.home_menu_settings),
    Suggestions(R.string.lb_title),
    Appearance(R.string.settings_category_appearance),
    Library(R.string.settings_library),
    Behavior(R.string.settings_category_behavior),
    Tags(R.string.tag_separators),
    Audio(R.string.settings_audio),
    Blacklist(R.string.settings_blacklist_folder),
    About(R.string.settings_about_app)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Settings(activity: MainActivity, active: Boolean, origin: String, close: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Main) }
    val prefs = remember(activity) { activity.appPreferences() }
    var refresh by rememberSaveable { mutableStateOf(false) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "mediastore_filter" || key == "folderFilter" || key == "album_covers") refresh = true
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val navigateBack = {
        when (page) {
            SettingsPage.Main -> {
                close()
                if (refresh) activity.updateLibrary()
            }
            SettingsPage.Blacklist -> page = SettingsPage.Behavior
            else -> page = SettingsPage.Main
        }
    }
    BackHandler(enabled = active, onBack = navigateBack)
    val background = colorResource(R.color.contrast_listBackground)
    NavigationPages(page, { if (it == SettingsPage.Blacklist) 2 else if (it == SettingsPage.Main) 0 else 1 },
        background) { screen ->
        val layer = rememberGraphicsLayer()
        val parent = when (screen) {
            SettingsPage.Main -> origin
            SettingsPage.Blacklist -> stringResource(SettingsPage.Behavior.title)
            else -> stringResource(SettingsPage.Main.title)
        }
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        Scaffold(
            modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = background,
            contentColor = MaterialTheme.colorScheme.onSurface,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                MusicHeader(stringResource(screen.title), navigateBack, scrollBehavior, background, parent, layer)
            }
        ) { padding ->
            val listModifier = Modifier.fillMaxSize().recordBackdrop(layer)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .imePadding()
            val top = padding.calculateTopPadding()
            if (screen == SettingsPage.Blacklist) {
                BlacklistSettings(activity, prefs, listModifier, top)
                return@Scaffold
            }
            LazyColumn(listModifier, contentPadding = PaddingValues(top = top + 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                when (screen) {
                    SettingsPage.Main -> item {
                        Column(Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(14.dp))
                            .background(colorResource(R.color.contrast_cardBackground))) {
                            val entries = listOf(
                                Triple(SettingsPage.Appearance, R.string.settings_appearance_summary, R.drawable.ic_palette),
                                Triple(SettingsPage.Library, R.string.music_folders, R.drawable.ic_folder),
                                Triple(SettingsPage.Behavior, R.string.settings_behavior_summary, R.drawable.ic_manufacturing),
                                Triple(SettingsPage.Tags, R.string.tag_summary, R.drawable.ic_genres),
                                Triple(SettingsPage.Audio, R.string.settings_player_options_summary, R.drawable.ic_headphones),
                                Triple(SettingsPage.Suggestions, R.string.lb_summary, R.drawable.ic_library_link_icon_artists),
                                Triple(SettingsPage.About, R.string.settings_about_cicada, R.drawable.ic_info)
                            )
                            entries.forEachIndexed { index, (target, summary, icon) ->
                                if (index > 0) HorizontalDivider(Modifier.padding(start = 58.dp), thickness = .5.dp)
                                PreferenceRow(stringResource(target.title), summary = stringResource(summary),
                                    icon = icon, onClick = { page = target })
                            }
                        }
                    }
                    SettingsPage.Suggestions -> item { ListenBrainzSettings(activity) }
                    SettingsPage.Appearance -> {
                        category(R.string.settings_preference_category_application)
                        item { ThemeSetting(prefs) }
                    }
                    SettingsPage.Library -> {
                        category(R.string.music_folders)
                        item { MusicFolderSettings(activity, prefs) }
                    }
                    SettingsPage.Behavior -> behaviorSettings(activity, prefs) { page = SettingsPage.Blacklist }
                    SettingsPage.Tags -> item {
                        TagSettings(prefs) {
                            refresh = false
                            activity.updateLibrary()
                            page = SettingsPage.Main
                        }
                    }
                    SettingsPage.Audio -> {
                        category(R.string.preference_category_quality)
                        item { PreferenceSwitch(prefs, "floatoutput", R.string.settings_float_output, R.string.settings_float_output_summary) }
                        item { PreferenceSwitch(prefs, "ps_hardware_acc", R.string.settings_hardware_acceleration,
                            R.string.settings_hardware_acceleration_summary, default = true) }
                        item {
                            Text(stringResource(R.string.audio_restart),
                                Modifier.padding(horizontal = PageMargin + 8.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, lineHeight = 17.sp)
                        }
                        category(R.string.settings_category_misc)
                        item { PreferenceSwitch(prefs, "skip_silence", R.string.settings_skip_silence, R.string.settings_skip_silence_summary) }
                    }
                    SettingsPage.Blacklist -> Unit
                    SettingsPage.About -> item { AboutCard(activity) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenHeader(
    @StringRes title: Int,
    background: androidx.compose.ui.graphics.Color,
    scrollBehavior: TopAppBarScrollBehavior,
    back: () -> Unit
) {
    MusicHeader(stringResource(title), back, scrollBehavior, background, stringResource(R.string.navigate_back))
}

private fun LazyListScope.category(@StringRes title: Int) = item {
    Text(
        stringResource(title), Modifier.padding(start = PageMargin, end = PageMargin, top = 12.dp),
        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun PreferenceRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Int? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().then(if (icon == null) Modifier.padding(horizontal = PageMargin - 4.dp)
            .clip(RoundedCornerShape(12.dp)) else Modifier)
            .background(colorResource(R.color.contrast_cardBackground)).then(modifier)
            .then(if (onClick == null) Modifier else Modifier.musicTap(scale = .984f, onClick = onClick))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            val tint = when (icon) {
                R.drawable.ic_palette -> Color(0xFF5856D6)
                R.drawable.ic_manufacturing -> Color(0xFF007AFF)
                R.drawable.ic_genres -> Color(0xFFFF9500)
                R.drawable.ic_headphones -> MaterialTheme.colorScheme.primary
                R.drawable.ic_library_link_icon_artists -> Color(0xFF24836D)
                else -> Color(0xFF73737B)
            }
            Icon(painterResource(icon), null, Modifier.padding(end = 12.dp).size(32.dp)
                .background(tint, RoundedCornerShape(8.dp)).padding(5.dp), tint = Color.White)
        }
        Column(Modifier.weight(1f).animateContentSize(tween(190, easing = MusicEase))) {
            Text(title, style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (summary != null) {
                Text(summary, Modifier.padding(top = 2.dp), fontSize = 14.sp, lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Disclosure()
        }
        trailing()
    }
}

@Composable
internal fun <T> preferenceValue(prefs: SharedPreferences, key: String, read: () -> T): State<T> {
    val latestRead by rememberUpdatedState(read)
    val state = remember(prefs, key) { mutableStateOf(read()) }
    DisposableEffect(prefs, key) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (key == changed || changed == null) state.value = latestRead()
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        state.value = latestRead()
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return state
}

@Composable
internal fun PreferenceSwitch(prefs: SharedPreferences, key: String, title: Int, summary: Int? = null,
    default: Boolean = false) {
    val checked by preferenceValue(prefs, key) { prefs.getBooleanStrict(key, default) }
    SwitchRow(title, summary, checked) { value -> prefs.edit { putBoolean(key, value) } }
}

@Composable
internal fun SwitchRow(title: Int, summary: Int?, checked: Boolean, change: (Boolean) -> Unit) {
    PreferenceRow(
        title = stringResource(title),
        summary = summary?.let { stringResource(it) },
        modifier = Modifier.toggleable(checked, role = Role.Switch, onValueChange = change)
    ) {
        MusicSwitch(checked)
    }
}

@Composable
private fun ThemeSetting(prefs: SharedPreferences) {
    val names = stringArrayResource(R.array.theme_switch)
    val values = stringArrayResource(R.array.theme_switch_val)
    val theme by preferenceValue(prefs, "theme_mode") { prefs.getStringStrict("theme_mode", "0") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        PreferenceRow(stringResource(R.string.settings_app_theme), summary = names.getOrNull(values.indexOf(theme)),
            onClick = { expanded = true })
        CicadaMenu(expanded, onDismissRequest = { expanded = false }, inset = 16.dp) {
            names.forEachIndexed { index, name ->
                MenuAction(text = { Text(name) }, checked = theme == values[index], onClick = {
                    expanded = false
                    val mode = values[index]
                    prefs.edit { putString("theme_mode", mode) }
                    AppCompatDelegate.setDefaultNightMode(when (mode) {
                        "1" -> AppCompatDelegate.MODE_NIGHT_YES
                        "2" -> AppCompatDelegate.MODE_NIGHT_NO
                        else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    })
                }, showDivider = index < names.lastIndex)
            }
        }
    }
}

private fun LazyListScope.behaviorSettings(activity: MainActivity, prefs: SharedPreferences, openBlacklist: () -> Unit) {
    category(R.string.settings_category_filters)
    item { DurationFilter(prefs) }
    item { PreferenceRow(stringResource(R.string.settings_blacklist_folder),
        summary = stringResource(R.string.settings_blacklist_folder_summary), onClick = openBlacklist) }
    category(R.string.settings_online)
    item { PreferenceSwitch(prefs, com.vidalwannabe.cicada.core.catalog.ONLINE_METADATA,
        R.string.catalog_metadata, R.string.catalog_explained, default = true) }
    item { PreferenceSwitch(prefs, BRAINZ_METADATA, R.string.brainz_metadata, R.string.brainz_explained) }
    category(R.string.settings_category_misc)
    item {
        PreferenceSwitch(prefs, AUDIO_ANALYSIS, R.string.local_analysis, R.string.local_analysis_summary)
        activity.libraryViewModel.analysisProgress.observeValue()?.let { percent ->
            Text(stringResource(R.string.analysis_progress, percent), Modifier.padding(horizontal = PageMargin),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = musicTypography.bodySmall)
        }
    }
    item { PreferenceSwitch(prefs, com.vidalwannabe.cicada.core.playback.CONTINUE_QUEUE,
        R.string.radio_autoplay, R.string.radio_autoplay_summary) }
    item { PreferenceSwitch(prefs, "autoplay", R.string.settings_play_on_launch, R.string.settings_play_on_launch_summary) }
    item { LyricsFolder(activity, prefs) }
    item { PreferenceSwitch(prefs, "trim_lyrics", R.string.settings_trim_lyrics) }
    item { if (hasScopedStorageWithMediaTypes()) CoverPermission(activity)
        else PreferenceSwitch(prefs, "album_covers", R.string.album_covers_compat, R.string.album_covers_compat_desc) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DurationFilter(prefs: SharedPreferences) {
    val key = "mediastore_filter"
    val default = integerResource(R.integer.filter_default_sec)
    val stored by preferenceValue(prefs, key) { prefs.getIntStrict(key, default) }
    var changing by remember { mutableFloatStateOf(stored.toFloat()) }
    LaunchedEffect(stored) { changing = stored.toFloat() }
    Column(Modifier.padding(horizontal = PageMargin - 4.dp)
        .background(colorResource(R.color.contrast_cardBackground), RoundedCornerShape(12.dp))
        .padding(top = 14.dp, bottom = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.settings_mediastore_filter), Modifier.weight(1f),
                fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(changing.roundToInt().toString(), Modifier.padding(start = 16.dp),
                fontSize = 15.sp, color = colorResource(R.color.md_theme_onSurfaceVariant))
        }
        val label = stringResource(R.string.settings_mediastore_filter)
        Slider(
            value = changing,
            onValueChange = { changing = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).semantics { contentDescription = label },
            thumb = {
                Box(Modifier.size(28.dp).graphicsLayer { shadowElevation = 4.dp.toPx(); shape = androidx.compose.foundation.shape.CircleShape }
                    .background(Color.White, androidx.compose.foundation.shape.CircleShape))
            },
            track = { state ->
                val active = MaterialTheme.colorScheme.primary
                val rest = MaterialTheme.colorScheme.onSurface.copy(.16f)
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(rest)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(state.value / 120f).background(active))
                }
            },
            valueRange = 0f..120f,
            onValueChangeFinished = { prefs.edit { putInt(key, changing.roundToInt()) } }
        )
    }
}

@Composable
private fun LyricsFolder(activity: MainActivity, prefs: SharedPreferences) {
    val folder by preferenceValue(prefs, LocalLyrics.FOLDER) { prefs.getStringStrict(LocalLyrics.FOLDER, null) }
    val choose = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            val read = Intent.FLAG_GRANT_READ_URI_PERMISSION
            val resolver = activity.contentResolver
            val granted = uri.authority == LocalLyrics.STORAGE_PROVIDER &&
                runCatching { resolver.takePersistableUriPermission(uri, read) }.isSuccess
            if (granted) {
                val previous = prefs.getStringStrict(LocalLyrics.FOLDER, null)
                prefs.edit { putString(LocalLyrics.FOLDER, uri.toString()) }
                if (previous != null && previous != uri.toString()) {
                    runCatching { resolver.releasePersistableUriPermission(previous.toUri(), read) }
                }
            } else {
                Toast.makeText(activity, R.string.local_lyrics_folder_only, Toast.LENGTH_LONG).show()
            }
        }
    }
    val summary = folder?.let {
        runCatching { DocumentsContract.getTreeDocumentId(it.toUri()).removePrefix("primary:") }
            .getOrNull()?.takeIf(String::isNotBlank)
    }
        ?: stringResource(R.string.local_lyrics_folder_summary)
    PreferenceRow(stringResource(R.string.local_lyrics_folder), summary = summary, onClick = { choose.launch(null) })
}

@Composable
private fun CoverPermission(activity: MainActivity) {
    fun granted() = android.os.Build.VERSION.SDK_INT >= 33 && activity.checkSelfPermission(android.Manifest.permission.READ_MEDIA_IMAGES) ==
        PackageManager.PERMISSION_GRANTED
    var checked by remember { mutableStateOf(granted()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (checked != granted()) {
            checked = granted()
            activity.updateLibrary()
        }
    }
    SwitchRow(R.string.album_covers_compat, R.string.album_covers_compat_desc, checked) {
        Toast.makeText(activity, if (checked) R.string.deny_images else R.string.grant_images, Toast.LENGTH_LONG).show()
        activity.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData("package:${activity.packageName}".toUri()))
    }
}

@Composable
private fun BlacklistSettings(activity: MainActivity, prefs: SharedPreferences, modifier: Modifier, top: androidx.compose.ui.unit.Dp) {
    val folders = activity.libraryViewModel.allFolderSet.observeValue().orEmpty()
    var query by rememberSaveable { mutableStateOf("") }
    val paths = remember(folders, query) {
        val term = query.trim()
        folders.filter { it.contains(term, ignoreCase = true) }.sortedWith(String.CASE_INSENSITIVE_ORDER)
    }
    val blacklist by preferenceValue(prefs, "folderFilter") {
        prefs.getStringSetStrict("folderFilter", null).orEmpty()
    }
    LazyColumn(modifier, contentPadding = PaddingValues(top = top, bottom = 24.dp)) {
        item { MusicField(query, { query = it }, stringResource(R.string.search),
            Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 10.dp), search = true) }
        if (paths.isEmpty() && query.isNotBlank()) item {
            Text(stringResource(R.string.search_no_results, query), Modifier.padding(PageMargin))
        }
        items(paths, key = { it }) { path ->
            val checked = path in blacklist
            Row(
                Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp)).background(colorResource(R.color.contrast_cardBackground))
                    .toggleable(checked, role = Role.Checkbox) { enabled ->
                    val current = prefs.getStringSetStrict("folderFilter", null).orEmpty()
                    prefs.edit { putStringSet("folderFilter", if (enabled) current + path else current - path) }
                }.heightIn(min = 60.dp).padding(start = 8.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    SelectionMark(checked)
                }
                val folder = java.io.File(path)
                Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                    Text(folder.name.ifBlank { path }, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    folder.parent?.let {
                        Text(it.removePrefix("/storage/emulated/0/"), fontSize = 13.sp, lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutCard(activity: MainActivity) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.contrast_cardBackground))
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            androidx.compose.foundation.Image(drawablePainter(R.mipmap.ic_launcher), null,
                Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)))
            Column {
                Text(stringResource(R.string.app_name), fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 34.sp)
                Text("${BuildConfig.VERSION_NAME} · ${BuildConfig.RELEASE_TYPE}",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider(Modifier.padding(start = 18.dp), thickness = .5.dp)
        val profile = stringResource(R.string.github_profile)
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).musicTap {
            activity.startActivity(Intent(Intent.ACTION_VIEW, profile.toUri()))
        }.padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
            Text(profile, color = MaterialTheme.colorScheme.primary, style = musicTypography.bodyLarge)
        }
    }
}

@Composable
private fun MusicFolderSettings(activity: MainActivity, prefs: SharedPreferences) {
    val roots by preferenceValue(prefs, MusicFolders.PATHS) {
        prefs.getStringSetStrict(MusicFolders.PATHS, null).orEmpty()
    }
    fun save(paths: Set<String>) {
        prefs.edit { putStringSet(MusicFolders.PATHS, paths) }
        activity.updateLibrary()
    }

    // The picker identifies a local directory. MediaStore still supplies the tracks
    // under the app's audio permission, so no persistent tree grant is needed.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val path = runCatching {
            require(uri.authority == LocalLyrics.STORAGE_PROVIDER)
            val id = DocumentsContract.getTreeDocumentId(uri)
            val volumeId = id.substringBefore(':')
            val relative = id.substringAfter(':', "")
            require(relative.split('/').none { it == ".." || it == "." })
            val volume = activity.getSystemService(StorageManager::class.java).storageVolumes.first {
                if (volumeId == "primary") it.isPrimary else volumeId.equals(it.uuid, ignoreCase = true)
            }
            requireNotNull(volume.directory).resolve(relative).absolutePath
        }.getOrNull()
        when {
            path == null -> Toast.makeText(activity, R.string.music_folder_local, Toast.LENGTH_LONG).show()
            path in roots -> Toast.makeText(activity, R.string.music_folder_duplicate, Toast.LENGTH_SHORT).show()
            else -> save(roots + path)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        PreferenceRow(stringResource(R.string.music_folder_add),
            summary = stringResource(if (roots.isEmpty()) R.string.music_folder_all else R.string.music_folder_selected),
            onClick = { picker.launch(null) })
        if (roots.isNotEmpty()) {
            val recursive by preferenceValue(prefs, MusicFolders.RECURSIVE) {
                prefs.getBooleanStrict(MusicFolders.RECURSIVE, true)
            }
            SwitchRow(R.string.music_subfolders, null, recursive) {
                prefs.edit { putBoolean(MusicFolders.RECURSIVE, it) }
                activity.updateLibrary()
            }
            roots.sorted().forEach { path ->
                PreferenceRow(java.io.File(path).name, summary = path) {
                    IconButton(onClick = { save(roots - path) }) {
                        Icon(painterResource(R.drawable.ic_remove),
                            stringResource(R.string.music_folder_remove, path),
                            Modifier.size(22.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
