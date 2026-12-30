package com.walk2earn.app.sensor

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.walk2earn.app.MainActivity
import java.util.Calendar
import java.util.Locale

object NotificationHelper {

    private const val CHANNEL_GOALS = "walk2earn_goals_channel"
    private const val CHANNEL_WATER = "walk2earn_water_channel"
    private const val CHANNEL_UPDATES = "walk2earn_updates_channel"
    private const val CHANNEL_CALORIES = "walk2earn_calories_channel"

    private fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val goalChannel = NotificationChannel(
                CHANNEL_GOALS,
                "Goal Completion & Milestones",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies you when you complete your daily step goal"
                enableVibration(true)
            }

            val waterChannel = NotificationChannel(
                CHANNEL_WATER,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminds you to drink water and stay hydrated throughout the day"
                enableVibration(true)
            }

            val updateChannel = NotificationChannel(
                CHANNEL_UPDATES,
                "Step Progress Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Provides step progress updates every 2 hours"
            }

            val calorieChannel = NotificationChannel(
                CHANNEL_CALORIES,
                "Calorie & Food Burn Milestones",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies you when you burn off food calorie milestones"
                enableVibration(true)
            }

            manager.createNotificationChannel(goalChannel)
            manager.createNotificationChannel(waterChannel)
            manager.createNotificationChannel(updateChannel)
            manager.createNotificationChannel(calorieChannel)
        }
    }

    private fun getLaunchPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(context, 101, intent, flags)
    }

    // 1. Completion of Daily Goal Notification
    fun showGoalCompletionNotification(context: Context, steps: Long, goal: Long) {
        ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_GOALS)
            .setContentTitle("🎉 Goal Crushed!")
            .setContentText("Awesome job! You hit %,d / %,d steps today!".format(Locale.US, steps, goal))
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentIntent(getLaunchPendingIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        manager.notify(10, notification)
    }

    // 2. Taking Water / Hydration Reminder Notification
    fun showWaterReminderNotification(context: Context, currentGlasses: Int, goalGlasses: Int) {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (currentHour >= 22 || currentHour < 6) return // Skip quiet hours (10 PM - 6 AM)

        ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_WATER)
            .setContentTitle("💧 Time to Drink Water!")
            .setContentText("Stay hydrated! You've logged $currentGlasses/$goalGlasses glasses today. Tap to drink a glass.")
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentIntent(getLaunchPendingIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        manager.notify(20, notification)
    }

    // 3. Step Display Update Notification (Every 2 Hours)
    fun showTwoHourStepUpdateNotification(context: Context, steps: Long) {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (currentHour >= 23 || currentHour < 5) return // Skip quiet hours (11 PM - 5 AM)

        ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_UPDATES)
            .setContentTitle("👟 2-Hour Steps Update")
            .setContentText("You've walked %,d steps so far today. Keep moving!".format(Locale.US, steps))
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentIntent(getLaunchPendingIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        manager.notify(30, notification)
    }

    // 4. Calorie & Food Burn Milestone Notification
    fun showCalorieBurnNotification(context: Context, foodName: String, foodEmoji: String, count: Float, caloriesKcal: Float) {
        ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_CALORIES)
            .setContentTitle("$foodEmoji Food Burn Milestone!")
            .setContentText("Awesome! Your walking today just burned off %.1f $foodName (%.0f kcal)!".format(Locale.US, count, caloriesKcal))
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentIntent(getLaunchPendingIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        manager.notify(40, notification)
    }
}
