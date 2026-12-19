package com.vidalwannabe.cicada.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.CicadaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CrashReport(log: String, close: () -> Unit) = CicadaTheme {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ScreenHeader(R.string.cicada_crashed, MaterialTheme.colorScheme.background, scrollBehavior, close) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp)) {
            SelectionContainer {
                Text(log, Modifier.fillMaxWidth().background(CicadaColors.card,
                    RoundedCornerShape(14.dp)).padding(16.dp), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontSize = 11.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
