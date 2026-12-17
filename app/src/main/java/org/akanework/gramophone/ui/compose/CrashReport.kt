package org.akanework.gramophone.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.akanework.gramophone.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CrashReport(log: String, close: () -> Unit) = CicadaTheme {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ScreenHeader(R.string.gramophone_crashed, MaterialTheme.colorScheme.background, scrollBehavior, close) }
    ) { padding ->
        SelectionContainer(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            Text(log, Modifier.padding(start = 24.dp, top = 12.dp, end = 24.dp, bottom = 12.dp),
                fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
