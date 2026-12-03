package br.unaerp.hunterdex.ui

/**
 * Estados possíveis de uma operação assíncrona exibida na tela.
 * Inspirado no `SuspendState` visto em aula.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
}
