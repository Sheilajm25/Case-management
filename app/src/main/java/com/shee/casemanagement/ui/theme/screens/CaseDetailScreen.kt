package com.shee.casemanagement.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.shee.casemanagement.navigation.AppRoutes
import com.shee.casemanagement.repositories.CaseRepositoryImpl
import com.shee.casemanagement.viewmodel.CaseDetailViewModel
import com.shee.casemanagement.viewmodel.CaseDetailViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(navController: NavHostController, caseId: Int, caseTitle: String? = null) {
    val caseRepository = remember { CaseRepositoryImpl() }
    val viewModel: CaseDetailViewModel = viewModel(
        factory = CaseDetailViewModelFactory(caseRepository, caseId),
        key = "CaseDetailViewModel_$caseId"
    )

    val caseState = viewModel.case.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val error = viewModel.error.collectAsState().value

    var title by remember { mutableStateOf(caseTitle ?: "") }
    var description by remember { mutableStateOf(caseState?.description ?: "") }
    var clientName by remember { mutableStateOf(caseState?.clientName ?: "") }
    var opposingParty by remember { mutableStateOf(caseState?.opposingParty ?: "") }
    var courtDate by remember { mutableStateOf(caseState?.courtDate ?: "") }
    var status by remember { mutableStateOf(caseState?.status ?: "") }

    val isCaseDetailsEntered = remember {
        derivedStateOf {
            title.isNotBlank() && description.isNotBlank() && clientName.isNotBlank() &&
                    opposingParty.isNotBlank() && courtDate.isNotBlank() && status.isNotBlank()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (caseTitle.isNullOrBlank()) "New Case Details" else "Case Details") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(
                        text = "Oops! We couldn’t load the case details.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please check your internet connection and try again.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadCase() }) {
                        Text("Retry")
                    }
                }

                else -> {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Case Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Client Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = opposingParty,
                        onValueChange = { opposingParty = it },
                        label = { Text("Opposing Party") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = courtDate,
                        onValueChange = { courtDate = it },
                        label = { Text("Court Date") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = status,
                        onValueChange = { status = it },
                        label = { Text("Status") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            // Assuming you have a way to save the case details and get the new case ID
                            viewModel.saveCase(title, description, clientName, opposingParty, courtDate, status) { newCaseId ->
                                if (newCaseId != -1) { // Check if save was successful (adjust logic as needed)
                                    navController.navigate(AppRoutes.Registration.createRoute(newCaseId)) {
                                        // Optionally clear the back stack up to CaseList if needed
                                        // popUpTo(AppRoutes.CaseList.route) { inclusive = false }
                                    }
                                } else {
                                    // Handle the error case if saving fails
                                    // For now, let's just print a message
                                    println("Error saving case details.")
                                }
                            }
                        },
                        enabled = isCaseDetailsEntered.value && !isLoading // Disable button while loading
                    ) {
                        Text(if (isLoading) "Saving Case..." else "Save Case & Proceed")
                    }
                }
            }
        }
    }
}