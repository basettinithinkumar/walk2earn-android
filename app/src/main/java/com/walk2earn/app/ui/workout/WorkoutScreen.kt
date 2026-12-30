package com.walk2earn.app.ui.workout

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.WorkoutSaveRequest
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.domain.VoiceCoachManager
import com.walk2earn.app.ui.BannerAd
import java.util.Locale

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)
private val accentRed = Color(0xFFFF5A60)

@Composable
fun WorkoutScreen(
    userRepository: UserRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val soundEnabled = remember { userRepository.isSoundEnabled() }
    val voiceCoach = remember { VoiceCoachManager(context) }
    var lastAnnouncedKm by remember { mutableStateOf(0) }

    DisposableEffect(Unit) {
        voiceCoach.speak("Workout started. Have a great walk!", soundEnabled)
        onDispose {
            voiceCoach.shutdown()
        }
    }

    var secondsElapsed by remember { mutableStateOf(0) }
    var isRunning by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // Active walking/running metrics based on user's custom stride length
    val strideMeters = userRepository.getStrideLengthMeters()
    val distanceMeters = secondsElapsed * (strideMeters / 0.625f)
    val distanceKm = distanceMeters / 1000f
    val caloriesBurned = secondsElapsed * 0.05f // ~180 kcal per hour walking
    val paceMinutes = if (distanceKm > 0f) (secondsElapsed / 60f) / distanceKm else 0f

    LaunchedEffect(distanceKm) {
        val currentKm = distanceKm.toInt()
        if (currentKm > 0 && currentKm > lastAnnouncedKm) {
            lastAnnouncedKm = currentKm
            voiceCoach.announceKm(currentKm, secondsElapsed, paceMinutes, soundEnabled)
        }
    }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            secondsElapsed++
        }
    }

    BackHandler {
        onBack()
    }

    val hours = secondsElapsed / 3600
    val minutes = (secondsElapsed % 3600) / 60
    val secs = secondsElapsed % 60
    val timeFormatted = if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, secs)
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("← EXIT", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isRunning) accentNeon.copy(alpha = 0.2f) else accentRed.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, if (isRunning) accentNeon else accentRed)
                        ) {
                            Text(
                                text = if (isRunning) "● LIVE WORKOUT" else "❚❚ PAUSED",
                                color = if (isRunning) accentNeon else accentRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                letterSpacing = 1.5.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    // Big Timer Display
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground),
                        border = BorderStroke(1.dp, accentNeon.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("WORKOUT DURATION", color = textMuted, fontSize = 11.sp, letterSpacing = 2.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                timeFormatted,
                                color = Color.White,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Metrics Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MetricBox(
                            title = "DISTANCE",
                            value = String.format(Locale.US, "%.2f", distanceKm),
                            unit = "KM",
                            accent = accentNeon,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "CALORIES",
                            value = String.format(Locale.US, "%.0f", caloriesBurned),
                            unit = "KCAL",
                            accent = accentGold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MetricBox(
                            title = "AVG PACE",
                            value = if (paceMinutes > 0f) String.format(Locale.US, "%.1f", paceMinutes) else "--",
                            unit = "MIN/KM",
                            accent = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "SPEED",
                            value = "4.3",
                            unit = "KM/H",
                            accent = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    // Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { isRunning = !isRunning },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) cardBackground else accentNeon,
                                contentColor = if (isRunning) Color.White else darkBackground
                            ),
                            border = if (isRunning) BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)) else null
                        ) {
                            Text(if (isRunning) "PAUSE" else "RESUME", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }

                        Button(
                            onClick = {
                                isRunning = false
                                isSaving = true
                                voiceCoach.speak("Workout completed! Excellent job!", soundEnabled)
                                scope.launch {
                                    try {
                                        val userId = userRepository.getUserId()
                                        if (userId != null && secondsElapsed > 10) {
                                            userRepository.updateBestWorkoutDuration(secondsElapsed)
                                            if (paceMinutes > 0f) {
                                                userRepository.updateBestPace(paceMinutes)
                                            }
                                            val req = WorkoutSaveRequest(
                                                user_id = userId,
                                                duration_seconds = secondsElapsed,
                                                distance_meters = distanceMeters,
                                                calories_burned = caloriesBurned
                                            )
                                            withContext(Dispatchers.IO) {
                                                ApiClient.api.saveWorkout(req)
                                            }
                                            Toast.makeText(context, "Workout saved successfully!", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Workout finished!", Toast.LENGTH_SHORT).show()
                                        }
                                        onBack()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to save workout: ${e.message}", Toast.LENGTH_LONG).show()
                                        onBack()
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            },
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentRed, contentColor = Color.White)
                        ) {
                            Text(if (isSaving) "SAVING..." else "FINISH & SAVE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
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
private fun MetricBox(title: String, value: String, unit: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(title, color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = accent, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Text(unit, color = textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}
