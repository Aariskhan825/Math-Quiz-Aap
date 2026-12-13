package com.mathquiz.rewards.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.data.model.AppSettingsDto
import com.mathquiz.rewards.data.model.RedeemTierDto
import com.mathquiz.rewards.data.model.RedemptionRequestDto
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState

private data class EditableTierRow(
    val coinsRequired: String,
    val amountInr: String,
    val buttonText: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    uiState: AppUiState,
    onRefresh: () -> Unit,
    onSaveTiers: (List<RedeemTierDto>) -> Unit,
    onSaveSettings: (AppSettingsDto) -> Unit,
    onApproveRedemption: (Int) -> Unit,
    onRejectRedemption: (Int) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Requests", "Redeem Table", "Rewards & Ads", "Support")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Control Room", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Users: ${uiState.admin.stats.totalUsers} • Pending: ${uiState.admin.stats.pendingRedemptions}",
                            fontSize = 11.sp,
                            color = SlateMuted
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = RoseRed, fontWeight = FontWeight.Bold)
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
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = BrandCard,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminRedemptionsTab(
                    redemptions = uiState.admin.redemptions,
                    onApprove = onApproveRedemption,
                    onReject = onRejectRedemption
                )
                1 -> AdminRedeemTableBuilderTab(
                    tiers = uiState.admin.tiers,
                    loading = uiState.admin.loading,
                    onSaveTiers = onSaveTiers
                )
                2 -> AdminRewardsAndAdsTab(
                    settings = uiState.admin.settings,
                    loading = uiState.admin.loading,
                    onSaveSettings = onSaveSettings
                )
                3 -> AdminSupportLinksTab(
                    settings = uiState.admin.settings,
                    loading = uiState.admin.loading,
                    onSaveSettings = onSaveSettings
                )
            }
        }
    }
}

