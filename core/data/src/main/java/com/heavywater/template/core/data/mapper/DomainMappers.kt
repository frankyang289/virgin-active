package com.virginactive.core.data.mapper

import com.virginactive.core.model.BookingResult
import com.virginactive.core.model.BookingStatus
import com.virginactive.core.model.CarouselAction
import com.virginactive.core.model.CarouselItem
import com.virginactive.core.model.ClassInstance
import com.virginactive.core.model.ClassStatus
import com.virginactive.core.model.ClubSummary
import com.virginactive.core.model.GoalItem
import com.virginactive.core.model.ManifestBlock
import com.virginactive.core.model.MembershipTier
import com.virginactive.core.model.RewardItem
import com.virginactive.core.model.TimetableDay
import com.virginactive.core.model.TimetableWeek
import com.virginactive.core.model.UserBookingStatus
import com.virginactive.core.model.UserProfile
import com.virginactive.core.network.dto.BookingResponseDto
import com.virginactive.core.network.dto.BookingStatusDto
import com.virginactive.core.network.dto.CarouselActionDto
import com.virginactive.core.network.dto.CarouselItemDto
import com.virginactive.core.network.dto.ClassCarouselBlockDto
import com.virginactive.core.network.dto.ClassInstanceDto
import com.virginactive.core.network.dto.ClassStatusDto
import com.virginactive.core.network.dto.GoalItemDto
import com.virginactive.core.network.dto.GreetingBlockDto
import com.virginactive.core.network.dto.HeroBlockDto
import com.virginactive.core.network.dto.ManifestBlockDto
import com.virginactive.core.network.dto.MembershipTierDto
import com.virginactive.core.network.dto.MyClubBlockDto
import com.virginactive.core.network.dto.MyGoalsBlockDto
import com.virginactive.core.network.dto.MyRewardsBlockDto
import com.virginactive.core.network.dto.PromotionBlockDto
import com.virginactive.core.network.dto.RewardItemDto
import com.virginactive.core.network.dto.TimetableDayDto
import com.virginactive.core.network.dto.TimetableResponseDto
import com.virginactive.core.network.dto.UserBookingStatusDto
import com.virginactive.core.network.dto.UserProfileDto

fun UserProfileDto.toDomain() = UserProfile(
    id = id,
    firstName = firstName,
    lastName = lastName,
    email = email,
    membershipTier = membershipTier.toDomain(),
    homeClub = ClubSummary(id = homeClub.id, name = homeClub.name),
)

fun MembershipTierDto.toDomain() = when (this) {
    MembershipTierDto.ESSENTIAL -> MembershipTier.ESSENTIAL
    MembershipTierDto.PREMIUM -> MembershipTier.PREMIUM
    MembershipTierDto.CLUB -> MembershipTier.CLUB
}

fun ManifestBlockDto.toDomain(): ManifestBlock = when (this) {
    is GreetingBlockDto -> ManifestBlock.Greeting(title = title)
    is HeroBlockDto -> ManifestBlock.Hero(title = title, subtitle = subtitle)
    is MyClubBlockDto -> ManifestBlock.MyClub(
        name = name,
        addressLine = addressLine,
        openingHoursToday = openingHoursToday,
        phoneNumber = phoneNumber,
    )
    is ClassCarouselBlockDto -> ManifestBlock.ClassCarousel(
        title = title,
        viewAllAction = viewAllAction?.toDomain(),
        items = items.map { it.toDomain() },
    )
    is MyRewardsBlockDto -> ManifestBlock.MyRewards(
        title = title,
        items = items.map { it.toDomain() },
    )
    is MyGoalsBlockDto -> ManifestBlock.MyGoals(
        title = title,
        items = items.map { it.toDomain() },
    )
    is PromotionBlockDto -> ManifestBlock.Promotion(
        title = title,
        subtitle = subtitle,
        imageRef = imageRef,
    )
    else -> ManifestBlock.Unknown
}

fun CarouselActionDto.toDomain() = CarouselAction(
    type = type,
    clubId = clubId,
    classId = classId,
)

fun CarouselItemDto.toDomain() = CarouselItem(
    id = id,
    title = title,
    subtitle = subtitle,
    imageRef = imageRef,
    startsAt = startsAt,
    actionLabel = actionLabel,
    actionRef = actionRef.toDomain(),
)

fun RewardItemDto.toDomain() = RewardItem(
    id = id,
    title = title,
    subtitle = subtitle,
    imageRef = imageRef,
    badge = badge,
)

fun GoalItemDto.toDomain() = GoalItem(
    id = id,
    title = title,
    subtitle = subtitle,
    imageRef = imageRef,
)

fun TimetableResponseDto.toDomain() = TimetableWeek(
    clubId = clubId,
    weekStart = weekStart,
    weekEnd = weekEnd,
    selectedDate = selectedDate,
    days = days.map { it.toDomain() },
)

fun TimetableDayDto.toDomain() = TimetableDay(
    date = date,
    classes = classes.map { it.toDomain() },
)

fun ClassInstanceDto.toDomain() = ClassInstance(
    classId = classId,
    clubId = clubId,
    title = title,
    trainer = trainer,
    type = type,
    startsAt = startsAt,
    endsAt = endsAt,
    spots = spots,
    available = available,
    waitlistCount = waitlistCount,
    status = status.toDomain(),
    userBookingStatus = userBookingStatus.toDomain(),
)

fun ClassStatusDto.toDomain() = when (this) {
    ClassStatusDto.AVAILABLE -> ClassStatus.AVAILABLE
    ClassStatusDto.FULL -> ClassStatus.FULL
    ClassStatusDto.CANCELLED -> ClassStatus.CANCELLED
}

fun UserBookingStatusDto.toDomain() = when (this) {
    UserBookingStatusDto.NONE -> UserBookingStatus.NONE
    UserBookingStatusDto.BOOKED -> UserBookingStatus.BOOKED
    UserBookingStatusDto.WAITLISTED -> UserBookingStatus.WAITLISTED
}

fun BookingResponseDto.toDomain() = BookingResult(
    bookingId = bookingId,
    status = status.toDomain(),
    waitlistPosition = waitlistPosition,
    classInstance = classInstance.toDomain(),
)

fun BookingStatusDto.toDomain() = when (this) {
    BookingStatusDto.BOOKED -> BookingStatus.BOOKED
    BookingStatusDto.WAITLISTED -> BookingStatus.WAITLISTED
}
