package com.virginactive.feature.classes.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.core.data.repository.ClassesRepository
import com.virginactive.core.model.BookingResult
import com.virginactive.core.model.ClassInstance
import com.virginactive.core.model.TimetableWeek
import com.virginactive.core.model.UserBookingStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ClassDetailViewModel.Factory::class)
class ClassDetailViewModel @AssistedInject constructor(
    private val classesRepository: ClassesRepository,
    @Assisted("clubId") val clubId: String,
    @Assisted("classId") val classId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ClassDetailUiState>(ClassDetailUiState.Loading)
    val uiState: StateFlow<ClassDetailUiState> = _uiState.asStateFlow()

    fun refresh() = load(clubId, classId)

    fun book() {
        viewModelScope.launch {
            _uiState.value = ClassDetailUiState.Booking
            classesRepository.bookClass(clubId, classId).fold(
                onSuccess = { result -> _uiState.value = ClassDetailUiState.BookingSuccess(result) },
                onFailure = { _uiState.value = ClassDetailUiState.BookingError(it.message) },
            )
        }
    }

    fun cancelBooking(classInstance: ClassInstance) {
        viewModelScope.launch {
            _uiState.value = ClassDetailUiState.Booking
            classesRepository.cancelBooking(clubId, classId).fold(
                onSuccess = { _uiState.value = ClassDetailUiState.Ready(classInstance.copy(userBookingStatus = UserBookingStatus.NONE)) },
                onFailure = { _uiState.value = ClassDetailUiState.BookingError(it.message) },
            )
        }
    }

    fun dismissError(classInstance: ClassInstance) {
        _uiState.value = ClassDetailUiState.Ready(classInstance)
    }

    fun load(clubId: String, classId: String) {
        viewModelScope.launch {
            _uiState.value = ClassDetailUiState.Loading
            classesRepository.getTimetable(clubId).fold(
                onSuccess = { week ->
                    val cls = week.findClass(classId)
                    if (cls != null) _uiState.value = ClassDetailUiState.Ready(cls)
                    else _uiState.value = ClassDetailUiState.NotFound
                },
                onFailure = { _uiState.value = ClassDetailUiState.LoadError(it.message) },
            )
        }
    }

    private fun TimetableWeek.findClass(id: String): ClassInstance? =
        days.flatMap { it.classes }.firstOrNull { it.classId == id }

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("clubId") clubId: String, @Assisted("classId") classId: String): ClassDetailViewModel
    }
}

sealed interface ClassDetailUiState {
    data object Loading : ClassDetailUiState
    data object NotFound : ClassDetailUiState
    data class LoadError(val message: String?) : ClassDetailUiState
    data class Ready(val classInstance: ClassInstance) : ClassDetailUiState
    data object Booking : ClassDetailUiState
    data class BookingSuccess(val result: BookingResult) : ClassDetailUiState
    data class BookingError(val message: String?) : ClassDetailUiState
}
