package com.walk2earn.app.ui.profile

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
fun HelpSupportScreen(
    userRepository: UserRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    BackHandler {
        onBack()
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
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
                    "HELP & SUPPORT",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "WE ARE HERE TO HELP YOU",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentGold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(40.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "CUSTOMER CARE EMAIL",
                            style = MaterialTheme.typography.titleSmall,
                            color = textMuted,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "walk2earnsupport@gmail.com",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentNeon,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Please feel free to reach out to us with any questions, issues, or feedback. When reporting a bug or wallet issue, please attach relevant screenshots if possible to help us resolve it faster!",
                            color = textMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:walk2earnsupport@gmail.com")
                                        putExtra(Intent.EXTRA_SUBJECT, "Walk2Earn Support Request")
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "No email client found", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentNeon,
                                contentColor = darkBackground
                            )
                        ) {
                            Text("EMAIL SUPPORT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                BannerAd()
            }
        }
    }
}
