package com.shee.casemanagement.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shee.casemanagement.data.Notification
import com.shee.casemanagement.repositories.CaseRepositoryImpl
import com.shee.casemanagement.repositories.NotificationRepositoryImpl
import com.shee.casemanagement.viewmodel.CaseDetailViewModel
import com.shee.casemanagement.viewmodel.CaseDetailViewModelFactory
import com.shee.casemanagement.viewmodel.NotificationViewModel
import com.shee.casemanagement.viewmodel.NotificationViewModelFactory
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(caseId: Int) {
    val notificationRepository = remember { NotificationRepositoryImpl() }
    val notificationViewModel: NotificationViewModel = viewModel(factory = NotificationViewModelFactory(notificationRepository))
    val notifications = notificationViewModel.notifications.collectAsState().value
    val isLoading = notificationViewModel.isLoading.collectAsState().value
    val error = notificationViewModel.error.collectAsState().value

    val caseRepository = remember { CaseRepositoryImpl() }
    val caseDetailViewModel: CaseDetailViewModel = viewModel(
        factory = CaseDetailViewModelFactory(caseRepository, caseId),
        key = "CaseDetailViewModel_$caseId"
    )
    val caseState = caseDetailViewModel.case.collectAsState().value

    LaunchedEffect(Unit) {
        notificationViewModel.loadNotifications()
        caseDetailViewModel.loadCase()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Notifications") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (isLoading || caseDetailViewModel.isLoading.collectAsState().value) {
                CircularProgressIndicator()
            } else if (error != null || caseDetailViewModel.error.collectAsState().value != null) {
                Text(
                    "Error loading notifications or case details.",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                val paymentNotification = Notification(
                    id = -1, // Unique ID
                    title = "Payment Successful",
                    body = "Your payment has been processed successfully.",
                    createdAt = java.time.LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    isRead = false,
                    caseId = caseId
                )

                val courtDateNotification = caseState?.courtDate?.let {
                    Notification(
                        id = -2, // Unique ID
                        title = "Court Hearing Scheduled",
                        body = "Your court hearing is scheduled for $it.",
                        createdAt = java.time.LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        isRead = false,
                        caseId = caseId
                    )
                }

                val allNotifications = remember(notifications, courtDateNotification) {
                    listOf(paymentNotification) + notifications + listOfNotNull(courtDateNotification)
                }

                if (allNotifications.isEmpty()) {
                    Text("No notifications available.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allNotifications) { notification ->
                            NotificationItem(notification = notification, onMarkAsRead = notificationViewModel::markAsRead)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: Notification, onMarkAsRead: (Int) -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(notification.title, style = MaterialTheme.typography.titleMedium)
                Text(notification.body, style = MaterialTheme.typography.bodyMedium)
                Text("Created At: ${notification.createdAt}")
                if (!notification.isRead) {
                    Button(onClick = { onMarkAsRead(notification.id) }) {
                        Text("Mark as Read")
                    }
                } else {
                    Text("Read", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}