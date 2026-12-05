package com.pixel.callreminderprototype.core.presentation.state

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * Small shared base for native feature ViewModels.
 *
 * Persistent feature data remains in repositories/stores. This class owns
 * only in-memory screen state and transient UI events.
 */
abstract class RemindoViewModel<State : Any, Event : Any>(
    initialState: State
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(initialState)
    val uiState: StateFlow<State> = mutableUiState.asStateFlow()

    private val eventChannel = Channel<Event>(capacity = Channel.BUFFERED)
    val uiEvents: Flow<Event> = eventChannel.receiveAsFlow()

    protected fun updateUiState(reducer: (State) -> State) {
        mutableUiState.update(reducer)
    }

    protected suspend fun sendUiEvent(event: Event) {
        eventChannel.send(event)
    }
}
