package com.walk2earn.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.android.gms.ads.MobileAds
import com.walk2earn.app.ui.Walk2EarnApp
import com.walk2earn.app.data.StepRepository
import com.walk2earn.app.data.WalletRepository
import com.walk2earn.app.data.RedemptionRepository
import com.walk2earn.app.sensor.StepSensorManager
import com.walk2earn.app.sensor.StepService
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.domain.AppUpdateChecker

class MainActivity : ComponentActivity() {

    private lateinit var repository: StepRepository
    private lateinit var walletRepository: WalletRepository
    private lateinit var redemptionRepository: RedemptionRepository
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        MobileAds.initialize(this) {}

        repository = StepRepository(applicationContext)
        walletRepository = WalletRepository(applicationContext)
        redemptionRepository = RedemptionRepository(applicationContext)
        userRepository = UserRepository(applicationContext)

        handleReferralIntent(intent)

        StepService.startIfGranted(applicationContext)

        setContent {
            Walk2EarnApp()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleReferralIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        AppUpdateChecker.checkForAppUpdate(this)
    }

    private fun handleReferralIntent(intent: Intent?) {
        try {
            val uri = intent?.data
            var code: String? = null
            if (uri != null) {
                code = uri.getQueryParameter("referrer") ?: uri.getQueryParameter("code")
            }
            if (code == null && intent?.hasExtra("referrer") == true) {
                code = intent?.getStringExtra("referrer")
            }
            if (!code.isNullOrBlank()) {
                userRepository.savePendingReferralCode(code.trim().uppercase())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
