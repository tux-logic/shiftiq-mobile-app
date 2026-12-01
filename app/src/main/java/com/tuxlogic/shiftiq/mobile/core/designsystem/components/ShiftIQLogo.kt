package com.tuxlogic.shiftiq.mobile.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuxlogic.shiftiq.mobile.R
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQAccentSkyBlue
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQOnSurfaceLight
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQPrimary
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.Slate500
import com.tuxlogic.shiftiq.mobile.core.localization.LocalizedText as Text

enum class ShiftIQLogoSize(
    val boxSize: Dp,
    val titleSize: TextUnit,
    val subtitleSize: TextUnit
) {
    Small(52.dp, 18.sp, 12.sp),
    Medium(72.dp, 26.sp, 14.sp),
    Large(96.dp, 32.sp, 16.sp)
}

/**
 * Official ShiftIQ Driver app logo and wordmark.
 */
@Composable
fun ShiftIQLogo(
    modifier: Modifier = Modifier,
    size: ShiftIQLogoSize = ShiftIQLogoSize.Medium,
    showText: Boolean = true,
    isDark: Boolean = false
) {
    val shape = RoundedCornerShape(size.boxSize * 0.25f)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size.boxSize)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = ShiftIQAccentSkyBlue.copy(alpha = 50f / 255f),
                    spotColor = Color.Black.copy(alpha = 40f / 255f)
                )
                .clip(shape)
                .background(DriverBrandPurple)
                .border(
                    width = 1.5.dp,
                    color = ShiftIQAccentSkyBlue.copy(alpha = 120f / 255f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_shiftiq_driver_app),
                contentDescription = "ShiftIQ Driver",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showText) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = if (isDark) Color.White else ShiftIQPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    ) {
                        append("Shift")
                    }
                    withStyle(
                        SpanStyle(
                            color = ShiftIQAccentSkyBlue,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                    ) {
                        append("IQ")
                    }
                    withStyle(
                        SpanStyle(
                            color = if (isDark) Color.White.copy(alpha = 0.85f) else ShiftIQOnSurfaceLight,
                            fontWeight = FontWeight.Medium,
                            fontSize = size.titleSize * 0.82f
                        )
                    ) {
                        append(" Driver")
                    }
                },
                fontSize = size.titleSize,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Gestión Inteligente de Talleres Automotrices",
                color = if (isDark) Color.White.copy(alpha = 0.65f) else SoftSlate,
                fontSize = size.subtitleSize,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Official ShiftIQ company brand banner logo.
 */
@Composable
fun ShiftIQCompanyLogo(
    modifier: Modifier = Modifier,
    height: Dp = 32.dp
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(CompanyBannerNavy)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.shiftiq_company_logo),
            contentDescription = "ShiftIQ",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(height)
                .aspectRatio(3f)
        )
    }
}

private val SoftSlate = Slate500
private val DriverBrandPurple = Color(0xFF3F1A7A)
private val CompanyBannerNavy = Color(0xFF030B22)
