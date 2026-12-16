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
import androidx.fragment.app.activityViewModels
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.appbar.MaterialToolbar
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.enableEdgeToEdgePaddingListener
import org.akanework.gramophone.logic.ui.MyRecyclerView
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.LibraryViewModel
import org.akanework.gramophone.ui.adapters.SongAdapter
import org.akanework.gramophone.ui.adapters.Sorter
import org.akanework.gramophone.ui.adapters.applyDetailInsets
import org.akanework.gramophone.ui.adapters.genreSections
import kotlin.random.Random

/**
 * GeneralSubFragment:
 *   Inherited from [BaseFragment]. Sub fragment of all
 * possible item types. TODO: Artist / AlbumArtist
 *
 * @see BaseFragment
 * @author AkaneTan, nift4
 */
@androidx.annotation.OptIn(UnstableApi::class)
class GeneralSubFragment : BaseFragment(true) {
    private val libraryViewModel: LibraryViewModel by activityViewModels()
    private var shuffleSeed = Random.nextLong()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("genreShuffleSeed", shuffleSeed)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {

        lateinit var itemList: List<MediaItem>

        val rootView = inflater.inflate(R.layout.fragment_general_sub, container, false)
        val topAppBar = rootView.findViewById<MaterialToolbar>(R.id.topAppBar)
        val collapsingToolbarLayout =
            rootView.findViewById<CollapsingToolbarLayout>(R.id.collapsingtoolbar)
        val recyclerView = rootView.findViewById<MyRecyclerView>(R.id.recyclerview)
        val appBarLayout = rootView.findViewById<AppBarLayout>(R.id.appbarlayout)
        appBarLayout.enableEdgeToEdgePaddingListener()

        if (libraryViewModel.albumItemList.value == null) {
            // TODO make it wait for lib load instead of breaking state restore
            // (still better than crashing, though)
            requireParentFragment().childFragmentManager.popBackStack()
            return null
        }
        val bundle = requireArguments()
        val itemType = bundle.getInt("Item")
        val position = bundle.getInt("Position")

        topAppBar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        if (itemType == R.id.genres || itemType == R.id.album || itemType == R.id.special_album)
            recyclerView.applyDetailInsets()
        else recyclerView.enableEdgeToEdgePaddingListener()
        recyclerView.setAppBar(appBarLayout)

        val title: String?

        var helper: Sorter.NaturalOrderHelper<MediaItem>? = null

        when (itemType) {
            R.id.album -> {
                val item = libraryViewModel.albumItemList.value!![position]
                title = item.title ?: requireContext().getString(R.string.unknown_album)
                itemList = item.songList
                helper =
                    Sorter.NaturalOrderHelper {
                        it.mediaMetadata.trackNumber?.plus(
                            it.mediaMetadata.discNumber?.times(1000) ?: 0
                        ) ?: 0
                    }
            }

            R.id.special_album -> {
                if (libraryViewModel.privateAlbumList.isNotEmpty()) {
                    val item = libraryViewModel.privateAlbumList[position]
                    title = item.title ?: requireContext().getString(R.string.unknown_album)
                    itemList = item.songList
                    helper =
                        Sorter.NaturalOrderHelper {
                            it.mediaMetadata.trackNumber?.plus(
                                it.mediaMetadata.discNumber?.times(1000) ?: 0
                            ) ?: 0
                        }
                } else {
                    requireParentFragment().childFragmentManager.popBackStack()
                    return null
                }
            }

            /*R.id.artist -> {
                val item = libraryViewModel.artistItemList.value!![position]
                title = item.title ?: requireContext().getString(R.string.unknown_artist)
                itemList = item.songList
            } TODO */

            R.id.genres -> {
                val genre = libraryViewModel.genreItemList.value?.getOrNull(position)
                if (genre == null) {
                    parentFragmentManager.popBackStack()
                    return null
                }
                collapsingToolbarLayout.title = genre.title ?: getString(R.string.unknown_genre)
                shuffleSeed = savedInstanceState?.getLong("genreShuffleSeed", shuffleSeed) ?: shuffleSeed
                recyclerView.layoutManager = LinearLayoutManager(requireContext())
                recyclerView.adapter = genreSections(libraryViewModel, genre.songList, shuffleSeed)
                return rootView
            }

            R.id.dates -> {
                // Dates
                val item = libraryViewModel.dateItemList.value!![position]
                title = item.title ?: requireContext().getString(R.string.unknown_year)
                itemList = item.songList
            }

            /*R.id.album_artist -> {
                // Album artists
                val item = libraryViewModel.albumArtistItemList.value!![position]
                title = item.title ?: requireContext().getString(R.string.unknown_artist)
                itemList = item.songList
            } TODO */

            R.id.playlist -> {
                // Playlists
                val item = libraryViewModel.playlistList.value!![position]
                title = if (item is MediaStoreUtils.RecentlyAdded) {
                    requireContext().getString(R.string.recently_added)
                } else {
                    item.title ?: requireContext().getString(R.string.unknown_playlist)
                }
                itemList = item.songList
                helper = Sorter.NaturalOrderHelper { itemList.indexOf(it) }
            }

            else -> throw IllegalArgumentException()
        }

        // Show title text.
        collapsingToolbarLayout.title = title

        val songAdapter =
            SongAdapter(
                this,
                itemList,
                true,
                helper,
                true,
                isSubFragment = true
            )

        recyclerView.adapter = songAdapter.concatAdapter

        // Build FastScroller.
        recyclerView.fastScroll(songAdapter, songAdapter.itemHeightHelper)

        return rootView
    }

    override fun onDestroyView() {
        view?.findViewById<MyRecyclerView>(R.id.recyclerview)?.adapter = null
        super.onDestroyView()
    }
}
