package com.walk2earn.app.domain

data class RedemptionRecord(
    val id: String,
    val brand: String,
    val amountPaise: Long,
    val status: String,
    val voucherCode: String?,
    val timestamp: Long
)
