package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shee.casemanagement.data.Case
import com.shee.casemanagement.repositories.CaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CaseDetailViewModel(
    private val repository: CaseRepository,
    private val caseId: Int
) : ViewModel() {

    private val _case = MutableStateFlow<Case?>(null)
    val case: StateFlow<Case?> = _case

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _newCaseId = MutableStateFlow<Int>(-1) // To hold the ID of the newly saved case
    val newCaseId: StateFlow<Int> = _newCaseId

    fun loadCase() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getCaseById(caseId)
                result.fold(
                    onSuccess = { _case.value = it },
                    onFailure = { _error.value = it.localizedMessage ?: "Unknown error occurred" }
                )
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unexpected error occurred."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveCase(
        title: String,
        description: String,
        clientName: String,
        opposingParty: String,
        courtDate: String,
        status: String,
        onCaseSaved: (Int) -> Unit // Callback to return the new case ID
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val newCase = Case(
                    id = 0, // Let the repository handle ID generation
                    title = title,
                    description = description,
                    clientName = clientName,
                    opposingParty = opposingParty,
                    courtDate = courtDate,
                    status = status
                )
                val result = repository.addCase(newCase) // Assuming you have an addCase function
                result.fold(
                    onSuccess = { savedCaseId ->
                        _newCaseId.value = savedCaseId
                        onCaseSaved(savedCaseId) // Invoke the callback with the new ID
                    },
                    onFailure = {
                        _error.value = it.localizedMessage ?: "Failed to save case."
                        onCaseSaved(-1) // Indicate failure
                    }
                )
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unexpected error during save."
                onCaseSaved(-1) // Indicate failure
            } finally {
                _isLoading.value = false
            }
        }
    }

    init {
        loadCase()
    }
}