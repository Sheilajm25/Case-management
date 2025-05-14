package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shee.casemanagement.data.Case
import com.shee.casemanagement.repositories.CaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CaseListViewModel(private val caseRepository: CaseRepository) : ViewModel() {
    private val _cases = MutableStateFlow<List<Case>>(emptyList())
    val cases: StateFlow<List<Case>> = _cases

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadCases()
    }

    private fun loadCases() {
        _isLoading.update { true }
        viewModelScope.launch {
            caseRepository.getAllCases()
                .onSuccess { _cases.update { it } }
                .onFailure { throwable ->
                    _error.update { (throwable as? Exception)?.message }
                }
            _isLoading.update { false }
        }
    }
}