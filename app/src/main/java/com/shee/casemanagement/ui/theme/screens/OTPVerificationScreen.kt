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
import com.shee.casemanagement.navigation.AppRoutes
import com.shee.casemanagement.repositories.AuthRepositoryImpl
import com.shee.casemanagement.viewmodel.AuthViewModel
import com.shee.casemanagement.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OTPVerificationScreen(
    navController: NavHostController,
    phoneNumber: String,
    verificationId: String
) {
    val context = LocalContext.current
    val activity = context as? Activity

    if (activity == null) {
        LaunchedEffect(Unit) {
            navController.popBackStack()
        }
        return
    }

    val authRepository = remember { AuthRepositoryImpl(context = activity) }
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository))

    var otpCode by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Verify OTP sent to $phoneNumber")
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = otpCode,
                onValueChange = {
                    otpCode = it
                    otpError = null // clear error as user types
                },
                label = { Text("OTP Code") },
                isError = otpError != null,
                singleLine = true
            )

            // Inline error message
            otpError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                // Basic validation
                if (otpCode.isBlank()) {
                    otpError = "Please enter the OTP."
                    return@Button
                }
                if (otpCode.length < 6) {
                    otpError = "OTP must be at least 6 digits."
                    return@Button
                }

                authViewModel.verifyOtp(verificationId, otpCode) { isSuccess ->
                    if (isSuccess) {
                        navController.navigate(AppRoutes.CaseList.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    } else {
                        CoroutineScope(Dispatchers.Main).launch {
                            snackbarHostState.showSnackbar(
                                message = "OTP verification failed. Please check the code and try again.",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                }
            }) {
                Text("Verify OTP")
            }
        }
    }
}
