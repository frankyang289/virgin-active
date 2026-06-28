package com.virginactive.feature.classes.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virginactive.core.model.BookingResult
import com.virginactive.core.model.ClassInstance
import com.virginactive.core.model.ClassStatus
import com.virginactive.core.model.UserBookingStatus
import com.virginactive.core.ui.InfoRow
import com.virginactive.core.ui.ScreenError
import com.virginactive.core.ui.ScreenLoading
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDetailScreen(
    clubId: String,
    classId: String,
    onNavigateUp: () -> Unit,
    onBookingConfirmed: (BookingResult) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassDetailViewModel = hiltViewModel(
        creationCallback = { factory: ClassDetailViewModel.Factory -> factory.create(clubId, classId) }
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(clubId, classId) { viewModel.load(clubId, classId) }

    LaunchedEffect(uiState) {
        if (uiState is ClassDetailUiState.BookingSuccess) {
            onBookingConfirmed((uiState as ClassDetailUiState.BookingSuccess).result)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.class_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.nav_back))
                    }
                },
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is ClassDetailUiState.Loading, is ClassDetailUiState.Booking -> ScreenLoading(
                modifier = Modifier.padding(paddingValues),
            )

            is ClassDetailUiState.NotFound -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.class_detail_not_found)) }

            is ClassDetailUiState.LoadError -> ScreenError(
                message = stringResource(R.string.class_detail_error_loading),
                onRetry = { viewModel.load(clubId, classId) },
                modifier = Modifier.padding(paddingValues),
            )

            is ClassDetailUiState.BookingError -> {
                // Show previous class state underneath the error dialog
            }

            is ClassDetailUiState.Ready -> ClassDetailContent(
                classInstance = state.classInstance,
                onBook = viewModel::book,
                onCancel = { viewModel.cancelBooking(state.classInstance) },
                modifier = Modifier.padding(paddingValues),
            )

            is ClassDetailUiState.BookingSuccess -> Unit
        }

        if (uiState is ClassDetailUiState.BookingError) {
            val error = (uiState as ClassDetailUiState.BookingError)
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(R.string.class_detail_booking_failed_title)) },
                text = { Text(error.message ?: stringResource(R.string.class_detail_booking_failed_message)) },
                confirmButton = {
                    TextButton(onClick = onNavigateUp) { Text(stringResource(R.string.action_ok)) }
                },
            )
        }
    }
}

@Composable
private fun ClassDetailContent(
    classInstance: ClassInstance,
    onBook: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCancellationWarning by rememberSaveable { mutableStateOf(false) }
    val isWithin12Hours = classInstance.isWithin12Hours()

    if (showCancellationWarning) {
        AlertDialog(
            onDismissRequest = { showCancellationWarning = false },
            title = { Text(stringResource(R.string.class_detail_cancel_warning_title)) },
            text = { Text(stringResource(R.string.class_detail_cancel_warning_message)) },
            confirmButton = {
                Button(onClick = { showCancellationWarning = false; onCancel() }) {
                    Text(stringResource(R.string.class_detail_cancel_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancellationWarning = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = classInstance.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(text = classInstance.trainer, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(4.dp))

        InfoRow(label = stringResource(R.string.class_detail_label_start), value = classInstance.startsAt.toReadableDateTime())
        InfoRow(label = stringResource(R.string.class_detail_label_end), value = classInstance.endsAt.toReadableDateTime())
        InfoRow(label = stringResource(R.string.class_detail_label_type), value = classInstance.type)

        when (classInstance.status) {
            ClassStatus.AVAILABLE -> InfoRow(
                label = stringResource(R.string.class_detail_label_spots),
                value = stringResource(R.string.class_detail_spots_available, classInstance.available, classInstance.spots),
            )
            ClassStatus.FULL -> InfoRow(
                label = stringResource(R.string.class_detail_label_spots),
                value = stringResource(R.string.class_detail_spots_full, classInstance.waitlistCount),
            )
            ClassStatus.CANCELLED -> InfoRow(
                label = stringResource(R.string.class_detail_label_status),
                value = stringResource(R.string.class_status_cancelled),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        when {
            classInstance.status == ClassStatus.CANCELLED -> Unit

            classInstance.userBookingStatus == UserBookingStatus.BOOKED ||
            classInstance.userBookingStatus == UserBookingStatus.WAITLISTED -> {
                val cancelLabel = if (classInstance.userBookingStatus == UserBookingStatus.WAITLISTED) {
                    stringResource(R.string.class_detail_button_leave_waitlist)
                } else {
                    stringResource(R.string.class_detail_button_cancel_booking)
                }
                OutlinedButton(
                    onClick = {
                        if (isWithin12Hours) showCancellationWarning = true else onCancel()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(cancelLabel) }
            }

            classInstance.status == ClassStatus.FULL -> Button(
                onClick = onBook,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.class_detail_button_join_waitlist)) }

            else -> Button(
                onClick = onBook,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.class_detail_button_book)) }
        }
    }
}

private fun ClassInstance.isWithin12Hours(): Boolean = try {
    val start = OffsetDateTime.parse(startsAt)
    val now = OffsetDateTime.now()
    ChronoUnit.HOURS.between(now, start) < 12
} catch (e: Exception) { false }

private fun String.toReadableDateTime(): String = try {
    val dt = OffsetDateTime.parse(this)
    dt.format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"))
} catch (e: Exception) { this }
