package com.pengingat.tugas

data class Task(
    val id: Long,
    val title: String,
    val timeMillis: Long,
    val done: Boolean = false,
    val notified: Boolean = false
)
