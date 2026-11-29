package com.tuxlogic.shiftiq.mobile.core.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuxlogic.shiftiq.mobile.core.localization.AppLanguageStore
import com.tuxlogic.shiftiq.mobile.core.localization.AppTranslations
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.PrimaryBlue

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun BiometricEnrollmentSheet(
    isAuthenticating: Boolean,
    onEnable: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { if (!isAuthenticating) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Surface(shape = CircleShape, color = PrimaryBlue.copy(alpha = 0.12f)) {
                Icon(
                    Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.padding(14.dp).size(30.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                translated("¿Activar ingreso rápido?"),
                color = Color(0xFF172033),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                translated("Usa tu huella o reconocimiento facial para desbloquear tu sesión al abrir ShiftIQ. También puedes configurarlo después en tu Perfil."),
                color = Color(0xFF64748B),
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onEnable,
                enabled = !isAuthenticating,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                if (isAuthenticating) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text(translated("Activar Huella / Rostro"), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDismiss, enabled = !isAuthenticating) {
                Text(translated("Ahora no"))
            }
        }
    }
}

private fun translated(text: String): String =
    AppTranslations.translate(text, AppLanguageStore.current)
