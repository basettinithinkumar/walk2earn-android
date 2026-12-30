package com.walk2earn.app.ui.profile

import android.content.Intent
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.ui.BannerAd

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)

@Composable
fun ReferralScreen(
    userRepository: UserRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val referralCode = userRepository.getReferralCode()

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
                        "REFER & EARN",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "INVITE FRIENDS & GET 10 WE COINS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(32.dp))

                    // Referral Code Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground),
                        border = BorderStroke(1.dp, accentNeon.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("YOUR UNIQUE REFERRAL CODE", color = textMuted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                referralCode,
                                color = accentNeon,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp
                            )
                            Spacer(Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(referralCode))
                                    Toast.makeText(context, "Referral code copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                            ) {
                                Text("COPY CODE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Share Button
                    Button(
                        onClick = {
                            val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}&referrer=$referralCode"
                            val shareMessage = "🏃‍♂️ Join me on Walk2Earn! Track your daily walking steps & earn real rewards!\n\n🎁 Use my unique Referral Code: $referralCode\n📲 Install App: $playStoreUrl"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareMessage)
                            }
                            context.startActivity(Intent.createChooser(intent, "Invite Friends via"))
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentGold, contentColor = darkBackground)
                    ) {
                        Text("👥 INVITE FRIENDS NOW", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }

                    Spacer(Modifier.height(24.dp))

                    Text(
                        "How it works:\n1. Share your unique code with friends.\n2. When they sign up using your code, they get 10 WE Coins.\n3. You also earn 10 WE Coins directly in your wallet!",
                        color = textMuted,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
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