@Composable
private fun AdminRedemptionsTab(
    redemptions: List<RedemptionRequestDto>,
    onApprove: (Int) -> Unit,
    onReject: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Redemption Requests Queue", style = MaterialTheme.typography.titleLarge)

        if (redemptions.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No redemption requests yet.",
                    color = SlateMuted,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            redemptions.forEach { item ->
                val (badgeBg, badgeFg) = when (item.status) {
                    "Approved" -> EmeraldLight to Color(0xFF065F46)
                    "Rejected" -> RoseLight to Color(0xFF991B1B)
                    else -> CoinGoldLight to Color(0xFF92400E)
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "@${item.username} • ₹${item.amountInr}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = item.status,
                                    color = badgeFg,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text("Email: ${item.email}", fontSize = 13.sp, color = SlateText)
                        Text(
                            "Coins: ${item.coinsDeducted} • ${formatTimestamp(item.createdAt)}",
                            fontSize = 12.sp,
                            color = SlateMuted
                        )

                        if (item.status == "Pending") {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onApprove(item.id) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                                ) {
                                    Text("Approve", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onReject(item.id) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseRed)
                                ) {
                                    Text("Reject & Refund", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRedeemTableBuilderTab(
    tiers: List<RedeemTierDto>,
    loading: Boolean,
    onSaveTiers: (List<RedeemTierDto>) -> Unit
) {
    var rows by remember(tiers) {
        mutableStateOf(
            tiers.map {
                EditableTierRow(
                    coinsRequired = it.coinsRequired.toString(),
                    amountInr = it.amountInr.toString(),
                    buttonText = it.buttonText
                )
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Dynamic Redeem Table Builder", style = MaterialTheme.typography.titleLarge)
        Text(
            "Configure [ Coins Required | Amount (₹) | Button Text ] rows. Changes immediately update the User Redeem Store.",
            color = SlateMuted,
            fontSize = 12.sp
        )

        rows.forEachIndexed { index, row ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = row.coinsRequired,
                        onValueChange = { v ->
                            rows = rows.toMutableList().also {
                                it[index] = row.copy(coinsRequired = v.filter { ch -> ch.isDigit() })
                            }
                        },
                        label = { Text("Coins", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = row.amountInr,
                        onValueChange = { v ->
                            rows = rows.toMutableList().also {
                                it[index] = row.copy(amountInr = v.filter { ch -> ch.isDigit() })
                            }
                        },
                        label = { Text("₹ Amt", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = row.buttonText,
                        onValueChange = { v ->
                            rows = rows.toMutableList().also {
                                it[index] = row.copy(buttonText = v)
                            }
                        },
                        label = { Text("Button", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    IconButton(onClick = {
                        rows = rows.toMutableList().also { it.removeAt(index) }
                    }) {
                        Icon(
                            imageVector = VectorIcons.Delete,
                            contentDescription = "Delete row",
                            tint = RoseRed
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                rows = rows + EditableTierRow(coinsRequired = "", amountInr = "", buttonText = "Redeem")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(VectorIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("+ Add New Row", fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = {
                val mapped = rows.mapNotNull { r ->
                    val coins = r.coinsRequired.toIntOrNull()
                    val amt = r.amountInr.toIntOrNull()
                    if (coins != null && coins > 0 && amt != null && amt > 0) {
                        RedeemTierDto(
                            coinsRequired = coins,
                            amountInr = amt,
                            buttonText = r.buttonText.ifBlank { "Redeem" }
                        )
                    } else null
                }
                onSaveTiers(mapped)
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
        ) {
            Text("Save Changes", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminRewardsAndAdsTab(
    settings: AppSettingsDto,
    loading: Boolean,
    onSaveSettings: (AppSettingsDto) -> Unit
) {
    var normalCoins by remember(settings) { mutableStateOf(settings.normalCoinReward.toString()) }
    var refNewUser by remember(settings) { mutableStateOf(settings.referralNewUserBonus.toString()) }
    var refReferrer by remember(settings) { mutableStateOf(settings.referralReferrerBonus.toString()) }

    var adsEnabled by remember(settings) { mutableStateOf(settings.adsEnabled) }
    var normalAdInt by remember(settings) { mutableStateOf(settings.normalAdInterval.toString()) }
    var doubleAdInt by remember(settings) { mutableStateOf(settings.doubleAdInterval.toString()) }
    var doubleAdCount by remember(settings) { mutableStateOf(settings.doubleAdCount.toString()) }
    var countdownSec by remember(settings) { mutableStateOf(settings.adCountdownSeconds.toString()) }
    var admobAppId by remember(settings) { mutableStateOf(settings.admobAppId) }
    var admobBannerUnitId by remember(settings) { mutableStateOf(settings.admobBannerUnitId) }
    var admobInterstitialUnitId by remember(settings) { mutableStateOf(settings.admobInterstitialUnitId) }
    var admobRewardedUnitId by remember(settings) { mutableStateOf(settings.admobRewardedUnitId) }
    var bannerScript by remember(settings) { mutableStateOf(settings.bannerAdScript) }
    var interstitialScript by remember(settings) { mutableStateOf(settings.interstitialAdScript) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Quiz & Referral Reward Controls", style = MaterialTheme.typography.titleLarge)

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = normalCoins,
                    onValueChange = { normalCoins = it.filter(Char::isDigit) },
                    label = { Text("Coins per Correct Answer (Normal Mode — 2x is automatic)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = refNewUser,
                    onValueChange = { refNewUser = it.filter(Char::isDigit) },
                    label = { Text("Referral Bonus Coins (New User)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = refReferrer,
                    onValueChange = { refReferrer = it.filter(Char::isDigit) },
                    label = { Text("Referral Bonus Coins (Promo Code Owner)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text("Ads & Frequency Manager", style = MaterialTheme.typography.titleLarge)

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Master Enable Ads", fontWeight = FontWeight.SemiBold)
                    Switch(checked = adsEnabled, onCheckedChange = { adsEnabled = it })
                }

                OutlinedTextField(
                    value = normalAdInt,
                    onValueChange = { normalAdInt = it.filter(Char::isDigit) },
                    label = { Text("Normal Mode: Show ad after every ___ questions") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = doubleAdInt,
                    onValueChange = { doubleAdInt = it.filter(Char::isDigit) },
                    label = { Text("2x Mode: Show ads after every ___ questions") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = doubleAdCount,
                    onValueChange = { doubleAdCount = it.filter(Char::isDigit) },
                    label = { Text("2x Mode: Consecutive ads per trigger") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = countdownSec,
                    onValueChange = { countdownSec = it.filter(Char::isDigit) },
                    label = { Text("Fallback Ad Countdown Timer (seconds)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Google AdMob Unit IDs (Leave Unit ID empty to use WebView/Smartlink fallback)",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = BrandIndigo
                )
                OutlinedTextField(
                    value = admobAppId,
                    onValueChange = { admobAppId = it },
                    label = { Text("AdMob App ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = admobBannerUnitId,
                    onValueChange = { admobBannerUnitId = it },
                    label = { Text("AdMob Banner Unit ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = admobInterstitialUnitId,
                    onValueChange = { admobInterstitialUnitId = it },
                    label = { Text("AdMob Interstitial Unit ID (Normal Mode)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = admobRewardedUnitId,
                    onValueChange = { admobRewardedUnitId = it },
                    label = { Text("AdMob Rewarded Video Unit ID (2x Mode)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                OutlinedTextField(
                    value = bannerScript,
                    onValueChange = { bannerScript = it },
                    label = { Text("Fallback Banner Ad Script / HTML Tag") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = interstitialScript,
                    onValueChange = { interstitialScript = it },
                    label = { Text("Fallback Interstitial / Smartlink Script / HTML Tag") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = {
                onSaveSettings(
                    settings.copy(
                        normalCoinReward = (normalCoins.toIntOrNull() ?: settings.normalCoinReward).coerceAtLeast(1),
                        referralNewUserBonus = refNewUser.toIntOrNull() ?: settings.referralNewUserBonus,
                        referralReferrerBonus = refReferrer.toIntOrNull() ?: settings.referralReferrerBonus,
                        adsEnabled = adsEnabled,
                        normalAdInterval = (normalAdInt.toIntOrNull() ?: settings.normalAdInterval).coerceAtLeast(1),
                        doubleAdInterval = (doubleAdInt.toIntOrNull() ?: settings.doubleAdInterval).coerceAtLeast(1),
                        doubleAdCount = (doubleAdCount.toIntOrNull() ?: settings.doubleAdCount).coerceAtLeast(1),
                        adCountdownSeconds = (countdownSec.toIntOrNull() ?: settings.adCountdownSeconds).coerceAtLeast(0),
                        admobAppId = admobAppId.trim(),
                        admobBannerUnitId = admobBannerUnitId.trim(),
                        admobInterstitialUnitId = admobInterstitialUnitId.trim(),
                        admobRewardedUnitId = admobRewardedUnitId.trim(),
                        bannerAdScript = bannerScript,
                        interstitialAdScript = interstitialScript
                    )
                )
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
        ) {
            Text("Save Rewards & Ads Settings", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminSupportLinksTab(
    settings: AppSettingsDto,
    loading: Boolean,
    onSaveSettings: (AppSettingsDto) -> Unit
) {
    var whatsapp by remember(settings) { mutableStateOf(settings.supportWhatsapp) }
    var email by remember(settings) { mutableStateOf(settings.supportEmail) }
    var telegram by remember(settings) { mutableStateOf(settings.supportTelegram) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Customer Support Links Manager", style = MaterialTheme.typography.titleLarge)
        Text(
            "Only non-empty fields appear as clickable buttons in the User Support modal; empty fields stay hidden.",
            color = SlateMuted,
            fontSize = 12.sp
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp Number / Link") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Support Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telegram,
                    onValueChange = { telegram = it },
                    label = { Text("Telegram Link / Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = {
                onSaveSettings(
                    settings.copy(
                        supportWhatsapp = whatsapp.trim(),
                        supportEmail = email.trim(),
                        supportTelegram = telegram.trim()
                    )
                )
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
        ) {
            Text("Save Support Links", fontWeight = FontWeight.Bold)
        }
    }
}
