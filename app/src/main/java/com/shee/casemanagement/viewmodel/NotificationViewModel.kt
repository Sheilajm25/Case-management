package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shee.casemanagement.data.Notification
import com.shee.casemanagement.repositories.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationViewModel(private val notificationRepository: NotificationRepository) : ViewModel() {
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadNotifications()
    }

    fun loadNotifications(caseId: Int? = null) {
        _isLoading.update { true }
        viewModelScope.launch {
            notificationRepository.getNotifications(caseId)
                .onSuccess { _notifications.update { it } }
                .onFailure { throwable ->
                    _error.update { (throwable as? Exception)?.message }
                }
            _isLoading.update { false }
        }
    }

    fun markAsRead(notificationId: Int) {
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
                .onSuccess { loadNotifications() } // Reload all notifications
                .onFailure { error ->
                    // Handle error, maybe update a UI state
                }
        }
    }

    class NotificationViewModelFactory(private val notificationRepository: NotificationRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return NotificationViewModel(notificationRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}