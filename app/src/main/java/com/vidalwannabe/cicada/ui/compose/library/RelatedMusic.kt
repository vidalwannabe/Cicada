package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.runtime.*
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.core.recommendation.Recommendations
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val LocalRecommendations = compositionLocalOf { Recommendations.Empty }

internal class RelatedMusic(
    val artists: List<Store.Artist> = emptyList(),
    val albums: List<Store.Album> = emptyList()
)

@Composable
internal fun LibraryActions.relatedMusic(seeds: List<MediaItem>, engine: Recommendations = LocalRecommendations.current): RelatedMusic {
    val index = library.index
    val related by produceState(RelatedMusic(), index, engine, seeds) {
        if (seeds.isEmpty()) {
            value = RelatedMusic()
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            fun MediaItem.artistKey() = (mediaMetadata.extras?.getStringArray("Artists")?.firstOrNull()
                ?: mediaMetadata.artist?.toString())?.lowercase()
            val original = seeds.mapTo(hashSetOf()) { it.artistKey() }
            val matches = engine.related(seeds).filter { it.artistKey() !in original }
            RelatedMusic(
                matches.mapNotNull { index.artists[it.artistKey()] }.distinctBy { it.title }.take(12),
                matches.mapNotNull(index::album).distinctBy { it.id }.take(12)
            )
        }
    }
    return related
}
