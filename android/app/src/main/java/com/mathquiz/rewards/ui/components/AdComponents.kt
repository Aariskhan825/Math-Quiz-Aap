package com.mathquiz.rewards.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.mathquiz.rewards.data.model.AppSettingsDto
import com.mathquiz.rewards.ui.theme.BorderLight
import com.mathquiz.rewards.ui.theme.BrandIndigo
import com.mathquiz.rewards.ui.theme.CoinGold
import com.mathquiz.rewards.ui.theme.SlateMuted
import kotlinx.coroutines.delay

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdHtmlWebView(
    htmlSnippet: String,
    modifier: Modifier = Modifier
) {
    val wrappedHtml = remember(htmlSnippet) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            html, body {
              margin: 0; padding: 0; width: 100%; height: 100%;
              display: flex; align-items: center; justify-content: center;
              background: #0F172A; color: #F8FAFC; font-family: sans-serif;
              overflow: hidden;
            }
          </style>
        </head>
        <body>$htmlSnippet</body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                loadDataWithBaseURL("https://localhost/", wrappedHtml, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://localhost/", wrappedHtml, "text/html", "UTF-8", null)
        }
    )
}

@Composable
fun BannerAdSlot(
    adsEnabled: Boolean,
    admobBannerUnitId: String,
    bannerScript: String,
    modifier: Modifier = Modifier
) {
    if (!adsEnabled) return

    val unitId = admobBannerUnitId.trim()
    var admobFailed by remember(unitId) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF1F5F9))
            .border(1.dp, BorderLight, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (unitId.isNotEmpty() && !admobFailed) {
            key(unitId) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        AdView(context).apply {
                            setAdSize(AdSize.BANNER)
                            adUnitId = unitId
                            adListener = object : AdListener() {
                                override fun onAdFailedToLoad(error: LoadAdError) {
                                    admobFailed = true
                                }
                            }
                            loadAd(AdRequest.Builder().build())
                        }
                    }
                )
            }
        } else if (bannerScript.isNotBlank()) {
            AdHtmlWebView(
                htmlSnippet = bannerScript,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BANNER AD SLOT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateMuted
                )
                Text(
                    text = "Configure AdMob Unit ID or HTML Script in Admin Panel",
                    fontSize = 11.sp,
                    color = SlateMuted
                )
            }
        }
    }
}

private enum class AdStepPhase {
    LOADING_ADMOB,
    SHOWING_ADMOB,
    FALLBACK_DIALOG
}

/**
 * Coordinates AdMob InterstitialAd (Normal mode) and RewardedAd / InterstitialAd (2x Double mode)
 * for N consecutive ads, with automatic fallback to WebView/Smartlink + countdown dialog
 * if no AdMob unit ID is configured or the network ad fails to load.
 */
