package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String, val nativeShort: String) {
    HINGLISH("HINGLISH", "Hinglish", "Hinglish"),
    INDORI("INDORI", "Indori", "इंदौरी"),
    RAJASTHANI("RAJASTHANI", "Rajasthani", "मारवाड़ी"),
    HINDI("HINDI", "हिन्दी", "हिन्दी"),
    ENGLISH("ENGLISH", "English", "English")
}

enum class DietaryFilter(val code: String) {
    BOTH("BOTH"),
    VEG("VEG"),
    NON_VEG("NON_VEG")
}

enum class MoodCategory {
    EMOTION,
    BODY_NEED,
    WEATHER_OCCASION
}

enum class MoodContext(
    val id: String,
    val category: MoodCategory,
    val emoji: String
) {
    HAPPY("happy", MoodCategory.EMOTION, "✨"),
    SAD_LOW("sad_low", MoodCategory.EMOTION, "🌧️"),
    STRESSED("stressed", MoodCategory.EMOTION, "😮‍💨"),
    LAZY_TIRED("lazy_tired", MoodCategory.EMOTION, "🛋️"),
    CRAVING_SPICY("craving_spicy", MoodCategory.EMOTION, "🌶️"),
    ROMANTIC_DATE("romantic_date", MoodCategory.EMOTION, "🕯️"),

    POST_GYM("post_gym", MoodCategory.BODY_NEED, "💪"),
    PERIOD_COMFORT("period_comfort", MoodCategory.BODY_NEED, "🫖"),
    LIGHT_SICK("light_sick", MoodCategory.BODY_NEED, "🥣"),
    LATE_NIGHT("late_night", MoodCategory.BODY_NEED, "🌙"),

    RAINY_MONSOON("rainy_monsoon", MoodCategory.WEATHER_OCCASION, "☔"),
    CHILLY_WINTER("chilly_winter", MoodCategory.WEATHER_OCCASION, "🧣"),
    HOT_SUMMER("hot_summer", MoodCategory.WEATHER_OCCASION, "☀️"),
    HOUSE_PARTY("house_party", MoodCategory.WEATHER_OCCASION, "🎉")
}

enum class RegionGroup {
    ALL,
    MP,
    UP,
    MAHARASHTRA,
    RAJASTHAN,
    GUJARAT,
    PUNJAB_DELHI,
    SOUTH_INDIA,
    EAST_NORTHEAST,
    MORE_STATES,
    INTERNATIONAL
}

enum class DishVisualStyle {
    POHA_JALEBI,
    CHAAT_PLATTER,
    DOSA_THALI,
    BIRYANI_BOWL,
    CURRY_BREAD,
    STREET_BUN,
    MOMOS_STEAMER,
    DHOKLA_FARSAN,
    SWEETS_BOWL,
    RAMEN_BOWL,
    PIZZA_SLICE,
    PASTA_BOWL,
    SUSHI_PLATE,
    TACOS_MEXICAN,
    BURGER_PLATE,
    KOREAN_STREET
}

data class Dish(
    val id: String,
    val name: String,
    val stateOrOrigin: String,
    val regionGroup: RegionGroup,
    val pureVeg: Boolean,
    val prepTime: String,
    val priceInr: Int,
    val calories: Int,
    val spiceLevel: Int,
    val shortDesc: String,
    val varieties: List<String> = emptyList(),
    val moodTags: List<MoodContext>,
    @DrawableRes val drawableRes: Int? = null,
    val visualStyle: DishVisualStyle
)

data class AiMoodPick(
    val dish: Dish,
    val aiReason: String,
    val matchScore: Int
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val dietaryFilter: String = DietaryFilter.BOTH.code,
    val languageCode: String = AppLanguage.HINGLISH.code,
    val favoriteDishIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MoodOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dishId: String = "",
    val dishName: String = "",
    val dishVariety: String = "",
    val priceInr: Long = 0L,
    val pureVeg: Boolean = true,
    val moodTag: String = "",
    val region: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
