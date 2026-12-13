package com.mathquiz.rewards.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.ui.components.PasswordTextField
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: AppUiState,
    onUpdateProfile: (String, String) -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val user = uiState.user ?: return
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var fullName by remember(user.fullName) { mutableStateOf(user.fullName) }
    var defaultEmail by remember(user.defaultRedeemEmail) { mutableStateOf(user.defaultRedeemEmail) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Promo Code", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(VectorIcons.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = BrandSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Share this Promo Code Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandIndigo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Share this Promo Code",
                        color = Color(0xFFE0E7FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = user.promoCode,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(user.promoCode))
                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = BrandIndigo
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = VectorIcons.Copy,
                                contentDescription = "Copy",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Copy", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Friends get +${uiState.settings.referralNewUserBonus} Coins & you earn +${uiState.settings.referralReferrerBonus} Coins when they sign up!",
                        color = Color(0xFFC7D2FE),
                        fontSize = 12.sp
                    )
                }
            }

            // Account Details Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Account Details", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Username: @${user.username}",
                        color = SlateMuted,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = defaultEmail,
                        onValueChange = { defaultEmail = it },
                        label = { Text("Default Redeem Email Address") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onUpdateProfile(fullName, defaultEmail) },
                        enabled = !uiState.isLoading && fullName.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                    ) {
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Change Password Section (with Vector Eye/EyeOff toggles)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Change Password", style = MaterialTheme.typography.titleMedium)

                    PasswordTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = "Current Password"
                    )

                    PasswordTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = "New Password"
                    )

                    Button(
                        onClick = {
                            onChangePassword(currentPassword, newPassword) {
                                currentPassword = ""
                                newPassword = ""
                            }
                        },
                        enabled = !uiState.isLoading && currentPassword.isNotBlank() && newPassword.length >= 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateText)
                    ) {
                        Text("Update Password", fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseRed)
            ) {
                Text("Log Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}
