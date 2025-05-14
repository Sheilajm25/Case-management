package com.shee.casemanagement.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shee.casemanagement.ui.theme.screens.*

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController(), startDestination: String = AppRoutes.Splash.route) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(AppRoutes.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(
            route = AppRoutes.Registration.route,
            arguments = listOf(navArgument("caseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getInt("caseId") ?: -1
            RegistrationScreen(navController = navController, caseId = caseId)
        }
        composable(
            route = AppRoutes.Login.route,
            arguments = listOf(navArgument("caseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getInt("caseId") ?: -1
            LoginScreen(navController = navController, caseId = caseId)
        }
        composable(AppRoutes.EnterPhoneNumber.route) {
            EnterPhoneNumberScreen(navController = navController)
        }
        composable(
            route = AppRoutes.OtpVerification.route,
            arguments = listOf(
                navArgument("phoneNumber") { type = NavType.StringType },
                navArgument("verificationId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber")
            val verificationId = backStackEntry.arguments?.getString("verificationId")

            if (phoneNumber != null && verificationId != null) {
                OTPVerificationScreen(navController = navController, phoneNumber = phoneNumber, verificationId = verificationId)
            } else {
                println("Error: Missing phoneNumber or verificationId arguments for OTPVerificationScreen")
            }
        }
        composable(AppRoutes.Notifications.route) {
            NotificationScreen(caseId = -1) // Still provide a default caseId
        }
        composable(
            route = AppRoutes.CaseDetail.route,
            arguments = listOf(
                navArgument("caseId") { type = NavType.IntType },
                navArgument("caseTitle") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val caseId: Int = backStackEntry.arguments?.getInt("caseId") ?: -1 // Default to -1 for new case
            val caseTitle: String? = backStackEntry.arguments?.getString("caseTitle")
            CaseDetailScreen(navController = navController, caseId = caseId, caseTitle = caseTitle)
        }
        composable(AppRoutes.CaseList.route) {
            CaseListScreen(navController = navController)
        }
        composable(
            route = AppRoutes.Payment.route,
            arguments = listOf(navArgument("caseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val caseId: Int = backStackEntry.arguments?.getInt("caseId") ?: -1 // Default to -1
            PaymentScreen(navController = navController, caseId = caseId)
        }
        composable(AppRoutes.PaymentHistory.route) {
            PaymentHistoryScreen(navController = navController)
        }
    }
}