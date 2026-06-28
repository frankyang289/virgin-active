package com.virginactive.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.virginactive.core.model.ClassInstance
import com.virginactive.core.model.ClassStatus
import com.virginactive.core.model.UserBookingStatus

@Composable
fun ClassStatusChip(
    classInstance: ClassInstance,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor) = when {
        classInstance.userBookingStatus == UserBookingStatus.BOOKED ->
            stringResource(R.string.core_ui_class_status_booked) to MaterialTheme.colorScheme.primaryContainer
        classInstance.userBookingStatus == UserBookingStatus.WAITLISTED ->
            stringResource(R.string.core_ui_class_status_waitlisted) to MaterialTheme.colorScheme.tertiaryContainer
        classInstance.status == ClassStatus.FULL ->
            stringResource(R.string.core_ui_class_status_full) to MaterialTheme.colorScheme.errorContainer
        classInstance.status == ClassStatus.CANCELLED ->
            stringResource(R.string.core_ui_class_status_cancelled) to MaterialTheme.colorScheme.surfaceVariant
        else ->
            stringResource(R.string.core_ui_class_status_available, classInstance.available) to MaterialTheme.colorScheme.secondaryContainer
    }
    SuggestionChip(
        modifier = modifier,
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = containerColor),
    )
}
