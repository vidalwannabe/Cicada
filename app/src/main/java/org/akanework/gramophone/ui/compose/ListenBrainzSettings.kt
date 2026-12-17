package org.akanework.gramophone.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.BrainzProfile
import org.akanework.gramophone.logic.utils.ListenBrainz
import org.akanework.gramophone.ui.MainActivity
import java.text.DateFormat
import java.util.Date

@Composable
internal fun ListenBrainzSettings(activity: MainActivity) {
    val service = remember { ListenBrainz.get(activity) }
    val profile by service.profile.collectAsStateWithLifecycle()
    var username by rememberSaveable { mutableStateOf("") }
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.lb_intro), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (profile.user.isEmpty()) {
            OutlinedTextField(username, { username = it.take(100) }, Modifier.fillMaxWidth(),
                enabled = !profile.busy, singleLine = true, label = { Text(stringResource(R.string.lb_user)) })
            Button({ service.refresh(true, username.trim()) },
                enabled = username.isNotBlank() && !profile.busy) { Text(stringResource(R.string.lb_connect)) }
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
                Button({ service.refresh(true) }, enabled = !profile.busy) { Text(stringResource(R.string.lb_refresh)) }
            } else Text(stringResource(R.string.lb_local))
            TextButton({ service.disconnect(); username = "" }) { Text(stringResource(R.string.lb_disconnect)) }
        }
        if (profile.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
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
