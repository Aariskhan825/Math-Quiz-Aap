package com.mathquiz.rewards.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Int,
    val fullName: String,
    val username: String,
    val promoCode: String,
    val defaultRedeemEmail: String = "",
    val coins: Int = 0,
    val totalCoinsEarned: Int = 0,
    val createdAt: String = ""
)

data class AppSettingsDto(
    @SerializedName("normal_coin_reward") val normalCoinReward: Int = 10,
    @SerializedName("referral_new_user_bonus") val referralNewUserBonus: Int = 50,
    @SerializedName("referral_referrer_bonus") val referralReferrerBonus: Int = 50,
    @SerializedName("normal_ad_interval") val normalAdInterval: Int = 3,
    @SerializedName("double_ad_interval") val doubleAdInterval: Int = 1,
    @SerializedName("double_ad_count") val doubleAdCount: Int = 2,
    @SerializedName("ad_countdown_seconds") val adCountdownSeconds: Int = 15,
    @SerializedName("banner_ad_script") val bannerAdScript: String = "",
    @SerializedName("interstitial_ad_script") val interstitialAdScript: String = "",
    @SerializedName("admobAppId") val admobAppId: String = "ca-app-pub-3940256099942544~3347511713",
    @SerializedName("admobBannerUnitId") val admobBannerUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    @SerializedName("admobInterstitialUnitId") val admobInterstitialUnitId: String = "ca-app-pub-3940256099942544/1033173712",
    @SerializedName("admobRewardedUnitId") val admobRewardedUnitId: String = "ca-app-pub-3940256099942544/5224354917",
    @SerializedName("ads_enabled") val adsEnabled: Boolean = true,
    @SerializedName("support_whatsapp") val supportWhatsapp: String = "",
    @SerializedName("support_email") val supportEmail: String = "",
    @SerializedName("support_telegram") val supportTelegram: String = ""
)

data class RedeemTierDto(
    val id: Int = 0,
    val coinsRequired: Int,
    val amountInr: Int,
    val buttonText: String = "Redeem"
)

data class LeaderboardEntryDto(
    val rank: Int,
    val userId: Int,
    val username: String,
    val fullName: String,
    val totalCoinsEarned: Int,
    val coins: Int
)

data class MyRankDto(
    val rank: Int,
    val userId: Int,
    val username: String,
    val totalCoinsEarned: Int
)

data class TransactionDto(
    val id: Int,
    val title: String,
    val amount: Int,
    val status: String,
    val type: String,
    val referenceId: Int? = null,
    val createdAt: String
)

data class RedemptionRequestDto(
    val id: Int,
    val userId: Int,
    val username: String,
    val email: String,
    val coinsDeducted: Int,
    val amountInr: Int,
    val status: String,
    val createdAt: String,
    val updatedAt: String = ""
)

data class CheckUsernameResponse(
    val available: Boolean,
    val valid: Boolean,
    val message: String
)

data class SignupRequest(
    val fullName: String,
    val username: String,
    val password: String,
    val referralCode: String = ""
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto,
    val settings: AppSettingsDto
)

data class AdminAuthResponse(
    val token: String,
    val admin: AdminInfoDto
)

data class AdminInfoDto(
    val username: String
)

data class MeResponse(
    val user: UserDto,
    val settings: AppSettingsDto,
    val myRank: MyRankDto?
)

data class ConfigResponse(
    val settings: AppSettingsDto,
    val tiers: List<RedeemTierDto>
)

data class UpdateProfileRequest(
    val fullName: String,
    val defaultRedeemEmail: String
)

data class UpdateProfileResponse(
    val user: UserDto,
    val message: String
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

data class MessageResponse(
    val message: String
)

data class TransactionsResponse(
    val transactions: List<TransactionDto>
)

data class LeaderboardResponse(
    val entries: List<LeaderboardEntryDto>,
    val myRank: MyRankDto?
)

data class QuizQuestionRequest(
    val mode: String
)

data class QuizQuestionResponse(
    val questionId: String,
    val mode: String,
    val prompt: String,
    val options: List<Int>,
    val rewardPreview: Int
)

data class QuizAnswerRequest(
    val questionId: String,
    val selectedAnswer: Int
)

data class QuizAnswerResponse(
    val correct: Boolean,
    val correctAnswer: Int,
    val coinsAwarded: Int,
    val coins: Int,
    val totalCoinsEarned: Int
)

data class RedeemTiersResponse(
    val tiers: List<RedeemTierDto>
)

data class RedeemRequestBody(
    val tierId: Int,
    val email: String
)

data class RedeemResponse(
    val message: String,
    val coins: Int,
    val request: RedemptionRequestDto
)

data class AdminStatsDto(
    val totalUsers: Int,
    val pendingRedemptions: Int
)

data class AdminOverviewResponse(
    val settings: AppSettingsDto,
    val tiers: List<RedeemTierDto>,
    val redemptions: List<RedemptionRequestDto>,
    val stats: AdminStatsDto
)

data class SaveTiersRequest(
    val tiers: List<RedeemTierDto>
)

data class SaveTiersResponse(
    val tiers: List<RedeemTierDto>,
    val message: String
)

data class SaveSettingsResponse(
    val settings: AppSettingsDto,
    val message: String
)

data class RedemptionActionResponse(
    val request: RedemptionRequestDto,
    val message: String
)

data class WalletUpdateEvent(
    val coins: Int,
    val totalCoinsEarned: Int
)
