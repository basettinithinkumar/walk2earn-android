package com.walk2earn.app.domain

object SmartGoalCoach {
    fun calculateRecommendedGoal(steps7DayAvg: Long): Long {
        return when {
            steps7DayAvg < 3000L -> 5000L
            steps7DayAvg < 7000L -> 7500L
            steps7DayAvg < 11000L -> 10000L
            steps7DayAvg < 14000L -> 12500L
            steps7DayAvg < 16000L -> 15000L
            steps7DayAvg < 18500L -> 17500L
            else -> 20000L
        }
    }
}
