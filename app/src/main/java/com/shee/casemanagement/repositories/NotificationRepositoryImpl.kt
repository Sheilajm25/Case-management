package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.Notification
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class NotificationRepositoryImpl : NotificationRepository {
    override suspend fun getNotifications(caseId: Int?): Result<List<Notification>> {
        delay(100)
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        val allNotifications = listOf(
            Notification(1, "Case Update", "The hearing for case #123 has been scheduled for May 20th.", LocalDateTime.now().minusDays(2).format(formatter), false, 123),
            Notification(2, "Payment Reminder", "Your payment for case #456 is due on May 15th.", LocalDateTime.now().minusHours(5).format(formatter), true, 456),
            Notification(3, "New Document", "A new document has been uploaded for case #789.", LocalDateTime.now().format(formatter), false, 789),
            // ... more notifications
        )

        return Result.success(
            if (caseId != null) {
                allNotifications.filter { it.caseId == caseId || it.caseId == -1 } // Example filtering logic
            } else {
                allNotifications
            }
        )
    }

    override suspend fun markAsRead(notificationId: Int): Result<Unit> {
        return Result.success(Unit)
    }
}