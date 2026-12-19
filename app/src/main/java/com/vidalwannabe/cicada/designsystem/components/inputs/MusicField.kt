package com.vidalwannabe.cicada.designsystem.components.inputs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap

@Composable
internal fun MusicField(
    value: String, onValueChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier,
    search: Boolean = false, onFocus: (Boolean) -> Unit = {}, onSubmit: () -> Unit = {}
) {
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    var focused by remember { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.primary
    val stroke by animateColorAsState(if (focused) accent.copy(.38f) else Color.Transparent,
        tween(160), label = "Field focus")
    val shape = RoundedCornerShape(10.dp)
    BasicTextField(value, onValueChange, modifier.fillMaxWidth().heightIn(min = if (search) 40.dp else 44.dp)
        .background(CicadaColors.field, shape).border(1.dp, stroke, shape)
        .semantics { contentDescription = hint }.onFocusChanged { focused = it.isFocused; onFocus(focused) },
        textStyle = musicTypography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        singleLine = true, cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = if (search) ImeAction.Search else ImeAction.Done),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }, onDone = { onSubmit() })
    ) { field ->
        Row(Modifier.fillMaxWidth().padding(start = if (search) 7.dp else 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (search) Icon(painterResource(R.drawable.tab_search), null,
                Modifier.padding(end = 5.dp).size(20.dp), secondary)
            Box(Modifier.weight(1f).padding(vertical = 5.dp)) {
                if (value.isEmpty()) Text(hint, color = secondary, style = musicTypography.bodyLarge,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                field()
            }
            AnimatedVisibility(value.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Icon(painterResource(R.drawable.ic_clear), stringResource(R.string.search_clear),
                    Modifier.size(38.dp).musicTap { onValueChange("") }.padding(9.dp), secondary)
            }
        }
    }
}
