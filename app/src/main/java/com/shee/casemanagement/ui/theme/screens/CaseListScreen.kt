package com.shee.casemanagement.ui.theme.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.shee.casemanagement.data.Case
import com.shee.casemanagement.navigation.AppRoutes
import com.shee.casemanagement.viewmodel.CaseListViewModel
import com.shee.casemanagement.viewmodel.CaseListViewModelFactory
import androidx.compose.runtime.remember
import com.shee.casemanagement.repositories.CaseRepositoryImpl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseListScreen(navController: NavHostController) {
    val caseRepository = remember { CaseRepositoryImpl() } // Instantiate CaseRepository
    val viewModel: CaseListViewModel = viewModel(factory = CaseListViewModelFactory(caseRepository))
    val cases = viewModel.cases.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val error = viewModel.error.collectAsState().value

    val defaultCaseTypes = listOf(
        "Traffic Case",
        "Marital Case",
        "Murder Case",
        "Theft Case",
        "Assault Case",
        "Property Dispute"
        // Add more case types as needed
    )

    // State to hold the message when no cases are available for payment
    var noCasesForPaymentMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Legal Cases") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(AppRoutes.CaseDetail.createRoute(-1))
            }) {
                Icon(Icons.Filled.Add, "Add new case")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { navController.navigate(AppRoutes.PaymentHistory.route) }) {
                    Text("Payment History")
                }
                Button(onClick = {
                    println("Navigate to Payment (Case Selection Needed)")
                    if (cases.isNotEmpty()) {
                        navController.navigate(AppRoutes.Payment.createRoute(cases.first().id))
                        noCasesForPaymentMessage = null // Clear any previous message
                    } else {
                        noCasesForPaymentMessage = "No cases available to make payment for."
                    }
                }) {
                    Text("Make Payment")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Display the "no cases" message if it's not null
            noCasesForPaymentMessage?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text("Quick Add Case:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                defaultCaseTypes.forEach { caseType ->
                    Button(onClick = {
                        navController.navigate(AppRoutes.CaseDetail.createRoute(-1, caseType))
                    }) {
                        Text(caseType)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Existing Cases:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            if (isLoading) {
                CircularProgressIndicator()
            } else if (error != null) {
                Text("Error loading cases: $error", color = MaterialTheme.colorScheme.error)
            } else if (cases.isEmpty()) {
                Text("No cases available.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cases) { case ->
                        CaseListItem(
                            case = case,
                            onCaseClick = { caseId ->
                                navController.navigate(AppRoutes.CaseDetail.createRoute(caseId))
                            },
                            onViewDetailsClick = { caseId ->
                                navController.navigate(AppRoutes.CaseDetail.createRoute(caseId))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CaseListItem(
    case: Case,
    onCaseClick: (Int) -> Unit,
    onViewDetailsClick: (Int) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCaseClick(case.id) } // Make the entire card clickable
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(case.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Client: ${case.clientName}")
            Text("Court Date: ${case.courtDate}") // Court date is already displayed here
            Text("Status: ${case.status}")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { onViewDetailsClick(case.id) }) {
                Text("View Details")
            }
        }
    }
}