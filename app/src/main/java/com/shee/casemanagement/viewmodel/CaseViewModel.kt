package com.shee.casemanagement.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.shee.casemanagement.data.Case

class CaseViewModel : ViewModel() {
    private val _cases = MutableLiveData<List<Case>>()
    val cases: LiveData<List<Case>> = _cases

    init {
        _cases.value = listOf(
            Case(1, "Land Dispute", "Boundary issue with neighbor", "John Doe", "Jane Smith", "2025-06-15", "Open"),
            Case(2, "Contract Breach", "Failure to fulfill agreement terms", "Acme Corp", "Beta Ltd", "2025-07-01", "Pending")
        )
    }

    fun addCase(newCase: Case) {
        val currentCases = _cases.value.orEmpty().toMutableList()
        currentCases.add(newCase.copy(id = currentCases.size + 1))
        _cases.value = currentCases
    }

}