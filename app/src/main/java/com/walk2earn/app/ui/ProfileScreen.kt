package com.walk2earn.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import java.util.Locale

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import kotlinx.coroutines.launch
import com.walk2earn.app.data.UserRepository

// CRED-like Design System Colors
private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)
private val accentRed = Color(0xFFFF5A60)

@Composable
fun ProfileScreen(
    profileImageUri: String?,
    userName: String?,
    userEmail: String? = null,
    isAdmin: Boolean,
    userRepository: UserRepository,
    onImageSelected: (String) -> Unit,
    onBack: () -> Unit,
    onDeleteAccount: () -> Unit,
    onAdminPanel: () -> Unit,
    onEditProfile: () -> Unit,
    onSettings: () -> Unit,
    onHelpSupport: () -> Unit,
    onReferralClick: () -> Unit,
    onConnectWatch: () -> Unit = {}
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let { onImageSelected(it.toString()) }
        }
    )

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 60.dp)
                        .verticalScroll(rememberScrollState()),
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
                        userName?.uppercase(Locale.US) ?: "PROFILE",
                        fontSize = 28.sp, 
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )

                    if (!userEmail.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            userEmail.lowercase(Locale.US),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = textMuted,
                            letterSpacing = 0.5.sp
                        )
                    }
                    
                    Spacer(Modifier.height(40.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .shadow(16.dp, CircleShape, ambientColor = accentNeon, spotColor = accentNeon)
                                    .clip(CircleShape)
                                    .background(cardBackground)
                                    .clickable {
                                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (profileImageUri.isNullOrEmpty()) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Add Photo",
                                        modifier = Modifier.size(60.dp),
                                        tint = textMuted
                                    )
                                } else {
                                    AsyncImage(
                                        model = getProfileImageModel(profileImageUri),
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "TAP TO CHANGE PHOTO", 
                                color = accentGold, 
                                fontSize = 10.sp, 
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Personal Bests Trophy Shelf Card
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("🏆 PERSONAL RECORDS", color = accentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TrophyItem(
                                    icon = "👟",
                                    title = "MOST STEPS",
                                    value = "%,d".format(userRepository.getBestDailySteps()),
                                    unit = "steps",
                                    modifier = Modifier.weight(1f)
                                )
                                TrophyItem(
                                    icon = "⚡",
                                    title = "BEST PACE",
                                    value = if (userRepository.getBestPace() > 0f) "%.1f".format(userRepository.getBestPace()) else "--",
                                    unit = "min/km",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val durationSec = userRepository.getBestWorkoutDuration()
                                val durationText = if (durationSec > 0) "${durationSec / 60}m ${durationSec % 60}s" else "--"
                                TrophyItem(
                                    icon = "⏱️",
                                    title = "BEST WORKOUT",
                                    value = durationText,
                                    unit = "duration",
                                    modifier = Modifier.weight(1f)
                                )
                                TrophyItem(
                                    icon = "🔥",
                                    title = "BEST STREAK",
                                    value = "${userRepository.getBestStreak()}",
                                    unit = "days",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    if (isAdmin) {
                        ProfileMenuItem(
                            icon = Icons.Default.Lock,
                            title = "ADMIN PANEL",
                            subtitle = "Manage redemptions & admins",
                            onClick = onAdminPanel
                        )
                        Spacer(Modifier.height(16.dp))
                    }

                    ProfileMenuItem(
                        icon = Icons.Default.Edit,
                        title = "EDIT PROFILE",
                        subtitle = "Update your name and personal details",
                        onClick = onEditProfile
                    )
                    
                    Spacer(Modifier.height(16.dp))

                    ProfileMenuItem(
                        icon = Icons.Default.Refresh,
                        title = "CONNECT SMARTWATCH",
                        subtitle = "Sync steps from Samsung, Noise, Fitbit & Garmin",
                        onClick = onConnectWatch
                    )

                    Spacer(Modifier.height(16.dp))

                    ProfileMenuItem(
                        icon = Icons.Default.Settings,
                        title = "SETTINGS",
                        subtitle = "App preferences and notifications",
                        onClick = onSettings
                    )

                    Spacer(Modifier.height(16.dp))

                    ProfileMenuItem(
                        icon = Icons.Default.Info,
                        title = "HELP & SUPPORT",
                        subtitle = "FAQs and Customer Care",
                        onClick = onHelpSupport
                    )

                    Spacer(Modifier.height(16.dp))

                    if (userRepository.isReferralsEnabled()) {
                        ProfileMenuItem(
                            icon = Icons.Default.Share,
                            title = "REFER & EARN",
                            subtitle = "Invite friends and earn 10 WE Coins",
                            onClick = onReferralClick
                        )

                        Spacer(Modifier.height(16.dp))
                    }

                    ProfileMenuItem(
                        icon = Icons.Default.Delete,
                        title = "DELETE ACCOUNT",
                        subtitle = "Permanently remove your account and data",
                        isDestructive = true,
                        onClick = { showDeleteConfirmation = true }
                    )
                    
                    Spacer(Modifier.height(24.dp))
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

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = cardBackground,
            titleContentColor = Color.White,
            textContentColor = textMuted,
            title = { Text("DELETE ACCOUNT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
            text = {
                Text("Are you sure you want to delete your account? You will instantly lose all your accumulated Wallet Balance and steps. This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmation = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentRed, contentColor = Color.White)
                ) {
                    Text("YES, DELETE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = textMuted)
                ) {
                    Text("CANCEL")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun TrophyItem(icon: String, title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
            Text(title, color = Color(0xFF94A0B2), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, color = Color(0xFFECEFF5), fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val accentColor = if (isDestructive) accentRed else accentNeon
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = darkBackground,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = textMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
