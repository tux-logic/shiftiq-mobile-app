package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.register

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.tuxlogic.shiftiq.mobile.core.localization.LocalizedText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthErrorBanner
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthLabeledField
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthPrimaryButton
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthScaffold
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.lockOutline
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.mailOutline
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.visibility
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.visibilityOff
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQPrimary
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.Slate200

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = hiltViewModel(),
    onBackToLogin: () -> Unit,
    onRegistrationSuccess: () -> Unit = onBackToLogin
) {
    val state by viewModel.uiState.collectAsState()
    val (title, subtitle) = when (state.step) {
        RegisterStep.ENTER_EMAIL -> "Crear cuenta de cliente" to "Verifica tu correo electrónico mediante un código OTP de 6 dígitos."
        RegisterStep.VERIFY_OTP -> "Crear cuenta de cliente" to "Ingresa el código de 6 dígitos enviado a tu correo."
        RegisterStep.CREATE_PASSWORD -> "Crear cuenta de cliente" to "Correo verificado. Crea una contraseña segura para tu cuenta."
    }

    AuthScaffold(
        title = title,
        subtitle = subtitle,
        showBackButton = true,
        showLogo = false,
        onBack = onBackToLogin
    ) {
        RegisterStepIndicator(step = state.step)
        Spacer(Modifier.height(20.dp))

        state.errorMessage?.let { AuthErrorBanner(message = it) }

        when (state.step) {
            RegisterStep.ENTER_EMAIL -> {
                AuthLabeledField(
                    label = "Correo electrónico",
                    value = state.email,
                    onValueChange = viewModel::onEmailChanged,
                    hint = "ej. example@email.com",
                    leadingIcon = mailOutline,
                    isError = state.email.isNotBlank() && !state.isEmailValid,
                    errorMessage = "Ingresa un correo electrónico válido.",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done)
                )
                Spacer(Modifier.height(24.dp))
                AuthPrimaryButton(
                    label = "Enviar código OTP",
                    isLoading = state.isLoading,
                    enabled = !state.isLoading,
                    onClick = viewModel::sendOtp
                )
            }

            RegisterStep.VERIFY_OTP -> {
                AuthLabeledField(
                    label = "Código OTP (6 dígitos)",
                    value = state.otpCode,
                    onValueChange = viewModel::onOtpCodeChanged,
                    hint = "123456",
                    leadingIcon = mailOutline,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
                Spacer(Modifier.height(16.dp))
                AuthPrimaryButton(
                    label = "Verificar código OTP",
                    isLoading = state.isLoading,
                    enabled = !state.isLoading,
                    onClick = viewModel::verifyOtp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Reenviar código",
                    color = ShiftIQPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally).clickable(enabled = !state.isLoading, onClick = viewModel::sendOtp)
                )
            }

            RegisterStep.CREATE_PASSWORD -> {
                AuthLabeledField(
                    label = "Contraseña",
                    value = state.password,
                    onValueChange = viewModel::onPasswordChanged,
                    hint = "••••••••••••",
                    leadingIcon = lockOutline,
                    visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            Icon(
                                imageVector = if (state.isPasswordVisible) visibilityOff else visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    }
                )
                Spacer(Modifier.height(16.dp))
                AuthLabeledField(
                    label = "Confirmar contraseña",
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChanged,
                    hint = "••••••••••••",
                    leadingIcon = lockOutline,
                    isError = state.confirmPassword.isNotEmpty() && !state.passwordsMatch,
                    errorMessage = "Las contraseñas no coinciden.",
                    visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
                )
                Spacer(Modifier.height(24.dp))
                AuthPrimaryButton(
                    label = "Crear cuenta",
                    isLoading = state.isLoading,
                    enabled = !state.isLoading,
                    onClick = { viewModel.createAccount(onRegistrationSuccess) }
                )
            }
        }
    }
}

@Composable
private fun RegisterStepIndicator(step: RegisterStep) {
    val currentIndex = when (step) {
        RegisterStep.ENTER_EMAIL -> 0
        RegisterStep.VERIFY_OTP -> 1
        RegisterStep.CREATE_PASSWORD -> 2
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(3) { index ->
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .then(
                        if (index <= currentIndex) Modifier
                            .background(ShiftIQPrimary, RoundedCornerShape(4.dp))
                        else Modifier.background(Slate200, RoundedCornerShape(4.dp))
                    )
            )
        }
    }
}
