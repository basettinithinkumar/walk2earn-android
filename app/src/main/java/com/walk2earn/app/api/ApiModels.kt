package com.walk2earn.app.api

data class StepSyncRequest(
    val user_id: String,
    val step_date: String,
    val verified_steps: Long,
    val source: String
)

data class StepSyncResponse(
    val user_id: String,
    val step_date: String,
    val accepted_steps: Long,
    val newly_credited_paise: Long,
    val balance_paise: Long
)

data class VerifyOtpRequest(
    val email: String,
    val otp_code: String
)
