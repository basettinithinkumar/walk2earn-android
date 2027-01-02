package com.walk2earn.app.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.AnnouncementResponse
import com.walk2earn.app.api.AuthRequest
import com.walk2earn.app.api.DailyClaimRequest
import com.walk2earn.app.api.RedeemRequest
import com.walk2earn.app.api.StepSyncRequest
import com.walk2earn.app.api.StepSyncService
import com.walk2earn.app.api.UserProfileUpdateRequest
import com.walk2earn.app.data.RedemptionRepository
import com.walk2earn.app.data.StepRepository
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.data.WalletRepository
import com.walk2earn.app.domain.RewardCalculator
import com.walk2earn.app.domain.SmartFoodConverter
import com.walk2earn.app.domain.SmartGoalCoach
import com.walk2earn.app.domain.SoundEffectManager
import com.walk2earn.app.domain.WalkerTier
import com.walk2earn.app.domain.WalletService
import com.walk2earn.app.sensor.NotificationHelper
import com.walk2earn.app.sensor.StepService
import com.walk2earn.app.ui.admin.AdminScreen
import com.walk2earn.app.ui.components.ConfettiEffect
import com.walk2earn.app.ui.auth.AuthNavigation
import com.walk2earn.app.ui.StatsScreen
import com.walk2earn.app.ui.wallet.BankDetailsScreen
import com.walk2earn.app.ui.wallet.RedemptionScreen
import com.walk2earn.app.ui.profile.EditProfileScreen
import com.walk2earn.app.ui.profile.HelpSupportScreen
import com.walk2earn.app.ui.profile.SettingsScreen
import com.walk2earn.app.ui.profile.ReferralScreen
import com.walk2earn.app.ui.leaderboard.LeaderboardScreen
import com.walk2earn.app.ui.workout.WorkoutScreen
import com.walk2earn.app.ui.wallet.WalletScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import com.walk2earn.app.health.HealthConnectAvailability
import com.walk2earn.app.health.HealthConnectManager
import com.walk2earn.app.ui.health.ConnectWatchScreen

