package com.walk2earn.app.domain

import com.walk2earn.app.data.WalletRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WalletService(private val walletRepository: WalletRepository) {

    /** Credits only the newly eligible paise for today's verified steps. */
    fun syncTodayReward(steps: Long): Long {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (walletRepository.getCreditedDate() != today) {
            walletRepository.setCreditedToday(today, 0L)
        }

        val eligiblePaise = RewardCalculator.earnedPaise(steps)
        val creditedPaise = walletRepository.getCreditedTodayPaise()
        val newPaise = eligiblePaise - creditedPaise

        if (newPaise > 0L) {
            walletRepository.creditPaise(newPaise, "Step reward for $steps verified steps")
            walletRepository.setCreditedToday(today, eligiblePaise)
            return newPaise
        }
        return 0L
    }
}
