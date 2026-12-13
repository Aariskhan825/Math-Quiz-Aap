package com.mathquiz.rewards.data.remote

import com.mathquiz.rewards.data.local.TokenManager
import com.mathquiz.rewards.data.model.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface ApiService {
    @GET("api/config")
    suspend fun getConfig(): Response<ConfigResponse>

    @GET("api/auth/check-username")
    suspend fun checkUsername(@Query("username") username: String): Response<CheckUsernameResponse>

    @POST("api/auth/signup")
    suspend fun signup(@Body body: SignupRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("api/auth/admin-login")
    suspend fun adminLogin(@Body body: LoginRequest): Response<AdminAuthResponse>

    @GET("api/user/me")
    suspend fun getMe(@Header("Authorization") bearer: String): Response<MeResponse>

    @PUT("api/user/profile")
    suspend fun updateProfile(
        @Header("Authorization") bearer: String,
        @Body body: UpdateProfileRequest
    ): Response<UpdateProfileResponse>

    @PUT("api/user/change-password")
    suspend fun changePassword(
        @Header("Authorization") bearer: String,
        @Body body: ChangePasswordRequest
    ): Response<MessageResponse>

    @GET("api/user/transactions")
    suspend fun getTransactions(@Header("Authorization") bearer: String): Response<TransactionsResponse>

    @GET("api/user/leaderboard")
    suspend fun getLeaderboard(@Header("Authorization") bearer: String): Response<LeaderboardResponse>

    @POST("api/quiz/question")
    suspend fun getQuizQuestion(
        @Header("Authorization") bearer: String,
        @Body body: QuizQuestionRequest
    ): Response<QuizQuestionResponse>

    @POST("api/quiz/answer")
    suspend fun submitQuizAnswer(
        @Header("Authorization") bearer: String,
        @Body body: QuizAnswerRequest
    ): Response<QuizAnswerResponse>

    @GET("api/redeem/tiers")
    suspend fun getRedeemTiers(): Response<RedeemTiersResponse>

    @POST("api/redeem/request")
    suspend fun submitRedeemRequest(
        @Header("Authorization") bearer: String,
        @Body body: RedeemRequestBody
    ): Response<RedeemResponse>

    @GET("api/admin/overview")
    suspend fun getAdminOverview(@Header("Authorization") bearer: String): Response<AdminOverviewResponse>

    @PUT("api/admin/redeem-tiers")
    suspend fun saveRedeemTiers(
        @Header("Authorization") bearer: String,
        @Body body: SaveTiersRequest
    ): Response<SaveTiersResponse>

    @PUT("api/admin/settings")
    suspend fun saveAdminSettings(
        @Header("Authorization") bearer: String,
        @Body body: AppSettingsDto
    ): Response<SaveSettingsResponse>

    @POST("api/admin/redemptions/{id}/approve")
    suspend fun approveRedemption(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int
    ): Response<RedemptionActionResponse>

    @POST("api/admin/redemptions/{id}/reject")
    suspend fun rejectRedemption(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int
    ): Response<RedemptionActionResponse>
}

object NetworkFactory {
    fun createOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        val dynamicHostInterceptor = Interceptor { chain ->
            val original = chain.request()
            val targetBase = tokenManager.serverUrl.toHttpUrlOrNull()
            val updatedRequest = if (targetBase != null) {
                val newUrl = original.url.newBuilder()
                    .scheme(targetBase.scheme)
                    .host(targetBase.host)
                    .port(targetBase.port)
                    .build()
                original.newBuilder().url(newUrl).build()
            } else {
                original
            }
            chain.proceed(updatedRequest)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            .addInterceptor(dynamicHostInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun createApiService(tokenManager: TokenManager, client: OkHttpClient): ApiService {
        return Retrofit.Builder()
            .baseUrl(tokenManager.serverUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
