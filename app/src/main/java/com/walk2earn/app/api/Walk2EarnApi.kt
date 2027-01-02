package com.walk2earn.app.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface Walk2EarnApi {

    @POST("api/auth/signup")
    suspend fun signup(
        @Body request: AuthRequest
    ): AuthResponse

    @POST("api/auth/verify_signup_otp")
    suspend fun verifySignupOtp(
        @Body request: VerifyOtpRequest
    ): AuthResponse

    @POST("api/auth/login")
    suspend fun login(
        @Body request: AuthRequest
    ): AuthResponse

    @POST("api/auth/forgot_password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Map<String, String>

    @POST("api/auth/reset_password")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): Map<String, String>
    
    @DELETE("api/auth/delete/{user_id}")
    suspend fun deleteAccount(
        @Path("user_id") userId: String
    )
    
    @GET("api/wallet/{user_id}")
    suspend fun getWallet(
        @Path("user_id") userId: String
    ): WalletResponse
    
    @POST("api/user/{user_id}/bank")
    suspend fun updateBankDetails(
        @Path("user_id") userId: String,
        @Body request: BankDetailsRequest
    )

    @GET("api/user/{user_id}/profile")
    suspend fun getUserProfile(
        @Path("user_id") userId: String
    ): UserProfileResponse

    @GET("api/leaderboard")
    suspend fun getLeaderboard(): List<LeaderboardItem>

    @GET("api/user/{user_id}/streak")
    suspend fun getStreak(
        @Path("user_id") userId: String
    ): StreakResponse

    @POST("api/workouts/save")
    suspend fun saveWorkout(
        @Body request: WorkoutSaveRequest
    ): WorkoutItemResponse

    @GET("api/workouts/{user_id}")
    suspend fun getWorkouts(
        @Path("user_id") userId: String
    ): List<WorkoutItemResponse>

    @POST("api/admin/broadcast")
    suspend fun broadcastNotification(
        @Body request: BroadcastRequest
    ): AnnouncementResponse

    @GET("api/announcements/latest")
    suspend fun getLatestAnnouncement(): AnnouncementResponse?

    @GET("api/admin/announcements")
    suspend fun getAdminAnnouncements(@Query("admin_id") adminId: String): List<AnnouncementResponse>

    @DELETE("api/admin/announcements/{id}")
    suspend fun deleteAnnouncement(@Path("id") id: String, @Query("admin_id") adminId: String): GenericResponse

    @DELETE("api/admin/announcements/clear")
    suspend fun clearAnnouncements(@Query("admin_id") adminId: String): GenericResponse

    @POST("api/daily-bonus/claim")
    suspend fun claimDailyBonus(
        @Body request: DailyClaimRequest
    ): DailyClaimResponse

    @PUT("api/user/{user_id}/profile")
    suspend fun updateProfile(
        @Path("user_id") userId: String,
        @Body request: UserProfileUpdateRequest
    ): Map<String, String>

    @POST("api/admin/quests/create")
    suspend fun createAdminQuest(
        @Body request: QuestCreateRequest
    ): QuestCardResponse

    @DELETE("api/admin/quests/{quest_id}")
    suspend fun deleteAdminQuest(
        @Path("quest_id") questId: String,
        @Query("admin_id") adminId: String
    ): GenericResponse

    @GET("api/quests/{user_id}")
    suspend fun getQuests(
        @Path("user_id") userId: String
    ): List<QuestCardResponse>

    @POST("api/quests/claim")
    suspend fun claimQuest(
        @Body request: QuestClaimRequest
    ): QuestClaimResponse

    @POST("api/steps/sync")
    suspend fun syncSteps(
        @Body request: StepSyncRequest
    ): StepSyncResponse
    
    @POST("api/redemptions")
    suspend fun redeemVoucher(
        @Body request: RedeemRequest
    ): RedeemResponse

    @GET("api/steps/{user_id}/summary")
    suspend fun getStepSummary(
        @Path("user_id") userId: String,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): StepSummaryResponse

    @GET("api/admin/config")
    suspend fun getAdminConfig(): Map<String, Boolean>

    @POST("api/admin/toggle_redemptions")
    suspend fun toggleRedemptions(
        @Header("admin-id") adminId: String,
        @Body request: AdminToggleRequest
    ): AdminToggleResponse

    @POST("api/admin/add_admin")
    suspend fun addAdmin(
        @Header("admin-id") adminId: String,
        @Body request: AdminAddRequest
    ): Map<String, String>

    @GET("api/admin/metrics")
    suspend fun getAdminMetrics(
        @Header("admin-id") adminId: String
    ): AdminMetricsResponse

    @GET("api/admin/users")
    suspend fun getAdminUsers(
        @Header("admin-id") adminId: String,
        @Query("query") query: String? = null
    ): List<AdminUserListItem>

    @POST("api/admin/users/{user_id}/suspend")
    suspend fun suspendUser(
        @Path("user_id") userId: String,
        @Query("suspend") suspend: Boolean,
        @Header("admin-id") adminId: String
    ): Map<String, String>

    @POST("api/admin/config/update")
    suspend fun updateAdminConfig(
        @Header("admin-id") adminId: String,
        @Body request: AdminConfigUpdateRequest
    ): Map<String, String>
}