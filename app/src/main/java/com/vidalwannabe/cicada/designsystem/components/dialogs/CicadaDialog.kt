package com.vidalwannabe.cicada.designsystem.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography

/** Shared iOS-style alert surface with edge-to-edge separators for confirmations and forms. */
@Composable
internal fun CicadaDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CicadaColors.menu,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                        ProvideTextStyle(musicTypography.titleMedium.copy(textAlign = TextAlign.Center), title)
                    }
                    if (text != null) {
                        Spacer(Modifier.height(6.dp))
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                            ProvideTextStyle(musicTypography.bodySmall.copy(textAlign = TextAlign.Center), text)
                        }
                    }
                }
                HorizontalDivider(thickness = .5.dp, color = CicadaColors.separator)
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 49.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        Box(Modifier.weight(1f).fillMaxHeight(), Alignment.Center) {
                            dismissButton()
                        }
                        VerticalDivider(Modifier.fillMaxHeight(), thickness = .5.dp, color = CicadaColors.separator)
                        Box(Modifier.weight(1f).fillMaxHeight(), Alignment.Center) {
                            confirmButton()
                        }
                    } else {
                        Box(Modifier.fillMaxWidth().fillMaxHeight(), Alignment.Center) {
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}
