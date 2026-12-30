package com.walk2earn.app.domain

object RewardCalculator {

    // 10,000 verified steps = 1 WE Coin = 100 paise.
    private const val STEPS_PER_RUPEE = 10_000L
    private const val PAISE_PER_RUPEE = 100L

    fun earnedPaise(steps: Long, dailyCap: Long = 15_000L): Long {
        // Daily reward cap (default 15,000 steps / 1.5 WE Coins)
        val cappedSteps = steps.coerceAtMost(dailyCap).coerceAtLeast(0L)
        return (cappedSteps * PAISE_PER_RUPEE) / STEPS_PER_RUPEE
    }

    fun earnedRupees(steps: Long): Double = earnedPaise(steps) / 100.0

    fun progress(steps: Long): Float {
        return (steps.coerceAtLeast(0L) % STEPS_PER_RUPEE).toFloat() /
            STEPS_PER_RUPEE.toFloat()
    }

    fun stepsToNextPaise(steps: Long): Long {
        val remainder = steps.coerceAtLeast(0L) % 100L
        return if (remainder == 0L) 100L else 100L - remainder
    }

    fun stepsToNextRupee(steps: Long): Long {
        val remainder = steps.coerceAtLeast(0L) % STEPS_PER_RUPEE
        return if (remainder == 0L) STEPS_PER_RUPEE else STEPS_PER_RUPEE - remainder
    }
}
