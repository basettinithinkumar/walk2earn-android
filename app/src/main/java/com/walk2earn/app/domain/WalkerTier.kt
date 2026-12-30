package com.walk2earn.app.domain

import androidx.compose.ui.graphics.Color

enum class WalkerTier(val title: String, val badge: String, val color: Color, val minSteps: Long) {
    BRONZE("Bronze Walker", "🥉", Color(0xFFCD7F32), 0L),
    SILVER("Silver Walker", "🥈", Color(0xFFC0C0C0), 50_000L),
    GOLD("Gold Walker", "🥇", Color(0xFFD4AF37), 200_000L),
    DIAMOND("Diamond Walker", "💎", Color(0xFF00FFB2), 500_000L);

    companion object {
        fun fromSteps(steps: Long): WalkerTier {
            return when {
                steps >= 500_000L -> DIAMOND
                steps >= 200_000L -> GOLD
                steps >= 50_000L -> SILVER
                else -> BRONZE
            }
        }
    }
}
