
package com.walk2earn.app.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StepRepository(context: Context) {

    private val prefs =
        context.getSharedPreferences("walk2earn", Context.MODE_PRIVATE)

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadToday(): Boolean {
        val today = todayKey()
        val savedDate = prefs.getString(KEY_DATE, null)

        if (savedDate != today) {
            prefs.edit()
                .putString(KEY_DATE, today)
                .putLong(KEY_STEPS, 0L)
                .putLong(KEY_TEST_STEPS, 0L)
                .putLong(KEY_FAKE_STEPS, 0L)
                .remove(KEY_BASELINE)
                .apply()

            return true
        }

        return false
    }

    fun getSensorSteps(): Long =
        prefs.getLong(KEY_STEPS, 0L)

    fun getSteps(): Long =
        (getSensorSteps() + prefs.getLong(KEY_TEST_STEPS, 0L))
            .coerceAtLeast(0L)

    fun saveSteps(steps: Long) {
        prefs.edit()
            .putString(KEY_DATE, todayKey())
            .putLong(KEY_STEPS, steps.coerceAtLeast(0L))
            .apply()
    }
    
    fun restoreStepsFromCloud(steps: Long) {
        prefs.edit()
            .putString(KEY_DATE, todayKey())
            .putLong(KEY_STEPS, steps.coerceAtLeast(0L))
            .remove(KEY_BASELINE) // Force baseline reset on next sensor event
            .apply()
    }
    
    fun getFakeSteps(): Long = prefs.getLong(KEY_FAKE_STEPS, 0L)
    
    fun addFakeSteps(amount: Long) {
        if (amount <= 0) return
        prefs.edit().putLong(KEY_FAKE_STEPS, getFakeSteps() + amount).apply()
    }

    fun addTestSteps(amount: Long) {
        if (amount <= 0L) return

        val newTestSteps =
            prefs.getLong(KEY_TEST_STEPS, 0L) + amount

        prefs.edit()
            .putLong(KEY_TEST_STEPS, newTestSteps)
            .apply()
    }

    fun getBaseline(): Long =
        prefs.getLong(KEY_BASELINE, -1L)

    fun saveBaseline(value: Long) {
        prefs.edit().putLong(KEY_BASELINE, value).apply()
    }

    fun clearBaseline() {
        prefs.edit().remove(KEY_BASELINE).apply()
    }

    fun resetForTesting() {
        prefs.edit()
            .putString(KEY_DATE, todayKey())
            .putLong(KEY_STEPS, 0L)
            .putLong(KEY_TEST_STEPS, 0L)
            .apply()
    }

    fun clearAllStepData() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_DATE = "date"
        private const val KEY_STEPS = "steps"
        private const val KEY_TEST_STEPS = "test_steps"
        private const val KEY_BASELINE = "baseline"
        private const val KEY_FAKE_STEPS = "fake_steps"
    }
}
