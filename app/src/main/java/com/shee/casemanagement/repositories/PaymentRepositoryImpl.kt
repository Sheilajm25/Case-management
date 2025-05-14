package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.Payment
import java.util.Date
import java.text.SimpleDateFormat

class PaymentRepositoryImpl : PaymentRepository {
    private val payments = mutableListOf<Payment>()
    private var nextId = 1

    override suspend fun getPaymentHistory(): Result<List<Payment>> {
        return Result.success(payments)
    }

    override suspend fun recordPayment(caseId: Int, amount: Double, mpesaTransactionId: String?): Result<Payment> {
        val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(Date())
        val newPayment = Payment(
            id = nextId++,
            caseId = caseId,
            amount = amount,
            transactionDate = currentDate, // Using currentDate for transactionDate
            status = "Pending",
            paymentDate = currentDate,   // Using currentDate for paymentDate as well
            mpesaTransactionId = mpesaTransactionId
        )
        payments.add(newPayment)
        return Result.success(newPayment)
    }
}