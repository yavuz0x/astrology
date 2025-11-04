package com.astrology.analiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import com.google.android.gms.ads.MobileAds

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        MobileAds.initialize(this)
        setContent {
            AstrologyAppRoot()
        }
    }
}

val LocalAppVersion = staticCompositionLocalOf { "1.0.0" }

@Composable
fun AstrologyAppRoot() {
    CompositionLocalProvider(LocalAppVersion provides BuildConfig.VERSION_NAME) {
        AstrologyTheme {
            AstrologyNavHost()
        }
    }
}
