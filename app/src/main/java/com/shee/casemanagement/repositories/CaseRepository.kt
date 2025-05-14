package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.Case

interface CaseRepository {
    suspend fun getAllCases(): Result<List<Case>>
    suspend fun getCaseById(caseId: Int): Result<Case?>
    suspend fun addCase(case: Case): Result<Int>
}