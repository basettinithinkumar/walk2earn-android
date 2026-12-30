package com.walk2earn.app.domain

data class FoodItem(
    val name: String,
    val emoji: String,
    val kcalPerItem: Float
)

object SmartFoodConverter {
    val FOOD_ITEMS = listOf(
        FoodItem("Slice of Pizza", "🍕", 250f),
        FoodItem("Glazed Donut", "🍩", 190f),
        FoodItem("Iced Latte", "☕", 120f),
        FoodItem("Fresh Apple", "🍎", 80f)
    )

    fun calculateEquivalents(caloriesKcal: Float, foodItem: FoodItem): Float {
        if (foodItem.kcalPerItem <= 0f) return 0f
        return caloriesKcal / foodItem.kcalPerItem
    }
}
