package com.walk2earn.app.domain

/** A local wallet transaction. In production this will come from the server ledger. */
data class WalletTransaction(
    val id: Long,
    val amountPaise: Long,
    val description: String,
    val timestamp: Long
)
