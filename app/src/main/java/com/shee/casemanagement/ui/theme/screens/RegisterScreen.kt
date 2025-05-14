package com.shee.casemanagement.ui.theme.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.shee.casemanagement.navigation.AppRoutes
import com.shee.casemanagement.repositories.AuthRepositoryImpl
import com.shee.casemanagement.viewmodel.AuthViewModel
import com.shee.casemanagement.viewmodel.AuthViewModelFactory

@Composable
fun RegistrationScreen(
    navController: NavHostController,
    caseId: Int
) {
    val context = LocalContext.current
    val authRepository = remember {
        val activity = context as? Activity
            ?: throw IllegalStateException("Context is not an Activity")
        AuthRepositoryImpl(FirebaseAuth.getInstance(), activity)
    }
    val factory = remember { AuthViewModelFactory(authRepository) }
    val viewModel: AuthViewModel = viewModel(factory = factory)
    val state = viewModel.registrationState.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Register", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.username,
            onValueChange = { viewModel.onRegistrationEvent(AuthViewModel.RegistrationUiEvent.UsernameChanged(it)) },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onRegistrationEvent(AuthViewModel.RegistrationUiEvent.EmailChanged(it)) },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.onRegistrationEvent(AuthViewModel.RegistrationUiEvent.PasswordChanged(it)) },
            label = { Text("Password") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.onRegistrationEvent(AuthViewModel.RegistrationUiEvent.Submit) },
            enabled = !state.isLoading
        ) {
            Text(if (state.isLoading) "Registering..." else "Register")
        }

        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }
        if (state.successMessage != null) {
            Text(state.successMessage, color = MaterialTheme.colorScheme.primary)
        }

        if (state.isRegistered) {
            LaunchedEffect(Unit) {
                navController.navigate(AppRoutes.CaseList.route) {
                    popUpTo(AppRoutes.Registration.route) { inclusive = true }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.navigate(AppRoutes.Login.createRoute(caseId)) }) {
            Text("Already have an account? Login")
        }
    }
}