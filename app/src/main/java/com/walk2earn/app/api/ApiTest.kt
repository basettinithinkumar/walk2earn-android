package com.walk2earn.app.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ApiTest {

    private const val TEST_USER_ID =
        "002292f9-80d3-4f29-9951-2264e32e513a"

    suspend fun syncTestSteps(): StepSyncResponse {
        return withContext(Dispatchers.IO) {
            ApiClient.api.syncSteps(
                StepSyncRequest(
                    user_id = TEST_USER_ID,
                    step_date = "2026-09-16",
                    verified_steps = 10000,
                    source = "ANDROID_TEST"
                )
            )
        }
    }
}