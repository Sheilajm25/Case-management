package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.shee.casemanagement.repositories.CaseRepository

class CaseListViewModelFactory(private val caseRepository: CaseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CaseListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CaseListViewModel(caseRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}