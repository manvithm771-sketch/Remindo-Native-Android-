package com.pixel.callreminderprototype.features.todo.domain.model

/** Native to-do record persisted by TodoStore and serialized through the JS bridge. */
data class TodoItem(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val missed: Boolean = false
)
