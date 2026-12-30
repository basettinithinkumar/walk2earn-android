package com.walk2earn.app.sensor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.StepSyncRequest
import com.walk2earn.app.api.StepSyncService
import com.walk2earn.app.data.StepRepository
import com.walk2earn.app.data.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MidnightSyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val userRepository = UserRepository(context)
        val stepRepository = StepRepository(context)
        
        val userId = userRepository.getUserId()
        val currentSteps = stepRepository.getSensorSteps()
        
        if (userId != null && currentSteps > 0) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Sync the entire previous day's accumulated steps and wallet exactly at midnight.
                    // Because it is now exactly 00:00, we must tell the backend these steps belong to "yesterday"
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterday = sdf.format(calendar.time)

                    val request = StepSyncRequest(
                        user_id = userId,
                        step_date = yesterday,
                        verified_steps = currentSteps,
                        source = "ANDROID_MIDNIGHT_CRON"
                    )
                    
                    ApiClient.api.syncSteps(request)
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    // Exactly at midnight, after syncing yesterday's total, force the hardware counter to reset locally
                    stepRepository.loadToday()
                }
            }
        }
    }
}
