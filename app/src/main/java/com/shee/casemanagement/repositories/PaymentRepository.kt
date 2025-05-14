package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.Payment

interface PaymentRepository {
    suspend fun getPaymentHistory(): Result<List<Payment>>
    suspend fun recordPayment(caseId: Int, amount: Double, mpesaTransactionId: String?): Result<Payment>
}