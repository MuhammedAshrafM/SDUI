package com.moashraf.feature_sdui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.moashraf.ui.renderer.ServerDrivenRenderer
import com.moashraf.ui.renderer.rememberSduiState

@Composable
fun SduiScreen(screenId: String, modifier: Modifier = Modifier, viewModel: SduiViewModel = hiltViewModel()) {
    val uiState = viewModel.uiState.collectAsState()
    LaunchedEffect(screenId) { viewModel.load(screenId) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val s = uiState.value) {
            is SduiUiState.Loading -> CircularProgressIndicator()
            is SduiUiState.Error -> Text(text = s.message, color = MaterialTheme.colorScheme.error)
            is SduiUiState.Success -> {
                val state = rememberSduiState()
                ServerDrivenRenderer(node = s.envelope.node, state = state, onAction = viewModel::onAction, modifier = Modifier.fillMaxSize())
            }
        }
    }
} 