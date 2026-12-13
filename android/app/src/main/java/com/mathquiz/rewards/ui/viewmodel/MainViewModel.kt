package com.mathquiz.rewards.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mathquiz.rewards.data.model.*
import com.mathquiz.rewards.data.remote.RealtimeClient
import com.mathquiz.rewards.data.remote.RealtimeEvent
import com.mathquiz.rewards.data.repository.AppRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UsernameCheckUi(
    val checking: Boolean = false,
    val available: Boolean? = null,
    val message: String = ""
)

data class QuizSessionUi(
    val mode: String = "normal",
    val question: QuizQuestionResponse? = null,
    val loadingQuestion: Boolean = false,
    val selectedOption: Int? = null,
    val answerResult: QuizAnswerResponse? = null,
    val questionsAnsweredCount: Int = 0,
    val showAdModal: Boolean = false,
    val adModalCount: Int = 1
)

data class AdminUiState(
    val loading: Boolean = false,
    val settings: AppSettingsDto = AppSettingsDto(),
    val tiers: List<RedeemTierDto> = emptyList(),
    val redemptions: List<RedemptionRequestDto> = emptyList(),
    val stats: AdminStatsDto = AdminStatsDto(0, 0),
    val statusMessage: String? = null
)

data class AppUiState(
    val isCheckingSession: Boolean = true,
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val isAdminAuthenticated: Boolean = false,
    val settings: AppSettingsDto = AppSettingsDto(),
    val tiers: List<RedeemTierDto> = emptyList(),
    val leaderboard: List<LeaderboardEntryDto> = emptyList(),
    val myRank: MyRankDto? = null,
    val transactions: List<TransactionDto> = emptyList(),
    val usernameCheck: UsernameCheckUi = UsernameCheckUi(),
    val quiz: QuizSessionUi = QuizSessionUi(),
    val admin: AdminUiState = AdminUiState(),
    val serverUrl: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val redeemSuccessPopupMessage: String? = null
)

