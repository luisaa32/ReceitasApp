package com.example.receitas.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.receitas.R
import com.example.receitas.ui.UiState

/**
 * Mostra o feedback certo para cada estado: carregando, vazio, erro ou o conteúdo.
 * Todas as telas usam este componente, então o comportamento é o mesmo no app inteiro.
 */
@Composable
fun <T> StateContent(
    state: UiState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    when (state) {
        is UiState.Loading -> LoadingView(modifier)
        is UiState.Empty -> MessageView(emoji = "🍽️", messageRes = state.messageRes, modifier = modifier)
        is UiState.Error -> MessageView(
            emoji = "⚠️",
            messageRes = state.messageRes,
            modifier = modifier,
            actionLabelRes = R.string.action_retry,
            onAction = onRetry
        )
        is UiState.Success -> content(state.data)
    }
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun MessageView(
    emoji: String,
    @StringRes messageRes: Int,
    modifier: Modifier = Modifier,
    @StringRes actionLabelRes: Int? = null, // opcional: só mostra o botão se houver ação
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        // Só desenha o botão quando os dois valores opcionais existem
        if (actionLabelRes != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction) { Text(stringResource(actionLabelRes)) }
        }
    }
}
