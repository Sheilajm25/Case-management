package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shee.casemanagement.data.Payment
import com.shee.casemanagement.repositories.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PaymentHistoryViewModel(private val paymentRepository: PaymentRepository) : ViewModel() {
    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    val payments: StateFlow<List<Payment>> = _payments

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadPaymentHistory()
    }

    private fun loadPaymentHistory() {
        _isLoading.update { true }
        viewModelScope.launch {
            paymentRepository.getPaymentHistory()
                .onSuccess { _payments.update { it } }
                .onFailure { throwable -> // Rename to throwable for clarity
                    _error.update { (throwable as? Exception)?.message }
                }
            _isLoading.update { false }
        }
    }
}