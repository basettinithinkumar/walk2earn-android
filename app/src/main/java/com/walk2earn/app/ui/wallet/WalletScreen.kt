package com.walk2earn.app.ui.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.QuestCardResponse
import com.walk2earn.app.api.QuestClaimRequest
import com.walk2earn.app.data.StepRepository
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.data.WalletRepository
import com.walk2earn.app.domain.SoundEffectManager
import com.walk2earn.app.domain.WalletTransaction
import com.walk2earn.app.domain.RedemptionRecord
import org.json.JSONObject
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    balancePaise: Long,
    totalEarnedPaise: Long,
    transactions: List<WalletTransaction>,
    onBack: () -> Unit,
    onRedeem: () -> Unit,
    redemptions: List<RedemptionRecord>,
    isDarkMode: Boolean = true,
    userRepository: UserRepository? = null,
    walletRepository: WalletRepository? = null,
    stepRepository: StepRepository? = null,
    userSteps: Long = 0L,
    onBalanceUpdated: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var questCards by remember { mutableStateOf<List<QuestCardResponse>>(emptyList()) }

    fun loadQuests() {
        if (userRepository != null) {
            val userId = userRepository.getUserId()
            if (userId != null) {
                scope.launch {
                    try {
                        questCards = withContext(Dispatchers.IO) {
                            ApiClient.api.getQuests(userId)
                        }
                    } catch (_: Exception) {}
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        loadQuests()
    }

    val accentGold = if (isDarkMode) Color(0xFFE5C158) else Color(0xFFF59E0B)
    val accentNeon = if (isDarkMode) Color(0xFF00E6A1) else Color(0xFF10B981)
    val accentRed = if (isDarkMode) Color(0xFFFF5A60) else Color(0xFFEF4444)

    val darkBackground = if (isDarkMode) Color(0xFF0F1015) else Color(0xFFF8FAFC)
    val cardBackground = if (isDarkMode) Color(0xFF1B1D26) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color(0xFFECEFF5) else Color(0xFF0F172A)
    val textMuted = if (isDarkMode) Color(0xFF94A0B2) else Color(0xFF64748B)

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(darkBackground)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onBack,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
                            border = BorderStroke(1.dp, textColor.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("← HOME", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "REWARDS & WALLET", 
                        fontSize = 32.sp, 
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "YOUR VERIFIED WE COIN EARNINGS", 
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    // Compact Balance Card (Half Height!)
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("AVAILABLE REWARD BALANCE", style = MaterialTheme.typography.titleSmall, color = textMuted, letterSpacing = 1.2.sp, fontSize = 10.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(formatCoins(balancePaise), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = accentGold)
                            Spacer(Modifier.height(4.dp))
                            Text("TOTAL EARNED: ${formatCoins(totalEarnedPaise)}", color = textMuted, fontSize = 11.sp, letterSpacing = 1.sp)
                            
                            Spacer(Modifier.height(12.dp))

                            val canRedeem = balancePaise >= 10000L
                            Button(
                                onClick = onRedeem,
                                enabled = canRedeem,
                                modifier = Modifier.fillMaxWidth().height(42.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canRedeem) accentNeon else cardBackground,
                                    contentColor = if (canRedeem) darkBackground else textMuted,
                                    disabledContainerColor = cardBackground.copy(alpha = 0.5f),
                                    disabledContentColor = textMuted.copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    if (canRedeem) "REDEEM 100 WE" else "REDEEM AVAILABLE AT 100 WE",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }

                if (questCards.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(12.dp))
                        Text("🎯 DAILY REWARD QUESTS", color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }

                    items(questCards) { quest ->
                        val userWater = userRepository?.getWaterGlasses() ?: 0
                        val currentVal = if (quest.quest_type == "WATER") userWater.toLong() else userSteps
                        val isCriteriaMet = currentVal >= quest.target_value

                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBackground)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🎯", fontSize = 18.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text(quest.title, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(quest.description, color = textMuted, fontSize = 11.sp)
                                    Spacer(Modifier.height(6.dp))
                                    val expiresDate = if (quest.expires_at.length >= 10) quest.expires_at.take(10) else "Active"
                                    Text("+${quest.reward_coins} WE REWARD • EXPIRES: $expiresDate", color = accentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                }

                                Spacer(Modifier.width(8.dp))

                                Button(
                                    onClick = {
                                        if (quest.is_claimed) return@Button
                                        if (!isCriteriaMet) {
                                            val remaining = (quest.target_value - currentVal).coerceAtLeast(0)
                                            Toast.makeText(context, "⚠️ Walk targeted steps to claim a coin! (%,d steps remaining)".format(remaining), Toast.LENGTH_LONG).show()
                                            return@Button
                                        }
                                        if (userRepository == null) return@Button
                                        val userId = userRepository.getUserId() ?: return@Button
                                        val sensorSteps = stepRepository?.getSteps()
                                        scope.launch {
                                            try {
                                                val res = withContext(Dispatchers.IO) {
                                                    ApiClient.api.claimQuest(
                                                        QuestClaimRequest(
                                                            user_id = userId,
                                                            quest_id = quest.id,
                                                            sensor_steps = sensorSteps
                                                        )
                                                    )
                                                }
                                                Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                                                if (res.success) {
                                                    if (walletRepository != null) {
                                                        walletRepository.restoreWalletFromCloud(res.balance_paise, res.total_earned_paise)
                                                    }
                                                    onBalanceUpdated?.invoke(res.balance_paise)
                                                    SoundEffectManager.playSuccessChime(context, userRepository.isSoundEnabled())
                                                    SoundEffectManager.vibrate(context, userRepository.isSoundEnabled())
                                                }
                                                loadQuests()
                                            } catch (e: HttpException) {
                                                val errorBody = e.response()?.errorBody()?.string()
                                                var msg = "Claim failed"
                                                if (errorBody != null && errorBody.contains("detail")) {
                                                    try {
                                                        val json = JSONObject(errorBody)
                                                        msg = json.getString("detail")
                                                    } catch (_: Exception) {}
                                                }
                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Claim error: ${e.message}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    },
                                    enabled = !quest.is_claimed,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (quest.is_claimed) cardBackground.copy(alpha = 0.5f) else (if (isCriteriaMet) accentNeon else accentGold.copy(alpha = 0.85f)),
                                        contentColor = if (quest.is_claimed) textMuted else darkBackground,
                                        disabledContainerColor = cardBackground.copy(alpha = 0.5f),
                                        disabledContentColor = textMuted
                                    )
                                ) {
                                    val buttonText = when {
                                        quest.is_claimed -> "CLAIMED ✓"
                                        else -> "CLAIM"
                                    }
                                    Text(
                                        buttonText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(12.dp))
                    Text("ACTIVITY", color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                }

                items(transactions) { tx ->
                    TransactionRow(transaction = tx, cardBackground = cardBackground, textColor = textColor, textMuted = textMuted, accentNeon = accentNeon)
                }

                items(redemptions) { red ->
                    RedemptionRow(redemption = red, cardBackground = cardBackground, textColor = textColor, textMuted = textMuted, accentGold = accentGold, accentRed = accentRed)
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(transaction: WalletTransaction, cardBackground: Color, textColor: Color, textMuted: Color, accentNeon: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.description.uppercase(Locale.US),
                    color = textColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    formatDate(transaction.timestamp),
                    color = textMuted,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp
                )
            }
            Text(
                "+${formatCoins(transaction.amountPaise)}",
                color = accentNeon,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun RedemptionRow(redemption: RedemptionRecord, cardBackground: Color, textColor: Color, textMuted: Color, accentGold: Color, accentRed: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${redemption.brand.uppercase(Locale.US)} VOUCHER",
                    color = textColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${formatDate(redemption.timestamp)} • ${redemption.status.uppercase(Locale.US)}",
                    color = textMuted,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp
                )
                if (!redemption.voucherCode.isNullOrEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Code: ${redemption.voucherCode}",
                        color = accentGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
            Text(
                "-${redemption.amountPaise / 100L}.00 WE",
                color = accentRed,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

private fun formatCoins(paise: Long): String =
    "%.2f WE".format(Locale.US, paise / 100.0)

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(timestamp))
