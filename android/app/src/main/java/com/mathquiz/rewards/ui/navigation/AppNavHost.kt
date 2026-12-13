package com.mathquiz.rewards.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mathquiz.rewards.ui.screens.*
import com.mathquiz.rewards.ui.theme.BrandIndigo
import com.mathquiz.rewards.ui.viewmodel.MainViewModel

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val DASHBOARD = "dashboard"
    const val QUIZ = "quiz"
    const val LEADERBOARD = "leaderboard"
    const val TRANSACTIONS = "transactions"
    const val PROFILE = "profile"
    const val REDEEM_STORE = "redeem_store"
}

@Composable
fun AppNavHost(viewModel: MainViewModel) {
    val uiState by viewModel.ui.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (uiState.isCheckingSession) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BrandIndigo)
        }
        return
    }

    val startDestination = when {
        uiState.user != null -> Routes.DASHBOARD
        uiState.isAdminAuthenticated -> Routes.ADMIN_DASHBOARD
        else -> Routes.LOGIN
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        uiState = uiState,
                        onLogin = { user, pass ->
                            viewModel.login(user, pass) {
                                navController.navigate(Routes.DASHBOARD) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        },
                        onNavigateSignup = { navController.navigate(Routes.SIGNUP) },
                        onNavigateAdminLogin = { navController.navigate(Routes.ADMIN_LOGIN) },
                        onUpdateServerUrl = { viewModel.updateServerUrl(it) }
                    )
                }

                composable(Routes.SIGNUP) {
                    SignupScreen(
                        uiState = uiState,
                        onUsernameChanged = { viewModel.checkUsernameAvailability(it) },
                        onSignup = { full, user, pass, ref ->
                            viewModel.signup(full, user, pass, ref) {
                                navController.navigate(Routes.DASHBOARD) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        },
                        onBackToLogin = { navController.popBackStack() }
                    )
                }

                composable(Routes.ADMIN_LOGIN) {
                    AdminLoginScreen(
                        uiState = uiState,
                        onAdminLogin = { user, pass ->
                            viewModel.adminLogin(user, pass) {
                                navController.navigate(Routes.ADMIN_DASHBOARD) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ADMIN_DASHBOARD) {
                    AdminDashboardScreen(
                        uiState = uiState,
                        onRefresh = { viewModel.refreshAdminOverview() },
                        onSaveTiers = { viewModel.saveAdminTiers(it) },
                        onSaveSettings = { viewModel.saveAdminSettings(it) },
                        onApproveRedemption = { viewModel.approveRedemption(it) },
                        onRejectRedemption = { viewModel.rejectRedemption(it) },
                        onLogout = {
                            viewModel.logoutAdmin {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(Routes.DASHBOARD) {
                    DashboardScreen(
                        uiState = uiState,
                        onStartNormalQuiz = {
                            viewModel.startQuizSession("normal")
                            navController.navigate(Routes.QUIZ)
                        },
                        onStartDoubleQuiz = {
                            viewModel.startQuizSession("double")
                            navController.navigate(Routes.QUIZ)
                        },
                        onOpenLeaderboard = {
                            viewModel.refreshLeaderboard()
                            navController.navigate(Routes.LEADERBOARD)
                        },
                        onOpenHistory = {
                            viewModel.refreshTransactions()
                            navController.navigate(Routes.TRANSACTIONS)
                        },
                        onOpenProfile = {
                            viewModel.refreshDashboard()
                            navController.navigate(Routes.PROFILE)
                        },
                        onOpenRedeemStore = {
                            viewModel.refreshRedeemTiers()
                            navController.navigate(Routes.REDEEM_STORE)
                        }
                    )
                }

                composable(Routes.QUIZ) {
                    QuizScreen(
                        uiState = uiState,
                        onSelectOption = { viewModel.submitAnswer(it) },
                        onAdFinished = { viewModel.onAdSequenceFinished() },
                        onBack = {
                            viewModel.refreshDashboard()
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.LEADERBOARD) {
                    LeaderboardScreen(
                        uiState = uiState,
                        onRefresh = { viewModel.refreshLeaderboard() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.TRANSACTIONS) {
                    TransactionsScreen(
                        uiState = uiState,
                        onRefresh = { viewModel.refreshTransactions() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onUpdateProfile = { name, email -> viewModel.updateProfile(name, email) },
                        onChangePassword = { cur, next, clear -> viewModel.changePassword(cur, next, clear) },
                        onLogout = {
                            viewModel.logoutUser {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.REDEEM_STORE) {
                    RedeemStoreScreen(
                        uiState = uiState,
                        onSubmitRedeem = { tierId, email, dismiss ->
                            viewModel.submitRedeem(tierId, email, dismiss)
                        },
                        onDismissSuccessPopup = { viewModel.dismissRedeemSuccessPopup() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
