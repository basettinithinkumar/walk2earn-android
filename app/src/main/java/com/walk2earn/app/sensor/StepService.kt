package com.walk2earn.app.sensor

import android.Manifest
import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.walk2earn.app.data.StepRepository
import com.walk2earn.app.data.WalletRepository
import com.walk2earn.app.domain.WalletService

import android.app.AlarmManager
import android.app.PendingIntent
import com.walk2earn.app.api.StepSyncService
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.domain.SmartFoodConverter
import java.util.Calendar

class StepService : Service() {

    private lateinit var stepSensorManager: StepSensorManager
    private lateinit var repository: StepRepository
    private lateinit var walletRepository: WalletRepository
    private lateinit var walletService: WalletService
    private lateinit var userRepository: UserRepository
    private lateinit var stepSyncService: StepSyncService

    private var last2HourNotifyTime = 0L
    private var lastWaterNotifyTime = 0L
    private var lastNotifiedCalorieMilestone = 0

    override fun onCreate() {
        super.onCreate()
        repository = StepRepository(applicationContext)
        walletRepository = WalletRepository(applicationContext)
        walletService = WalletService(walletRepository)
        userRepository = UserRepository(applicationContext)
        stepSyncService = com.walk2earn.app.api.StepSyncService()
        
        stepSensorManager = StepSensorManager(
            context = applicationContext,
            repository = repository,
            onStepsUpdated = { steps ->
                walletService.syncTodayReward(steps)
                checkPeriodicNotifications(steps)
                checkCalorieMilestone(steps)
                if (steps >= userRepository.getStepGoal() && !userRepository.hasCelebratedGoalToday()) {
                    userRepository.setCelebratedGoalToday(true)
                    NotificationHelper.showGoalCompletionNotification(applicationContext, steps, userRepository.getStepGoal())
                }
            }
        )
        
        scheduleMidnightSync()
    }

    private fun checkCalorieMilestone(steps: Long) {
        val calories = steps * 0.04f
        val milestone = (calories / 200f).toInt()
        if (milestone > 0 && milestone > lastNotifiedCalorieMilestone) {
            lastNotifiedCalorieMilestone = milestone
            val pizzaItem = SmartFoodConverter.FOOD_ITEMS.first()
            val equivalents = SmartFoodConverter.calculateEquivalents(calories, pizzaItem)
            NotificationHelper.showCalorieBurnNotification(
                context = applicationContext,
                foodName = pizzaItem.name,
                foodEmoji = pizzaItem.emoji,
                count = equivalents,
                caloriesKcal = calories
            )
        }
    }

    private fun checkPeriodicNotifications(steps: Long) {
        val now = System.currentTimeMillis()
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        
        // 1. Every 2 Hours Step Update Notification (Skip Quiet Hours 11 PM - 5 AM)
        if (last2HourNotifyTime == 0L || (now - last2HourNotifyTime) >= 2 * 60 * 60 * 1000L) {
            last2HourNotifyTime = now
            val isStepQuietHours = currentHour >= 23 || currentHour < 5
            if (!isStepQuietHours) {
                NotificationHelper.showTwoHourStepUpdateNotification(applicationContext, steps)
            }
        }

        // 2. Every 3 Hours Water Reminder Notification (Skip Quiet Hours 10 PM - 6 AM)
        if (lastWaterNotifyTime == 0L || (now - lastWaterNotifyTime) >= 3 * 60 * 60 * 1000L) {
            lastWaterNotifyTime = now
            val isWaterQuietHours = currentHour >= 22 || currentHour < 6
            if (!isWaterQuietHours) {
                val currentGlasses = userRepository.getWaterGlasses()
                val goalGlasses = userRepository.getWaterGoal()
                if (currentGlasses < goalGlasses) {
                    NotificationHelper.showWaterReminderNotification(applicationContext, currentGlasses, goalGlasses)
                }
            }
        }
    }

    private fun scheduleMidnightSync() {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, MidnightSyncReceiver::class.java)
        
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, flags)

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If it's already past exactly midnight, schedule for tomorrow midnight
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification())
        stepSensorManager.start()
        return START_STICKY
    }

    override fun onDestroy() {
        stepSensorManager.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): Notification {
        val channelId = "walk2earn_steps"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Step Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tracks your steps in the background to earn rewards"
            }
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Walk2Earn")
            .setContentText("Tracking your steps in the background")
            .setSmallIcon(R.drawable.ic_menu_directions) // Placeholder icon
            .setOngoing(true)
            .build()
    }

    companion object {
        fun showDailyRewardNotification(context: Context) {
            val channelId = "walk2earn_rewards"
            val manager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "Daily Rewards",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Reminds you to claim your daily WE Coin reward"
                }
                manager.createNotificationChannel(channel)
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setContentTitle("🎁 Daily Habit Reminder")
                .setContentText("You haven't claimed your free +1 WE Coin today! Tap to claim.")
                .setSmallIcon(R.drawable.ic_dialog_info)
                .setAutoCancel(true)
                .build()

            manager.notify(2, notification)
        }

        fun startIfGranted(context: Context) {
            val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
            
            if (permissionGranted) {
                val serviceIntent = Intent(context, StepService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
        }
    }
}
