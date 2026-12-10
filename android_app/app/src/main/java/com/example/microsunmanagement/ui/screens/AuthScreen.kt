package com.example.microsunmanagement.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AppViewModel,
    onLoginSuccess: () -> Unit,
    onSignUpSuccess: () -> Unit = onLoginSuccess,
    onAdminLoginSuccess: () -> Unit = onLoginSuccess
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var authMode by remember { mutableStateOf("SIGN_IN") } // "SIGN_IN", "SIGN_UP", "ADMIN"
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var farmSize by remember { mutableStateOf("") }
    var soilType by remember { mutableStateOf("") }
    var soilDropdownExpanded by remember { mutableStateOf(false) }
    var resetMessage by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val isLoading by viewModel.isLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()

    val soilOptions = listOf(
        "Red Loamy Soil",
        "Black Cotton Soil",
        "Alluvial Soil",
        "Clay Loam Soil",
        "Laterite Soil",
        "Sandy Loam Soil"
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // High-definition Banana Plantation Farm background image (bg.png)
        androidx.compose.foundation.Image(
            painter = painterResource(id = R.drawable.bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Top Left Header Logo
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🌿 ", fontSize = 18.sp)
            Text(
                text = "MICROSUN MANAGEMENT",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.sp
            )
        }

        // Centered Split Glassmorphism Login / Sign Up Card
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .verticalScroll(rememberScrollState())
                ) {
                    // Top Emerald Green Branding Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1B6B38))
                            .padding(vertical = 28.dp, horizontal = 24.dp)
                    ) {
                        // Soft decorative translucent circular overlay
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .align(Alignment.CenterEnd)
                                .offset(x = 30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        )

                        Column {
                            Text(
                                text = "MICROSUN",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "MANAGEMENT",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Banana Crop Agricultural System",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    // Bottom Frosted Glass Form Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE2E8F0).copy(alpha = 0.92f))
                            .padding(20.dp)
                    ) {
                        Column {
                            // 3-Way Segmented Mode Switcher

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFCBD5E1).copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(
                                        "SIGN_IN" to "Sign In",
                                        "SIGN_UP" to "Sign Up",
                                        "ADMIN" to "MASTER"
                                    ).forEach { (modeKey, modeTitle) ->
                                        val isSelected = (authMode == modeKey)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) Color(0xFF16532B) else Color.Transparent,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    authMode = modeKey
                                                    viewModel.clearAuthError()
                                                    email = ""
                                                    password = ""
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 9.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = modeTitle,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else if (modeKey == "ADMIN") Color(0xFF16532B) else Color(0xFF334155),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (authMode == "ADMIN") {
                                // ADMIN LOGIN FORM
                                Text(
                                    text = "MASTER LOG IN",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF0F172A),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                )

                                Text("Admin Email", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter admin email address", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFFF59E0B),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                Text("Security Key", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter master security key", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFFF59E0B),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                if (!authError.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFEE2E2),
                                        border = BorderStroke(1.dp, Color(0xFFF87171)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("⚠️", fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = authError ?: "",
                                                fontSize = 13.sp,
                                                color = Color(0xFFB91C1C),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        viewModel.signInAsAdmin(email, password) {
                                            onAdminLoginSuccess()
                                        }
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.Black, strokeWidth = 2.5.dp)
                                    } else {
                                        Text("MASTER LOG IN", fontSize = 14.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                                    }
                                }
                            } else if (authMode == "SIGN_UP") {
                                Text(
                                    text = "Join Our Network",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16532B)
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Field 1: Full Name
                                Text("Full Name", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter your full name", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                // Field 2: Email Address
                                Text("Email Address (Used for Login)", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter your email address", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                // Field 3: Mobile Number
                                Text("Mobile Number", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it; viewModel.clearAuthError() },
                                    placeholder = { Text("+91 98421 09876", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                // Field 4: Farm Size (Acres)
                                Text("Farm Size (Acres)", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = farmSize,
                                    onValueChange = { farmSize = it; viewModel.clearAuthError() },
                                    placeholder = { Text("E.g., 5.5", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                // Field 5: Soil Type Dropdown
                                Text("Soil Type", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier.fillMaxWidth().height(52.dp).clickable { soilDropdownExpanded = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (soilType.isNotEmpty()) soilType else "Select Soil",
                                                fontSize = 13.sp,
                                                color = if (soilType.isNotEmpty()) Color(0xFF0F172A) else Color(0xFF94A3B8)
                                            )
                                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = Color(0xFF16532B))
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = soilDropdownExpanded,
                                        onDismissRequest = { soilDropdownExpanded = false },
                                        modifier = Modifier.background(Color.White)
                                    ) {
                                        soilOptions.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option, color = Color(0xFF0F172A), fontSize = 13.sp) },
                                                onClick = {
                                                    soilType = option
                                                    soilDropdownExpanded = false
                                                    viewModel.clearAuthError()
                                                }
                                            )
                                        }
                                    }
                                }

                                // Field 6: Password
                                Text("Password", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter your password", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                if (!authError.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFEE2E2),
                                        border = BorderStroke(1.dp, Color(0xFFF87171)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("⚠️", fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = authError ?: "",
                                                fontSize = 13.sp,
                                                color = Color(0xFFB91C1C),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        viewModel.signUp(email, password, fullName, phone, farmSize, soilType) {
                                            onSignUpSuccess()
                                        }
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF1E293B), strokeWidth = 2.5.dp)
                                    } else {
                                        Text("Sign Up", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                    }
                                }
                            } else {
                                // SIGN IN FIELDS
                                Text(
                                    text = "Welcome Back",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16532B)
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text("Email Address", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter your email address", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                Text("Password", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it; viewModel.clearAuthError() },
                                    placeholder = { Text("Enter your password", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1B6B38),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                Text(
                                    text = "Forgot Password?",
                                    fontSize = 11.sp,
                                    color = Color(0xFF16532B),
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        viewModel.sendPasswordReset(email) { _, msg ->
                                            resetMessage = msg
                                            showResetDialog = true
                                        }
                                    }
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                if (!authError.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFEE2E2),
                                        border = BorderStroke(1.dp, Color(0xFFF87171)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("⚠️", fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = authError ?: "",
                                                fontSize = 13.sp,
                                                color = Color(0xFFB91C1C),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        viewModel.signIn(email, password) {
                                            onLoginSuccess()
                                        }
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF1E293B), strokeWidth = 2.5.dp)
                                    } else {
                                        Text("Sign In", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Password Reset Feedback Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Password Reset", fontWeight = FontWeight.Bold) },
                text = { Text(resetMessage ?: "") },
                confirmButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("OK", color = Color(0xFF1B6B38), fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White
            )
        }
    }
}
