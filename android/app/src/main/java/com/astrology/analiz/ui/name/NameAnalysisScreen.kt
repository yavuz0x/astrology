package com.astrology.analiz.ui.name

import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.astrology.analiz.R
import com.astrology.analiz.ui.components.AnalysisResultCard
import com.astrology.analiz.ui.state.UiState

@Composable
fun NameAnalysisRoute(
    viewModel: NameAnalysisViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    NameAnalysisScreen(
        uiState = state,
        onSubmit = { fullname -> viewModel.submit(fullname) },
        onReset = viewModel::reset,
    )
}

@Composable
fun NameAnalysisScreen(
    uiState: UiState<com.astrology.analiz.domain.model.NameAnalysis>,
    onSubmit: (String) -> Unit,
    onReset: () -> Unit,
) {
    var fullname by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onReset() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(id = R.string.action_name_analysis),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = fullname,
            onValueChange = { fullname = it },
            label = { Text(text = stringResource(id = R.string.placeholder_fullname)) },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            onClick = { onSubmit(fullname) },
        ) {
            Text(text = stringResource(id = R.string.cta_analyze))
        }

        AnalysisResultCard(
            title = stringResource(id = R.string.analysis_result_title),
            isLoading = uiState is UiState.Loading,
            error = (uiState as? UiState.Error)?.message,
            content = when (uiState) {
                is UiState.Success -> {
                    val analysis = uiState.data.analysis
                    @Composable {
                        Text(
                            text = analysis,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Start,
                        )
                    }
                }
                else -> null
            },
        )
    }
}
