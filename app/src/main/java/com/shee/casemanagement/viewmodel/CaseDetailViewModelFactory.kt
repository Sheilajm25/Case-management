package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.shee.casemanagement.repositories.CaseRepository

class CaseDetailViewModelFactory(
    private val repository: CaseRepository,
    private val caseId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CaseDetailViewModel::class.java)) {
            return CaseDetailViewModel(repository, caseId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
