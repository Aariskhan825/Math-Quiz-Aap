package com.mathquiz.rewards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mathquiz.rewards.ui.navigation.AppNavHost
import com.mathquiz.rewards.ui.theme.MathQuizRewardsTheme
import com.mathquiz.rewards.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MathQuizApp

        setContent {
            MathQuizRewardsTheme {
                val vm: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(app.repository, app.realtimeClient)
                )
                AppNavHost(viewModel = vm)
            }
        }
    }
}
