package org.akanework.gramophone.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.akanework.gramophone.R

@Composable
internal fun CicadaMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier.widthIn(min = 224.dp, max = 300.dp),
        shape = RoundedCornerShape(15.dp),
        containerColor = colorResource(R.color.contrast_cardBackground),
        shadowElevation = 12.dp,
        content = content
    )
}

@Composable
internal fun MenuAction(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    checked: Boolean? = null
) {
    DropdownMenuItem(
        text = {
            ProvideTextStyle(MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 20.sp)) {
                text()
            }
        },
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.semantics { if (checked != null) selected = checked },
        trailingIcon = if (checked != null) ({
            if (checked) Icon(painterResource(R.drawable.ic_check_mark), null,
                Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        }) else icon?.let { id ->
            { Icon(painterResource(id), null, Modifier.size(21.dp)) }
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
    )
}
