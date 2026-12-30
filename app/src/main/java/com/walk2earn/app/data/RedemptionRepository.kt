package com.walk2earn.app.data

import android.content.Context
import com.walk2earn.app.domain.RedemptionRecord
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class RedemptionRepository(context: Context) {

    private val prefs =
        context.getSharedPreferences("walk2earn_redemptions", Context.MODE_PRIVATE)

    fun createTestRedemption(brand: String, amountPaise: Long, voucherCode: String? = null): RedemptionRecord {
        val record = RedemptionRecord(
            id = UUID.randomUUID().toString(),
            brand = brand,
            amountPaise = amountPaise,
            status = "SUCCESS",
            voucherCode = voucherCode,
            timestamp = System.currentTimeMillis()
        )

        val records = getRedemptions().toMutableList()
        records.add(record)

        prefs.edit()
            .putString(KEY_REDEMPTIONS, recordsToJson(records))
            .apply()

        return record
    }

    fun getRedemptions(): List<RedemptionRecord> {
        val raw = prefs.getString(KEY_REDEMPTIONS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        RedemptionRecord(
                            id = item.getString("id"),
                            brand = item.getString("brand"),
                            amountPaise = item.getLong("amountPaise"),
                            status = item.getString("status"),
                            voucherCode = if (item.has("voucherCode")) item.getString("voucherCode") else null,
                            timestamp = item.getLong("timestamp")
                        )
                    )
                }
            }.asReversed()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun recordsToJson(records: List<RedemptionRecord>): String {
        val array = JSONArray()
        records.takeLast(MAX_REDEMPTIONS).forEach { record ->
            array.put(
                JSONObject().apply {
                    put("id", record.id)
                    put("brand", record.brand)
                    put("amountPaise", record.amountPaise)
                    put("status", record.status)
                    if (record.voucherCode != null) put("voucherCode", record.voucherCode)
                    put("timestamp", record.timestamp)
                }
            )
        }
        return array.toString()
    }

    fun saveRedemptions(records: List<RedemptionRecord>) {
        prefs.edit()
            .putString(KEY_REDEMPTIONS, recordsToJson(records))
            .apply()
    }

    companion object {
        private const val KEY_REDEMPTIONS = "redemptions"
        private const val MAX_REDEMPTIONS = 100
    }
}
