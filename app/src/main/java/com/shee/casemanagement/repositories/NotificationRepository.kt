package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.Notification

interface NotificationRepository {
    suspend fun getNotifications(caseId: Int? = null): Result<List<Notification>>
    suspend fun markAsRead(notificationId: Int): Result<Unit>
}

