package com.shee.casemanagement.data

data class Case(
    val id: Int,
    val title: String,
    val description: String,
    val clientName: String,
    val opposingParty: String,
    val courtDate: String,
    val status: String
)