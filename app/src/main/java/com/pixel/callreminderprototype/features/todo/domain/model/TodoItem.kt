package com.pixel.callreminderprototype.features.todo.domain.model

/** Native to-do record persisted by TodoLocalDataSource and serialized through the local JSON codec. */
data class TodoItem(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val missed: Boolean = false
)
