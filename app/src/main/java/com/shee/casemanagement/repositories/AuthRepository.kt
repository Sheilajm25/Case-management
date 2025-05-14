package com.shee.casemanagement.repositories

import android.app.Activity
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject

interface AuthRepository {
    suspend fun sendVerificationCode(
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onVerificationFailed: (FirebaseException) -> Unit
    )

    suspend fun verifyOtp(verificationId: String, otpCode: String): Boolean

    suspend fun register(username: String, email: String, password: String): Result<Unit>

    suspend fun login(username: String, password: String): Result<Unit>

    suspend fun getVerificationIdForNumber(phoneNumber: String): String?
}

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val context: Activity // ✅ now required and non-null
) : AuthRepository {

    private val TAG = "AuthRepositoryImpl"
    private val verificationIdMap = mutableMapOf<String, String>()

    override suspend fun sendVerificationCode(
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onVerificationFailed: (FirebaseException) -> Unit
    ) {
        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(context) // ✅ safe usage
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    Log.d(TAG, "onVerificationCompleted: ${credential.smsCode}")
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    Log.w(TAG, "onVerificationFailed: ${e.message}")
                    onVerificationFailed(e)
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    Log.d(TAG, "onCodeSent: $verificationId")
                    verificationIdMap[phoneNumber] = verificationId
                    onCodeSent(verificationId)
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override suspend fun verifyOtp(verificationId: String, otpCode: String): Boolean {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
            firebaseAuth.signInWithCredential(credential).await()
            Log.d(TAG, "verifyOtp: OTP verification successful")
            true
        } catch (e: Exception) {
            Log.w(TAG, "verifyOtp: OTP verification failed", e)
            false
        }
    }

    override suspend fun register(username: String, email: String, password: String): Result<Unit> {
        // In a real app, you would send this data to your backend or use Firebase Auth
        Log.d(TAG, "register: Username=$username, Email=$email, Password=$password (Placeholder)")
        // Simulate success
        return Result.success(Unit)
        // In case of failure:
        // return Result.failure(Exception("Registration failed"))
    }

    override suspend fun login(username: String, password: String): Result<Unit> {
        // In a real app, you would authenticate with your backend or Firebase Auth
        Log.d(TAG, "login: Username=$username, Password=$password (Placeholder)")
        // Simulate success
        return Result.success(Unit)
        // In case of failure:
        // return Result.failure(Exception("Login failed"))
    }

    override suspend fun getVerificationIdForNumber(phoneNumber: String): String? {
        return verificationIdMap[phoneNumber]
    }
}