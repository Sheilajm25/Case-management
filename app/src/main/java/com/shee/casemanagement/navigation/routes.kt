package com.shee.casemanagement.navigation

sealed class AppRoutes(val route: String) {
    object Splash : AppRoutes("splash")
    object Registration : AppRoutes("registration/{caseId}") {
        fun createRoute(caseId: Int) = "registration/$caseId"
    }
    object Login : AppRoutes("login/{caseId}") {
        fun createRoute(caseId: Int) = "login/$caseId"
    }
    object EnterPhoneNumber : AppRoutes("enter_phone")

    object OtpVerification : AppRoutes("otp_verification/{phoneNumber}/{verificationId}") {
        fun createRoute(phoneNumber: String, verificationId: String): String {
            return "otp_verification/$phoneNumber/$verificationId"
        }
    }

    object Notifications : AppRoutes("notifications")
    object CaseDetail : AppRoutes("case_detail/{caseId}?caseTitle={caseTitle}") {
        fun createRoute(caseId: Int = -1, caseTitle: String? = null): String {
            return "case_detail/$caseId${if (caseTitle != null) "?caseTitle=$caseTitle" else ""}"
        }
    }
    object CaseList : AppRoutes("case_list")
    object Payment : AppRoutes("payment/{caseId}") {
        fun createRoute(caseId: Int) = "payment/$caseId"
    }
    object PaymentHistory : AppRoutes("payment_history")
}