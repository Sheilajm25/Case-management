package com.shee.casemanagement.data

data class Payment(
    val id: Int,
    val caseId: Int,
    val amount: Double,
    val transactionDate: String,
    val status: String,
    val paymentDate: String,
    val mpesaTransactionId: String? = null
)