package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.shee.casemanagement.repositories.PaymentRepository

class PaymentHistoryViewModelFactory(private val paymentRepository: PaymentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaymentHistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PaymentHistoryViewModel(paymentRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}