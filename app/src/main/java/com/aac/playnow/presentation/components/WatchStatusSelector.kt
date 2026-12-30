package com.aac.playnow.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aac.playnow.R
import com.aac.playnow.domain.model.WatchStatus

@Composable
fun WatchStatusSelector(
    status: WatchStatus,
    onStatusSelected: (WatchStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilterChip(
            selected = status != WatchStatus.NOT_WATCHED,
            onClick = { expanded = true },
            label = {
                Text(
                    text = when (status) {
                        WatchStatus.NOT_WATCHED -> "Not Watched"
                        WatchStatus.WATCHING -> "Watching In Progress"
                        WatchStatus.COMPLETED -> "Completed"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = when (status) {
                        WatchStatus.NOT_WATCHED -> Icons.Filled.Clear
                        WatchStatus.WATCHING -> Icons.Filled.PlayArrow
                        WatchStatus.COMPLETED -> Icons.Filled.CheckCircle
                    },
                    contentDescription = "Watch status",
                    tint = when (status) {
                        WatchStatus.NOT_WATCHED -> MaterialTheme.colorScheme.onSurfaceVariant
                        WatchStatus.WATCHING -> MaterialTheme.colorScheme.tertiary
                        WatchStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Expand status options",
                    modifier = Modifier.size(20.dp)
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.not_watched)) },
                onClick = {
                    expanded = false
                    onStatusSelected(WatchStatus.NOT_WATCHED)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            DropdownMenuItem(
                text = { Text(stringResource(R.string.watching_in_progress)) },
                onClick = {
                    expanded = false
                    onStatusSelected(WatchStatus.WATCHING)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            DropdownMenuItem(
                text = { Text(stringResource(R.string.completed)) },
                onClick = {
                    expanded = false
                    onStatusSelected(WatchStatus.COMPLETED)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}

@Composable
fun MarkAllEpisodesConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.mark_all_episodes_as_watched),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.marking_warning),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.proceed))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
