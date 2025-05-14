package com.shee.casemanagement.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shee.casemanagement.data.Payment
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.shee.casemanagement.repositories.PaymentRepositoryImpl
import com.shee.casemanagement.viewmodel.PaymentHistoryViewModel
import com.shee.casemanagement.viewmodel.PaymentHistoryViewModelFactory
import androidx.compose.runtime.remember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(navController: NavHostController) {
    val paymentRepository = remember { PaymentRepositoryImpl() }
    val viewModel: PaymentHistoryViewModel = viewModel(factory = PaymentHistoryViewModelFactory(paymentRepository))
    val payments = viewModel.payments.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val error = viewModel.error.collectAsState().value

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Payment History") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else if (error != null) {
                Text("Error loading payment history: $error", color = MaterialTheme.colorScheme.error)
            } else if (payments.isEmpty()) {
                Text("No payment history available.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(payments) { payment ->
                        PaymentHistoryItem(payment = payment)
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentHistoryItem(payment: Payment) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Amount: ${payment.amount}", style = MaterialTheme.typography.titleMedium)
            Text("Payment Date: ${payment.paymentDate}")
            Text("Status: ${payment.status}")
            Text("Case ID: ${payment.caseId}")
        }
    }
}