package com.virginactive.core.network.dto

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class ManifestResponseDto(val blocks: List<ManifestBlockDto>)

@Serializable(with = ManifestBlockDtoSerializer::class)
sealed class ManifestBlockDto

@Serializable
data class GreetingBlockDto(val title: String) : ManifestBlockDto()

@Serializable
data class HeroBlockDto(val title: String, val subtitle: String) : ManifestBlockDto()

@Serializable
data class MyClubBlockDto(
    val name: String,
    val addressLine: String,
    val openingHoursToday: String,
    val phoneNumber: String,
) : ManifestBlockDto()

@Serializable
data class ClassCarouselBlockDto(
    val title: String,
    val viewAllAction: CarouselActionDto? = null,
    val items: List<CarouselItemDto> = emptyList(),
) : ManifestBlockDto()

@Serializable
data class MyRewardsBlockDto(
    val title: String,
    val items: List<RewardItemDto> = emptyList(),
) : ManifestBlockDto()

@Serializable
data class MyGoalsBlockDto(
    val title: String,
    val items: List<GoalItemDto> = emptyList(),
) : ManifestBlockDto()

@Serializable
data class PromotionBlockDto(
    val title: String,
    val subtitle: String,
    val imageRef: String? = null,
) : ManifestBlockDto()

@Serializable
data class UnknownBlockDto(val type: String = "") : ManifestBlockDto()

@Serializable
data class CarouselActionDto(
    val type: String,
    val clubId: String,
    val classId: String? = null,
)

@Serializable
data class CarouselItemDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String? = null,
    val startsAt: String,
    val actionLabel: String,
    val actionRef: CarouselActionDto,
)

@Serializable
data class RewardItemDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageRef: String? = null,
    val badge: String? = null,
)

@Serializable
data class GoalItemDto(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val imageRef: String? = null,
)

object ManifestBlockDtoSerializer : JsonContentPolymorphicSerializer<ManifestBlockDto>(ManifestBlockDto::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ManifestBlockDto> =
        when (element.jsonObject["type"]?.jsonPrimitive?.content) {
            "greeting" -> GreetingBlockDto.serializer()
            "hero" -> HeroBlockDto.serializer()
            "myClub" -> MyClubBlockDto.serializer()
            "classCarousel" -> ClassCarouselBlockDto.serializer()
            "myRewards" -> MyRewardsBlockDto.serializer()
            "myGoals" -> MyGoalsBlockDto.serializer()
            "promotion" -> PromotionBlockDto.serializer()
            else -> UnknownBlockDto.serializer()
        }
}
