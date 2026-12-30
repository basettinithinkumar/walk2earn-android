package com.walk2earn.app.api

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StepSyncService {

    private val repository = StepApiRepository()

    suspend fun syncTodaySteps(
        userId: String,
        sensorSteps: Long
    ): StepSyncResponse {

        val today = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

        return repository.syncSteps(
            userId = userId,
            stepDate = today,
            verifiedSteps = sensorSteps,
            source = "ANDROID_SENSOR"
        )
    }
}
