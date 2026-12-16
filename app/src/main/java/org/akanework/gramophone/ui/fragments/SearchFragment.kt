/*
 *     Copyright (C) 2024 Akane Foundation
 *
 *     Gramophone is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Gramophone is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.akanework.gramophone.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.applyGeneralMenuItem
import org.akanework.gramophone.logic.enableEdgeToEdgePaddingListener
import org.akanework.gramophone.logic.ui.MyRecyclerView
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.LibraryViewModel
import org.akanework.gramophone.ui.adapters.AlbumAdapter
import org.akanework.gramophone.ui.adapters.ArtistAdapter
import org.akanework.gramophone.ui.adapters.BaseAdapter
import org.akanework.gramophone.ui.adapters.HeaderAdapter
import org.akanework.gramophone.ui.adapters.SongAdapter

/**
 * SearchFragment:
 *   A fragment that contains a search bar which browses
 * the library finding items matching user input.
 *
 * @author AkaneTan
 */
class SearchFragment : BaseFragment(null) {
    private val libraryViewModel: LibraryViewModel by activityViewModels()

    private data class Results(
        val artists: List<MediaStoreUtils.Artist> = emptyList(),
        val albums: List<MediaStoreUtils.Album> = emptyList(),
        val songs: List<MediaItem> = emptyList()
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_search, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val appBarLayout = view.findViewById<AppBarLayout>(R.id.appbarlayout)
        val topAppBar = view.findViewById<MaterialToolbar>(R.id.topAppBar)
        val editText = view.findViewById<EditText>(R.id.edit_text)
        val recyclerView = view.findViewById<MyRecyclerView>(R.id.recyclerview)
        appBarLayout.enableEdgeToEdgePaddingListener()
        val artistHeader = HeaderAdapter(R.string.category_artists, visible = false)
        val albumHeader = HeaderAdapter(R.string.category_albums, visible = false)
        val songHeader = HeaderAdapter(R.string.category_songs, visible = false)
        val artists = ArtistAdapter(
            this, libraryViewModel.artistItemList, libraryViewModel.albumArtistItemList,
            searchResults = true
        )
        val albums = AlbumAdapter(this, emptyList(), isSubFragment = true).apply {
            layoutType = BaseAdapter.LayoutType.LIST
        }
        val songs = SongAdapter(
            this, emptyList(), true, null, false, isSubFragment = true, rawOrderExposed = true
        )
        topAppBar.overflowIcon = AppCompatResources.getDrawable(
            requireContext(), R.drawable.ic_more_vert_bold
        )!!.apply {
            setTint(
                resources.getColor(R.color.contrast_themeColor, null)
            )
        }

        recyclerView.enableEdgeToEdgePaddingListener(ime = true)
        recyclerView.setAppBar(appBarLayout)
        recyclerView.layoutManager = LinearLayoutManager(activity)
        val sections = ConcatAdapter(artistHeader, artists, albumHeader, albums, songHeader, songs)
        recyclerView.adapter = sections
        recyclerView.fastScroll(null, null)
        topAppBar.applyGeneralMenuItem(this, libraryViewModel)

        fun render(results: Results) {
            artistHeader.visible = results.artists.isNotEmpty()
            albumHeader.visible = results.albums.isNotEmpty()
            songHeader.visible = results.songs.isNotEmpty()
            artists.updateList(results.artists, now = true, canDiff = false)
            albums.updateList(results.albums, now = true, canDiff = false)
            songs.updateList(results.songs, now = true, canDiff = false)
            recyclerView.scrollToPosition(0)
        }

        var search: Job? = null
        fun refresh() {
            search?.cancel()
            val query = editText.text.toString().trim()
            if (query.isEmpty()) {
                if (sections.itemCount > 0) render(Results())
                return
            }
            val libraryArtists = libraryViewModel.artistItemList.value.orEmpty()
            val libraryAlbums = libraryViewModel.albumItemList.value.orEmpty()
            val librarySongs = libraryViewModel.mediaItemList.value.orEmpty()
            search = viewLifecycleOwner.lifecycleScope.launch {
                val results = withContext(Dispatchers.Default) {
                    fun CharSequence?.matchesQuery(): Boolean = this?.contains(query, true) == true
                    Results(
                        artists = libraryArtists.filter {
                            ensureActive()
                            it.title.matchesQuery()
                        },
                        albums = libraryAlbums.filter {
                            ensureActive()
                            it.title.matchesQuery() || it.artist.matchesQuery()
                        },
                        songs = librarySongs.filter {
                            ensureActive()
                            val metadata = it.mediaMetadata
                            metadata.title.matchesQuery() || metadata.albumTitle.matchesQuery() ||
                                metadata.artist.matchesQuery()
                        }
                    )
                }
                render(results)
            }
        }

        editText.addTextChangedListener { refresh() }
        libraryViewModel.artistItemList.observe(viewLifecycleOwner) { refresh() }
        libraryViewModel.albumItemList.observe(viewLifecycleOwner) { refresh() }
        libraryViewModel.mediaItemList.observe(viewLifecycleOwner) { refresh() }
    }

    override fun onDestroyView() {
        requireView().findViewById<MyRecyclerView>(R.id.recyclerview).adapter = null
        super.onDestroyView()
    }
}
