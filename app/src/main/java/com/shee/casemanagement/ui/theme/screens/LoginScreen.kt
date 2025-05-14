package com.shee.casemanagement.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.shee.casemanagement.navigation.AppRoutes
import com.shee.casemanagement.viewmodel.AuthViewModel

@Composable
fun LoginScreen(navController: NavHostController, caseId: Int, viewModel: AuthViewModel = viewModel()) {
    val state = viewModel.loginState.collectAsState().value
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.username,
            onValueChange = { viewModel.onLoginEvent(AuthViewModel.LoginUiEvent.UsernameChanged(it)) },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.onLoginEvent(AuthViewModel.LoginUiEvent.PasswordChanged(it)) },
            label = { Text("Password") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (passwordVisible) PasswordVisualTransformation() else PasswordVisualTransformation(),
            trailingIcon = {
                val imageVector = if (passwordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff

                val description = if (passwordVisible) "Hide password" else "Show password"
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = imageVector, contentDescription = description)
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { viewModel.onLoginEvent(AuthViewModel.LoginUiEvent.Submit) }, enabled = !state.isLoading) {
            Text(if (state.isLoading) "Logging in..." else "Login")
        }

        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }
        if (state.successMessage != null) {
            Text(state.successMessage, color = MaterialTheme.colorScheme.primary)
        }

        if (state.isLoggedIn) {
            LaunchedEffect(Unit) {
                navController.navigate(AppRoutes.CaseList.route) {
                    popUpTo(AppRoutes.Login.route) { inclusive = true }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.navigate(AppRoutes.Registration.createRoute(caseId)) }) {
            Text("Don't have an account? Register")
        }
    }
}