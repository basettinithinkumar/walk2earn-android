package com.walk2earn.app.ui.leaderboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.LeaderboardItem
import com.walk2earn.app.api.StepSyncService
import com.walk2earn.app.data.StepRepository
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.ui.BannerAd
import java.util.Locale

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)

@Composable
fun LeaderboardScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var leaderboard by remember { mutableStateOf<List<LeaderboardItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // Auto-sync today's steps before fetching leaderboard for 100% real-time accuracy
                val userRepository = UserRepository(context)
                val userId = userRepository.getUserId()
                if (userId != null) {
                    try {
                        val repo = StepRepository(context)
                        val syncService = StepSyncService()
                        withContext(Dispatchers.IO) {
                            syncService.syncTodaySteps(userId, repo.getSensorSteps())
                        }
                    } catch (_: Exception) { }
                }

                val list = withContext(Dispatchers.IO) {
                    ApiClient.api.getLeaderboard()
                }
                leaderboard = list
            } catch (e: Exception) {
                errorMessage = "Failed to load leaderboard: ${e.message}"
            } finally {
                isLoading = false
            }
        }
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
                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onBack,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("← BACK", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        "GLOBAL LEADERBOARD",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "TOP WALKERS RANKING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(32.dp))

                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = accentNeon)
                        }
                    } else if (errorMessage != null) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text(errorMessage!!, color = Color.Red, fontSize = 14.sp)
                        }
                    } else if (leaderboard.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("No leaderboard data available yet.", color = textMuted, fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(leaderboard) { item ->
                                LeaderboardRow(item)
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
    }
}

@Composable
private fun LeaderboardRow(item: LeaderboardItem) {
    val rankColor = when (item.rank) {
        1 -> accentGold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> textMuted
    }

    Card(
        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = darkBackground,
                    modifier = Modifier.size(36.dp),
                    border = BorderStroke(1.5.dp, rankColor)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "#${item.rank}",
                            color = rankColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column {
                    Text(
                        text = (item.full_name ?: "Walker").uppercase(Locale.US),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%,d".format(item.total_steps),
                    color = accentNeon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "TOTAL STEPS",
                    color = textMuted,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
