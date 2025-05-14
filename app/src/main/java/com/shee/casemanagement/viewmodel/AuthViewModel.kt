package com.shee.casemanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.shee.casemanagement.repositories.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _registrationState = MutableStateFlow(RegistrationState())
    val registrationState: StateFlow<RegistrationState> = _registrationState

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState

    private val _otpVerificationState = MutableStateFlow(OtpVerificationState())
    val otpVerificationState: StateFlow<OtpVerificationState> = _otpVerificationState

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    private val _hasEnteredCaseDetails = MutableStateFlow(false) // New state
    val hasEnteredCaseDetails: StateFlow<Boolean> = _hasEnteredCaseDetails

    // Function to be called when case details are entered
    fun onCaseDetailsEntered() {
        _hasEnteredCaseDetails.value = true
    }

    fun onRegistrationEvent(event: RegistrationUiEvent) {
        when (event) {
            is RegistrationUiEvent.UsernameChanged -> _registrationState.update { it.copy(username = event.username) }
            is RegistrationUiEvent.EmailChanged -> _registrationState.update { it.copy(email = event.email) }
            is RegistrationUiEvent.PasswordChanged -> _registrationState.update { it.copy(password = event.password) }
            is RegistrationUiEvent.Submit -> registerUser()
        }
    }

    private fun registerUser() {
        _registrationState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.register(
                _registrationState.value.username,
                _registrationState.value.email,
                _registrationState.value.password
            ).onSuccess {
                _registrationState.update { it.copy(isLoading = false, isRegistered = true, successMessage = "Registration successful") }
            }.onFailure { error ->
                _registrationState.update { it.copy(isLoading = false, error = error.message) }
            }
        }
    }

    fun onLoginEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.UsernameChanged -> _loginState.update { it.copy(username = event.username) }
            is LoginUiEvent.PasswordChanged -> _loginState.update { it.copy(password = event.password) }
            is LoginUiEvent.Submit -> loginUser()
        }
    }

    private fun loginUser() {
        _loginState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.login(
                _loginState.value.username,
                _loginState.value.password
            ).onSuccess {
                _loginState.update { it.copy(isLoading = false, isLoggedIn = true, successMessage = "Login successful") }
            }.onFailure { error ->
                _loginState.update { it.copy(isLoading = false, error = error.message) }
            }
        }
    }

    fun sendVerificationCode(phoneNumber: String, onCodeSent: (String) -> Unit, onVerificationFailed: (FirebaseException) -> Unit) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            authRepository.sendVerificationCode(
                phoneNumber = phoneNumber,
                onCodeSent = { verificationId ->
                    _uiState.update { it.copy(isLoading = false) }
                    onCodeSent(verificationId)
                },
                onVerificationFailed = { exception ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = exception.message) }
                    onVerificationFailed(exception)
                }
            )
        }
    }

    fun verifyOtp(verificationId: String, otpCode: String, onResult: (Boolean) -> Unit) {
        _otpVerificationState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val isSuccess = authRepository.verifyOtp(verificationId, otpCode)
            _otpVerificationState.update { it.copy(isLoading = false, isVerificationSuccessful = isSuccess) }
            onResult(isSuccess)
        }
    }

    data class RegistrationState(
        val username: String = "",
        val email: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val isRegistered: Boolean = false,
        val successMessage: String? = null
    )

    sealed class RegistrationUiEvent() {
        data class UsernameChanged(val username: String) : RegistrationUiEvent()
        data class EmailChanged(val email: String) : RegistrationUiEvent()
        data class PasswordChanged(val password: String) : RegistrationUiEvent()
        object Submit : RegistrationUiEvent()
    }

    data class LoginState(
        val username: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val isLoggedIn: Boolean = false,
        val successMessage: String? = null
    )

    sealed class LoginUiEvent() {
        data class UsernameChanged(val username: String) : LoginUiEvent()
        data class PasswordChanged(val password: String) : LoginUiEvent()
        object Submit : LoginUiEvent()
    }

    data class OtpVerificationState(
        val isLoading: Boolean = false,
        val error: String? = null,
        val isVerificationSuccessful: Boolean = false
    )
}

