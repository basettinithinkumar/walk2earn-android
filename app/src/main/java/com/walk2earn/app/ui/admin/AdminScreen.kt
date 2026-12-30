package com.walk2earn.app.ui.admin

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.AdminAddRequest
import com.walk2earn.app.api.AdminConfigUpdateRequest
import com.walk2earn.app.api.AdminMetricsResponse
import com.walk2earn.app.api.AdminUserListItem
import com.walk2earn.app.api.AnnouncementResponse
import com.walk2earn.app.api.BroadcastRequest
import com.walk2earn.app.api.QuestCardResponse
import com.walk2earn.app.api.QuestCreateRequest
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.ui.BannerAd
import java.util.Locale

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val accentRed = Color(0xFFFF5A60)
private val textMuted = Color(0xFF94A0B2)

@Composable
fun AdminScreen(
    userRepository: UserRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var metrics by remember { mutableStateOf<AdminMetricsResponse?>(null) }
    var isLoadingMetrics by remember { mutableStateOf(true) }

    // User Search State
    var searchQuery by remember { mutableStateOf("") }
    var userList by remember { mutableStateOf<List<AdminUserListItem>>(emptyList()) }
    var isSearchingUsers by remember { mutableStateOf(false) }
    var userToSuspend by remember { mutableStateOf<AdminUserListItem?>(null) }

    // Add Admin State
    var newAdminEmail by remember { mutableStateOf("") }
    var isAddingAdmin by remember { mutableStateOf(false) }

    val adminId = userRepository.getUserId() ?: ""

    // Fetch initial metrics
    fun loadMetrics() {
        scope.launch {
            isLoadingMetrics = true
            try {
                val data = withContext(Dispatchers.IO) {
                    ApiClient.api.getAdminMetrics(adminId)
                }
                metrics = data
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load metrics: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoadingMetrics = false
            }
        }
    }

    fun searchUsers() {
        scope.launch {
            isSearchingUsers = true
            try {
                val list = withContext(Dispatchers.IO) {
                    ApiClient.api.getAdminUsers(adminId, searchQuery.takeIf { it.isNotBlank() })
                }
                userList = list
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to search users: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isSearchingUsers = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadMetrics()
        searchUsers()
    }

    BackHandler {
        onBack()
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 60.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(Modifier.height(24.dp))

                    OutlinedButton(
                        onClick = onBack,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("← BACK TO APP", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(24.dp))
                    Text(
                        "ADMIN DASHBOARD",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "WALK2EARN SYSTEM ARCHITECTURE & CONTROL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentRed,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    // Navigation Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("OVERVIEW", "CAMPAIGN", "USERS").forEachIndexed { index, title ->
                            val isSelected = selectedTab == index
                            Button(
                                onClick = { selectedTab = index },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) accentNeon else cardBackground,
                                    contentColor = if (isSelected) darkBackground else Color.White
                                )
                            ) {
                                Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    when (selectedTab) {
                        0 -> {
                            // TAB 0: ANALYTICS & OVERVIEW
                            if (isLoadingMetrics) {
                                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = accentNeon)
                                }
                            } else metrics?.let { m ->
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    item {
                                        MetricCard(
                                            title = "TOTAL REGISTERED USERS",
                                            value = "%,d".format(m.total_users),
                                            accent = Color.White
                                        )
                                    }
                                    item {
                                        MetricCard(
                                            title = "ACTIVE USERS TODAY (DAU)",
                                            value = "%,d".format(m.active_users_today),
                                            accent = accentNeon
                                        )
                                    }
                                    item {
                                        MetricCard(
                                            title = "TOTAL STEPS WALKED (ALL TIME)",
                                            value = "%,d STEPS".format(m.total_steps_all_time),
                                            accent = accentNeon
                                        )
                                    }
                                    item {
                                    MetricCard(
                                        title = "TOTAL SYSTEM LIABILITIES (WE COINS)",
                                        value = "%.2f WE".format(m.total_wallet_balance_paise / 100.0),
                                        accent = accentGold
                                    )
                                }
                                }
                            }
                        }

                        1 -> {
                            // TAB 1: CAMPAIGN & SYSTEM CONTROLS
                            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                                // Redemptions Toggle Card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("GLOBAL REDEMPTIONS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                if (metrics?.redemptions_enabled == true) "Active: Users can redeem coupons" else "Stopped: Redemptions paused",
                                                color = if (metrics?.redemptions_enabled == true) accentNeon else accentRed,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Switch(
                                            checked = metrics?.redemptions_enabled ?: true,
                                            onCheckedChange = { enabled ->
                                                scope.launch {
                                                    try {
                                                        ApiClient.api.updateAdminConfig(adminId, AdminConfigUpdateRequest(redemptions_enabled = enabled))
                                                        loadMetrics()
                                                        Toast.makeText(context, if (enabled) "Redemptions Enabled" else "Redemptions Disabled", Toast.LENGTH_SHORT).show()
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Failed to update: ${e.message}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = accentNeon,
                                                checkedTrackColor = accentNeon.copy(alpha = 0.5f),
                                                uncheckedThumbColor = accentRed,
                                                uncheckedTrackColor = accentRed.copy(alpha = 0.5f)
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Refer & Earn Toggle Button
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("REFER & EARN FEATURE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                if (metrics?.referrals_enabled == true) "Active: Users can invite & earn" else "Off: Referrals hidden from all users",
                                                color = if (metrics?.referrals_enabled == true) accentNeon else accentRed,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Switch(
                                            checked = metrics?.referrals_enabled ?: true,
                                            onCheckedChange = { enabled ->
                                                scope.launch {
                                                    try {
                                                        ApiClient.api.updateAdminConfig(adminId, AdminConfigUpdateRequest(referrals_enabled = enabled))
                                                        userRepository.setReferralsEnabled(enabled)
                                                        loadMetrics()
                                                        Toast.makeText(context, if (enabled) "Refer & Earn Enabled" else "Refer & Earn Disabled for All Users", Toast.LENGTH_SHORT).show()
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Failed to update: ${e.message}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = accentNeon,
                                                checkedTrackColor = accentNeon.copy(alpha = 0.5f),
                                                uncheckedThumbColor = accentRed,
                                                uncheckedTrackColor = accentRed.copy(alpha = 0.5f)
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Daily Step Cap Selector
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text("DAILY REWARD STEP CAP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Max steps credited for earnings per day", color = textMuted, fontSize = 11.sp)
                                        Spacer(Modifier.height(16.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(10000, 15000, 20000).forEach { cap ->
                                                val isSelected = metrics?.daily_step_cap == cap
                                                OutlinedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            try {
                                                                ApiClient.api.updateAdminConfig(adminId, AdminConfigUpdateRequest(daily_step_cap = cap))
                                                                loadMetrics()
                                                                Toast.makeText(context, "Step cap set to %,d".format(cap), Toast.LENGTH_SHORT).show()
                                                            } catch (e: Exception) {
                                                                Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = if (isSelected) accentNeon.copy(alpha = 0.2f) else Color.Transparent,
                                                        contentColor = if (isSelected) accentNeon else Color.White
                                                    ),
                                                    border = BorderStroke(1.dp, if (isSelected) accentNeon else Color.White.copy(alpha = 0.2f))
                                                ) {
                                                    Text("%,d".format(cap), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Reward Multiplier Event
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text("EVENT REWARD MULTIPLIER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Boost user step earning rate (e.g. 2x Weekend Bonus)", color = textMuted, fontSize = 11.sp)
                                        Spacer(Modifier.height(16.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(1.0f, 1.5f, 2.0f).forEach { mult ->
                                                val isSelected = metrics?.reward_multiplier == mult
                                                OutlinedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            try {
                                                                ApiClient.api.updateAdminConfig(adminId, AdminConfigUpdateRequest(reward_multiplier = mult))
                                                                loadMetrics()
                                                                Toast.makeText(context, "Multiplier set to ${mult}x", Toast.LENGTH_SHORT).show()
                                                            } catch (e: Exception) {
                                                                Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = if (isSelected) accentGold.copy(alpha = 0.2f) else Color.Transparent,
                                                        contentColor = if (isSelected) accentGold else Color.White
                                                    ),
                                                    border = BorderStroke(1.dp, if (isSelected) accentGold else Color.White.copy(alpha = 0.2f))
                                                ) {
                                                    Text("${mult}x", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Push Notification Broadcast Card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    var broadcastTitle by remember { mutableStateOf("") }
                                    var broadcastBody by remember { mutableStateOf("") }
                                    var isBroadcasting by remember { mutableStateOf(false) }

                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text("📢 PUSH NOTIFICATION BROADCAST", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Send a broadcast alert to all users' devices", color = textMuted, fontSize = 11.sp)
                                        Spacer(Modifier.height(16.dp))

                                        OutlinedTextField(
                                            value = broadcastTitle,
                                            onValueChange = { broadcastTitle = it },
                                            label = { Text("Notification Title") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accentNeon,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = accentNeon,
                                                unfocusedLabelColor = textMuted,
                                                focusedContainerColor = cardBackground,
                                                unfocusedContainerColor = cardBackground
                                            )
                                        )

                                        Spacer(Modifier.height(12.dp))

                                        OutlinedTextField(
                                            value = broadcastBody,
                                            onValueChange = { broadcastBody = it },
                                            label = { Text("Notification Message") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accentNeon,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = accentNeon,
                                                unfocusedLabelColor = textMuted,
                                                focusedContainerColor = cardBackground,
                                                unfocusedContainerColor = cardBackground
                                            )
                                        )

                                        Spacer(Modifier.height(16.dp))

                                        var broadcastDays by remember { mutableStateOf("7") }

                                        OutlinedTextField(
                                            value = broadcastDays,
                                            onValueChange = { broadcastDays = it },
                                            label = { Text("Valid For (Days)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accentNeon,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = accentNeon,
                                                unfocusedLabelColor = textMuted,
                                                focusedContainerColor = cardBackground,
                                                unfocusedContainerColor = cardBackground
                                            )
                                        )

                                        Spacer(Modifier.height(16.dp))

                                        Button(
                                            onClick = {
                                                val days = broadcastDays.toIntOrNull()
                                                if (broadcastTitle.isBlank() || broadcastBody.isBlank() || days == null || days <= 0) {
                                                    Toast.makeText(context, "Please enter title, message and valid days", Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }
                                                isBroadcasting = true
                                                scope.launch {
                                                    try {
                                                        withContext(Dispatchers.IO) {
                                                            ApiClient.api.broadcastNotification(
                                                                BroadcastRequest(admin_id = adminId, title = broadcastTitle.trim(), body = broadcastBody.trim(), valid_days = days)
                                                            )
                                                        }
                                                        Toast.makeText(context, "Notification broadcasted successfully!", Toast.LENGTH_LONG).show()
                                                        broadcastTitle = ""
                                                        broadcastBody = ""
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Broadcast failed: ${e.message}", Toast.LENGTH_LONG).show()
                                                    } finally {
                                                        isBroadcasting = false
                                                    }
                                                }
                                            },
                                            enabled = !isBroadcasting,
                                            modifier = Modifier.fillMaxWidth().height(50.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                                        ) {
                                            Text(if (isBroadcasting) "BROADCASTING..." else "📢 BROADCAST NOW", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                        }

                                        var activeAnnouncements by remember { mutableStateOf<List<AnnouncementResponse>>(emptyList()) }
                                        LaunchedEffect(selectedTab) {
                                            if (selectedTab == 1) {
                                                try {
                                                    activeAnnouncements = withContext(Dispatchers.IO) {
                                                        ApiClient.api.getAdminAnnouncements(adminId)
                                                    }
                                                } catch (_: Exception) {}
                                            }
                                        }

                                        Spacer(Modifier.height(16.dp))
                                        if (activeAnnouncements.isNotEmpty()) {
                                            Text("ACTIVE BROADCASTS", color = accentGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Spacer(Modifier.height(8.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                activeAnnouncements.forEach { ann ->
                                                    Card(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = CardDefaults.cardColors(containerColor = darkBackground),
                                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(ann.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                                Text(ann.body, color = textMuted, fontSize = 11.sp, maxLines = 1)
                                                                Text("Expires: ${ann.expires_at.take(10)}", color = accentRed, fontSize = 9.sp)
                                                            }
                                                            IconButton(onClick = {
                                                                scope.launch {
                                                                    try {
                                                                        withContext(Dispatchers.IO) {
                                                                            ApiClient.api.deleteAnnouncement(ann.id, adminId)
                                                                            activeAnnouncements = ApiClient.api.getAdminAnnouncements(adminId)
                                                                        }
                                                                        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
                                                                    } catch (e: Exception) {
                                                                        Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }) {
                                                                Text("🗑️", fontSize = 16.sp)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Manage Reward Quest Cards
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    var questTitle by remember { mutableStateOf("") }
                                    var questDesc by remember { mutableStateOf("") }
                                    var questRewardText by remember { mutableStateOf("1") }
                                    var questTargetText by remember { mutableStateOf("2000") }
                                    var questDaysText by remember { mutableStateOf("7") }
                                    var questType by remember { mutableStateOf("STEPS") }
                                    var isPostingQuest by remember { mutableStateOf(false) }
                                    var activeQuests by remember { mutableStateOf<List<QuestCardResponse>>(emptyList()) }

                                    fun loadAdminQuests() {
                                        scope.launch {
                                            try {
                                                activeQuests = withContext(Dispatchers.IO) {
                                                    ApiClient.api.getQuests(adminId)
                                                }
                                            } catch (_: Exception) {}
                                        }
                                    }

                                    LaunchedEffect(Unit) {
                                        loadAdminQuests()
                                    }

                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text("🎯 MANAGE REWARD QUEST CARDS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Post daily bonus quest cards for all users", color = textMuted, fontSize = 11.sp)
                                        Spacer(Modifier.height(16.dp))

                                        OutlinedTextField(
                                            value = questTitle,
                                            onValueChange = { questTitle = it },
                                            label = { Text("Quest Title (e.g. Morning Walker)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accentNeon,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = accentNeon,
                                                unfocusedLabelColor = textMuted
                                            )
                                        )

                                        Spacer(Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = questDesc,
                                            onValueChange = { questDesc = it },
                                            label = { Text("Description (e.g. Walk 2,000 steps today)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accentNeon,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = accentNeon,
                                                unfocusedLabelColor = textMuted
                                            )
                                        )

                                        Spacer(Modifier.height(10.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = questRewardText,
                                                onValueChange = { questRewardText = it.filter { c -> c.isDigit() } },
                                                label = { Text("Reward Coins (+WE)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = accentNeon,
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )

                                            OutlinedTextField(
                                                value = questTargetText,
                                                onValueChange = { questTargetText = it.filter { c -> c.isDigit() } },
                                                label = { Text("Target Value") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = accentNeon,
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                        }

                                        Spacer(Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = questDaysText,
                                            onValueChange = { questDaysText = it.filter { c -> c.isDigit() } },
                                            label = { Text("Valid For (Days)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accentNeon,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = accentNeon,
                                                unfocusedLabelColor = textMuted
                                            )
                                        )

                                        Spacer(Modifier.height(16.dp))

                                        Button(
                                            onClick = {
                                                val reward = questRewardText.toIntOrNull() ?: 1
                                                val target = questTargetText.toLongOrNull() ?: 2000L
                                                val days = questDaysText.toIntOrNull() ?: 7
                                                if (questTitle.isBlank() || questDesc.isBlank()) {
                                                    Toast.makeText(context, "Please enter quest title and description", Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }
                                                isPostingQuest = true
                                                scope.launch {
                                                    try {
                                                        withContext(Dispatchers.IO) {
                                                            ApiClient.api.createAdminQuest(
                                                                QuestCreateRequest(
                                                                    admin_id = adminId,
                                                                    title = questTitle.trim(),
                                                                    description = questDesc.trim(),
                                                                    reward_coins = reward,
                                                                    quest_type = questType,
                                                                    target_value = target,
                                                                    valid_days = days
                                                                )
                                                            )
                                                        }
                                                        Toast.makeText(context, "Reward Quest Card posted successfully!", Toast.LENGTH_SHORT).show()
                                                        questTitle = ""
                                                        questDesc = ""
                                                        loadAdminQuests()
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                                                    } finally {
                                                        isPostingQuest = false
                                                    }
                                                }
                                            },
                                            enabled = !isPostingQuest,
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                                        ) {
                                            Text(if (isPostingQuest) "POSTING..." else "POST QUEST CARD", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                        }

                                        Spacer(Modifier.height(16.dp))

                                        if (activeQuests.isNotEmpty()) {
                                            Text("ACTIVE QUEST CARDS (${activeQuests.size})", color = accentGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Spacer(Modifier.height(8.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                activeQuests.forEach { q ->
                                                    Card(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = CardDefaults.cardColors(containerColor = darkBackground),
                                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(q.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                                Text(q.description, color = textMuted, fontSize = 11.sp)
                                                                Text("Reward: +${q.reward_coins} WE • Expires: ${q.expires_at.take(10)}", color = accentNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                            IconButton(onClick = {
                                                                scope.launch {
                                                                    try {
                                                                        withContext(Dispatchers.IO) {
                                                                            ApiClient.api.deleteAdminQuest(q.id, adminId)
                                                                        }
                                                                        Toast.makeText(context, "Quest deleted for all users", Toast.LENGTH_SHORT).show()
                                                                        loadAdminQuests()
                                                                    } catch (e: Exception) {
                                                                        Toast.makeText(context, "Delete failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }) {
                                                                Text("🗑️", fontSize = 16.sp)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // TAB 2: USERS & ANTI-FRAUD
                            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                // Search Bar
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = {
                                        searchQuery = it
                                        searchUsers()
                                    },
                                    label = { Text("SEARCH USER BY EMAIL", letterSpacing = 1.sp, fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentNeon,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = accentNeon,
                                        focusedContainerColor = cardBackground,
                                        unfocusedContainerColor = cardBackground,
                                        focusedLabelColor = accentNeon,
                                        unfocusedLabelColor = textMuted
                                    )
                                )

                                Spacer(Modifier.height(16.dp))

                                // Grant Admin Expandable
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("GRANT ADMIN PRIVILEGES", color = accentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                        Spacer(Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = newAdminEmail,
                                                onValueChange = { newAdminEmail = it },
                                                placeholder = { Text("email@example.com", fontSize = 12.sp) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = accentNeon,
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Button(
                                                onClick = {
                                                    if (newAdminEmail.isBlank()) return@Button
                                                    isAddingAdmin = true
                                                    scope.launch {
                                                        try {
                                                            ApiClient.api.addAdmin(adminId, AdminAddRequest(newAdminEmail.trim()))
                                                            Toast.makeText(context, "Granted Admin to $newAdminEmail", Toast.LENGTH_SHORT).show()
                                                            newAdminEmail = ""
                                                            searchUsers()
                                                        } catch (e: Exception) {
                                                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                                        } finally {
                                                            isAddingAdmin = false
                                                        }
                                                    }
                                                },
                                                enabled = newAdminEmail.isNotBlank() && !isAddingAdmin,
                                                colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                                            ) {
                                                Text("GRANT", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                if (isSearchingUsers) {
                                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = accentNeon)
                                    }
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        items(userList) { u ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(u.full_name?.uppercase(Locale.US) ?: "WALKER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text(u.email, color = textMuted, fontSize = 11.sp)
                                                        if (u.is_admin) {
                                                            Text("ADMIN ACCESS", color = accentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }

                                                    Button(
                                                        onClick = { userToSuspend = u },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = if (u.is_suspended) accentNeon else accentRed,
                                                            contentColor = darkBackground
                                                        ),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(if (u.is_suspended) "UNSUSPEND" else "SUSPEND", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(darkBackground)
                ) {
                    BannerAd()
                }
            }
        }

        userToSuspend?.let { targetUser ->
            val willSuspend = !targetUser.is_suspended
            val actionTitle = if (willSuspend) "Suspend User?" else "Un-suspend User?"
            val actionMessage = if (willSuspend) {
                "Are you sure you want to suspend ${targetUser.full_name ?: targetUser.email}? They will be blocked from accessing Walk2Earn."
            } else {
                "Are you sure you want to un-suspend ${targetUser.full_name ?: targetUser.email}? Their access will be restored."
            }

            AlertDialog(
                onDismissRequest = { userToSuspend = null },
                title = { Text(actionTitle, fontWeight = FontWeight.Bold, color = Color.White) },
                text = { Text(actionMessage, color = textMuted, fontSize = 14.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            val userToProcess = targetUser
                            userToSuspend = null
                            scope.launch {
                                try {
                                    ApiClient.api.suspendUser(userToProcess.user_id, willSuspend, adminId)
                                    Toast.makeText(context, if (willSuspend) "User Suspended" else "User Un-suspended", Toast.LENGTH_SHORT).show()
                                    searchUsers()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (willSuspend) accentRed else accentNeon,
                            contentColor = darkBackground
                        )
                    ) {
                        Text(if (willSuspend) "SUSPEND" else "UNSUSPEND", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { userToSuspend = null }) {
                        Text("CANCEL", color = Color.White)
                    }
                },
                containerColor = cardBackground
            )
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, accent: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = textMuted, letterSpacing = 1.5.sp, fontSize = 10.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}
