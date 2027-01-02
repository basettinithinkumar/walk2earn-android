package com.walk2earn.app.ui.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import retrofit2.HttpException
import org.json.JSONObject
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.AuthRequest
import com.walk2earn.app.api.ForgotPasswordRequest
import com.walk2earn.app.api.ResetPasswordRequest
import com.walk2earn.app.api.VerifyOtpRequest
import com.walk2earn.app.data.UserRepository
import kotlinx.coroutines.delay

// CRED-like Design System Colors
private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)

enum class AuthScreen { LOGIN, SIGNUP, FORGOT_PASSWORD }

@Composable
fun AuthNavigation(
    userRepository: UserRepository? = null,
    onAuthSuccess: (isNewAccount: Boolean, email: String, pass: String, name: String, gender: String?, age: Int?, dob: String?, height: Float?, weight: Float?, referralCode: String?) -> Unit
) {
    var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }

    when (currentScreen) {
        AuthScreen.LOGIN -> LoginScreen(
            onLoginSuccess = { email, pass -> onAuthSuccess(false, email, pass, "", null, null, null, null, null, null) },
            onNavigateSignUp = { currentScreen = AuthScreen.SIGNUP },
            onNavigateForgotPassword = { currentScreen = AuthScreen.FORGOT_PASSWORD }
        )
        AuthScreen.SIGNUP -> SignUpScreen(
            userRepository = userRepository,
            onSignUpSuccess = { email, pass, name, gender, age, dob, height, weight, refCode -> onAuthSuccess(true, email, pass, name, gender, age, dob, height, weight, refCode) },
            onNavigateLogin = { currentScreen = AuthScreen.LOGIN }
        )
        AuthScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(
            onResetRequested = { currentScreen = AuthScreen.LOGIN },
            onNavigateLogin = { currentScreen = AuthScreen.LOGIN }
        )
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String, String) -> Unit,
    onNavigateSignUp: () -> Unit,
    onNavigateForgotPassword: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthContainer(title = "WELCOME BACK", subtitle = "LOG IN TO YOUR ACCOUNT") {
        CustomTextField(
            value = email,
            onValueChange = { email = it },
            label = "EMAIL",
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(16.dp))
        CustomTextField(
            value = password,
            onValueChange = { password = it },
            label = "PASSWORD",
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
        
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onNavigateForgotPassword) {
                Text("FORGOT PASSWORD?", color = textMuted, fontSize = 12.sp, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(32.dp))

        PrimaryButton(text = "LOG IN", onClick = { onLoginSuccess(email, password) }, enabled = email.isNotBlank() && password.isNotBlank())

        Spacer(Modifier.height(24.dp))

        TextButton(onClick = onNavigateSignUp) {
            Text("NEW HERE? CREATE AN ACCOUNT", color = accentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun SignUpScreen(
    userRepository: UserRepository? = null,
    onSignUpSuccess: (String, String, String, String?, Int?, String?, Float?, Float?, String?) -> Unit,
    onNavigateLogin: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    val initialReferralCode = remember { userRepository?.getPendingReferralCode() ?: "" }
    var referralCode by remember { mutableStateOf(initialReferralCode) }

    var step by remember { mutableStateOf(1) } // 1: Details form, 2: 6-digit OTP verification
    var otpCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }

    fun validateEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        return email.matches(emailRegex)
    }

    AuthContainer(title = "JOIN WALK2EARN", subtitle = if (step == 1) "START EARNING REWARDS TODAY" else "ENTER 6-DIGIT VERIFICATION CODE") {
        if (errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1215))
            ) {
                Text(
                    text = "⚠️ $errorMessage",
                    color = Color(0xFFFF5A60),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        if (successMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F382B))
            ) {
                Text(
                    text = "✅ $successMessage",
                    color = Color(0xFF00E6A1),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        if (step == 1) {
            CustomTextField(
                value = name,
                onValueChange = { name = it; errorMessage = null },
                label = "FULL NAME"
            )
            Spacer(Modifier.height(16.dp))
            CustomTextField(
                value = email,
                onValueChange = { 
                    email = it
                    errorMessage = null
                    emailError = if (email.isNotEmpty() && !validateEmail(email)) "Invalid email format" else null
                },
                label = "EMAIL",
                keyboardType = KeyboardType.Email
            )
            if (emailError != null) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    Text(emailError!!, color = Color.Red, fontSize = 10.sp, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            CustomTextField(
                value = password,
                onValueChange = { password = it; errorMessage = null },
                label = "PASSWORD",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )
            
            Spacer(Modifier.height(16.dp))
            
            Text("OPTIONAL HEALTH PROFILE", color = accentNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            CustomTextField(value = gender, onValueChange = { gender = it }, label = "GENDER (M/F/O)")
            Spacer(Modifier.height(8.dp))
            CustomTextField(value = age, onValueChange = { age = it }, label = "AGE", keyboardType = KeyboardType.Number)
            Spacer(Modifier.height(8.dp))
            CustomTextField(value = dob, onValueChange = { dob = it }, label = "DATE OF BIRTH (DD-MM-YYYY)")
            Spacer(Modifier.height(8.dp))
            CustomTextField(value = height, onValueChange = { height = it }, label = "HEIGHT (CM)", keyboardType = KeyboardType.Number)
            Spacer(Modifier.height(8.dp))
            CustomTextField(value = weight, onValueChange = { weight = it }, label = "WEIGHT (KG)", keyboardType = KeyboardType.Number)
            Spacer(Modifier.height(8.dp))
            CustomTextField(value = referralCode, onValueChange = { referralCode = it }, label = "REFERRAL CODE (OPTIONAL)", imeAction = ImeAction.Done)

            Spacer(Modifier.height(40.dp))

            PrimaryButton(
                text = if (isLoading) "CREATING ACCOUNT..." else "CREATE ACCOUNT", 
                onClick = {
                    isLoading = true
                    errorMessage = null
                    successMessage = null
                    scope.launch {
                        try {
                            val request = AuthRequest(
                                email = email.trim(),
                                password = password,
                                full_name = name.trim(),
                                gender = gender.takeIf { it.isNotBlank() },
                                age = age.toIntOrNull(),
                                date_of_birth = dob.takeIf { it.isNotBlank() },
                                height_cm = height.toFloatOrNull(),
                                weight_kg = weight.toFloatOrNull(),
                                referral_code = referralCode.takeIf { it.isNotBlank() }
                            )
                            val res = ApiClient.api.signup(request)
                            successMessage = res.message
                            step = 2
                        } catch (e: HttpException) {
                            val errorBody = e.response()?.errorBody()?.string()
                            var msg = "Signup failed"
                            if (errorBody != null && errorBody.contains("detail")) {
                                try {
                                    val json = JSONObject(errorBody)
                                    msg = json.getString("detail")
                                } catch (_: Exception) {}
                            }
                            errorMessage = msg
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Network error"
                        } finally {
                            isLoading = false
                        }
                    }
                }, 
                enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && emailError == null && !isLoading
            )
        } else {
            CustomTextField(
                value = otpCode,
                onValueChange = { otpCode = it; errorMessage = null },
                label = "6-DIGIT VERIFICATION CODE",
                keyboardType = KeyboardType.Number
            )

            Spacer(Modifier.height(32.dp))

            PrimaryButton(
                text = if (isLoading) "VERIFYING..." else "VERIFY & LOG IN",
                onClick = {
                    isLoading = true
                    errorMessage = null
                    successMessage = null
                    scope.launch {
                        try {
                            val res = ApiClient.api.verifySignupOtp(VerifyOtpRequest(email = email.trim(), otp_code = otpCode.trim()))
                            successMessage = "Account verified! Logging you in..."
                            delay(1000)
                            onSignUpSuccess(
                                email.trim(),
                                password,
                                name.trim(),
                                gender.takeIf { it.isNotBlank() },
                                age.toIntOrNull(),
                                dob.takeIf { it.isNotBlank() },
                                height.toFloatOrNull(),
                                weight.toFloatOrNull(),
                                referralCode.takeIf { it.isNotBlank() }
                            )
                        } catch (e: HttpException) {
                            val errorBody = e.response()?.errorBody()?.string()
                            var msg = "Verification failed"
                            if (errorBody != null && errorBody.contains("detail")) {
                                try {
                                    val json = JSONObject(errorBody)
                                    msg = json.getString("detail")
                                } catch (_: Exception) {}
                            }
                            errorMessage = msg
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Network error"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = otpCode.isNotBlank() && !isLoading
            )

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    successMessage = null
                    scope.launch {
                        try {
                            val request = AuthRequest(
                                email = email.trim(),
                                password = password,
                                full_name = name.trim(),
                                gender = gender.takeIf { it.isNotBlank() },
                                age = age.toIntOrNull(),
                                date_of_birth = dob.takeIf { it.isNotBlank() },
                                height_cm = height.toFloatOrNull(),
                                weight_kg = weight.toFloatOrNull(),
                                referral_code = referralCode.takeIf { it.isNotBlank() }
                            )
                            val res = ApiClient.api.signup(request)
                            successMessage = "New 6-digit verification code sent to ${email.trim()}!"
                        } catch (e: Exception) {
                            errorMessage = "Failed to resend code: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading
            ) {
                Text("RESEND CODE", color = accentNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(24.dp))

        TextButton(onClick = onNavigateLogin) {
            Text("ALREADY HAVE AN ACCOUNT? LOG IN", color = accentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onResetRequested: () -> Unit,
    onNavigateLogin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(1) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val isValidEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    AuthContainer(title = "RESET PASSWORD", subtitle = if (step == 1) "ENTER YOUR REGISTERED EMAIL" else "ENTER CODE & NEW PASSWORD") {
        if (errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1215))
            ) {
                Text(
                    text = "⚠️ $errorMessage",
                    color = Color(0xFFFF5A60),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        if (successMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F382B))
            ) {
                Text(
                    text = "✅ $successMessage",
                    color = Color(0xFF00E6A1),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        if (step == 1) {
            CustomTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                },
                label = "EMAIL ADDRESS",
                keyboardType = KeyboardType.Email
            )

            if (email.isNotBlank() && !isValidEmail) {
                Spacer(Modifier.height(4.dp))
                Text("Please enter a valid email address", color = Color.Red, fontSize = 11.sp)
            }

            Spacer(Modifier.height(32.dp))

            PrimaryButton(
                text = if (isLoading) "SENDING CODE..." else "SEND RESET CODE",
                onClick = {
                    isLoading = true
                    errorMessage = null
                    successMessage = null
                    scope.launch {
                        try {
                            val res = ApiClient.api.forgotPassword(ForgotPasswordRequest(email.trim()))
                            val msg = res["message"] ?: "Reset code sent to your email address!"
                            successMessage = msg
                            step = 2
                        } catch (e: HttpException) {
                            val errorBody = e.response()?.errorBody()?.string()
                            var msg = "Failed to send reset code"
                            if (errorBody != null && errorBody.contains("detail")) {
                                try {
                                    val json = JSONObject(errorBody)
                                    msg = json.getString("detail")
                                } catch (_: Exception) {}
                            }
                            errorMessage = msg
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Network error"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = isValidEmail && !isLoading
            )
        } else {
            CustomTextField(
                value = token,
                onValueChange = {
                    token = it
                    errorMessage = null
                },
                label = "6-DIGIT RESET CODE",
                keyboardType = KeyboardType.Number
            )
            Spacer(Modifier.height(16.dp))
            CustomTextField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    errorMessage = null
                },
                label = "NEW PASSWORD",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )

            Spacer(Modifier.height(32.dp))

            PrimaryButton(
                text = if (isLoading) "RESETTING..." else "UPDATE PASSWORD",
                onClick = {
                    isLoading = true
                    errorMessage = null
                    successMessage = null
                    scope.launch {
                        try {
                            val res = ApiClient.api.resetPassword(ResetPasswordRequest(email.trim(), token.trim(), newPassword))
                            successMessage = "Password successfully reset! Returning to Login..."
                            delay(1500)
                            onNavigateLogin()
                        } catch (e: HttpException) {
                            val errorBody = e.response()?.errorBody()?.string()
                            var msg = "Reset failed"
                            if (errorBody != null && errorBody.contains("detail")) {
                                try {
                                    val json = JSONObject(errorBody)
                                    msg = json.getString("detail")
                                } catch (_: Exception) {}
                            }
                            errorMessage = msg
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Network error"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = token.isNotBlank() && newPassword.isNotBlank() && !isLoading
            )
        }

        Spacer(Modifier.height(24.dp))

        TextButton(onClick = onNavigateLogin) {
            Text("← BACK TO LOG IN", color = textMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun AuthContainer(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(Modifier.height(20.dp))
                    // Glow logo placeholder
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .shadow(16.dp, CircleShape, spotColor = accentNeon, ambientColor = accentNeon)
                            .clip(CircleShape)
                            .background(cardBackground)
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("W2E", color = accentNeon, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 2.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    content()

                    Spacer(Modifier.height(40.dp))
                }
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
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, letterSpacing = 1.sp, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
            if (isPassword) {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(
                        text = if (passwordVisible) "HIDE" else "SHOW",
                        color = accentNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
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

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) accentNeon else cardBackground,
            contentColor = if (enabled) darkBackground else textMuted,
            disabledContainerColor = cardBackground.copy(alpha = 0.5f),
            disabledContentColor = textMuted.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}