class MainViewModel(
    private val repo: AppRepository,
    private val realtime: RealtimeClient
) : ViewModel() {

    private val _ui = MutableStateFlow(
        AppUiState(serverUrl = repo.tokenManager.serverUrl)
    )
    val ui: StateFlow<AppUiState> = _ui.asStateFlow()

    private var usernameCheckJob: Job? = null

    init {
        observeRealtimeEvents()
        restoreSession()
    }

    private fun observeRealtimeEvents() {
        viewModelScope.launch {
            realtime.events.collect { event ->
                when (event) {
                    is RealtimeEvent.WalletUpdated -> {
                        _ui.update { state ->
                            state.copy(
                                user = state.user?.copy(
                                    coins = event.payload.coins,
                                    totalCoinsEarned = event.payload.totalCoinsEarned
                                )
                            )
                        }
                    }
                    is RealtimeEvent.LeaderboardUpdated -> {
                        val userId = _ui.value.user?.id
                        val found = event.entries.find { it.userId == userId }
                        _ui.update { state ->
                            state.copy(
                                leaderboard = event.entries,
                                myRank = found?.let {
                                    MyRankDto(it.rank, it.userId, it.username, it.totalCoinsEarned)
                                } ?: state.myRank
                            )
                        }
                    }
                    is RealtimeEvent.SettingsUpdated -> {
                        _ui.update { state ->
                            state.copy(
                                settings = event.settings,
                                admin = state.admin.copy(settings = event.settings)
                            )
                        }
                    }
                    is RealtimeEvent.RedeemTiersUpdated -> {
                        _ui.update { state ->
                            state.copy(
                                tiers = event.tiers,
                                admin = state.admin.copy(tiers = event.tiers)
                            )
                        }
                    }
                    is RealtimeEvent.RedemptionChanged -> {
                        if (_ui.value.isAdminAuthenticated) {
                            refreshAdminOverview()
                        }
                        if (_ui.value.user != null) {
                            refreshTransactions()
                        }
                    }
                }
            }
        }
    }

    fun restoreSession() {
        viewModelScope.launch {
            _ui.update { it.copy(isCheckingSession = true) }
            repo.getConfig().onSuccess { cfg ->
                _ui.update { it.copy(settings = cfg.settings, tiers = cfg.tiers) }
            }

            val userToken = repo.tokenManager.userToken
            if (!userToken.isNullOrBlank()) {
                repo.getMe().onSuccess { me ->
                    _ui.update {
                        it.copy(
                            user = me.user,
                            settings = me.settings,
                            myRank = me.myRank,
                            isCheckingSession = false
                        )
                    }
                    realtime.connect(userToken)
                    refreshRedeemTiers()
                }.onFailure {
                    repo.tokenManager.clearUserSession()
                    _ui.update { it.copy(user = null, isCheckingSession = false) }
                }
            } else {
                val adminToken = repo.tokenManager.adminToken
                if (!adminToken.isNullOrBlank()) {
                    repo.getAdminOverview().onSuccess { overview ->
                        _ui.update {
                            it.copy(
                                isAdminAuthenticated = true,
                                admin = AdminUiState(
                                    settings = overview.settings,
                                    tiers = overview.tiers,
                                    redemptions = overview.redemptions,
                                    stats = overview.stats
                                ),
                                isCheckingSession = false
                            )
                        }
                        realtime.connect(adminToken)
                    }.onFailure {
                        repo.tokenManager.clearAdminSession()
                        _ui.update { it.copy(isAdminAuthenticated = false, isCheckingSession = false) }
                    }
                } else {
                    _ui.update { it.copy(isCheckingSession = false) }
                }
            }
        }
    }

    fun updateServerUrl(rawUrl: String) {
        repo.tokenManager.serverUrl = rawUrl
        _ui.update {
            it.copy(
                serverUrl = repo.tokenManager.serverUrl,
                infoMessage = "Server URL updated to ${repo.tokenManager.serverUrl}"
            )
        }
        viewModelScope.launch {
            repo.getConfig().onSuccess { cfg ->
                _ui.update { it.copy(settings = cfg.settings, tiers = cfg.tiers) }
            }
        }
    }

    fun clearMessages() {
        _ui.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun dismissRedeemSuccessPopup() {
        _ui.update { it.copy(redeemSuccessPopupMessage = null) }
    }

    fun checkUsernameAvailability(rawUsername: String) {
        usernameCheckJob?.cancel()
        val trimmed = rawUsername.trim()
        if (trimmed.isEmpty()) {
            _ui.update { it.copy(usernameCheck = UsernameCheckUi()) }
            return
        }
        usernameCheckJob = viewModelScope.launch {
            _ui.update { it.copy(usernameCheck = UsernameCheckUi(checking = true)) }
            delay(350L)
            repo.checkUsername(trimmed).onSuccess { res ->
                _ui.update {
                    it.copy(
                        usernameCheck = UsernameCheckUi(
                            checking = false,
                            available = res.available,
                            message = res.message
                        )
                    )
                }
            }.onFailure {
                _ui.update { it.copy(usernameCheck = UsernameCheckUi()) }
            }
        }
    }

    fun login(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            repo.login(username.trim(), password).onSuccess { res ->
                repo.tokenManager.userToken = res.token
                _ui.update {
                    it.copy(
                        isLoading = false,
                        user = res.user,
                        settings = res.settings
                    )
                }
                realtime.connect(res.token)
                refreshRedeemTiers()
                onSuccess()
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun signup(
        fullName: String,
        username: String,
        password: String,
        referralCode: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            repo.signup(fullName.trim(), username.trim(), password, referralCode.trim()).onSuccess { res ->
                repo.tokenManager.userToken = res.token
                _ui.update {
                    it.copy(
                        isLoading = false,
                        user = res.user,
                        settings = res.settings,
                        usernameCheck = UsernameCheckUi()
                    )
                }
                realtime.connect(res.token)
                refreshRedeemTiers()
                onSuccess()
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun adminLogin(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            repo.adminLogin(username.trim(), password).onSuccess { res ->
                repo.tokenManager.adminToken = res.token
                _ui.update { it.copy(isLoading = false, isAdminAuthenticated = true) }
                realtime.connect(res.token)
                refreshAdminOverview()
                onSuccess()
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun logoutUser(onLoggedOut: () -> Unit) {
        repo.tokenManager.clearUserSession()
        realtime.disconnect()
        _ui.update {
            it.copy(
                user = null,
                transactions = emptyList(),
                leaderboard = emptyList(),
                quiz = QuizSessionUi()
            )
        }
        onLoggedOut()
    }

    fun logoutAdmin(onLoggedOut: () -> Unit) {
        repo.tokenManager.clearAdminSession()
        realtime.disconnect()
        _ui.update { it.copy(isAdminAuthenticated = false, admin = AdminUiState()) }
        onLoggedOut()
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            repo.getMe().onSuccess { me ->
                _ui.update {
                    it.copy(user = me.user, settings = me.settings, myRank = me.myRank)
                }
            }
            refreshRedeemTiers()
        }
    }

    fun refreshRedeemTiers() {
        viewModelScope.launch {
            repo.getRedeemTiers().onSuccess { res ->
                _ui.update { it.copy(tiers = res.tiers) }
            }
        }
    }

    fun refreshLeaderboard() {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true) }
            repo.getLeaderboard().onSuccess { res ->
                _ui.update {
                    it.copy(isLoading = false, leaderboard = res.entries, myRank = res.myRank)
                }
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun refreshTransactions() {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true) }
            repo.getTransactions().onSuccess { res ->
                _ui.update { it.copy(isLoading = false, transactions = res.transactions) }
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun updateProfile(fullName: String, defaultRedeemEmail: String) {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            repo.updateProfile(fullName, defaultRedeemEmail).onSuccess { res ->
                _ui.update {
                    it.copy(isLoading = false, user = res.user, infoMessage = res.message)
                }
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onCleared: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            repo.changePassword(currentPassword, newPassword).onSuccess { res ->
                _ui.update { it.copy(isLoading = false, infoMessage = res.message) }
                onCleared()
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    // --- Quiz Mode Controls ---

    fun startQuizSession(mode: String) {
        _ui.update {
            it.copy(
                quiz = QuizSessionUi(
                    mode = mode,
                    loadingQuestion = true,
                    questionsAnsweredCount = 0
                )
            )
        }
        loadNextQuestion(mode)
    }

    fun loadNextQuestion(mode: String = _ui.value.quiz.mode) {
        viewModelScope.launch {
            _ui.update {
                it.copy(
                    quiz = it.quiz.copy(
                        loadingQuestion = true,
                        selectedOption = null,
                        answerResult = null
                    )
                )
            }
            repo.getQuizQuestion(mode).onSuccess { q ->
                _ui.update {
                    it.copy(
                        quiz = it.quiz.copy(
                            question = q,
                            loadingQuestion = false
                        )
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        quiz = it.quiz.copy(loadingQuestion = false),
                        errorMessage = err.message
                    )
                }
            }
        }
    }

    fun submitAnswer(selectedOption: Int) {
        val currentQ = _ui.value.quiz.question ?: return
        if (_ui.value.quiz.selectedOption != null) return

        viewModelScope.launch {
            _ui.update {
                it.copy(quiz = it.quiz.copy(selectedOption = selectedOption))
            }
            repo.submitQuizAnswer(currentQ.questionId, selectedOption).onSuccess { res ->
                val newCount = _ui.value.quiz.questionsAnsweredCount + 1
                val settings = _ui.value.settings
                val isDouble = _ui.value.quiz.mode == "double"
                val interval = if (isDouble) settings.doubleAdInterval else settings.normalAdInterval
                val shouldShowAd = settings.adsEnabled && interval > 0 && (newCount % interval == 0)
                val adCount = if (isDouble) settings.doubleAdCount.coerceAtLeast(1) else 1

                _ui.update { state ->
                    state.copy(
                        user = state.user?.copy(
                            coins = res.coins,
                            totalCoinsEarned = res.totalCoinsEarned
                        ),
                        quiz = state.quiz.copy(
                            answerResult = res,
                            questionsAnsweredCount = newCount
                        )
                    )
                }

                // Brief visual feedback delay before next question or Ad modal
                delay(900L)
                if (shouldShowAd) {
                    _ui.update {
                        it.copy(quiz = it.quiz.copy(showAdModal = true, adModalCount = adCount))
                    }
                } else {
                    loadNextQuestion(_ui.value.quiz.mode)
                }
            }.onFailure { err ->
                _ui.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun onAdSequenceFinished() {
        _ui.update { it.copy(quiz = it.quiz.copy(showAdModal = false)) }
        loadNextQuestion(_ui.value.quiz.mode)
    }

    // --- Redeem Store ---

    fun submitRedeem(tierId: Int, email: String, onDismissDialog: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            repo.submitRedeemRequest(tierId, email.trim()).onSuccess { res ->
                onDismissDialog()
                _ui.update { state ->
                    state.copy(
                        isLoading = false,
                        user = state.user?.copy(coins = res.coins),
                        redeemSuccessPopupMessage = res.message
                    )
                }
            }.onFailure { err ->
                _ui.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    // --- Admin Controls ---

    fun refreshAdminOverview() {
        viewModelScope.launch {
            _ui.update { it.copy(admin = it.admin.copy(loading = true)) }
            repo.getAdminOverview().onSuccess { overview ->
                _ui.update {
                    it.copy(
                        settings = overview.settings,
                        tiers = overview.tiers,
                        admin = it.admin.copy(
                            loading = false,
                            settings = overview.settings,
                            tiers = overview.tiers,
                            redemptions = overview.redemptions,
                            stats = overview.stats
                        )
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        admin = it.admin.copy(loading = false),
                        errorMessage = err.message
                    )
                }
            }
        }
    }

    fun saveAdminTiers(tiers: List<RedeemTierDto>) {
        viewModelScope.launch {
            _ui.update { it.copy(admin = it.admin.copy(loading = true), errorMessage = null) }
            repo.saveRedeemTiers(tiers).onSuccess { res ->
                _ui.update {
                    it.copy(
                        tiers = res.tiers,
                        infoMessage = res.message,
                        admin = it.admin.copy(loading = false, tiers = res.tiers)
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(admin = it.admin.copy(loading = false), errorMessage = err.message)
                }
            }
        }
    }

    fun saveAdminSettings(settings: AppSettingsDto) {
        viewModelScope.launch {
            _ui.update { it.copy(admin = it.admin.copy(loading = true), errorMessage = null) }
            repo.saveAdminSettings(settings).onSuccess { res ->
                _ui.update {
                    it.copy(
                        settings = res.settings,
                        infoMessage = res.message,
                        admin = it.admin.copy(loading = false, settings = res.settings)
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(admin = it.admin.copy(loading = false), errorMessage = err.message)
                }
            }
        }
    }

    fun approveRedemption(id: Int) {
        viewModelScope.launch {
            repo.approveRedemption(id).onSuccess { res ->
                _ui.update { it.copy(infoMessage = res.message) }
                refreshAdminOverview()
            }.onFailure { err ->
                _ui.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun rejectRedemption(id: Int) {
        viewModelScope.launch {
            repo.rejectRedemption(id).onSuccess { res ->
                _ui.update { it.copy(infoMessage = res.message) }
                refreshAdminOverview()
            }.onFailure { err ->
                _ui.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    class Factory(
        private val repo: AppRepository,
        private val realtime: RealtimeClient
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repo, realtime) as T
        }
    }
}
