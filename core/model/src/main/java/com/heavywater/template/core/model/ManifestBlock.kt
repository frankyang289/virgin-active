package com.virginactive.core.model

sealed class ManifestBlock {
    data class Greeting(val title: String) : ManifestBlock()
    data class Hero(val title: String, val subtitle: String) : ManifestBlock()
    data class MyClub(
        val name: String,
        val addressLine: String,
        val openingHoursToday: String,
        val phoneNumber: String,
    ) : ManifestBlock()
    data class ClassCarousel(
        val title: String,
        val viewAllAction: CarouselAction?,
        val items: List<CarouselItem>,
    ) : ManifestBlock()
    data class MyRewards(val title: String, val items: List<RewardItem>) : ManifestBlock()
    data class MyGoals(val title: String, val items: List<GoalItem>) : ManifestBlock()
    data class Promotion(
        val title: String,
        val subtitle: String,
        val imageRef: String?,
    ) : ManifestBlock()
    data object Unknown : ManifestBlock()
}

data class CarouselAction(
    val type: String,
    val clubId: String,
    val classId: String? = null,
)

data class CarouselItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String?,
    val startsAt: String,
    val actionLabel: String,
    val actionRef: CarouselAction,
)

data class RewardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String?,
    val badge: String?,
)

data class GoalItem(
    val id: String,
    val title: String,
    val subtitle: String?,
    val imageRef: String?,
)
