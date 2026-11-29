package com.tuxlogic.shiftiq.mobile.feature.fleet.presentation.b2c

import androidx.compose.runtime.Composable

/** Customer-only shell. The screens exposed here follow the customer portal used in Flutter. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun MainB2CScreen(onNavigateToLogin: () -> Unit = {}) {
    CustomerPortalRoute(onNavigateToLogin = onNavigateToLogin)
}
