package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.register

enum class RegisterStep {
    ENTER_EMAIL,
    VERIFY_OTP,
    CREATE_PASSWORD
}

data class RegisterUiState(
    val step: RegisterStep = RegisterStep.ENTER_EMAIL,
    val email: String = "",
    val otpCode: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isEmailValid: Boolean
        get() = email.trim().contains('@')

    val isOtpCodeComplete: Boolean
        get() = otpCode.length == 6

    val passwordsMatch: Boolean
        get() = password == confirmPassword
}
