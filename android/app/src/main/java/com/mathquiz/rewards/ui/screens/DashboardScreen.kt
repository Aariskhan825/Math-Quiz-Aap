package com.mathquiz.rewards.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.ui.components.BannerAdSlot
import com.mathquiz.rewards.ui.components.SupportDialog
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState

@Composable
fun DashboardScreen(
    uiState: AppUiState,
    onStartNormalQuiz: () -> Unit,
    onStartDoubleQuiz: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenRedeemStore: () -> Unit
) {
    val user = uiState.user ?: return
    val settings = uiState.settings
    var showSupport by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSurface)
    ) {
        // Top Header Bar
        Surface(
            color = BrandCard,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "@${user.username}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = SlateText
                        )
                        Text(
                            text = user.fullName,
                            fontSize = 12.sp,
                            color = SlateMuted
                        )
                    }

                    // Live Coin Balance Pill
                    Surface(
                        color = CoinGoldLight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable { onOpenRedeemStore() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = VectorIcons.Coin,
                                contentDescription = "Coins",
                                tint = CoinGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${user.coins}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Header Action Icons: Leaderboard, Transaction History, Profile, Customer Support
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HeaderNavChip(
                        icon = VectorIcons.Trophy,
                        label = "Leaderboard",
                        onClick = onOpenLeaderboard
                    )
                    HeaderNavChip(
                        icon = VectorIcons.History,
                        label = "History",
                        onClick = onOpenHistory
                    )
                    HeaderNavChip(
                        icon = VectorIcons.User,
                        label = "Profile",
                        onClick = onOpenProfile
                    )
                    HeaderNavChip(
                        icon = VectorIcons.Support,
                        label = "Support",
                        onClick = { showSupport = true }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Prominent Play Store Redeem Store Card
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenRedeemStore() },
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF059669), Color(0xFF10B981))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = VectorIcons.PlayStore,
                                    contentDescription = "Redeem Store",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Redeem Store",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "Play Store Gift Codes • ${uiState.tiers.size} Packs",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Redeem",
                                color = Color(0xFF065F46),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Choose Quiz Mode",
                style = MaterialTheme.typography.titleLarge
            )

            // Mode 1: Normal Math Quiz
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Normal Math Quiz",
                            style = MaterialTheme.typography.titleLarge,
                            color = SlateText
                        )
                        Surface(
                            color = EmeraldLight,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "+${settings.normalCoinReward} Coins / Answer",
                                color = Color(0xFF065F46),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Practice +, −, ×, and ÷ questions with standard rewards and light ad breaks every ${settings.normalAdInterval} questions.",
                        color = SlateMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onStartNormalQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                    ) {
                        Text("Play Normal Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Mode 2: Double Coin Earning (2x)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Double Coin Earning (2x)",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Surface(
                            color = CoinGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "+${settings.normalCoinReward * 2} Coins (2x)",
                                color = Color(0xFF451A03),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Earn 2x coins on every correct answer! Triggers ${settings.doubleAdCount} rewarded ad(s) every ${settings.doubleAdInterval} question(s).",
                        color = Color(0xFFC7D2FE),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onStartDoubleQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoinGold,
                            contentColor = Color(0xFF451A03)
                        )
                    ) {
                        Text("Play 2x Double Mode", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // Quick Referral Summary
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProfile() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Invite & Earn Bonus Coins", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Your Code: ${user.promoCode} • Share in Profile",
                            color = BrandIndigo,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                    Text("View →", color = SlateMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        BannerAdSlot(
            adsEnabled = settings.adsEnabled,
            admobBannerUnitId = settings.admobBannerUnitId,
            bannerScript = settings.bannerAdScript,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }

    if (showSupport) {
        SupportDialog(
            settings = settings,
            onDismiss = { showSupport = false }
        )
    }
}

@Composable
private fun HeaderNavChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF1F5F9)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BrandIndigo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SlateText
            )
        }
    }
}
