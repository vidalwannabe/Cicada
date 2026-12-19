package com.vidalwannabe.cicada.designsystem.components.indicators

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography

@Composable
internal fun MusicEmpty(
    icon: Int, title: String, modifier: Modifier = Modifier, message: String? = null,
    action: @Composable () -> Unit = {}
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(painterResource(icon), null, Modifier.size(52.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        Text(title, Modifier.padding(top = 14.dp), style = musicTypography.headlineSmall, textAlign = TextAlign.Center)
        if (message != null) Text(message, Modifier.padding(top = 6.dp, bottom = 8.dp),
            style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
        action()
    }
}
