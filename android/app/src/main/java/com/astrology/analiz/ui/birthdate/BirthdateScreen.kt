package com.astrology.analiz.ui.birthdate

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.astrology.analiz.R
import com.astrology.analiz.domain.model.BirthdateAnalysis
import com.astrology.analiz.domain.model.BirthdatePremiumAnalysis
import com.astrology.analiz.ui.ads.InterstitialController
import com.astrology.analiz.ui.components.AnalysisResultCard
import com.astrology.analiz.ui.state.UiState

@Composable
fun BirthdateRoute(
    isSubscribed: Boolean,
    onSubscribeClick: () -> Unit,
    interstitialController: InterstitialController?,
    viewModel: BirthdateViewModel = hiltViewModel(),
) {
    val basicState by viewModel.basicState.collectAsState()
    val premiumState by viewModel.premiumState.collectAsState()
    val context = LocalContext.current

    BirthdateScreen(
        isSubscribed = isSubscribed,
        basicState = basicState,
        premiumState = premiumState,
        onAnalyze = { d, m, y ->
            viewModel.analyzeBasic(d, m, y)
        },
        onPremium = { d, m, y ->
            if (isSubscribed) {
                viewModel.analyzePremium(d, m, y)
                if (context is Activity && interstitialController != null) {
                    interstitialController.show(context)
                }
            } else {
                onSubscribeClick()
            }
        },
    )
}

@Composable
fun BirthdateScreen(
    isSubscribed: Boolean,
    basicState: UiState<BirthdateAnalysis>,
    premiumState: UiState<BirthdatePremiumAnalysis>,
    onAnalyze: (String, String, String) -> Unit,
    onPremium: (String, String, String) -> Unit,
) {
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(id = R.string.action_birthdate_analysis),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = day,
                onValueChange = { if (it.length <= 2) day = it.filter { ch -> ch.isDigit() } },
                label = { Text(text = "GG") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                singleLine = true,
            )
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = month,
                onValueChange = { if (it.length <= 2) month = it.filter { ch -> ch.isDigit() } },
                label = { Text(text = "AA") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                singleLine = true,
            )
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = year,
                onValueChange = { if (it.length <= 4) year = it.filter { ch -> ch.isDigit() } },
                label = { Text(text = "YYYY") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                singleLine = true,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                modifier = Modifier.weight(1f).height(52.dp),
                onClick = { onAnalyze(day, month, year) },
            ) {
                Text(text = stringResource(id = R.string.cta_analyze))
            }
            Button(
                modifier = Modifier.weight(1f).height(52.dp),
                onClick = { onPremium(day, month, year) },
                enabled = isSubscribed,
            ) {
                Text(text = stringResource(id = R.string.cta_premium_report))
            }
        }
        if (!isSubscribed) {
            Text(
                text = stringResource(id = R.string.premium_locked),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        AnalysisResultCard(
            title = stringResource(id = R.string.analysis_result_title),
            isLoading = basicState is UiState.Loading,
            error = (basicState as? UiState.Error)?.message,
            content = when (basicState) {
                is UiState.Success -> {
                    val summary = basicState.data.summary
                    val highlights = basicState.data.highlights
                    @Composable {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = summary, style = MaterialTheme.typography.bodyLarge)
                            highlights.forEach {
                                Text(text = "• $it", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                else -> null
            },
        )

        if (isSubscribed) {
            AnalysisResultCard(
                title = stringResource(id = R.string.cta_premium_report),
                isLoading = premiumState is UiState.Loading,
                error = (premiumState as? UiState.Error)?.message,
                content = when (premiumState) {
                    is UiState.Success -> {
                        val report = premiumState.data.report
                        val transits = premiumState.data.transits
                        @Composable {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(text = report, style = MaterialTheme.typography.bodyLarge)
                                transits.forEach {
                                    Surface(tonalElevation = 2.dp, shape = MaterialTheme.shapes.medium) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(text = it.date, style = MaterialTheme.typography.labelMedium)
                                            Text(text = it.theme, style = MaterialTheme.typography.titleSmall)
                                            Text(text = it.description, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> null
                },
            )
        }
    }
}
