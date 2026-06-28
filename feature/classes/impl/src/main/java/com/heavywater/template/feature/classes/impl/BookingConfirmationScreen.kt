package com.virginactive.feature.classes.impl

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.virginactive.core.model.BookingResult
import com.virginactive.core.model.BookingStatus
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmationScreen(
    result: BookingResult,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cls = result.classInstance

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.booking_confirmation_title)) })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(16.dp))

            val headlineRes = if (result.status == BookingStatus.WAITLISTED)
                R.string.booking_confirmation_waitlisted_headline
            else
                R.string.booking_confirmation_booked_headline
            Text(
                text = stringResource(headlineRes),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            val waitlistPosition = result.waitlistPosition
            if (result.status == BookingStatus.WAITLISTED && waitlistPosition != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.booking_confirmation_waitlist_position, waitlistPosition),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(text = cls.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(text = cls.trainer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                text = cls.startsAt.toReadableDateTime(),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.booking_confirmation_duration,
                    cls.startsAt.toTimeLabel(), cls.endsAt.toTimeLabel()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = { context.addToCalendar(result) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.booking_confirmation_button_add_to_calendar))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { context.setReminder(result) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.booking_confirmation_button_set_reminder))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.booking_confirmation_button_done))
            }
        }
    }
}

private fun Context.addToCalendar(result: BookingResult) {
    val cls = result.classInstance
    val start = runCatching { OffsetDateTime.parse(cls.startsAt).toInstant().toEpochMilli() }.getOrNull() ?: return
    val end = runCatching { OffsetDateTime.parse(cls.endsAt).toInstant().toEpochMilli() }.getOrNull() ?: return

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
        putExtra(CalendarContract.Events.TITLE, cls.title)
        putExtra(CalendarContract.Events.DESCRIPTION, "Trainer: ${cls.trainer}")
        putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
    }
    startActivity(intent)
}

private fun Context.setReminder(result: BookingResult) {
    val cls = result.classInstance
    val start = runCatching { OffsetDateTime.parse(cls.startsAt).toInstant().toEpochMilli() }.getOrNull() ?: return
    val reminderAt = start - (15 * 60 * 1000L)

    val alarmIntent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, reminderAt)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, start)
        putExtra(CalendarContract.Events.TITLE, "Reminder: ${cls.title}")
        putExtra(CalendarContract.Events.DESCRIPTION, "Your class starts in 15 minutes")
        putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false)
    }
    startActivity(alarmIntent)
}

private fun String.toReadableDateTime(): String = try {
    OffsetDateTime.parse(this).format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"))
} catch (e: Exception) { this }

private fun String.toTimeLabel(): String = try {
    substringAfter("T").substring(0, 5)
} catch (e: Exception) { this }
