package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.recovery

enum class RecoveryStep {
    EMAIL,
    RESET_PASSWORD
}

data class RecoveryUiState(
    val step: RecoveryStep = RecoveryStep.EMAIL,
    val email: String = "",
    val emailError: String? = null,
    val recoveryToken: String = "",
    val tokenError: String? = null,
    val newPassword: String = "",
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isEmailValid: Boolean
        get() = email.trim().isNotBlank() && email.trim().contains('@')
}
