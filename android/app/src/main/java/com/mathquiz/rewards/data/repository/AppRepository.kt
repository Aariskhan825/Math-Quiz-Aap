package com.mathquiz.rewards.data.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mathquiz.rewards.data.local.TokenManager
import com.mathquiz.rewards.data.model.*
import com.mathquiz.rewards.data.remote.ApiService
import retrofit2.Response

class AppRepository(
    private val api: ApiService,
    val tokenManager: TokenManager
) {
    private val gson = Gson()

    private fun userBearer(): String = "Bearer ${tokenManager.userToken.orEmpty()}"
    private fun adminBearer(): String = "Bearer ${tokenManager.adminToken.orEmpty()}"

    private suspend fun <T> safeCall(call: suspend () -> Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errBody = response.errorBody()?.string()
                val msg = extractErrorMessage(errBody) ?: "Request failed (${response.code()})"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error. Check server URL."))
        }
    }

    private fun extractErrorMessage(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            gson.fromJson(raw, JsonObject::class.java)?.get("error")?.asString
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getConfig(): Result<ConfigResponse> = safeCall { api.getConfig() }

    suspend fun checkUsername(username: String): Result<CheckUsernameResponse> =
        safeCall { api.checkUsername(username) }

    suspend fun signup(
        fullName: String,
        username: String,
        password: String,
        referralCode: String
    ): Result<AuthResponse> = safeCall {
        api.signup(SignupRequest(fullName, username, password, referralCode))
    }

    suspend fun login(username: String, password: String): Result<AuthResponse> = safeCall {
        api.login(LoginRequest(username, password))
    }

    suspend fun adminLogin(username: String, password: String): Result<AdminAuthResponse> = safeCall {
        api.adminLogin(LoginRequest(username, password))
    }

    suspend fun getMe(): Result<MeResponse> = safeCall { api.getMe(userBearer()) }

    suspend fun updateProfile(fullName: String, defaultRedeemEmail: String): Result<UpdateProfileResponse> =
        safeCall { api.updateProfile(userBearer(), UpdateProfileRequest(fullName, defaultRedeemEmail)) }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<MessageResponse> =
        safeCall { api.changePassword(userBearer(), ChangePasswordRequest(currentPassword, newPassword)) }

    suspend fun getTransactions(): Result<TransactionsResponse> =
        safeCall { api.getTransactions(userBearer()) }

    suspend fun getLeaderboard(): Result<LeaderboardResponse> =
        safeCall { api.getLeaderboard(userBearer()) }

    suspend fun getQuizQuestion(mode: String): Result<QuizQuestionResponse> =
        safeCall { api.getQuizQuestion(userBearer(), QuizQuestionRequest(mode)) }

    suspend fun submitQuizAnswer(questionId: String, selectedAnswer: Int): Result<QuizAnswerResponse> =
        safeCall { api.submitQuizAnswer(userBearer(), QuizAnswerRequest(questionId, selectedAnswer)) }

    suspend fun getRedeemTiers(): Result<RedeemTiersResponse> = safeCall { api.getRedeemTiers() }

    suspend fun submitRedeemRequest(tierId: Int, email: String): Result<RedeemResponse> =
        safeCall { api.submitRedeemRequest(userBearer(), RedeemRequestBody(tierId, email)) }

    suspend fun getAdminOverview(): Result<AdminOverviewResponse> =
        safeCall { api.getAdminOverview(adminBearer()) }

    suspend fun saveRedeemTiers(tiers: List<RedeemTierDto>): Result<SaveTiersResponse> =
        safeCall { api.saveRedeemTiers(adminBearer(), SaveTiersRequest(tiers)) }

    suspend fun saveAdminSettings(settings: AppSettingsDto): Result<SaveSettingsResponse> =
        safeCall { api.saveAdminSettings(adminBearer(), settings) }

    suspend fun approveRedemption(id: Int): Result<RedemptionActionResponse> =
        safeCall { api.approveRedemption(adminBearer(), id) }

    suspend fun rejectRedemption(id: Int): Result<RedemptionActionResponse> =
        safeCall { api.rejectRedemption(adminBearer(), id) }
}
