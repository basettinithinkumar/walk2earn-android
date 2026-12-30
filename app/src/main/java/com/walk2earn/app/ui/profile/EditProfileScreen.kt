package com.walk2earn.app.ui.profile

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.UserProfileUpdateRequest
import com.walk2earn.app.data.UserRepository
import com.walk2earn.app.ui.BannerAd

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentNeon = Color(0xFF00E6A1)
private val accentGold = Color(0xFFE5C158)
private val textMuted = Color(0xFF94A0B2)
private val accentRed = Color(0xFFFF5A60)

@Composable
fun EditProfileScreen(
    userRepository: UserRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(userRepository.getUserName() ?: "") }
    var gender by remember { mutableStateOf(userRepository.getGender()) }
    var age by remember { mutableStateOf(userRepository.getAge()) }
    var dob by remember { mutableStateOf(userRepository.getDob()) }
    var height by remember { mutableStateOf(userRepository.getHeight()) }
    var weight by remember { mutableStateOf(userRepository.getWeight()) }

    var isEditable by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isFetching by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Fetch latest profile from server on open
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val userId = userRepository.getUserId()
                if (userId != null) {
                    val profile = withContext(Dispatchers.IO) {
                        ApiClient.api.getUserProfile(userId)
                    }
                    name = profile.full_name ?: name
                    gender = profile.gender ?: gender
                    age = profile.age?.toString() ?: age
                    dob = profile.date_of_birth ?: dob
                    height = profile.height_cm?.toString() ?: height
                    weight = profile.weight_kg?.toString() ?: weight

                    userRepository.saveProfileDetails(
                        name,
                        gender,
                        profile.age,
                        profile.date_of_birth,
                        profile.height_cm,
                        profile.weight_kg
                    )
                }
            } catch (e: Exception) {
                // Fallback to local repo data if offline
            } finally {
                isFetching = false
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
                        .padding(bottom = 60.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(Modifier.height(24.dp))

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
                            Text("← BACK", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        if (!isEditable && !isFetching) {
                            Button(
                                onClick = { isEditable = true },
                                colors = ButtonDefaults.buttonColors(containerColor = accentNeon, contentColor = darkBackground),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("EDIT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text(
                        "USER PROFILE",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (isFetching) "LOADING PROFILE..." else if (isEditable) "EDITING PERSONAL DETAILS" else "VIEWING PERSONAL DETAILS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isEditable) accentNeon else accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    if (isFetching) {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = accentNeon)
                        }
                    } else {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("FULL NAME", letterSpacing = 1.sp, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = isEditable,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentNeon,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.White,
                                disabledBorderColor = Color.White.copy(alpha = 0.1f),
                                disabledLabelColor = textMuted,
                                cursorColor = accentNeon,
                                focusedContainerColor = cardBackground,
                                unfocusedContainerColor = cardBackground,
                                disabledContainerColor = cardBackground,
                                focusedLabelColor = accentNeon,
                                unfocusedLabelColor = textMuted
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = gender,
                            onValueChange = { gender = it },
                            label = { Text("GENDER (M/F/O)", letterSpacing = 1.sp, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = isEditable,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentNeon,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.White,
                                disabledBorderColor = Color.White.copy(alpha = 0.1f),
                                disabledLabelColor = textMuted,
                                cursorColor = accentNeon,
                                focusedContainerColor = cardBackground,
                                unfocusedContainerColor = cardBackground,
                                disabledContainerColor = cardBackground,
                                focusedLabelColor = accentNeon,
                                unfocusedLabelColor = textMuted
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it },
                            label = { Text("AGE", letterSpacing = 1.sp, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = isEditable,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentNeon,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.White,
                                disabledBorderColor = Color.White.copy(alpha = 0.1f),
                                disabledLabelColor = textMuted,
                                cursorColor = accentNeon,
                                focusedContainerColor = cardBackground,
                                unfocusedContainerColor = cardBackground,
                                disabledContainerColor = cardBackground,
                                focusedLabelColor = accentNeon,
                                unfocusedLabelColor = textMuted
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = { Text("DATE OF BIRTH (DD-MM-YYYY)", letterSpacing = 1.sp, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = isEditable,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentNeon,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.White,
                                disabledBorderColor = Color.White.copy(alpha = 0.1f),
                                disabledLabelColor = textMuted,
                                cursorColor = accentNeon,
                                focusedContainerColor = cardBackground,
                                unfocusedContainerColor = cardBackground,
                                disabledContainerColor = cardBackground,
                                focusedLabelColor = accentNeon,
                                unfocusedLabelColor = textMuted
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it },
                            label = { Text("HEIGHT (CM)", letterSpacing = 1.sp, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = isEditable,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentNeon,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.White,
                                disabledBorderColor = Color.White.copy(alpha = 0.1f),
                                disabledLabelColor = textMuted,
                                cursorColor = accentNeon,
                                focusedContainerColor = cardBackground,
                                unfocusedContainerColor = cardBackground,
                                disabledContainerColor = cardBackground,
                                focusedLabelColor = accentNeon,
                                unfocusedLabelColor = textMuted
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("WEIGHT (KG)", letterSpacing = 1.sp, fontSize = 12.sp) },
                            singleLine = true,
                            enabled = isEditable,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentNeon,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.White,
                                disabledBorderColor = Color.White.copy(alpha = 0.1f),
                                disabledLabelColor = textMuted,
                                cursorColor = accentNeon,
                                focusedContainerColor = cardBackground,
                                unfocusedContainerColor = cardBackground,
                                disabledContainerColor = cardBackground,
                                focusedLabelColor = accentNeon,
                                unfocusedLabelColor = textMuted
                            )
                        )

                        Spacer(Modifier.height(24.dp))

                        errorMessage?.let { error ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = error,
                                    color = accentRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        if (isEditable) {
                            Button(
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    scope.launch {
                                        try {
                                            val userId = userRepository.getUserId() ?: throw Exception("Not logged in")
                                            val ageInt = age.toIntOrNull()
                                            val heightFloat = height.toFloatOrNull()
                                            val weightFloat = weight.toFloatOrNull()

                                            val req = UserProfileUpdateRequest(
                                                full_name = name.takeIf { it.isNotBlank() },
                                                gender = gender.takeIf { it.isNotBlank() },
                                                age = ageInt,
                                                date_of_birth = dob.takeIf { it.isNotBlank() },
                                                height_cm = heightFloat,
                                                weight_kg = weightFloat
                                            )
                                            ApiClient.api.updateProfile(userId, req)
                                            userRepository.saveProfileDetails(
                                                name.trim(),
                                                gender.trim(),
                                                ageInt,
                                                dob.trim(),
                                                heightFloat,
                                                weightFloat
                                            )
                                            
                                            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                                            isEditable = false
                                        } catch (e: Exception) {
                                            errorMessage = "Failed to update profile: ${e.localizedMessage ?: e.message}"
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                },
                                enabled = name.isNotBlank() && !isLoading,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentNeon,
                                    contentColor = darkBackground,
                                    disabledContainerColor = cardBackground
                                )
                            ) {
                                Text(if (isLoading) "SAVING..." else "SAVE CHANGES", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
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
