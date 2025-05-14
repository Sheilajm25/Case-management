package com.shee.casemanagement.data

import java.time.LocalDateTime

data class Notification(
    val id: Int,
    val title: String,
    val body: String,
    val createdAt: String,
    val isRead: Boolean = false,
    val caseId: Int = -1
)