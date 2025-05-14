package com.shee.casemanagement.ui.theme.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterPhoneNumberScreen(navController: NavHostController) {
    val context = LocalContext.current as Activity
    val authRepository = remember { AuthRepositoryImpl(context = context) }
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository))
    var phoneNumber by remember { mutableStateOf("") }

    val uiState by authViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Enter Your Phone Number", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions.Default,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (phoneNumber.isNotBlank()) {
                    authViewModel.sendVerificationCode(
                        phoneNumber = phoneNumber,
                        onCodeSent = { verificationId ->
                            navController.navigate(
                                AppRoutes.OtpVerification.createRoute(
                                    phoneNumber = phoneNumber,
                                    verificationId = verificationId // <-- Pass the verificationId!
                                )
                            )
                        },
                        onVerificationFailed = { firebaseException ->
                            println("Verification failed: ${firebaseException.message}")
                            // TODO: Implement UI to show this error message to the user (e.g., Snackbar)
                        }
                    )
                } else {
                    // TODO: Implement UI to show a message that the phone number cannot be blank
                }
            },
            enabled = !uiState.isLoading
        ) {
            Text("Send OTP")
        }

        if (uiState.isLoading) {
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator()
        }

        uiState.errorMessage?.let { errorMessage ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}


