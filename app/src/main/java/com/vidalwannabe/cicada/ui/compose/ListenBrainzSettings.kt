package com.vidalwannabe.cicada.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.BrainzProfile
import com.vidalwannabe.cicada.logic.utils.ListenBrainz
import com.vidalwannabe.cicada.ui.MainActivity
import java.text.DateFormat
import java.util.Date
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.inputs.MusicField
import com.vidalwannabe.cicada.designsystem.components.preferences.SwitchRow
import com.vidalwannabe.cicada.designsystem.components.preferences.PreferenceGroup

@Composable
internal fun ListenBrainzSettings(activity: MainActivity) {
    val service = remember { ListenBrainz.get(activity) }
    val profile by service.profile.collectAsStateWithLifecycle()
    var username by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.lb_intro), Modifier.padding(horizontal = 4.dp),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PreferenceGroup {
            if (profile.user.isEmpty()) {
                MusicField(username, { username = it.take(100) }, stringResource(R.string.lb_user),
                    Modifier.fillMaxWidth(), onSubmit = { if (username.isNotBlank() && !profile.busy) service.refresh(true, username.trim()) })
                ActionLabel(R.string.lb_connect, username.isNotBlank() && !profile.busy) { service.refresh(true, username.trim()) }
            } else {
                Text(profile.user, style = MaterialTheme.typography.titleLarge)
                SwitchRow(R.string.lb_enabled, null, profile.enabled, service::enable)
                if (profile.enabled) {
                    if (profile.updated > 0) {
                        Text(stringResource(R.string.lb_updated, DateFormat.getDateTimeInstance(
                            DateFormat.SHORT, DateFormat.SHORT).format(Date(profile.updated))))
                        val total = (ListenBrainz.mixKeys + "recommendations").sumOf { profile.rows[it].orEmpty().size }
                        Text(stringResource(R.string.lb_counts, profile.rows["recent"].orEmpty().size, total))
                        if (total == 0 && !profile.busy) Text(stringResource(R.string.lb_empty))
                    }
                    ActionLabel(R.string.lb_refresh, !profile.busy) { service.refresh(true) }
                } else Text(stringResource(R.string.lb_local))
                ActionLabel(R.string.lb_disconnect, true, destructive = true) { service.disconnect(); username = "" }
            }
        }
        if (profile.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 4.dp))
        profile.error?.let {
            Text(stringResource(when (it) {
                BrainzProfile.Problem.MISSING -> R.string.lb_missing
                BrainzProfile.Problem.NETWORK -> R.string.lb_error
                BrainzProfile.Problem.PARTIAL -> R.string.lb_partial
                BrainzProfile.Problem.VERIFICATION -> R.string.lb_verify
            }), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ActionLabel(label: Int, enabled: Boolean, destructive: Boolean = false, action: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 46.dp).musicTap(enabled, onClick = action), contentAlignment = Alignment.Center) {
        Text(stringResource(label), color = if (destructive) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary, style = musicTypography.titleMedium)
    }
}
