package com.walk2earn.app.ui.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.walk2earn.app.ui.BannerAd
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.BankDetailsRequest
import com.walk2earn.app.data.UserRepository

// CRED-like Design System Colors
private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val textMuted = Color(0xFF94A0B2)

@Composable
fun BankDetailsScreen(
    userRepository: UserRepository,
    onBack: () -> Unit
) {
    var accountName by remember { mutableStateOf(userRepository.getBankAccountName() ?: "") }
    var accountNumber by remember { mutableStateOf(userRepository.getBankAccount() ?: "") }
    var confirmAccountNumber by remember { mutableStateOf(userRepository.getBankAccount() ?: "") }
    var ifscCode by remember { mutableStateOf(userRepository.getBankIfsc() ?: "") }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    
    val passwordsMatch = accountNumber == confirmAccountNumber
    val isFormValid = accountName.isNotBlank() && accountNumber.isNotBlank() && ifscCode.isNotBlank() && passwordsMatch

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(Modifier.height(24.dp))
                
                OutlinedButton(
                    onClick = onBack,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("← BACK", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Spacer(Modifier.height(32.dp))
                Text(
                    "BANK DETAILS", 
                    fontSize = 32.sp, 
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "FOR SECURE WALLET WITHDRAWALS", 
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentNeon,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(40.dp))
                
                CustomTextField(value = accountName, onValueChange = { accountName = it.uppercase() }, label = "ACCOUNT HOLDER NAME")
                Spacer(Modifier.height(16.dp))
                
                CustomTextField(value = accountNumber, onValueChange = { accountNumber = it }, label = "ACCOUNT NUMBER", isPassword = true, keyboardType = KeyboardType.Number)
                Spacer(Modifier.height(16.dp))
                
                CustomTextField(value = confirmAccountNumber, onValueChange = { confirmAccountNumber = it }, label = "CONFIRM ACCOUNT NUMBER", keyboardType = KeyboardType.Number)
                if (accountNumber.isNotEmpty() && confirmAccountNumber.isNotEmpty() && !passwordsMatch) {
                    Text("Account numbers do not match", color = Color.Red, fontSize = 10.sp, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                }
                
                Spacer(Modifier.height(16.dp))
                CustomTextField(value = ifscCode, onValueChange = { ifscCode = it.replace(" ", "").uppercase() }, label = "IFSC CODE")

                Spacer(Modifier.height(40.dp))
                
                if (errorMessage != null) {
                    Text(errorMessage!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))
                }

                Button(
                    onClick = {
                        isLoading = true
                        errorMessage = null
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val userId = userRepository.getUserId() ?: throw Exception("User not logged in")
                                val req = BankDetailsRequest(accountNumber, ifscCode, accountName)
                                ApiClient.api.updateBankDetails(userId, req)
                                userRepository.saveBankDetails(accountNumber, ifscCode, accountName)
                                CoroutineScope(Dispatchers.Main).launch { 
                                    Toast.makeText(context, "Bank details securely saved!", Toast.LENGTH_SHORT).show()
                                    onBack() 
                                }
                            } catch (e: Exception) {
                                errorMessage = "Failed to update: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = isFormValid && !isLoading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFormValid) accentNeon else cardBackground,
                        contentColor = if (isFormValid) darkBackground else textMuted,
                        disabledContainerColor = cardBackground.copy(alpha = 0.5f)
                    )
                ) {
                    Text(if (isLoading) "SAVING..." else "SECURELY SAVE DETAILS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                Spacer(Modifier.height(8.dp))
                BannerAd()
            }
        }
    }
}

@Composable
private fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, letterSpacing = 1.sp, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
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
}
