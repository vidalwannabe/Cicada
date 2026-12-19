package com.vidalwannabe.cicada.designsystem.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.NavigationMotion

internal val tabs = listOf(
    R.string.home to R.drawable.tab_home,
    R.string.tab_new to R.drawable.tab_browse,
    R.string.tab_radio to R.drawable.tab_radio,
    R.string.library to R.drawable.tab_library,
    R.string.search to R.drawable.tab_search
)

@Composable
internal fun BottomNavigation(tab: Int, select: (Int) -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .height(dimensionResource(R.dimen.bottom_sheet_height)).selectableGroup()) {
            tabs.forEachIndexed { index, (title, icon) ->
                val active = index == tab
                val color by animateColorAsState(if (active) MaterialTheme.colorScheme.primary
                    else CicadaColors.inactiveTab, NavigationMotion.tabTint, label = "Tab tint")
                val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                val pressed by source.collectIsPressedAsState()
                val scale by animateFloatAsState(when {
                    pressed -> .86f
                    active -> 1.055f
                    else -> 1f
                }, NavigationMotion.tabPress, label = "Tab press")
                Column(
                    Modifier.weight(1f).fillMaxHeight().selectable(active, interactionSource = source,
                        indication = null, role = Role.Tab, onClick = { select(index) }),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(painterResource(icon), null, Modifier.size(30.dp).graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }, tint = color)
                    Text(stringResource(title), color = color, style = musicTypography.labelSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
