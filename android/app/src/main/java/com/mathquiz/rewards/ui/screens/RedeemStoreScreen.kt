package com.mathquiz.rewards.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.data.model.RedeemTierDto
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemStoreScreen(
    uiState: AppUiState,
    onSubmitRedeem: (Int, String, () -> Unit) -> Unit,
    onDismissSuccessPopup: () -> Unit,
    onBack: () -> Unit
) {
    val user = uiState.user ?: return
    var showInsufficientDialog by remember { mutableStateOf(false) }
    var selectedTier by remember { mutableStateOf<RedeemTierDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Redeem Store", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(VectorIcons.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Surface(
                        color = CoinGoldLight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = VectorIcons.Coin,
                                contentDescription = null,
                                tint = CoinGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${user.coins}",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF92400E)
                            )
                        }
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
                .padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = VectorIcons.PlayStore,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Google Play Redeem Codes",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Select a pack below to redeem your coins.",
                            color = Color(0xFFD1FAE5),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (uiState.tiers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No redeem packs available right now.", color = SlateMuted)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.tiers, key = { it.id }) { tier ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandCard),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "₹${tier.amountInr} Play Store Code",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = SlateText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = VectorIcons.Coin,
                                            contentDescription = null,
                                            tint = CoinGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${tier.coinsRequired} Coins",
                                            color = SlateMuted,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (user.coins < tier.coinsRequired) {
                                            showInsufficientDialog = true
                                        } else {
                                            selectedTier = tier
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldGreen
                                    )
                                ) {
                                    Text(tier.buttonText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInsufficientDialog) {
        AlertDialog(
            onDismissRequest = { showInsufficientDialog = false },
            title = { Text("Insufficient Coins", fontWeight = FontWeight.Bold) },
            text = {
                Text("Insufficient Coins! Earn more coins to redeem this pack.")
            },
            confirmButton = {
                Button(onClick = { showInsufficientDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    selectedTier?.let { tier ->
        var emailInput by remember(tier.id) { mutableStateOf(user.defaultRedeemEmail) }
        val isEmailValid = remember(emailInput) {
            android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput.trim()).matches()
        }

        AlertDialog(
            onDismissRequest = { selectedTier = null },
            title = {
                Text("Confirm Redemption (₹${tier.amountInr})", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "This will deduct ${tier.coinsRequired} Coins from your balance.",
                        fontWeight = FontWeight.SemiBold,
                        color = SlateText,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Redeem Email ID") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Your Redeem Code will be sent to this Email ID. You can keep this email or edit it below before submitting.",
                        color = SlateMuted,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitRedeem(tier.id, emailInput) {
                            selectedTier = null
                        }
                    },
                    enabled = isEmailValid && !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Submit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTier = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    uiState.redeemSuccessPopupMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = onDismissSuccessPopup,
            title = {
                Text(
                    text = "Request Submitted!",
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldGreen
                )
            },
            text = {
                Text(msg, fontSize = 14.sp, color = SlateText)
            },
            confirmButton = {
                Button(
                    onClick = onDismissSuccessPopup,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
