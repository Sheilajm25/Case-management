package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.Case

class CaseRepositoryImpl : CaseRepository {
    private val cases = mutableListOf(
        Case(1, "Land Dispute", "Boundary issue with neighbor", "John Doe", "Jane Smith", "2025-06-15", "Open"),
        Case(2, "Contract Breach", "Failure to fulfill agreement terms", "Acme Corp", "Beta Ltd", "2025-07-01", "Pending")
    )
    private var nextId = 3 // Simple way to generate IDs

    override suspend fun getAllCases(): Result<List<Case>> {
        return Result.success(cases)
    }

    override suspend fun getCaseById(caseId: Int): Result<Case?> {
        return Result.success(cases.find { it.id == caseId })
    }

    override suspend fun addCase(case: Case): Result<Int> {
        val newCase = case.copy(id = nextId++)
        cases.add(newCase)
        return Result.success(newCase.id)
    }
}