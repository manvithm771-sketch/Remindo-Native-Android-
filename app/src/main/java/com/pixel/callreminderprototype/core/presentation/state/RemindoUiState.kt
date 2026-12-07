package com.pixel.callreminderprototype.core.presentation.state

/**
 * Standard state for native feature screens.
 *
 * Empty collections belong in Success(data) and are interpreted by the
 * screen as an empty state. Error contains a safe, user-presentable message;
 * exception objects and Android types must not cross into the UI layer.
 */
sealed interface RemindoUiState<out T> {
    data object Loading : RemindoUiState<Nothing>

    data class Success<T>(
        val data: T
    ) : RemindoUiState<T>

    data class Error(
        val message: String
    ) : RemindoUiState<Nothing>
}
