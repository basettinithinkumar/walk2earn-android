package com.walk2earn.app.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StepApiRepository {

    suspend fun syncSteps(
        userId: String,
        stepDate: String,
        verifiedSteps: Long,
        source: String = "ANDROID"
    ): StepSyncResponse {
        return withContext(Dispatchers.IO) {
            ApiClient.api.syncSteps(
                StepSyncRequest(
                    user_id = userId,
                    step_date = stepDate,
                    verified_steps = verifiedSteps,
                    source = source
                )
            )
        }
    }
}
