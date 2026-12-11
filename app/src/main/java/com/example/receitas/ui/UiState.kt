package com.example.receitas.ui

import androidx.annotation.StringRes

/**
 * Estados possíveis de uma tela que depende de uma operação assíncrona.
 * Cada tela exibe um feedback diferente para cada estado.
 */
sealed interface UiState<out T> {
    /** Operação em andamento: mostra um indicador de progresso. */
    data object Loading : UiState<Nothing>

    /** Operação concluída, mas sem nada para mostrar (ex.: busca sem resultados). */
    data class Empty(@param:StringRes val messageRes: Int) : UiState<Nothing>

    /** Operação falhou: mostra a mensagem e um botão "Tentar novamente". */
    data class Error(@param:StringRes val messageRes: Int) : UiState<Nothing>

    /** Operação concluída com dados. */
    data class Success<T>(val data: T) : UiState<T>
}
