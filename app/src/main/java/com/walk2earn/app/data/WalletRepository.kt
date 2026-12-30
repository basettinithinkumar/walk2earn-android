package com.walk2earn.app.data

import android.content.Context
import com.walk2earn.app.domain.WalletTransaction
import org.json.JSONArray
import org.json.JSONObject

class WalletRepository(context: Context) {

    private val prefs = context.getSharedPreferences("walk2earn_wallet", Context.MODE_PRIVATE)

    fun getBalancePaise(): Long = prefs.getLong(KEY_BALANCE_PAISE, 0L)
    fun getTotalEarnedPaise(): Long = prefs.getLong(KEY_TOTAL_EARNED_PAISE, 0L)
    fun getCreditedTodayPaise(): Long = prefs.getLong(KEY_CREDITED_TODAY_PAISE, 0L)
    fun getCreditedDate(): String? = prefs.getString(KEY_CREDITED_DATE, null)

    fun setCreditedToday(date: String, paise: Long) {
        prefs.edit().putString(KEY_CREDITED_DATE, date)
            .putLong(KEY_CREDITED_TODAY_PAISE, paise).apply()
    }

    fun addTestBalancePaise(amountPaise: Long) {
        if (amountPaise <= 0L) return
        creditPaise(amountPaise, "Developer test credit")
    }

    fun addTestBalanceRupees(amountRupees: Long) = addTestBalancePaise(amountRupees * 100L)

    fun debitPaise(amountPaise: Long): Boolean {
        if (amountPaise <= 0L) return false
        val balance = getBalancePaise()
        if (balance < amountPaise) return false
        prefs.edit().putLong(KEY_BALANCE_PAISE, balance - amountPaise).apply()
        return true
    }

    fun restoreWalletFromCloud(balancePaise: Long, totalEarnedPaise: Long) {
        prefs.edit()
            .putLong(KEY_BALANCE_PAISE, balancePaise)
            .putLong(KEY_TOTAL_EARNED_PAISE, totalEarnedPaise)
            .apply()
    }

    fun creditPaise(amountPaise: Long, description: String) {
        if (amountPaise <= 0L) return
        val newBalance = getBalancePaise() + amountPaise
        val newTotal = getTotalEarnedPaise() + amountPaise
        val now = System.currentTimeMillis()
        val transactions = getTransactions().toMutableList()
        transactions.add(WalletTransaction(now, amountPaise, description, now))
        prefs.edit().putLong(KEY_BALANCE_PAISE, newBalance)
            .putLong(KEY_TOTAL_EARNED_PAISE, newTotal)
            .putString(KEY_TRANSACTIONS, transactionsToJson(transactions)).apply()
    }

    fun getTransactions(): List<WalletTransaction> {
        val raw = prefs.getString(KEY_TRANSACTIONS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(WalletTransaction(item.getLong("id"), item.getLong("amountPaise"),
                        item.getString("description"), item.getLong("timestamp")))
                }
            }.asReversed()
        } catch (_: Exception) { emptyList() }
    }

    private fun transactionsToJson(transactions: List<WalletTransaction>): String {
        val array = JSONArray()
        transactions.takeLast(MAX_TRANSACTIONS).forEach { t ->
            array.put(JSONObject().apply {
                put("id", t.id); put("amountPaise", t.amountPaise)
                put("description", t.description); put("timestamp", t.timestamp)
            })
        }
        return array.toString()
    }

    fun clearAllWalletData() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_BALANCE_PAISE = "balance_paise"
        private const val KEY_TOTAL_EARNED_PAISE = "total_earned_paise"
        private const val KEY_CREDITED_TODAY_PAISE = "credited_today_paise"
        private const val KEY_CREDITED_DATE = "credited_date"
        private const val KEY_TRANSACTIONS = "transactions"
        private const val MAX_TRANSACTIONS = 100
    }
}
