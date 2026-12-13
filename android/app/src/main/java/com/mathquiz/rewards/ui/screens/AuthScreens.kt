package com.mathquiz.rewards.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.ui.components.PasswordTextField
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState

@Composable
fun LoginScreen(
    uiState: AppUiState,
    onLogin: (String, String) -> Unit,
    onNavigateSignup: () -> Unit,
    onNavigateAdminLogin: () -> Unit,
    onUpdateServerUrl: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showServerDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSurface)
            .padding(20.dp)
    ) {
        IconButton(
            onClick = { showServerDialog = true },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = VectorIcons.Settings,
                contentDescription = "Server Settings",
                tint = SlateMuted
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = BrandIndigo.copy(alpha = 0.12f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(
                    imageVector = VectorIcons.Coin,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(40.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Math Quiz & Rewards",
                style = MaterialTheme.typography.headlineMedium,
                color = SlateText
            )
            Text(
                text = "Solve math puzzles. Earn coins. Redeem rewards.",
                color = SlateMuted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Sign In",
                        style = MaterialTheme.typography.titleLarge
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    PasswordTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password"
                    )

                    Button(
                        onClick = { onLogin(username, password) },
                        enabled = !uiState.isLoading && username.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text("Login", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("New here?", color = SlateMuted, fontSize = 14.sp)
                        TextButton(onClick = onNavigateSignup) {
                            Text("Create Account", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            TextButton(onClick = onNavigateAdminLogin) {
                Icon(
                    imageVector = VectorIcons.Shield,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Admin Login", color = SlateMuted, fontSize = 13.sp)
            }
        }
    }

    if (showServerDialog) {
        var urlDraft by remember(uiState.serverUrl) { mutableStateOf(uiState.serverUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Backend Server URL", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Use http://10.0.2.2:3000/ on Android Emulator, or http://127.0.0.1:3000/ when running on the same phone with Termux.",
                        fontSize = 12.sp,
                        color = SlateMuted
                    )
                    OutlinedTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it },
                        label = { Text("Server URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateServerUrl(urlDraft)
                    showServerDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SignupScreen(
    uiState: AppUiState,
    onUsernameChanged: (String) -> Unit,
    onSignup: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSurface)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onBackToLogin) {
            Icon(VectorIcons.ArrowBack, contentDescription = "Back", tint = SlateText)
        }

        Spacer(Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Create Account", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Join Math Quiz & Rewards and get your personal promo code.",
                    color = SlateMuted,
                    fontSize = 13.sp
                )

                // 1. Full Name (Required)
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. Username (Required + Real-time availability indicator)
                Column {
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            onUsernameChanged(it)
                        },
                        label = { Text("Username *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        isError = uiState.usernameCheck.available == false,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val check = uiState.usernameCheck
                    if (check.checking) {
                        Text(
                            text = "Checking username availability...",
                            color = SlateMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    } else if (check.message.isNotBlank()) {
                        Text(
                            text = check.message,
                            color = if (check.available == true) EmeraldGreen else RoseRed,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }

                // 3. Password (Required + Vector Eye/EyeOff toggle)
                PasswordTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password *"
                )

                // 4. Referral / Promo Code (Optional - placed at the very bottom)
                OutlinedTextField(
                    value = referralCode,
                    onValueChange = { referralCode = it.uppercase() },
                    label = { Text("Referral / Promo Code (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                val canSubmit = !uiState.isLoading &&
                    fullName.isNotBlank() &&
                    username.isNotBlank() &&
                    password.length >= 4 &&
                    uiState.usernameCheck.available != false

                Button(
                    onClick = { onSignup(fullName, username, password, referralCode) },
                    enabled = canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLoginScreen(
    uiState: AppUiState,
    onAdminLogin: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSurface)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onBack) {
            Icon(VectorIcons.ArrowBack, contentDescription = "Back", tint = SlateText)
        }

        Spacer(Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = VectorIcons.Shield,
                        contentDescription = null,
                        tint = BrandIndigo,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Admin Control Room", style = MaterialTheme.typography.titleLarge)
                }

                Text(
                    text = "Sign in with your administrator credentials.",
                    color = SlateMuted,
                    fontSize = 13.sp
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Admin Username") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                PasswordTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Admin Password"
                )

                Button(
                    onClick = { onAdminLogin(username, password) },
                    enabled = !uiState.isLoading && username.isNotBlank() && password.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateText)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Enter Admin Panel", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