@Composable
fun Walk2EarnApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userRepository = remember { UserRepository(context) }
    val repository = remember { StepRepository(context) }
    val walletRepository = remember { WalletRepository(context) }
    val redemptionRepository = remember { RedemptionRepository(context) }
    val walletService = remember(walletRepository) { WalletService(walletRepository) }
    val stepSyncService = remember { StepSyncService() }

    var isLoggedIn by remember { mutableStateOf(userRepository.isLoggedIn()) }
    var steps by remember { mutableLongStateOf(repository.getSteps()) }
    var walletRefresh by remember { mutableLongStateOf(0L) }
    var walletBalancePaise by remember { mutableLongStateOf(walletRepository.getBalancePaise()) }
    var stepGoal by remember { mutableLongStateOf(userRepository.getStepGoal()) }
    var currentStreak by remember { mutableStateOf(0) }
    var currentAnnouncement by remember { mutableStateOf<AnnouncementResponse?>(null) }
    var selectedTab by remember { mutableStateOf(0) }
    var hasClaimedDaily by remember { mutableStateOf(false) }
    var isDarkMode by remember { mutableStateOf(userRepository.isDarkMode()) }
    var isLoading by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf(userRepository.getUserName()) }
    var userEmail by remember { mutableStateOf(userRepository.getUserEmail()) }

    var showProfile by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showHelpSupport by remember { mutableStateOf(false) }
    var showReferral by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var showRedemption by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showLeaderboard by remember { mutableStateOf(false) }
    var showWorkoutScreen by remember { mutableStateOf(false) }
    var showBankDetails by remember { mutableStateOf(false) }
    var showTestConfetti by remember { mutableStateOf(false) }
    var showConnectWatch by remember { mutableStateOf(false) }
    var profileImageUri by remember { mutableStateOf(userRepository.getProfileImageUri()) }

    LaunchedEffect(steps, stepGoal, currentStreak) {
        userRepository.updateBestDailySteps(steps)
        userRepository.updateBestStreak(currentStreak)
        if (steps >= stepGoal && !userRepository.hasCelebratedGoalToday()) {
            userRepository.setCelebratedGoalToday(true)
            showTestConfetti = true
            NotificationHelper.showGoalCompletionNotification(context, steps, stepGoal)
            SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
            SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
        }
    }

    BackHandler(enabled = showRedemption) { showRedemption = false }
    BackHandler(enabled = showWallet && !showRedemption) { showWallet = false }
    BackHandler(enabled = showBankDetails) { showBankDetails = false }
    BackHandler(enabled = showEditProfile) { showEditProfile = false }
    BackHandler(enabled = showSettings) { showSettings = false }
    BackHandler(enabled = showHelpSupport) { showHelpSupport = false }
    BackHandler(enabled = showReferral) { showReferral = false }
    BackHandler(enabled = showAdminPanel) { showAdminPanel = false }
    BackHandler(enabled = showProfile && !showBankDetails && !showAdminPanel && !showEditProfile && !showSettings && !showHelpSupport) { showProfile = false }
    BackHandler(enabled = showStats) { showStats = false }
    BackHandler(enabled = showLeaderboard) { showLeaderboard = false }
    BackHandler(enabled = showWorkoutScreen) { showWorkoutScreen = false }
    BackHandler(enabled = showConnectWatch) { showConnectWatch = false }

    currentAnnouncement?.let { ann ->
        AlertDialog(
            onDismissRequest = { },
            title = { Text(ann.title, fontWeight = FontWeight.Bold) },
            text = { Text(ann.body) },
            confirmButton = {
                Button(
                    onClick = {
                        userRepository.setLastSeenAnnouncement(ann.id)
                        currentAnnouncement = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FFB2), contentColor = Color.Black)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFA0A0A0)
        )
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            scope.launch {
                try {
                    val userId = userRepository.getUserId()
                    if (userId != null) {
                        val streakRes = withContext(Dispatchers.IO) {
                            ApiClient.api.getStreak(userId)
                        }
                        currentStreak = streakRes.current_streak

                        val walletRes = withContext(Dispatchers.IO) {
                            ApiClient.api.getWallet(userId)
                        }
                        hasClaimedDaily = walletRes.has_claimed_today == true
                        if (!hasClaimedDaily) {
                            StepService.showDailyRewardNotification(context)
                        }
                        walletBalancePaise = walletRes.balance_paise
                        walletRepository.restoreWalletFromCloud(walletRes.balance_paise, walletRes.total_earned_paise)

                        val ann = withContext(Dispatchers.IO) {
                            try { ApiClient.api.getLatestAnnouncement() } catch (_: Exception) { null }
                        }
                        if (ann != null) {
                            val lastSeenId = userRepository.getLastSeenAnnouncement()
                            if (lastSeenId != ann.id) {
                                currentAnnouncement = ann
                            }
                        }

                        val prof = withContext(Dispatchers.IO) {
                            try { ApiClient.api.getUserProfile(userId) } catch (_: Exception) { null }
                        }
                        if (prof?.profile_image_url != null) {
                            userRepository.saveProfileImageUrl(prof.profile_image_url)
                            profileImageUri = prof.profile_image_url
                        }

                        val cfg = withContext(Dispatchers.IO) {
                            try { ApiClient.api.getAdminConfig() } catch (_: Exception) { null }
                        }
                        if (cfg != null && cfg.containsKey("referrals_enabled")) {
                            userRepository.setReferralsEnabled(cfg["referrals_enabled"] == true)
                        }

                        val healthConnect = HealthConnectManager(context)
                        if (healthConnect.checkAvailability() == HealthConnectAvailability.AVAILABLE && healthConnect.hasAllPermissions()) {
                            val watchSteps = healthConnect.readTodaySteps()
                            if (watchSteps > steps) {
                                repository.restoreStepsFromCloud(watchSteps)
                                steps = repository.getSteps()
                                walletService.syncTodayReward(steps)
                                walletBalancePaise = walletRepository.getBalancePaise()
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    if (!isLoggedIn) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF00FFB2))
            }
        } else {
            AuthNavigation(
                userRepository = userRepository,
                onAuthSuccess = { isNewAccount, email, password, name, gender, age, dob, height, weight, refCode ->
                    scope.launch {
                        isLoading = true
                        try {
                            val request = AuthRequest(email, password, name, gender, age, dob, height, weight, refCode)
                            val response = if (isNewAccount) {
                                ApiClient.api.signup(request)
                            } else {
                                ApiClient.api.login(request)
                            }

                            if (isNewAccount) {
                                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                            }

                            val userId = response.user_id
                            val fetchedUserName = response.full_name ?: "Walker"
                            userName = fetchedUserName
                            userEmail = response.email

                            if (!response.profile_image_url.isNullOrEmpty()) {
                                userRepository.saveProfileImageUrl(response.profile_image_url)
                                profileImageUri = response.profile_image_url
                            }
                            userRepository.setReferralsEnabled(response.referrals_enabled ?: true)

                            val walletResponse = ApiClient.api.getWallet(userId)
                            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            val stepSummary = ApiClient.api.getStepSummary(userId, todayKey, todayKey)
                            val todaySteps = stepSummary.total_steps

                            walletRepository.clearAllWalletData()
                            walletRepository.restoreWalletFromCloud(walletResponse.balance_paise, walletResponse.total_earned_paise)
                            walletBalancePaise = walletResponse.balance_paise

                            repository.clearAllStepData()
                            repository.restoreStepsFromCloud(todaySteps)
                            steps = todaySteps

                            val stepGoal = response.daily_step_goal ?: 10000

                            userRepository.setLoggedIn(
                                loggedIn = true,
                                userId = userId,
                                userName = fetchedUserName,
                                stepGoal = stepGoal.toLong(),
                                userEmail = response.email,
                                isAdmin = response.is_admin ?: (response.email == "nithinkumarbasetti@gmail.com")
                            )
                            isLoggedIn = true
                        } catch (e: HttpException) {
                            val errorBody = e.response()?.errorBody()?.string()
                            var errorMsg = "Authentication failed"
                            if (errorBody != null) {
                                try {
                                    val json = JSONObject(errorBody)
                                    if (json.has("detail")) {
                                        errorMsg = json.getString("detail")
                                    } else {
                                        errorMsg = errorBody
                                    }
                                } catch (_: Exception) {
                                    errorMsg = errorBody
                                }
                            }
                            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )
        }
        return
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val activityGranted = permissions[Manifest.permission.ACTIVITY_RECOGNITION] ?: false
        if (activityGranted) {
            StepService.startIfGranted(context)
        }
        steps = repository.getSteps()
        walletService.syncTodayReward(steps)
        walletBalancePaise = walletRepository.getBalancePaise()
        walletRefresh++
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            StepService.startIfGranted(context)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                try {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val newDayStarted = repository.loadToday()
        if (newDayStarted) {
            steps = 0L
            val prevDaySteps = repository.getSensorSteps()
            val userId = userRepository.getUserId()
            if (prevDaySteps > 0 && userId != null) {
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterday = sdf.format(calendar.time)

                    val request = StepSyncRequest(
                        user_id = userId,
                        step_date = yesterday,
                        verified_steps = prevDaySteps,
                        source = "ANDROID_FAILSAFE"
                    )
                    ApiClient.api.syncSteps(request)
                } catch (e: Exception) {
                    // Ignore
                }
            }
        } else {
            steps = repository.getSteps()
        }

        walletService.syncTodayReward(steps)
        walletBalancePaise = walletRepository.getBalancePaise()
        walletRefresh++
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            steps = repository.getSteps()
            walletService.syncTodayReward(steps)
            walletBalancePaise = walletRepository.getBalancePaise()
            walletRefresh++
        }
    }

    if (showBankDetails) {
        BankDetailsScreen(
            userRepository = userRepository,
            onBack = { showBankDetails = false }
        )
    } else if (showEditProfile) {
        EditProfileScreen(
            userRepository = userRepository,
            onBack = { showEditProfile = false }
        )
    } else if (showSettings) {
        SettingsScreen(
            userRepository = userRepository,
            onBack = { showSettings = false }
        )
    } else if (showHelpSupport) {
        HelpSupportScreen(
            userRepository = userRepository,
            onBack = { showHelpSupport = false }
        )
    } else if (showReferral) {
        ReferralScreen(
            userRepository = userRepository,
            onBack = { showReferral = false }
        )
    } else if (showLeaderboard) {
        LeaderboardScreen(
            onBack = { showLeaderboard = false }
        )
    } else if (showWorkoutScreen) {
        WorkoutScreen(
            userRepository = userRepository,
            onBack = { showWorkoutScreen = false }
        )
    } else if (showAdminPanel) {
        AdminScreen(
            userRepository = userRepository,
            onBack = { showAdminPanel = false }
        )
    } else if (showProfile) {
        ProfileScreen(
            profileImageUri = profileImageUri,
            userName = userName,
            userEmail = userEmail,
            isAdmin = userRepository.isAdmin(),
            userRepository = userRepository,
            onImageSelected = { uri ->
                userRepository.saveProfileImage(Uri.parse(uri))?.let { savedPath ->
                    profileImageUri = savedPath
                    scope.launch(Dispatchers.IO) {
                        try {
                            val userId = userRepository.getUserId()
                            if (userId != null) {
                                ApiClient.api.updateProfile(userId, UserProfileUpdateRequest(profile_image_url = savedPath))
                            }
                        } catch (_: Exception) {}
                    }
                }
            },
            onDeleteAccount = {
                scope.launch {
                    try {
                        val userId = userRepository.getUserId()
                        if (userId != null) {
                            ApiClient.api.deleteAccount(userId)
                            walletRepository.clearAllWalletData()
                            repository.clearAllStepData()
                            walletBalancePaise = 0L
                            steps = 0L
                            userRepository.setLoggedIn(false)
                            isLoggedIn = false
                            Toast.makeText(context, "Account successfully deleted", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Failed to delete account: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onBack = { showProfile = false },
            onAdminPanel = { showAdminPanel = true },
            onEditProfile = { showEditProfile = true },
            onSettings = { showSettings = true },
            onHelpSupport = { showHelpSupport = true },
            onReferralClick = { showReferral = true },
            onConnectWatch = { showProfile = false; showConnectWatch = true }
        )
    } else if (showStats) {
        StatsScreen(
            userId = userRepository.getUserId() ?: "",
            onBack = { showStats = false }
        )
    } else if (showRedemption) {
        RedemptionScreen(
            balancePaise = walletBalancePaise,
            onBack = { showRedemption = false },
            onConfirmTestRedemption = { brand, amountPaise ->
                try {
                    val userId = userRepository.getUserId() ?: throw Exception("Not logged in")
                    val request = RedeemRequest(
                        user_id = userId,
                        voucher_brand = brand,
                        amount_paise = amountPaise
                    )
                    val response = ApiClient.api.redeemVoucher(request)

                    walletRepository.restoreWalletFromCloud(response.balance_paise, walletRepository.getTotalEarnedPaise())
                    walletBalancePaise = response.balance_paise

                    redemptionRepository.createTestRedemption(
                        brand = brand,
                        amountPaise = amountPaise,
                        voucherCode = response.voucher_code
                    )
                    walletRefresh++
                    true
                } catch (e: HttpException) {
                    val errorBody = e.response()?.errorBody()?.string()
                    var errorMsg = "Redemption failed"
                    if (errorBody != null && errorBody.contains("detail")) {
                        try {
                            val json = JSONObject(errorBody)
                            errorMsg = json.getString("detail")
                        } catch (_: Exception) { }
                    }
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                    false
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    false
                }
            }
        )
    } else {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensorAvailable = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
        val accentNeon = if (isDarkMode) Color(0xFF00E6A1) else Color(0xFF10B981)
        val accentGold = if (isDarkMode) Color(0xFFE5C158) else Color(0xFFF59E0B)
        val textMuted = if (isDarkMode) Color(0xFF94A0B2) else Color(0xFF64748B)

        Scaffold(
            bottomBar = {
                Column {
                    BannerAd()
                    NavigationBar(
                        containerColor = if (isDarkMode) Color(0xFF161821) else Color(0xFFFFFFFF),
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accentNeon,
                                selectedTextColor = accentNeon,
                                unselectedIconColor = textMuted,
                                unselectedTextColor = textMuted,
                                indicatorColor = if (isDarkMode) Color(0xFF222531) else Color(0xFFF1F5F9)
                            )
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { showWorkoutScreen = true },
                            icon = { Text("🏃‍♂️", fontSize = 20.sp) },
                            label = { Text("Workout", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                unselectedIconColor = accentNeon,
                                unselectedTextColor = accentNeon,
                                indicatorColor = if (isDarkMode) Color(0xFF222531) else Color(0xFFF1F5F9)
                            )
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Rewards") },
                            label = { Text("Rewards", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accentGold,
                                selectedTextColor = accentGold,
                                unselectedIconColor = textMuted,
                                unselectedTextColor = textMuted,
                                indicatorColor = if (isDarkMode) Color(0xFF222531) else Color(0xFFF1F5F9)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                if (showConnectWatch) {
                    ConnectWatchScreen(
                        currentPhoneSteps = steps,
                        onBack = { showConnectWatch = false },
                        onStepsSynced = { watchSteps ->
                            repository.restoreStepsFromCloud(watchSteps)
                            steps = repository.getSteps()
                            walletService.syncTodayReward(steps)
                            walletBalancePaise = walletRepository.getBalancePaise()
                            walletRefresh++
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val userId = userRepository.getUserId()
                                    if (userId != null) {
                                        stepSyncService.syncTodaySteps(userId, steps)
                                    }
                                } catch (_: Exception) {}
                            }
                        }
                    )
                } else {
                    Crossfade(targetState = selectedTab, label = "tabCrossfade") { tab ->
                        if (tab == 0) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                HomeScreen(
                                    steps = steps,
                                    stepGoal = stepGoal,
                                    allTimeSteps = walletRepository.getTotalEarnedPaise() * 100L,
                                    userRepository = userRepository,
                                    onUpdateStepGoal = { newGoal ->
                                        userRepository.setStepGoal(newGoal)
                                        stepGoal = newGoal
                                        userRepository.setCelebratedGoalToday(false) // TEST OVERRIDE FOR ANIMATION
                                        SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
                                        SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
                                        Toast.makeText(context, "Daily step goal updated to %,d".format(newGoal), Toast.LENGTH_SHORT).show()
                                    },
                                sensorAvailable = sensorAvailable,
                                walletBalancePaise = walletBalancePaise,
                                profileImageUri = profileImageUri,
                                userName = userName,
                                userEmail = userEmail,
                                isAdmin = userRepository.isAdmin(),
                                currentStreak = currentStreak,
                                hasClaimedDaily = hasClaimedDaily,
                                isDarkMode = isDarkMode,
                                onToggleTheme = {
                                    isDarkMode = !isDarkMode
                                    userRepository.setDarkMode(isDarkMode)
                                },
                                onWallet = { selectedTab = 1 },
                                onProfileClick = { showProfile = true },
                                onAdminPanelClick = { showAdminPanel = true },
                                onStatsClick = { showStats = true },
                                onLeaderboardClick = { showLeaderboard = true },
                                onWorkoutClick = { showWorkoutScreen = true },
                                onClaimDailyBonus = {
                                    scope.launch {
                                    try {
                                        val userId = userRepository.getUserId()
                                        if (userId != null) {
                                            val res = withContext(Dispatchers.IO) {
                                                ApiClient.api.claimDailyBonus(DailyClaimRequest(userId))
                                            }
                                            Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                                            if (res.success) {
                                                walletRepository.restoreWalletFromCloud(res.balance_paise, walletRepository.getTotalEarnedPaise() + 100)
                                                walletBalancePaise = res.balance_paise
                                                hasClaimedDaily = true
                                                walletRefresh++
                                                SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
                                                SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Claim failed: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onSyncRealSteps = {
                                scope.launch {
                                    try {
                                        val userId = userRepository.getUserId()
                                        if (userId != null) {
                                            val response = stepSyncService.syncTodaySteps(
                                                userId = userId,
                                                sensorSteps = repository.getSteps()
                                            )
                                            Toast.makeText(
                                                context,
                                                "Success! Backed up ${response.accepted_steps} steps to the cloud.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        Toast.makeText(
                                            context,
                                            "Cloud Sync failed: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            onAddTestBalance = {
                                walletRepository.addTestBalanceRupees(100)
                                walletBalancePaise = walletRepository.getBalancePaise()
                                walletRefresh++
                                Toast.makeText(context, "Added 100 WE Coins", Toast.LENGTH_SHORT).show()
                            },
                            onAddTestSteps = {
                                repository.addTestSteps(1000)
                                steps = repository.getSteps()
                                walletService.syncTodayReward(steps)
                                walletBalancePaise = walletRepository.getBalancePaise()
                                walletRefresh++
                                Toast.makeText(context, "Added 1000 Test Steps", Toast.LENGTH_SHORT).show()
                            }
                        )

                        var showConfetti by remember { mutableStateOf(false) }
                        LaunchedEffect(steps, stepGoal) {
                            if (steps >= stepGoal && !userRepository.hasCelebratedGoalToday()) {
                                userRepository.setCelebratedGoalToday(true)
                                showConfetti = true
                                SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
                                SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
                            }
                        }
                        if (showConfetti) {
                            ConfettiEffect(onFinished = { showConfetti = false })
                        }
                    }
                } else {
                    WalletScreen(
                        balancePaise = walletBalancePaise,
                        totalEarnedPaise = walletRepository.getTotalEarnedPaise(),
                        transactions = walletRepository.getTransactions(),
                        onBack = { selectedTab = 0 },
                        onRedeem = { showRedemption = true },
                        redemptions = redemptionRepository.getRedemptions(),
                        isDarkMode = isDarkMode,
                        userRepository = userRepository,
                        walletRepository = walletRepository,
                        stepRepository = repository,
                        userSteps = steps,
                        onBalanceUpdated = { newBalance ->
                            walletBalancePaise = newBalance
                            walletRefresh++
                        }
                    )
                }
            }
        }
    }
}
}
}

@Composable
private fun HomeScreen(
    steps: Long,
    stepGoal: Long,
    allTimeSteps: Long,
    userRepository: UserRepository,
    onUpdateStepGoal: (Long) -> Unit,
    sensorAvailable: Boolean,
    walletBalancePaise: Long,
    profileImageUri: String?,
    userName: String?,
    userEmail: String?,
    isAdmin: Boolean,
    currentStreak: Int,
    hasClaimedDaily: Boolean,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onWallet: () -> Unit,
    onProfileClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onStatsClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onWorkoutClick: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onSyncRealSteps: () -> Unit,
    onAddTestBalance: () -> Unit,
    onAddTestSteps: () -> Unit
) {
    val context = LocalContext.current
    val earnedPaise = RewardCalculator.earnedPaise(steps)
    val progress = (steps.toFloat() / stepGoal.toFloat()).coerceIn(0f, 1f)
    val remaining = (stepGoal - steps).coerceAtLeast(0L)

    val darkBackground = if (isDarkMode) Color(0xFF0F1015) else Color(0xFFF8FAFC)
    val cardBackground = if (isDarkMode) Color(0xFF1B1D26) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color(0xFFECEFF5) else Color(0xFF0F172A)
    val accentGold = if (isDarkMode) Color(0xFFE5C158) else Color(0xFFF59E0B)
    val accentNeon = if (isDarkMode) Color(0xFF00E6A1) else Color(0xFF10B981)
    val textMuted = if (isDarkMode) Color(0xFF94A0B2) else Color(0xFF64748B)

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Column(modifier = Modifier.fillMaxSize().background(darkBackground).padding(top = 4.dp)) {
                // Sticky Top Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 0.dp, bottom = 2.dp)
                ) {
                    IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.align(Alignment.CenterStart).size(36.dp)
                    ) {
                        if (profileImageUri.isNullOrEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = if (isDarkMode) Color.White else Color(0xFF101010),
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            AsyncImage(
                                model = getProfileImageModel(profileImageUri),
                                contentDescription = "Profile Picture",
                                modifier = Modifier.size(32.dp).clip(CircleShape).border(1.dp, accentGold, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)) {
                        Text(
                            text = formatDisplayName(userName),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) Color.White else Color(0xFF101010),
                            letterSpacing = 1.5.sp
                        )
                        Spacer(Modifier.height(1.dp))
                        val tier = WalkerTier.fromSteps(allTimeSteps)
                        Text(
                            text = "${tier.badge} ${tier.title.uppercase(Locale.US)}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = tier.color,
                            letterSpacing = 1.sp
                        )
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.align(Alignment.CenterEnd).size(36.dp)
                    ) {
                        Text(
                            text = if (isDarkMode) "☀️" else "🌙",
                            fontSize = 18.sp
                        )
                    }
                }

                // Scrollable Body Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(Modifier.height(8.dp))

                    // Footprint Steps Card side by side with Vertical Goal Selector & Global Leader
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.width(100.dp)) {
                            Text(
                                text = "%,d".format(steps),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) Color.White else Color(0xFF101010)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "STEPS TODAY",
                                fontSize = 9.sp,
                                color = textMuted,
                                letterSpacing = 1.5.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            val distanceKm = steps * 0.0008f
                            val co2Grams = distanceKm * 120f
                            val co2Text = if (co2Grams >= 1000f) {
                                String.format(Locale.US, "🌍 %.2fkg CO2", co2Grams / 1000f)
                            } else {
                                String.format(Locale.US, "🌍 %.0fg CO2", co2Grams)
                            }

                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                            ) {
                                Text(
                                    text = co2Text,
                                    color = Color(0xFF4CAF50),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(4.dp))

                        Box(
                            modifier = Modifier
                                .size(82.dp, 190.dp)
                                .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = accentNeon, ambientColor = accentNeon)
                                .clip(RoundedCornerShape(24.dp))
                                .background(cardBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            FootprintProgress(
                                progress = progress,
                                isDarkMode = isDarkMode,
                                modifier = Modifier.fillMaxSize().padding(10.dp)
                            )
                        }

                        Spacer(Modifier.width(4.dp))

                        // Vertical Line with 7 pointers in between foot image and global leader
                        VerticalStepGoalSelector(
                            currentGoal = stepGoal,
                            onGoalSelected = { newGoal ->
                                onUpdateStepGoal(newGoal)
                            },
                            isDarkMode = isDarkMode
                        )

                        Spacer(Modifier.width(4.dp))

                        // Global Leader mini widget
                        Card(
                            modifier = Modifier
                                .width(74.dp)
                                .height(190.dp)
                                .shadow(12.dp, RoundedCornerShape(24.dp))
                                .clickable { onLeaderboardClick() },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBackground)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("👑", fontSize = 22.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "GLOBAL",
                                    color = accentGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    "LEADER",
                                    color = if (isDarkMode) Color.White else Color(0xFF101010),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "TAP VIEW",
                                    color = accentNeon,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = if (remaining > 0) "$remaining steps to max reward!" else "MAX REWARD REACHED! 🎉",
                        color = if (remaining > 0) textMuted else accentNeon,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    // Smart Goal Coach Card
                    val recommendedGoal = SmartGoalCoach.calculateRecommendedGoal(steps)
                    var isGoalDismissed by remember { mutableStateOf(false) }

                    if (recommendedGoal != stepGoal && !isGoalDismissed) {
                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBackground)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("🤖", fontSize = 22.sp)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text("SMART GOAL COACH", color = accentGold, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(1.dp))
                                            Text("Recommended: %,d steps today".format(recommendedGoal), color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            onUpdateStepGoal(recommendedGoal)
                                            isGoalDismissed = true
                                            SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
                                            SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
                                            Toast.makeText(context, "Smart Goal %,d Applied!".format(recommendedGoal), Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.height(36.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = Color.Black)
                                    ) {
                                        Text("ACCEPT", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }

                    // Distance & Calories Fitness Card
                    val strideMeters = userRepository.getStrideLengthMeters()
                    val distanceKm = (steps * strideMeters) / 1000f
                    val caloriesKcal = steps * 0.04f
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📍 DISTANCE", color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(String.format(Locale.US, "%.2f km", distanceKm), color = if (isDarkMode) Color.White else Color(0xFF101010), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            Box(modifier = Modifier.width(1.dp).height(30.dp).background(if (isDarkMode) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f)))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔥 CALORIES", color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(String.format(Locale.US, "%.0f kcal", caloriesKcal), color = accentGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Smart Food Burn Converter Card
                    var selectedFoodIdx by remember { mutableStateOf(0) }
                    val currentFood = SmartFoodConverter.FOOD_ITEMS[selectedFoodIdx]
                    val foodEquivalents = SmartFoodConverter.calculateEquivalents(caloriesKcal, currentFood)

                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(currentFood.emoji, fontSize = 20.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("FOOD BURN CONVERTER", color = accentGold, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(1.dp))
                                        Text("%.1f ${currentFood.name}s Burned!".format(Locale.US, foodEquivalents), color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(Modifier.width(6.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    SmartFoodConverter.FOOD_ITEMS.forEachIndexed { idx, item ->
                                        val isSelected = selectedFoodIdx == idx
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) accentNeon.copy(alpha = 0.25f) else Color.Transparent)
                                                .clickable { selectedFoodIdx = idx },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(item.emoji, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Daily Hydration Card
                    var waterGlasses by remember { mutableStateOf(userRepository.getWaterGlasses()) }
                    val waterGoal = userRepository.getWaterGoal()
                    val waterProgress = (waterGlasses.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)

                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("💧", fontSize = 22.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("DAILY HYDRATION", color = textMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                                        Spacer(Modifier.height(1.dp))
                                        Text("$waterGlasses / $waterGoal Glasses (${waterGlasses * 250} ml)", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                Button(
                                    onClick = {
                                        waterGlasses = userRepository.addWaterGlass()
                                        SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
                                        SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
                                        if (waterGlasses == waterGoal) {
                                            NotificationHelper.showWaterReminderNotification(context, waterGlasses, waterGoal)
                                            Toast.makeText(context, "🎉 Daily Hydration Goal Reached! (2,000 ml)", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "+1 Glass Logged! (${waterGlasses * 250} ml)", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B0FF), contentColor = Color.White)
                                ) {
                                    Text("+1 GLASS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { waterProgress },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF00B0FF),
                                trackColor = if (isDarkMode) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Walking Streak Card
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔥", fontSize = 28.sp)
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text("WALKING STREAK", color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text("$currentStreak DAYS STREAK", color = if (isDarkMode) Color.White else Color(0xFF101010), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("5K GOAL", color = accentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    if (!hasClaimedDaily) {
                        Spacer(Modifier.height(16.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🎁 DAILY HABIT BONUS", color = accentNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("Tap the floating coin to claim today's reward!", color = if (isDarkMode) Color.White else Color(0xFF101010), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))

                            AnimatedDailyCoin(onClaim = onClaimDailyBonus)
                        }
                        Spacer(Modifier.height(32.dp))
                    }

                    Text("DATA & ACCOUNT", color = textMuted, fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(16.dp))

                    if (isAdmin) {
                        Button(
                            onClick = onAdminPanelClick,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF5252),
                                contentColor = Color.White
                            )
                        ) {
                            Text("👑 OPEN ADMIN DASHBOARD", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(Modifier.height(12.dp))
                    }

                    Button(
                        onClick = onStatsClick,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cardBackground, contentColor = accentNeon)
                    ) {
                        Text("VIEW PROGRESS STATS", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onWorkoutClick,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cardBackground, contentColor = accentNeon)
                    ) {
                        Text("🏃‍♂️ START OUTDOOR WORKOUT", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onSyncRealSteps,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cardBackground, contentColor = textColor)
                    ) {
                        Text("SECURE CLOUD SYNC", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(12.dp))

                    if (userEmail == "nithinkumarbasetti@gmail.com") {
                        OutlinedButton(
                            onClick = onAddTestSteps,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = accentGold),
                            border = BorderStroke(1.dp, accentGold.copy(alpha = 0.5f))
                        ) {
                            Text("+ 1000 TEST STEPS", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onAddTestBalance,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = accentGold),
                            border = BorderStroke(1.dp, accentGold.copy(alpha = 0.5f))
                        ) {
                            Text("+ 100 WE Coins", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(Modifier.height(12.dp))
                    }

                    Text(
                        text = if (sensorAvailable) "Sensor Connected" else "Sensor Disconnected",
                        color = if (sensorAvailable) accentNeon else Color.Red,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun AnimatedDailyCoin(onClaim: () -> Unit) {
    var isClaiming by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "coin")
    val idleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleScale"
    )

    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    val rotationAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1f) }
    val alphaAnim = remember { Animatable(1f) }

    val accentGold = Color(0xFFE5C158)
    val accentNeon = Color(0xFF00E6A1)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(
                scaleX = if (isClaiming) scaleAnim.value else idleScale,
                scaleY = if (isClaiming) scaleAnim.value else idleScale,
                translationY = if (isClaiming) 0f else offsetY,
                rotationY = rotationAnim.value
            )
            .alpha(alphaAnim.value)
            .clickable(enabled = !isClaiming) {
                isClaiming = true
                scope.launch {
                    launch {
                        rotationAnim.animateTo(
                            targetValue = 1080f, // 3 full turns
                            animationSpec = tween(600, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        scaleAnim.animateTo(
                            targetValue = 1.35f, // Pop up
                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                        )
                        scaleAnim.animateTo(
                            targetValue = 0f, // Pop down / disappear
                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        delay(500L)
                        alphaAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(100)
                        )
                    }
                    delay(650L)
                    onClaim()
                }
            }
            .padding(8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .shadow(16.dp, CircleShape, spotColor = accentGold, ambientColor = accentGold)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFFD700), Color(0xFFD4AF37), Color(0xFF996515))
                    )
                )
                .border(BorderStroke(3.dp, Color.White), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🪙", fontSize = 36.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (isClaiming) "CLAIMING..." else "TAP TO CLAIM +1 WE",
            color = accentNeon,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun FootprintProgress(progress: Float, modifier: Modifier = Modifier, isDarkMode: Boolean = true) {
    val infiniteTransition = rememberInfiniteTransition(label = "water")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val trackColor = if (isDarkMode) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.08f)
    val waterColor1 = Color(0xFF00B0FF).copy(alpha = 0.85f)
    val waterColor2 = Color(0xFF4FC3F7).copy(alpha = 0.65f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val footprint = Path().apply {
            moveTo(w * 0.45f, h * 0.98f)
            cubicTo(w * 0.20f, h * 0.95f, w * 0.15f, h * 0.85f, w * 0.25f, h * 0.65f)
            cubicTo(w * 0.30f, h * 0.55f, w * 0.20f, h * 0.45f, w * 0.20f, h * 0.35f)
            cubicTo(w * 0.20f, h * 0.15f, w * 0.80f, h * 0.20f, w * 0.95f, h * 0.40f)
            cubicTo(w * 1.05f, h * 0.50f, w * 0.70f, h * 0.60f, w * 0.75f, h * 0.75f)
            cubicTo(w * 0.80f, h * 0.90f, w * 0.65f, h * 0.98f, w * 0.45f, h * 0.98f)
            close()
            
            addOval(Rect(w * 0.10f, h * 0.01f, w * 0.35f, h * 0.22f))
            addOval(Rect(w * 0.40f, h * 0.08f, w * 0.55f, h * 0.21f))
            addOval(Rect(w * 0.58f, h * 0.14f, w * 0.72f, h * 0.25f))
            addOval(Rect(w * 0.75f, h * 0.21f, w * 0.86f, h * 0.31f))
            addOval(Rect(w * 0.88f, h * 0.30f, w * 0.97f, h * 0.38f))
        }

        drawPath(footprint, color = trackColor)

        if (progress > 0f) {
            clipPath(footprint) {
                val waterHeight = h * (1f - progress.coerceIn(0f, 1f))
                
                // Wave 1
                val wavePath1 = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, waterHeight)
                    val frequency = 0.06f
                    val amplitude = 5f
                    var x = 0f
                    while (x <= w) {
                        val y = waterHeight + amplitude * sin((x * frequency + wavePhase).toDouble()).toFloat()
                        lineTo(x, y)
                        x += 2f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(wavePath1, color = waterColor1)

                // Wave 2
                val wavePath2 = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, waterHeight + 3f)
                    val frequency = 0.05f
                    val amplitude = 7f
                    var x = 0f
                    while (x <= w) {
                        val y = (waterHeight + 3f) + amplitude * cos((x * frequency + wavePhase * 1.3f).toDouble()).toFloat()
                        lineTo(x, y)
                        x += 2f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(wavePath2, color = waterColor2)
            }
        }
    }
}

private fun formatDisplayName(name: String?): String {
    if (name.isNullOrBlank()) return "WALK2EARN"
    val firstWord = name.trim().split("\\s+".toRegex()).firstOrNull() ?: name
    val truncated = if (firstWord.length > 8) firstWord.take(8) else firstWord
    return truncated.uppercase(Locale.US)
}

fun getProfileImageModel(uriOrDataUrl: String?): Any? {
    if (uriOrDataUrl.isNullOrEmpty()) return null
    if (uriOrDataUrl.startsWith("data:image/")) {
        return try {
            val base64 = uriOrDataUrl.substringAfter("base64,")
            Base64.decode(base64, Base64.DEFAULT)
        } catch (_: Exception) {
            uriOrDataUrl
        }
    }
    return uriOrDataUrl
}

@Composable
private fun VerticalStepGoalSelector(
    currentGoal: Long,
    onGoalSelected: (Long) -> Unit,
    isDarkMode: Boolean
) {
    val goals = listOf(20000L, 17500L, 15000L, 12500L, 10000L, 7500L, 5000L)
    val accentNeon = if (isDarkMode) Color(0xFF00E6A1) else Color(0xFF10B981)
    val textMuted = if (isDarkMode) Color(0xFF94A0B2) else Color(0xFF64748B)
    val darkBackground = if (isDarkMode) Color(0xFF0F1015) else Color(0xFFF8FAFC)

    Box(
        modifier = Modifier
            .width(54.dp)
            .height(190.dp),
        contentAlignment = Alignment.Center
    ) {
        // Vertical line
        Box(
            modifier = Modifier
                .width(2.dp)
                .fillMaxHeight()
                .background(accentNeon.copy(alpha = 0.4f))
        )

        // Pointers and labels
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            goals.forEach { goal ->
                val isSelected = currentGoal == goal
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onGoalSelected(goal) }
                ) {
                    Text(
                        text = "${goal / 1000f}k",
                        color = if (isSelected) accentNeon else textMuted,
                        fontSize = 8.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 14.dp else 10.dp)
                            .shadow(if (isSelected) 4.dp else 0.dp, CircleShape)
                            .clip(CircleShape)
                            .background(if (isSelected) accentNeon else (if (isDarkMode) Color(0xFF333333) else Color(0xFFCCCCCC)))
                            .border(BorderStroke(1.5.dp, if (isSelected) Color.White else textMuted), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(darkBackground))
                        }
                    }
                }
            }
        }
    }
}

private fun formatCoins(paise: Long): String =
    "%.2f WE".format(Locale.US, paise / 100.0)
