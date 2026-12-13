package com.mathquiz.rewards

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.mathquiz.rewards.data.local.TokenManager
import com.mathquiz.rewards.data.remote.NetworkFactory
import com.mathquiz.rewards.data.remote.RealtimeClient
import com.mathquiz.rewards.data.repository.AppRepository

class MathQuizApp : Application() {
    lateinit var tokenManager: TokenManager
        private set
    lateinit var repository: AppRepository
        private set
    lateinit var realtimeClient: RealtimeClient
        private set

    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        tokenManager = TokenManager(this)
        val okHttp = NetworkFactory.createOkHttpClient(tokenManager)
        val apiService = NetworkFactory.createApiService(tokenManager, okHttp)
        repository = AppRepository(apiService, tokenManager)
        realtimeClient = RealtimeClient(okHttp, tokenManager)
    }
}
