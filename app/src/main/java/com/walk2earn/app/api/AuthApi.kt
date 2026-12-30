package com.walk2earn.app.api

data class AuthRequest(
    val email: String,
    val password: String,
    val full_name: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    val date_of_birth: String? = null,
    val height_cm: Float? = null,
    val weight_kg: Float? = null,
    val referral_code: String? = null
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val email: String,
    val token: String,
    val new_password: String
)

data class AuthResponse(
    val user_id: String,
    val email: String,
    val full_name: String?,
    val profile_image_url: String? = null,
    val daily_step_goal: Int?,
    val is_admin: Boolean?,
    val redemptions_enabled: Boolean?,
    val referrals_enabled: Boolean? = true,
    val message: String
)

data class AdminAddRequest(
    val email: String
)

data class AdminToggleRequest(
    val enabled: Boolean
)

data class AdminToggleResponse(
    val redemptions_enabled: Boolean
)

data class AdminMetricsResponse(
    val total_users: Int,
    val active_users_today: Int,
    val total_steps_all_time: Long,
    val total_wallet_balance_paise: Long,
    val redemptions_enabled: Boolean,
    val referrals_enabled: Boolean? = true,
    val daily_step_cap: Int,
    val reward_multiplier: Float
)

data class AdminUserListItem(
    val user_id: String,
    val email: String,
    val full_name: String?,
    val is_admin: Boolean,
    val is_suspended: Boolean,
    val created_at: String
)

data class AdminConfigUpdateRequest(
    val daily_step_cap: Int? = null,
    val reward_multiplier: Float? = null,
    val redemptions_enabled: Boolean? = null,
    val referrals_enabled: Boolean? = null
)

data class BankDetailsRequest(
    val account_number: String,
    val ifsc_code: String,
    val account_name: String
)

data class UserProfileUpdateRequest(
    val full_name: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    val date_of_birth: String? = null,
    val height_cm: Float? = null,
    val weight_kg: Float? = null,
    val profile_image_url: String? = null
)

data class UserProfileResponse(
    val user_id: String,
    val email: String,
    val full_name: String?,
    val profile_image_url: String? = null,
    val gender: String?,
    val age: Int?,
    val date_of_birth: String?,
    val height_cm: Float?,
    val weight_kg: Float?
)

data class LeaderboardItem(
    val rank: Int,
    val user_id: String,
    val full_name: String?,
    val total_steps: Long
)

data class WalletResponse(
    val user_id: String,
    val balance_paise: Long,
    val total_earned_paise: Long,
    val has_claimed_today: Boolean? = false
)

data class StreakResponse(
    val current_streak: Int,
    val best_streak: Int
)

data class DailyClaimResponse(
    val success: Boolean,
    val message: String,
    val balance_paise: Long,
    val has_claimed_today: Boolean
)

data class DailyClaimRequest(
    val user_id: String
)

data class WorkoutSaveRequest(
    val user_id: String,
    val duration_seconds: Int,
    val distance_meters: Float,
    val calories_burned: Float
)

data class WorkoutItemResponse(
    val id: String,
    val duration_seconds: Int,
    val distance_meters: Float,
    val calories_burned: Float,
    val created_at: String
)

data class BroadcastRequest(
    val admin_id: String,
    val title: String,
    val body: String,
    val valid_days: Int
)

data class AnnouncementResponse(
    val id: String,
    val title: String,
    val body: String,
    val created_at: String,
    val expires_at: String
)

data class GenericResponse(
    val success: Boolean,
    val message: String
)

data class QuestCreateRequest(
    val admin_id: String,
    val title: String,
    val description: String,
    val reward_coins: Int = 1,
    val quest_type: String = "STEPS",
    val target_value: Long = 2000,
    val valid_days: Int = 7
)

data class QuestCardResponse(
    val id: String,
    val title: String,
    val description: String,
    val reward_coins: Int,
    val quest_type: String,
    val target_value: Long,
    val is_claimed: Boolean = false,
    val created_at: String,
    val expires_at: String
)

data class QuestClaimRequest(
    val user_id: String,
    val quest_id: String,
    val sensor_steps: Long? = null
)

data class QuestClaimResponse(
    val success: Boolean,
    val message: String,
    val balance_paise: Long,
    val total_earned_paise: Long
)

data class StepHistoryItem(
    val step_date: String,
    val verified_steps: Long
)

data class StepSummaryResponse(
    val user_id: String,
    val start_date: String,
    val end_date: String,
    val total_steps: Long,
    val history: List<StepHistoryItem>
)

data class RedeemRequest(
    val user_id: String,
    val voucher_brand: String,
    val amount_paise: Long
)

data class RedeemResponse(
    val redemption_id: String,
    val user_id: String,
    val voucher_brand: String,
    val amount_paise: Long,
    val status: String,
    val voucher_code: String?,
    val balance_paise: Long
)
