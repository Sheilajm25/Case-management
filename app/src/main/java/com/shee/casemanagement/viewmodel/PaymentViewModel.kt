package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shee.casemanagement.repositories.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PaymentViewModel(private val paymentRepository: PaymentRepository) : ViewModel() {
    private val _paymentState = MutableStateFlow(PaymentState())
    val paymentState: StateFlow<PaymentState> = _paymentState

    fun onPaymentEvent(event: PaymentUiEvent) {
        when (event) {
            is PaymentUiEvent.AmountChanged -> _paymentState.update { it.copy(amount = event.amount) }
            is PaymentUiEvent.InitiatePayment -> recordPayment(event.caseId, _paymentState.value.amount.toDoubleOrNull() ?: 0.0)
        }
    }

    private fun recordPayment(caseId: Int, amount: Double) {
        _paymentState.update { it.copy(isLoading = true, error = null, paymentSuccess = false) }
        viewModelScope.launch {
            paymentRepository.recordPayment(caseId, amount, null)
                .onSuccess {
                    _paymentState.update { it.copy(isLoading = false, paymentSuccess = true, successMessage = "Payment recorded") }
                }
                .onFailure { error ->
                    _paymentState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    data class PaymentState(
        val amount: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val paymentSuccess: Boolean = false,
        val successMessage: String? = null
    )

    sealed class PaymentUiEvent() {
        data class AmountChanged(val amount: String) : PaymentUiEvent()
        data class InitiatePayment(val caseId: Int) : PaymentUiEvent()
    }
}