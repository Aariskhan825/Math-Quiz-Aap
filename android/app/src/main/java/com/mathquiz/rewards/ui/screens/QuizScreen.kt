package com.mathquiz.rewards.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.ui.components.BannerAdSlot
import com.mathquiz.rewards.ui.components.QuizAdSequenceHandler
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState

@Composable
fun QuizScreen(
    uiState: AppUiState,
    onSelectOption: (Int) -> Unit,
    onAdFinished: () -> Unit,
    onBack: () -> Unit
) {
    val quiz = uiState.quiz
    val user = uiState.user
    val settings = uiState.settings
    val isDouble = quiz.mode == "double"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDouble) Color(0xFF0F172A) else BrandSurface)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = VectorIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDouble) Color.White else SlateText
                )
            }

            Surface(
                color = if (isDouble) CoinGold else BrandIndigo.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = if (isDouble) "2x Double Coin Mode" else "Normal Math Quiz",
                    color = if (isDouble) Color(0xFF451A03) else BrandIndigo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Surface(
                color = CoinGoldLight,
                shape = RoundedCornerShape(50)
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
                        text = "${user?.coins ?: 0}",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF92400E),
                        fontSize = 14.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val question = quiz.question
            if (quiz.loadingQuestion || question == null) {
                CircularProgressIndicator(color = if (isDouble) CoinGold else BrandIndigo)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Loading next question...",
                    color = if (isDouble) Color(0xFFCBD5E1) else SlateMuted
                )
            } else {
                Text(
                    text = "Question #${quiz.questionsAnsweredCount + 1} • Reward: +${question.rewardPreview} Coins",
                    color = if (isDouble) Color(0xFFFDE68A) else SlateMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDouble) Color(0xFF1E293B) else BrandCard
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = question.prompt,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDouble) Color.White else SlateText,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // 4 Clickable Option Cards (2x2 grid)
                val rows = question.options.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { option ->
                                val result = quiz.answerResult
                                val isSelected = quiz.selectedOption == option

                                val bgColor = when {
                                    result != null && option == result.correctAnswer -> EmeraldLight
                                    result != null && isSelected && !result.correct -> RoseLight
                                    isDouble -> Color(0xFF1E293B)
                                    else -> BrandCard
                                }
                                val borderColor = when {
                                    result != null && option == result.correctAnswer -> EmeraldGreen
                                    result != null && isSelected && !result.correct -> RoseRed
                                    isSelected -> BrandIndigo
                                    isDouble -> Color(0xFF334155)
                                    else -> BorderLight
                                }
                                val textColor = when {
                                    result != null && option == result.correctAnswer -> Color(0xFF065F46)
                                    result != null && isSelected && !result.correct -> Color(0xFF991B1B)
                                    isDouble -> Color.White
                                    else -> SlateText
                                }

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = bgColor,
                                    border = BorderStroke(2.dp, borderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(74.dp)
                                        .clickable(enabled = quiz.selectedOption == null) {
                                            onSelectOption(option)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = option.toString(),
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                val result = quiz.answerResult
                if (result != null) {
                    Surface(
                        color = if (result.correct) EmeraldLight else RoseLight,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (result.correct) {
                                "Correct! +${result.coinsAwarded} Coins added!"
                            } else {
                                "Wrong answer! Correct was ${result.correctAnswer}"
                            },
                            color = if (result.correct) Color(0xFF065F46) else Color(0xFF991B1B),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        BannerAdSlot(
            adsEnabled = settings.adsEnabled,
            admobBannerUnitId = settings.admobBannerUnitId,
            bannerScript = settings.bannerAdScript,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }

    if (quiz.showAdModal) {
        QuizAdSequenceHandler(
            mode = quiz.mode,
            totalAds = quiz.adModalCount,
            settings = settings,
            onFinished = onAdFinished
        )
    }
}
