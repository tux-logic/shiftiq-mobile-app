package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.recovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuxlogic.shiftiq.mobile.core.common.result.onFailure
import com.tuxlogic.shiftiq.mobile.core.common.result.onSuccess
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.RequestPasswordRecoveryUseCase
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecoveryViewModel @Inject constructor(
    private val requestPasswordRecoveryUseCase: RequestPasswordRecoveryUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecoveryUiState())
    val uiState: StateFlow<RecoveryUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onRecoveryTokenChanged(value: String) {
        _uiState.update { it.copy(recoveryToken = value, tokenError = null, errorMessage = null) }
    }

    fun onNewPasswordChanged(value: String) {
        _uiState.update { it.copy(newPassword = value, passwordError = null, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRequestRecovery() {
        val email = _uiState.value.email.trim()
        val emailError = when {
            email.isBlank() -> "Ingresa tu correo electrónico."
            !email.contains('@') -> "Ingresa un correo electrónico válido."
            else -> null
        }
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError, errorMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, emailError = null) }
            val result = runCatching { requestPasswordRecoveryUseCase(email) }.getOrElse { exception ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "No se pudo enviar el token de recuperación.")
                }
                return@launch
            }
            result.onSuccess {
                _uiState.update {
                    it.copy(isLoading = false, step = RecoveryStep.RESET_PASSWORD, recoveryToken = "", errorMessage = null)
                }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }

    fun onResetPassword(onSuccess: () -> Unit = {}) {
        val state = _uiState.value
        val tokenError = if (state.recoveryToken.trim().isEmpty()) {
            "Ingresa el token de recuperación."
        } else {
            null
        }
        val passwordError = if (state.newPassword.length < 8) {
            "La contraseña debe tener al menos 8 caracteres."
        } else {
            null
        }
        if (tokenError != null || passwordError != null) {
            _uiState.update {
                it.copy(tokenError = tokenError, passwordError = passwordError, errorMessage = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, tokenError = null, passwordError = null)
            }
            val result = runCatching {
                resetPasswordUseCase(
                    token = state.recoveryToken.trim(),
                    newPassword = state.newPassword
                )
            }.getOrElse { exception ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "No se pudo actualizar la contraseña.")
                }
                return@launch
            }
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                onSuccess()
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }
}
