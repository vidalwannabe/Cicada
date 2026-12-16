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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.appbar.MaterialToolbar
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.enableEdgeToEdgePaddingListener
import org.akanework.gramophone.logic.ui.MyRecyclerView
import org.akanework.gramophone.ui.LibraryViewModel
import org.akanework.gramophone.ui.adapters.applyDetailInsets
import org.akanework.gramophone.ui.adapters.artistSections

class ArtistSubFragment : BaseFragment(true) {
    private val library: LibraryViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val args = requireArguments()
        val artists = if (args.getInt("Item") == R.id.album_artist)
            library.albumArtistItemList else library.artistItemList
        val artist = artists.value?.getOrNull(args.getInt("Position"))
        if (artist == null) {
            parentFragmentManager.popBackStack()
            return null
        }
        val root = inflater.inflate(R.layout.fragment_general_sub, container, false)
        val bar = root.findViewById<AppBarLayout>(R.id.appbarlayout)
        bar.enableEdgeToEdgePaddingListener()
        root.findViewById<MaterialToolbar>(R.id.topAppBar).setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
        root.findViewById<CollapsingToolbarLayout>(R.id.collapsingtoolbar).title =
            artist.title ?: getString(R.string.unknown_artist)
        val list = root.findViewById<MyRecyclerView>(R.id.recyclerview)
        list.applyDetailInsets()
        list.setAppBar(bar)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = artistSections(library, artist)
        return root
    }

    override fun onDestroyView() {
        view?.findViewById<MyRecyclerView>(R.id.recyclerview)?.adapter = null
        super.onDestroyView()
    }
}
