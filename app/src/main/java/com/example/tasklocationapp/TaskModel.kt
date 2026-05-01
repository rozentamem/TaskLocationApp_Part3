package com.example.tasklocationapp

import java.util.UUID

data class TaskModel(
    val title: String,
    val date: String,
    val coords: String,
    var isDone: Boolean = false,
    val id: String = UUID.randomUUID().toString()
)
