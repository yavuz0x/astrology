package com.astrology.analiz

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.astrology.analiz.navigation.TopLevelDestination
import com.astrology.analiz.ui.ads.BannerAd
import com.astrology.analiz.ui.ads.rememberInterstitialController
import com.astrology.analiz.ui.birthdate.BirthdateRoute
import com.astrology.analiz.ui.home.HomeScreen
import com.astrology.analiz.ui.name.NameAnalysisRoute
import com.astrology.analiz.ui.subscription.PremiumScreen
import com.astrology.analiz.ui.subscription.SubscriptionViewModel
import com.astrology.analiz.ui.supplement.StaticInfoScreen

@Composable
fun AstrologyNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
    val isSubscribed by subscriptionViewModel.isSubscribed.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TopLevelDestination.HOME.route
    var menuExpanded by remember { mutableStateOf(false) }

    val showAds = !isSubscribed
    val interstitialController = rememberInterstitialController(enabled = showAds)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = titleForRoute(currentRoute))
                },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = null)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.menu_subscription)) },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(TopLevelDestination.PREMIUM.route)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.menu_remove_ads)) },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(TopLevelDestination.PREMIUM.route)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.menu_privacy)) },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(TopLevelDestination.PRIVACY.route)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.menu_terms)) },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(TopLevelDestination.TERMS.route)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.menu_about)) },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(TopLevelDestination.ABOUT.route)
                            },
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier.padding(paddingValues),
        ) {
            composable(TopLevelDestination.HOME.route) {
                HomeScreen(
                    onNavigateToName = {
                        navController.navigate(TopLevelDestination.NAME_ANALYSIS.route)
                    },
                    onNavigateToBirthdate = {
                        navController.navigate(TopLevelDestination.BIRTHDATE_ANALYSIS.route)
                    },
                    banner = {
                        BannerAd(
                            modifier = Modifier,
                            enabled = showAds,
                        )
                    },
                )
            }
            composable(TopLevelDestination.NAME_ANALYSIS.route) {
                NameAnalysisRoute()
            }
            composable(TopLevelDestination.BIRTHDATE_ANALYSIS.route) {
                BirthdateRoute(
                    isSubscribed = isSubscribed,
                    onSubscribeClick = {
                        navController.navigate(TopLevelDestination.PREMIUM.route)
                    },
                    interstitialController = if (showAds) interstitialController else null,
                )
            }
            composable(TopLevelDestination.PREMIUM.route) {
                PremiumScreen(
                    isSubscribed = isSubscribed,
                    onSubscribe = { subscriptionViewModel.setSubscribed(true) },
                    onCancel = { subscriptionViewModel.setSubscribed(false) },
                )
            }
            composable(TopLevelDestination.PRIVACY.route) {
                StaticInfoScreen(
                    title = stringResource(id = R.string.menu_privacy),
                    body = privacyText(),
                )
            }
            composable(TopLevelDestination.TERMS.route) {
                StaticInfoScreen(
                    title = stringResource(id = R.string.menu_terms),
                    body = termsText(),
                )
            }
            composable(TopLevelDestination.ABOUT.route) {
                StaticInfoScreen(
                    title = stringResource(id = R.string.menu_about),
                    body = aboutText(),
                )
            }
        }
    }
}

@Composable
private fun titleForRoute(route: String): String {
    return when (route) {
        TopLevelDestination.HOME.route -> stringResource(id = R.string.app_name)
        TopLevelDestination.NAME_ANALYSIS.route -> stringResource(id = R.string.action_name_analysis)
        TopLevelDestination.BIRTHDATE_ANALYSIS.route -> stringResource(id = R.string.action_birthdate_analysis)
        TopLevelDestination.PREMIUM.route -> stringResource(id = R.string.cta_subscribe)
        TopLevelDestination.PRIVACY.route -> stringResource(id = R.string.menu_privacy)
        TopLevelDestination.TERMS.route -> stringResource(id = R.string.menu_terms)
        TopLevelDestination.ABOUT.route -> stringResource(id = R.string.menu_about)
        else -> stringResource(id = R.string.app_name)
    }
}

private fun privacyText(): String = """
Astrology Analiz uygulaması gizliliğinizi önemsiyor. Toplanan veriler yalnızca
analiz üretmek için kullanılır, üçüncü taraflarla paylaşılmaz. Doğum tarihi gibi
kişisel bilgiler cihazda veya backend'de kalıcı olarak saklanmaz.
""".trimIndent()

private fun termsText(): String = """
Uygulamayı kullanarak sağladığınız bilgilerin doğru olduğunu kabul edersiniz.
Analiz çıktıları eğlence ve farkındalık amaçlıdır; profesyonel yönlendirme yerine
geçmez. Premium abonelik, satın alma onayıyla etkinleşir ve dilediğiniz zaman
iptal edilebilir.
""".trimIndent()

private fun aboutText(): String = """
Astrology Analiz, isim ve doğum tarihi bilgileriniz üzerinden astro-numerolojik
öngörüler sunan modern bir yapay zekâ uygulamasıdır. Tamamen Türkçe arayüz,
reklamsız premium deneyim ve detaylı transit raporlarıyla kişisel içgörülerinizi
zenginleştirir.
""".trimIndent()
