package com.astrology.analiz.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.astrology.analiz.BuildConfig
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

@Composable
fun BannerAd(modifier: Modifier = Modifier, enabled: Boolean) {
    if (!enabled) {
        return
    }
    val context = LocalContext.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AdView(ctx).apply {
                adSize = AdSize.BANNER
                adUnitId = BuildConfig.AD_MOB_BANNER_ID
                loadAd(AdRequest.Builder().build())
            }
        },
        update = { view -> view.loadAd(AdRequest.Builder().build()) },
    )
}

class InterstitialController(
    private val adUnitId: String,
) {
    private var interstitialAd: InterstitialAd? = null

    fun load(context: android.content.Context) {
        InterstitialAd.load(
            context,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }
            },
        )
    }

    fun show(activity: android.app.Activity) {
        interstitialAd?.show(activity)
        interstitialAd = null
    }
}

@Composable
fun rememberInterstitialController(enabled: Boolean): InterstitialController? {
    val context = LocalContext.current
    val controller = remember(enabled) {
        if (enabled) InterstitialController(BuildConfig.AD_MOB_INTERSTITIAL_ID) else null
    }
    LaunchedEffect(controller) {
        controller?.load(context)
    }
    DisposableEffect(controller) {
        onDispose {
            controller?.let {
                // Nothing to dispose explicitly; references cleared on GC.
            }
        }
    }
    return controller
}
