package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuxlogic.shiftiq.mobile.core.common.result.AppResult
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.LoginUseCase
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.RegisterUseCase
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.SendOtpUseCase
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val loginUseCase: LoginUseCase,
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()
    private var verifiedEmail: String = ""

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onOtpCodeChanged(value: String) {
        _uiState.update { it.copy(otpCode = value.filter(Char::isDigit).take(6), errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun sendOtp() {
        val email = _uiState.value.email.trim()
        if (!RegisterUiState(email = email).isEmailValid) {
            _uiState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = runCatching { sendOtpUseCase(email) }.getOrElse {
                _uiState.update { state -> state.copy(isLoading = false, errorMessage = it.message ?: "No se pudo enviar el código.") }
                return@launch
            }
            when (result) {
                is AppResult.Success -> {
                    verifiedEmail = email
                    _uiState.update { it.copy(isLoading = false, step = RegisterStep.VERIFY_OTP, otpCode = "", errorMessage = null) }
                }
                is AppResult.Failure -> _uiState.update { it.copy(isLoading = false, errorMessage = result.error.message) }
            }
        }
    }

    fun verifyOtp() {
        val state = _uiState.value
        if (!state.isOtpCodeComplete) {
            _uiState.update { it.copy(errorMessage = "Ingresa el código de 6 dígitos enviado a tu correo.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = runCatching { verifyOtpUseCase(verifiedEmail, state.otpCode) }.getOrElse {
                _uiState.update { current -> current.copy(isLoading = false, errorMessage = it.message ?: "No se pudo verificar el código.") }
                return@launch
            }
            when (result) {
                is AppResult.Success -> {
                    if (result.data) {
                        _uiState.update { it.copy(isLoading = false, step = RegisterStep.CREATE_PASSWORD, errorMessage = null) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "El código ingresado es incorrecto o ha expirado.") }
                    }
                }
                is AppResult.Failure -> _uiState.update { it.copy(isLoading = false, errorMessage = result.error.message) }
            }
        }
    }

    fun createAccount(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.password.length < 8) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres.") }
            return
        }
        if (!state.passwordsMatch) {
            _uiState.update { it.copy(errorMessage = "Las contraseñas no coinciden.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val registration = runCatching { registerUseCase(verifiedEmail, state.password) }.getOrElse {
                _uiState.update { current -> current.copy(isLoading = false, errorMessage = it.message ?: "No se pudo crear la cuenta.") }
                return@launch
            }
            if (registration is AppResult.Failure) {
                _uiState.update { it.copy(isLoading = false, errorMessage = registration.error.message) }
                return@launch
            }

            val login = runCatching { loginUseCase(verifiedEmail, state.password) }.getOrElse {
                _uiState.update { current -> current.copy(isLoading = false, errorMessage = it.message ?: "La cuenta se creó, pero no se pudo iniciar sesión.") }
                return@launch
            }
            when (login) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                    onSuccess()
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = "La cuenta se creó, pero no se pudo iniciar sesión: ${login.error.message}")
                }
            }
        }
    }

    fun onBack(onExit: () -> Unit) {
        when (_uiState.value.step) {
            RegisterStep.ENTER_EMAIL -> onExit()
            RegisterStep.VERIFY_OTP -> _uiState.update {
                it.copy(step = RegisterStep.ENTER_EMAIL, errorMessage = null)
            }
            RegisterStep.CREATE_PASSWORD -> _uiState.update {
                it.copy(step = RegisterStep.VERIFY_OTP, errorMessage = null)
            }
        }
    }
}
