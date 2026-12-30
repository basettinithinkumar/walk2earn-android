package com.walk2earn.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("walk2earn_user", Context.MODE_PRIVATE)

    fun getProfileImageUri(): String? = prefs.getString(KEY_PROFILE_IMAGE, null)

    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, "Walker")
    
    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
    
    fun getStepGoal(): Long = prefs.getLong(KEY_STEP_GOAL, 10000L)
    
    fun setStepGoal(goal: Long) {
        prefs.edit().putLong(KEY_STEP_GOAL, goal).apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    
    fun getBankAccount(): String? = prefs.getString(KEY_BANK_ACCOUNT, null)
    fun getBankIfsc(): String? = prefs.getString(KEY_BANK_IFSC, null)
    fun getBankAccountName(): String? = prefs.getString(KEY_BANK_NAME, null)
    fun getReferralCode(): String {
        val stored = prefs.getString(KEY_REFERRAL_CODE, null)
        if (!stored.isNullOrBlank() && stored != "W2E-WALKER") {
            return stored
        }
        val userId = getUserId()
        val code = if (!userId.isNullOrBlank()) {
            "WALK-" + userId.replace("-", "").take(6).uppercase(Locale.US)
        } else {
            "WALK-" + (100000..999999).random()
        }
        prefs.edit().putString(KEY_REFERRAL_CODE, code).apply()
        return code
    }

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_IS_DARK_MODE, true)
    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DARK_MODE, enabled).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun isReferralsEnabled(): Boolean = prefs.getBoolean(KEY_REFERRALS_ENABLED, true)
    fun setReferralsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REFERRALS_ENABLED, enabled).apply()
    }

    fun getLastSeenAnnouncement(): String? = prefs.getString("last_seen_announcement", null)
    fun setLastSeenAnnouncement(id: String) {
        prefs.edit().putString("last_seen_announcement", id).apply()
    }

    fun savePendingReferralCode(code: String) {
        prefs.edit().putString("pending_referral_code", code).apply()
    }

    fun getPendingReferralCode(): String? = prefs.getString("pending_referral_code", null)

    fun getWaterGlasses(): Int {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return prefs.getInt("water_glasses_$today", 0)
    }

    fun addWaterGlass(): Int {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val current = getWaterGlasses() + 1
        prefs.edit().putInt("water_glasses_$today", current).apply()
        return current
    }

    fun getWaterGoal(): Int = prefs.getInt("water_goal", 8)

    fun getBestDailySteps(): Long = prefs.getLong(KEY_BEST_DAILY_STEPS, 0L)
    fun updateBestDailySteps(steps: Long) {
        if (steps > getBestDailySteps()) {
            prefs.edit().putLong(KEY_BEST_DAILY_STEPS, steps).apply()
        }
    }

    fun getBestPace(): Float = prefs.getFloat(KEY_BEST_PACE, 0f)
    fun updateBestPace(pace: Float) {
        if (pace > 0f) {
            val currentBest = getBestPace()
            if (currentBest == 0f || pace < currentBest) {
                prefs.edit().putFloat(KEY_BEST_PACE, pace).apply()
            }
        }
    }

    fun getBestWorkoutDuration(): Int = prefs.getInt(KEY_BEST_WORKOUT_DURATION, 0)
    fun updateBestWorkoutDuration(seconds: Int) {
        if (seconds > getBestWorkoutDuration()) {
            prefs.edit().putInt(KEY_BEST_WORKOUT_DURATION, seconds).apply()
        }
    }

    fun getBestStreak(): Int = prefs.getInt(KEY_BEST_STREAK, 0)
    fun updateBestStreak(streak: Int) {
        if (streak > getBestStreak()) {
            prefs.edit().putInt(KEY_BEST_STREAK, streak).apply()
        }
    }

    fun hasCelebratedGoalToday(): Boolean {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastDate = prefs.getString("celebrated_goal_date", null)
        return lastDate == today
    }

    fun setCelebratedGoalToday(celebrated: Boolean) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        prefs.edit().putString("celebrated_goal_date", if (celebrated) today else null).apply()
    }

    fun saveReferralCode(code: String) {
        prefs.edit().putString(KEY_REFERRAL_CODE, code).apply()
    }

    fun isAdmin(): Boolean {
        if (getUserEmail() == "nithinkumarbasetti@gmail.com") return true
        return prefs.getBoolean(KEY_IS_ADMIN, false)
    }

    fun setLoggedIn(loggedIn: Boolean, userId: String? = null, userName: String? = null, stepGoal: Long? = null, userEmail: String? = null, isAdmin: Boolean = false) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, loggedIn)
            putBoolean(KEY_IS_ADMIN, isAdmin)
            if (userId != null) {
                putString(KEY_USER_ID, userId)
            } else {
                remove(KEY_USER_ID)
            }
            if (userName != null) {
                putString(KEY_USER_NAME, userName)
            } else {
                remove(KEY_USER_NAME)
            }
            if (userEmail != null) {
                putString(KEY_USER_EMAIL, userEmail)
            } else {
                remove(KEY_USER_EMAIL)
            }
            if (stepGoal != null) {
                putLong(KEY_STEP_GOAL, stepGoal)
            } else {
                remove(KEY_STEP_GOAL)
            }
        }.apply()
    }

    fun saveBankDetails(account: String, ifsc: String, name: String) {
        prefs.edit().apply {
            putString(KEY_BANK_ACCOUNT, account)
            putString(KEY_BANK_IFSC, ifsc)
            putString(KEY_BANK_NAME, name)
        }.apply()
    }

    fun saveProfileDetails(name: String, gender: String, age: Int?, dateOfBirth: String?, height: Float?, weight: Float?) {
        prefs.edit().apply {
            putString(KEY_USER_NAME, name)
            putString(KEY_GENDER, gender)
            if (age != null) putInt(KEY_AGE, age) else remove(KEY_AGE)
            if (dateOfBirth != null) putString(KEY_DOB, dateOfBirth) else remove(KEY_DOB)
            if (height != null) putFloat(KEY_HEIGHT, height) else remove(KEY_HEIGHT)
            if (weight != null) putFloat(KEY_WEIGHT, weight) else remove(KEY_WEIGHT)
        }.apply()
    }

    fun getGender(): String = prefs.getString(KEY_GENDER, "") ?: ""
    fun getAge(): String = prefs.getInt(KEY_AGE, 0).let { if (it > 0) it.toString() else "" }
    fun getDob(): String = prefs.getString(KEY_DOB, "") ?: ""
    fun getHeight(): String = prefs.getFloat(KEY_HEIGHT, 0f).let { if (it > 0f) it.toString() else "" }
    fun getWeight(): String = prefs.getFloat(KEY_WEIGHT, 0f).let { if (it > 0f) it.toString() else "" }

    fun getStrideLengthMeters(): Float {
        val heightStr = getHeight()
        val heightCm = heightStr.toFloatOrNull()
        return if (heightCm != null && heightCm > 50f) {
            (heightCm * 0.415f) / 100f
        } else {
            0.75f // Standard default stride length (75 cm)
        }
    }

    fun saveProfileImageUrl(url: String) {
        prefs.edit().putString(KEY_PROFILE_IMAGE, url).apply()
    }

    fun saveProfileImage(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val bytes = inputStream.readBytes()
            inputStream.close()
            val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val maxDim = 250
            val scaled = if (original.width > maxDim || original.height > maxDim) {
                val aspect = original.width.toFloat() / original.height.toFloat()
                val targetW = if (aspect >= 1f) maxDim else (maxDim * aspect).toInt()
                val targetH = if (aspect <= 1f) maxDim else (maxDim / aspect).toInt()
                Bitmap.createScaledBitmap(original, targetW, targetH, true)
            } else {
                original
            }
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, baos)
            val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            val dataUrl = "data:image/jpeg;base64,$base64"
            prefs.edit().putString(KEY_PROFILE_IMAGE, dataUrl).apply()
            dataUrl
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    companion object {
        private const val KEY_PROFILE_IMAGE = "profile_image_uri"
        private const val KEY_REFERRALS_ENABLED = "referrals_enabled"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_STEP_GOAL = "step_goal"
        private const val KEY_IS_ADMIN = "is_admin"
        private const val KEY_BANK_ACCOUNT = "bank_account"
        private const val KEY_BANK_IFSC = "bank_ifsc"
        private const val KEY_BANK_NAME = "bank_name"
        private const val KEY_REFERRAL_CODE = "referral_code"
        private const val KEY_GENDER = "key_gender"
        private const val KEY_AGE = "key_age"
        private const val KEY_DOB = "key_dob"
        private const val KEY_HEIGHT = "key_height"
        private const val KEY_WEIGHT = "key_weight"
        private const val KEY_IS_DARK_MODE = "is_dark_mode"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_BEST_DAILY_STEPS = "best_daily_steps"
        private const val KEY_BEST_PACE = "best_pace"
        private const val KEY_BEST_WORKOUT_DURATION = "best_workout_duration"
        private const val KEY_BEST_STREAK = "best_streak"
    }
}
