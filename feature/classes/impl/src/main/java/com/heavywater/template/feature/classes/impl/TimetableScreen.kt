package com.virginactive.feature.classes.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virginactive.core.model.ClassInstance
import com.virginactive.core.model.TimetableDay
import com.virginactive.core.ui.ClassStatusChip
import com.virginactive.core.ui.ScreenError
import com.virginactive.core.ui.ScreenLoading
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    clubId: String,
    onClassClick: (clubId: String, classId: String) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TimetableViewModel = hiltViewModel(
        creationCallback = { factory: TimetableViewModel.Factory -> factory.create(clubId) }
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedDayIndex by viewModel.selectedDayIndex.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.retry() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.timetable_title)) })
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is TimetableUiState.Loading -> ScreenLoading(
                modifier = Modifier.padding(paddingValues),
            )

            is TimetableUiState.Error -> ScreenError(
                message = stringResource(R.string.timetable_error_loading),
                onRetry = viewModel::retry,
                modifier = Modifier.padding(paddingValues),
            )

            is TimetableUiState.Success -> {
                val days = state.week.days
                Column(modifier = Modifier.padding(paddingValues)) {
                    ScrollableTabRow(selectedTabIndex = selectedDayIndex) {
                        days.forEachIndexed { index, day ->
                            Tab(
                                selected = index == selectedDayIndex,
                                onClick = { viewModel.selectDay(index) },
                                text = { Text(day.date.toDayLabel()) },
                            )
                        }
                    }
                    if (days.isNotEmpty()) {
                        DaySchedule(
                            day = days[selectedDayIndex],
                            onClassClick = onClassClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DaySchedule(
    day: TimetableDay,
    onClassClick: (clubId: String, classId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sorted = day.classes.sortedBy { it.startsAt }
    if (sorted.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.timetable_no_classes))
        }
        return
    }
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(sorted, key = { it.classId }) { classInstance ->
            ClassRow(
                classInstance = classInstance,
                onClick = { onClassClick(classInstance.clubId, classInstance.classId) },
            )
        }
    }
}

@Composable
private fun ClassRow(
    classInstance: ClassInstance,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = classInstance.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text = classInstance.trainer, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "${classInstance.startsAt.toTimeLabel()} – ${classInstance.endsAt.toTimeLabel()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ClassStatusChip(classInstance = classInstance)
        }
    }
}


private fun String.toDayLabel(): String = try {
    val date = LocalDate.parse(this)
    "${date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${date.dayOfMonth}"
} catch (e: Exception) { this }

private fun String.toTimeLabel(): String = try {
    substringAfter("T").substring(0, 5)
} catch (e: Exception) { this }
