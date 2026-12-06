package com.pixel.callreminderprototype.core.presentation.events

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Process-local stream for short-lived UI messages emitted by native features.
 *
 * The app shell owns presentation; feature layers only publish messages.
 */
object NativeUiEventBus {
    private val _messages = MutableSharedFlow<String>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val messages = _messages.asSharedFlow()

    suspend fun showMessage(message: String) {
        val normalized = message.trim()
        if (normalized.isNotEmpty()) {
            _messages.emit(normalized)
        }
    }
}
