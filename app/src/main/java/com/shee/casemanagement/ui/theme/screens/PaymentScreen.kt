package com.shee.casemanagement.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.shee.casemanagement.navigation.AppRoutes
import com.shee.casemanagement.viewmodel.PaymentViewModel
import com.shee.casemanagement.viewmodel.PaymentViewModelFactory
import androidx.compose.runtime.remember
import com.shee.casemanagement.repositories.PaymentRepositoryImpl
import androidx.compose.runtime.LaunchedEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(navController: NavHostController, caseId: Int) {
    val paymentRepository = remember { PaymentRepositoryImpl() }
    val viewModel: PaymentViewModel = viewModel(factory = PaymentViewModelFactory(paymentRepository))
    val state = viewModel.paymentState.collectAsState().value

    if (state.paymentSuccess) {
        LaunchedEffect(Unit) {
            navController.navigate(AppRoutes.Notifications.route) {
                popUpTo(AppRoutes.Payment.createRoute(caseId)) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Make Payment") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Payment for Case $caseId", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.amount,
                onValueChange = { viewModel.onPaymentEvent(PaymentViewModel.PaymentUiEvent.AmountChanged(it)) },
                label = { Text("Amount (KES)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.onPaymentEvent(PaymentViewModel.PaymentUiEvent.InitiatePayment(caseId)) },
                enabled = !state.isLoading && state.amount.isNotBlank()
            ) {
                Text(if (state.isLoading) "Processing..." else "Pay")
            }

            state.error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            state.successMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}