@Composable
fun QuizAdSequenceHandler(
    mode: String,
    totalAds: Int,
    settings: AppSettingsDto,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val safeTotal = totalAds.coerceAtLeast(1)
    val isDouble = mode == "double"

    var currentAdIndex by remember { mutableIntStateOf(1) }
    var phase by remember(currentAdIndex) { mutableStateOf(AdStepPhase.LOADING_ADMOB) }

    fun advanceOrFinish() {
        if (currentAdIndex < safeTotal) {
            currentAdIndex++
        } else {
            onFinished()
        }
    }

    LaunchedEffect(currentAdIndex, mode, settings) {
        val rewardedUnitId = settings.admobRewardedUnitId.trim()
        val interstitialUnitId = settings.admobInterstitialUnitId.trim()

        if (activity == null) {
            phase = AdStepPhase.FALLBACK_DIALOG
            return@LaunchedEffect
        }

        val useRewarded = isDouble && rewardedUnitId.isNotEmpty()
        val targetInterstitial = if (!useRewarded && interstitialUnitId.isNotEmpty()) interstitialUnitId else ""

        if (!useRewarded && targetInterstitial.isEmpty()) {
            phase = AdStepPhase.FALLBACK_DIALOG
            return@LaunchedEffect
        }

        phase = AdStepPhase.LOADING_ADMOB
        var handled = false

        if (useRewarded) {
            RewardedAd.load(
                context,
                rewardedUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        if (handled) return
                        handled = true
                        phase = AdStepPhase.SHOWING_ADMOB
                        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                advanceOrFinish()
                            }

                            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                phase = AdStepPhase.FALLBACK_DIALOG
                            }
                        }
                        ad.show(activity) {
                            // Reward callback acknowledged; dismissal triggers advanceOrFinish()
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        if (handled) return
                        handled = true
                        phase = AdStepPhase.FALLBACK_DIALOG
                    }
                }
            )
        } else {
            InterstitialAd.load(
                context,
                targetInterstitial,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        if (handled) return
                        handled = true
                        phase = AdStepPhase.SHOWING_ADMOB
                        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                advanceOrFinish()
                            }

                            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                phase = AdStepPhase.FALLBACK_DIALOG
                            }
                        }
                        ad.show(activity)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        if (handled) return
                        handled = true
                        phase = AdStepPhase.FALLBACK_DIALOG
                    }
                }
            )
        }

        // Safety fallback timeout so offline devices never stall while loading AdMob
        delay(6000L)
        if (!handled && phase == AdStepPhase.LOADING_ADMOB) {
            handled = true
            phase = AdStepPhase.FALLBACK_DIALOG
        }
    }

    when (phase) {
        AdStepPhase.LOADING_ADMOB -> {
            Dialog(
                onDismissRequest = {},
                properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0F172A)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = CoinGold)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isDouble) {
                                "Loading Rewarded Ad $currentAdIndex of $safeTotal..."
                            } else {
                                "Loading Ad..."
                            },
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
        AdStepPhase.SHOWING_ADMOB -> {
            // Full-screen AdMob overlay is active
        }
        AdStepPhase.FALLBACK_DIALOG -> {
            FallbackInterstitialAdDialog(
                currentAdIndex = currentAdIndex,
                totalAds = safeTotal,
                countdownSeconds = settings.adCountdownSeconds,
                adScript = settings.interstitialAdScript,
                onContinue = { advanceOrFinish() }
            )
        }
    }
}

@Composable
fun FallbackInterstitialAdDialog(
    currentAdIndex: Int,
    totalAds: Int,
    countdownSeconds: Int,
    adScript: String,
    onContinue: () -> Unit
) {
    val safeTotal = totalAds.coerceAtLeast(1)
    val safeCountdown = countdownSeconds.coerceAtLeast(0)
    var remaining by remember(currentAdIndex) { mutableIntStateOf(safeCountdown) }

    LaunchedEffect(currentAdIndex, safeCountdown) {
        remaining = safeCountdown
        while (remaining > 0) {
            delay(1000L)
            remaining--
        }
    }

    Dialog(
        onDismissRequest = { /* Prevent back dismiss until countdown finishes */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F172A),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BrandIndigo.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Rewarded Ad $currentAdIndex of $safeTotal",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        color = if (remaining > 0) Color(0xFF334155) else Color(0xFF065F46),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = if (remaining > 0) "Wait ${remaining}s" else "Reward Ready",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    if (adScript.isNotBlank()) {
                        AdHtmlWebView(
                            htmlSnippet = adScript,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = VectorIcons.Coin,
                                contentDescription = null,
                                tint = CoinGold,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Sponsored Video / Smartlink Ad",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "AdMob fallback active. Configure AdMob Unit IDs or paste a custom HTML/Smartlink script in Admin Panel.",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onContinue,
                    enabled = remaining == 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandIndigo,
                        disabledContainerColor = Color(0xFF334155),
                        disabledContentColor = Color(0xFF94A3B8)
                    )
                ) {
                    val label = when {
                        remaining > 0 -> "Continue in ${remaining}s..."
                        currentAdIndex < safeTotal -> "Next Ad (${currentAdIndex + 1}/$safeTotal)"
                        else -> "Close & Continue Quiz"
                    }
                    Text(text = label, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
