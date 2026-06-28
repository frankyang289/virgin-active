package com.virginactive.core.model

data class TimetableWeek(
    val clubId: String,
    val weekStart: String,
    val weekEnd: String,
    val selectedDate: String,
    val days: List<TimetableDay>,
)

data class TimetableDay(
    val date: String,
    val classes: List<ClassInstance>,
)
