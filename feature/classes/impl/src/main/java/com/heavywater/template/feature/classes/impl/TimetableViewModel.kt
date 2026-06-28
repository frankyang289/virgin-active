package com.virginactive.feature.classes.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.core.data.repository.ClassesRepository
import com.virginactive.core.model.TimetableWeek
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = TimetableViewModel.Factory::class)
class TimetableViewModel @AssistedInject constructor(
    private val classesRepository: ClassesRepository,
    @Assisted val clubId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TimetableUiState>(TimetableUiState.Loading)
    val uiState: StateFlow<TimetableUiState> = _uiState.asStateFlow()

    private val _selectedDayIndex = MutableStateFlow(0)
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex.asStateFlow()

    fun retry() = loadTimetable()

    fun selectDay(index: Int) {
        _selectedDayIndex.value = index
    }

    private fun loadTimetable() {
        viewModelScope.launch {
            _uiState.value = TimetableUiState.Loading
            classesRepository.getTimetable(clubId).fold(
                onSuccess = { week ->
                    val todayIndex = week.days.indexOfFirst { it.date == week.selectedDate }
                    _selectedDayIndex.value = if (todayIndex >= 0) todayIndex else 0
                    _uiState.value = TimetableUiState.Success(week)
                },
                onFailure = { _uiState.value = TimetableUiState.Error(it.message) },
            )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(clubId: String): TimetableViewModel
    }
}

sealed interface TimetableUiState {
    data object Loading : TimetableUiState
    data class Success(val week: TimetableWeek) : TimetableUiState
    data class Error(val message: String?) : TimetableUiState
}
