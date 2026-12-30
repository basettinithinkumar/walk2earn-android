package com.walk2earn.app.ui.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import java.util.Locale
import com.walk2earn.app.ui.BannerAd

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import android.widget.Toast

const val MIN_REDEMPTION_PAISE = 10_000L

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentGold = Color(0xFFE5C158)
private val accentNeon = Color(0xFF00E6A1)
private val textMuted = Color(0xFF94A0B2)

private data class VoucherOption(val id: String, val name: String, val icon: String)

private val VOUCHER_BRANDS = listOf(
    VoucherOption("AMAZON", "Amazon Pay Gift Card", "🛒"),
    VoucherOption("FLIPKART", "Flipkart Gift Card", "🛍️"),
    VoucherOption("SWIGGY", "Swiggy Food Coupon", "🍔"),
    VoucherOption("ZOMATO", "Zomato Dining Voucher", "🍕"),
    VoucherOption("BOOKMYSHOW", "BookMyShow Movie Pass", "🎬"),
    VoucherOption("GOOGLEPLAY", "Google Play Redeem Code", "🎮"),
    VoucherOption("PAYTM", "Paytm UPI Cash Transfer", "💳"),
    VoucherOption("STARBUCKS", "Starbucks Coffee Card", "☕")
)

@Composable
fun RedemptionScreen(
    balancePaise: Long,
    onBack: () -> Unit,
    onConfirmTestRedemption: suspend (brand: String, amountPaise: Long) -> Boolean
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedBrand by remember { mutableStateOf("AMAZON") }
    var redeemAmountText by remember { mutableStateOf("100") }
    var isLoading by remember { mutableStateOf(false) }
    var redeemedCodeDialog by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val amountRupees = redeemAmountText.toLongOrNull() ?: 0L
    val amountPaise = amountRupees * 100L
    val isValidAmount = amountRupees >= 100 && (amountRupees % 100 == 0L)
    val hasEnoughBalance = balancePaise >= amountPaise && balancePaise >= MIN_REDEMPTION_PAISE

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
                        .padding(bottom = 60.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(Modifier.height(16.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onBack,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("← BACK", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    
                    Text(
                        "REDEEM REWARDS", 
                        fontSize = 32.sp, 
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "INSTANT REWARD COUPONS & GIFT CARDS • 1 WE COIN = ₹1", 
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    // Balance Card
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("AVAILABLE BALANCE", style = MaterialTheme.typography.titleSmall, color = textMuted, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(formatCoins(balancePaise), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = accentGold)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Amount Input
                    OutlinedTextField(
                        value = redeemAmountText,
                        onValueChange = { redeemAmountText = it.filter { char -> char.isDigit() } },
                        label = { Text("REDEEM AMOUNT (MULTIPLES OF 100 WE COINS)", letterSpacing = 1.sp, fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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

                    if (!isValidAmount && redeemAmountText.isNotEmpty()) {
                        Text(
                            "Amount must be a multiple of 100 WE (e.g., 100, 200, 500)",
                            color = Color.Red,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    Text("SELECT VOUCHER BRAND", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(10.dp))

                    VOUCHER_BRANDS.forEach { option ->
                        val isSelected = selectedBrand == option.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .selectable(
                                    selected = isSelected,
                                    onClick = { selectedBrand = option.id },
                                    role = Role.RadioButton
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) cardBackground.copy(alpha = 0.9f) else cardBackground.copy(alpha = 0.4f)
                            ),
                            border = BorderStroke(
                                1.dp, 
                                if (isSelected) accentNeon else Color.White.copy(alpha = 0.05f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = accentNeon,
                                        unselectedColor = textMuted
                                    )
                                )
                                Text(option.icon, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp))
                                Text(
                                    option.name.uppercase(Locale.US), 
                                    modifier = Modifier.padding(start = 10.dp),
                                    color = if (isSelected) Color.White else textMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (!isValidAmount || !hasEnoughBalance) return@Button
                            isLoading = true
                            scope.launch {
                                try {
                                    val success = onConfirmTestRedemption(selectedBrand, amountPaise)
                                    if (success) {
                                        val prefix = when(selectedBrand) {
                                            "AMAZON" -> "AMZN"
                                            "FLIPKART" -> "FLIP"
                                            "SWIGGY" -> "SWIG"
                                            "ZOMATO" -> "ZOM"
                                            "BOOKMYSHOW" -> "BMS"
                                            "GOOGLEPLAY" -> "GPLAY"
                                            "PAYTM" -> "PAYTM"
                                            "STARBUCKS" -> "SBUX"
                                            else -> "W2E"
                                        }
                                        redeemedCodeDialog = "$prefix-${(1000..9999).random()}-${(100000..999999).random()}"
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Redemption error: ${e.message}", Toast.LENGTH_LONG).show()
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        enabled = isValidAmount && hasEnoughBalance && !isLoading,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isValidAmount && hasEnoughBalance) accentNeon else cardBackground,
                            contentColor = if (isValidAmount && hasEnoughBalance) darkBackground else textMuted,
                            disabledContainerColor = cardBackground.copy(alpha = 0.5f),
                            disabledContentColor = textMuted.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            if (isLoading) "PROCESSING VOUCHER..." else "REDEEM ₹$amountRupees WE VOUCHER",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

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

        redeemedCodeDialog?.let { code ->
            AlertDialog(
                onDismissRequest = { redeemedCodeDialog = null },
                title = { Text("🎉 VOUCHER GENERATED!", fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp) },
                text = {
                    Column {
                        Text("Your voucher code has been successfully generated and added to your wallet history!", color = textMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = darkBackground,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text(
                                code,
                                color = accentNeon,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                letterSpacing = 2.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(code))
                            Toast.makeText(context, "Voucher code copied!", Toast.LENGTH_SHORT).show()
                            redeemedCodeDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground)
                    ) {
                        Text("COPY VOUCHER CODE", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { redeemedCodeDialog = null }) {
                        Text("CLOSE", color = Color.White)
                    }
                },
                containerColor = cardBackground
            )
        }
    }
}

private fun formatCoins(paise: Long): String =
    "%.2f WE".format(Locale.US, paise / 100.0)
