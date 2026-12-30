package com.walk2earn.app.ui.health

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.HealthConnectClient
import androidx.lifecycle.viewmodel.compose.viewModel

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)

@Composable
fun ConnectWatchScreen(
    onBack: () -> Unit,
    onStepsSynced: (Long) -> Unit,
    currentPhoneSteps: Long = 0L,
    modifier: Modifier = Modifier,
    viewModel: HealthConnectViewModel = viewModel(
        factory = HealthConnectViewModel.Factory(LocalContext.current.applicationContext)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showMismatchDialog by remember { mutableStateOf(false) }
    var pendingWatchSteps by remember { mutableStateOf(0L) }

    BackHandler {
        onBack()
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.checkHealthConnectState()
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = viewModel.permissionsContract,
        onResult = { _ ->
            viewModel.checkHealthConnectState()
        }
    )

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 120.dp),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("← BACK", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text(
                        "CONNECT SMARTWATCH",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "HEALTH CONNECT SYNC (SAMSUNG, NOISE, FITBIT, GARMIN)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))

                    // Setup Instructions Card
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("📋 HOW TO CONNECT YOUR WATCH", color = accentGold, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(12.dp))

                            Text("1. 📱 Open Your Smartwatch App", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Open Fastrack World, Samsung Health, NoiseFit, Fitbit, Boat Crest, or Garmin Connect on your phone.", color = textMuted, fontSize = 11.sp)

                            Spacer(Modifier.height(8.dp))

                            Text("2. 🔗 Enable Health Connect Sharing", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("In your watch app settings, turn ON Google Health Connect step syncing.", color = textMuted, fontSize = 11.sp)

                            Spacer(Modifier.height(8.dp))

                            Text("3. 🔑 Grant Walk2Earn Access", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Tap 'OPEN HEALTH CONNECT SETTINGS' below and turn ON 'Steps' permission for Walk2Earn.", color = textMuted, fontSize = 11.sp)

                            Spacer(Modifier.height(8.dp))

                            Text("4. 🚀 Apply Watch Steps", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Return here and tap 'APPLY WATCH STEPS TO ACCOUNT' to credit your steps!", color = textMuted, fontSize = 11.sp)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    when (val state = uiState) {
                        is HealthConnectState.Checking -> {
                            CircularProgressIndicator(color = accentNeon)
                            Spacer(Modifier.height(16.dp))
                            Text("Checking Health Connect...", color = textMuted)
                        }
                        is HealthConnectState.NotSupported -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                            ) {
                                Text(
                                    text = "Health Connect is not supported on this device. (Requires Android 9 or higher).",
                                    textAlign = TextAlign.Center,
                                    color = Color.Red,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                        is HealthConnectState.InstallRequired -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("⌚ INSTALL HEALTH CONNECT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Google Health Connect is required to sync steps from Samsung Health, NoiseFit, Fitbit, Boat, or Garmin smartwatches.",
                                        textAlign = TextAlign.Center,
                                        color = textMuted,
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    Button(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                data = Uri.parse("market://details?id=com.google.android.apps.healthdata")
                                                setPackage("com.android.vending")
                                            }
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("INSTALL FROM PLAY STORE", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        is HealthConnectState.PermissionsRequired -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("⌚ GRANT SMARTWATCH ACCESS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Allow Walk2Earn to read steps from Health Connect to sync your daily watch progress.",
                                        textAlign = TextAlign.Center,
                                        color = textMuted,
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    Button(
                                        onClick = {
                                            try {
                                                permissionsLauncher.launch(viewModel.permissions)
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "Please install Google Health Connect from Play Store.", Toast.LENGTH_LONG).show()
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    data = Uri.parse("market://details?id=com.google.android.apps.healthdata")
                                                    setPackage("com.android.vending")
                                                }
                                                context.startActivity(intent)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("GRANT PERMISSIONS", fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(Modifier.height(12.dp))

                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                val intent = Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
                                                context.startActivity(intent)
                                            } catch (_: Exception) {
                                                try {
                                                    val intent = Intent("android.health.connect.action.MANAGE_HEALTH_PERMISSIONS")
                                                    intent.putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Please open Health Connect from phone Settings", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, accentNeon),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accentNeon),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("OPEN HEALTH CONNECT SETTINGS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    Spacer(Modifier.height(12.dp))

                                    TextButton(onClick = { viewModel.checkHealthConnectState() }) {
                                        Text("🔄 RE-CHECK SYNC STATUS", color = accentGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        is HealthConnectState.Connected -> {
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("⌚ SMARTWATCH CONNECTED!", color = accentNeon, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(12.dp))
                                    Text("TODAY'S WATCH STEPS", color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text("%,d".format(state.todaySteps), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                    Spacer(Modifier.height(24.dp))
                                    Button(
                                        onClick = {
                                            pendingWatchSteps = state.todaySteps
                                            if (state.todaySteps == 0L && currentPhoneSteps > 0L) {
                                                Toast.makeText(context, "⚠️ Watch steps are 0. Kept your phone count of %,d steps!".format(currentPhoneSteps), Toast.LENGTH_LONG).show()
                                                onBack()
                                            } else if (state.todaySteps < currentPhoneSteps) {
                                                showMismatchDialog = true
                                            } else {
                                                onStepsSynced(state.todaySteps)
                                                Toast.makeText(context, "Synced %,d steps from smartwatch!".format(state.todaySteps), Toast.LENGTH_LONG).show()
                                                onBack()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("APPLY WATCH STEPS TO ACCOUNT", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        is HealthConnectState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBackground)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Error: ${state.message}", color = Color.Red, textAlign = TextAlign.Center, fontSize = 12.sp)
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { viewModel.checkHealthConnectState() },
                                        colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                                    ) {
                                        Text("RETRY", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                if (showMismatchDialog) {
                    AlertDialog(
                        onDismissRequest = { showMismatchDialog = false },
                        title = {
                            Text("⚠️ STEP COUNT NOTICE", fontWeight = FontWeight.Bold, color = Color.White)
                        },
                        text = {
                            Text(
                                "Your current phone step count (%,d steps) is higher than your watch step count (%,d steps).\n\nDo you want to keep your higher phone step count or override with watch steps?".format(
                                    currentPhoneSteps, pendingWatchSteps
                                ),
                                color = textMuted,
                                fontSize = 13.sp
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    onStepsSynced(currentPhoneSteps)
                                    Toast.makeText(context, "Kept higher phone step count of %,d steps!".format(currentPhoneSteps), Toast.LENGTH_LONG).show()
                                    showMismatchDialog = false
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                            ) {
                                Text("KEEP PHONE STEPS (%,d)".format(currentPhoneSteps), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    onStepsSynced(pendingWatchSteps)
                                    Toast.makeText(context, "Updated to watch step count of %,d steps!".format(pendingWatchSteps), Toast.LENGTH_LONG).show()
                                    showMismatchDialog = false
                                    onBack()
                                }
                            ) {
                                Text("USE WATCH STEPS (%,d)".format(pendingWatchSteps), color = Color.White, fontSize = 11.sp)
                            }
                        },
                        containerColor = cardBackground
                    )
                }
            }
        }
    }
}
