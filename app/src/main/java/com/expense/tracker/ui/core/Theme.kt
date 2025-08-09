package com.expense.tracker.ui.core

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.expense.tracker.R

data class AppColors(
    val primary: Color = Color(0xFF4CAF50),
    val primaryDark: Color = Color(0xFF558B2F),
    val primaryAccent: Color = Color(0xFFFF9D00),
    val textDarkV0: Color = Color(0xFF101F43),
    val textDarkV1: Color = Color(0xFF404C69),
    val textDarkV2: Color = Color(0xFF5F6981),
    val textDarkV4: Color = Color(0xFF9198A9),
    val textLight: Color = Color(0xFFFFFFFF),
    val textTeal: Color = Color(0xFF21484C),
    val textGradient: List<Color> = listOf(Color(0xFF0089F3), Color(0xFF5C63D6)),
    val surfaceMain: Color = Color(0xFFF5F5F5),
    val surfaceHigh: Color = Color(0xFFFFFFFF),
    val surfaceLow: List<Color> = listOf(Color(0xFF2A3ACA), Color(0xFF0B2F5E)),
    val ctaPrimaryEnabledSurface: List<Color> = listOf(Color(0xFF35D3E1), Color(0xFF0D3594)),
    val ctaPrimaryEnabledText: Color = Color(0xFFFFFFFF),
    val ctaPrimaryDisabledSurface: List<Color> = listOf(Color(0xFFB1D9DE), Color(0xFFC0CEF0)),
    val ctaPrimaryDisabledText: Color = Color(0xFFFFFFFF),
    val ctaSecondaryEnabledSurface: Color = Color(0xFFEFF0F3),
    val ctaSecondaryEnabledText: Color = Color(0xFF264A9F),
    val ctaSecondaryDisabledSurface: Color = Color(0xFFEFF0F3),
    val ctaSecondaryDisabledText: Color = Color(0xFF9BACD3),
    val ctaTertiarySurface: Color = Color(0x00FFFFFF),
    val ctaTertiaryText: Color = Color(0xFF264A9F),
    val outlineV0: Color = Color(0xFFE9EDF5),
    val outlineV1: Color = Color(0xFFBCC7E1),
    val shadowBuyButton: Color = Color(0x4D1F7DB8),
    val shadowBottomNav: Color = Color(0x0D1F7DB8),
    val iconBlue: Color = Color(0xFF264A9F),
    val iconTeal: Color = Color(0xFF4EACB5),
    val iconWhite: Color = Color(0xFFFFFFFF),
    val scrimV0: Color = Color(0xCC020E28),
    val containerWhite: Color = Color(0xFFFFFFFF),
    val barSurface: Color = Color(0xFFB3FFD7),
    val barOutline:Color = Color(0xFFDCFBE9),
    val sectionGradientV1: List<Color> = listOf(Color(0xFFD1AEFE), Color(0xFF47CEFF)),
    val sectionGradientV2: List<Color> = listOf(Color(0xFFE8F1FF), Color(0xFFFFFFFF)),
    val bannerGradientV1: List<Color> = listOf(Color(0xFFDCFBE9), Color(0xFFB3FFD7)),
    val bannerGradientV2: List<Color> = listOf(Color(0xFFFDEBEB), Color(0xFFF7C2C0)),
    val bannerGradientV3: List<Color> = listOf(Color(0xFFDFFFFC), Color(0xFFEBBF9A)),
    val bannerGradientV4: List<Color> = listOf(Color(0xFFF8EAFC), Color(0xFFFFD9DF)),
    val bannerGradientV5: List<Color> = listOf(Color(0xFFD8EDFF), Color(0xFF6EB1EB)),
    val cardGradientCoupon: List<Color> = listOf(Color(0xFF35D3E1), Color(0xFF4CB1EA)),
    val nstpGradientCounterOffer: List<Color> = listOf(Color(0xFF4CAF50), Color(0xFF81C784)),
    val nstpGradientInfo: List<Color> = listOf(Color(0xFFF3791F), Color(0xFFFBD5BA)),
    val nstpGradientDefault: List<Color> = listOf(Color(0xFFD0DDFF), Color(0xFF6890F1)),
    val darkBgGradient: List<Color> = listOf(Color(0x00000000), Color(0xCC000000)),
    val gradientPriority0: List<Color> = listOf(Color(0xFFF8C9C7), Color(0xFFD64741)),
    val gradientPriority1: List<Color> = listOf(Color(0xFFFBD5BA), Color(0xFFF3791F)),
    val gradientPriority2: List<Color> = listOf(Color(0xFF4975EF), Color(0xFF6890F1)),
    val gradientPriority3: List<Color> = listOf(Color(0xFF84C193), Color(0xFF439455)),
    val gradientPriority1V2: Color = Color(0xFFF3791F),
    val stateLink: Color = Color(0xFF9BACD3),
    val stateActivePlus: Color = Color(0xFF34DE00),
    val stateActive: Color = Color(0xFF4EA965),
    val stateExpiring: Color = Color(0xFFDD6E1C),
    val stateDecline: Color = Color(0xFFA32824),
    val stateExpiredNotification: Color = Color(0xFFE63933),
    val pastelV1Surface: Color = Color(0xFFE3F0FF),
    val pastelV1Outline: Color = Color(0xFFC2DEFF),
    val pastelV2Surface: Color = Color(0xFFECE8FF),
    val pastelV2Outline: Color = Color(0xFFD9D1FF),
    val pastelV3Surface: Color = Color(0xFFF7DDFF),
    val pastelV3Outline: Color = Color(0xFFF2C9FF),
    val pastelV4Surface: Color = Color(0xFFFFE3F6),
    val pastelV4Outline: Color = Color(0xFFFFD6F2),
    val pastelV5Surface: Color = Color(0xFFFDEBEB),
    val pastelV5Outline: Color = Color(0xFFFFD5D5),
    val pastelV6Surface: Color = Color(0xFFFEF2E9),
    val pastelV6Outline: Color = Color(0xFFFFE8D8),
    val pastelV7Surface: Color = Color(0xFFE3FFFD),
    val pastelV7Outline: Color = Color(0xFF90F6EE),
    val pastelV8Surface: Color = Color(0xFFDCF5F8),
    val pastelV8Outline: Color = Color(0xFFABECF3),
    val pastelV9Surface: Color = Color(0xFFFFFDD2),
    val pastelV9Outline: Color = Color(0xFFF2EEAC),
    val alertSuccess: Color = Color(0xFF4EA965),
    val alertWarning: Color = Color(0xFFDD6E1C),
    val alertError: Color = Color(0xFFE63933),
    val textLabel: Color = Color(0xFF516EB2),
    val textInput: Color = Color(0xFF101F43),
    val textPlaceholder: Color = Color(0xFF5F6981),
    val stepperIconText: Color = Color(0xFFFFFFFF),
    val stepperLabel: Color = Color(0xFF264A9F),
    val stepperOutline: Color = Color(0xFFE9EDF5),
    val stepperIconActive: List<Color> = listOf(Color(0xFF0089F3), Color(0xFF5C63D6)),
    val stepperIconInactive: Color = Color(0xFFBCC7E1),
    val bgInput: Color = Color(0xFFFFFFFF),
    val bgDropdownSelected: Color = Color(0xFFE2EDFF),
    val greyScale200: Color = Color(0xFFE1E4ED),
    val textIcon: Color = Color(0xFF264A9F),
    val shimmerColor: Color = Color(0xFFD4D4D4),
    val containerSolidTeal30: Color = Color(0xFFC8E5E8),
    val ratingStarColor: Color = Color(0xFFF1D500),
    val black: Color = Color(0xFF000000),
    val red: Color = Color(0xFFFF0000),
    val green: Color = Color(0xFF00FF00),
    val blue: Color = Color(0xFF0000FF),
    val yellow: Color = Color(0xFFFFFF00),
    val purple: Color = Color(0xFF800080),
    val orange: Color = Color(0xFFFFA500),
    val pink: Color = Color(0xFFFFC0CB),
    val brown: Color = Color(0xFFA52A2A),
    val cyan: Color = Color(0xFF00FFFF),
    val magenta: Color = Color(0xFFFF00FF),
    val transparent: Color = Color.Transparent,
    val white: Color = Color(0xFFFFFFFF),
    val starYellow: Color = Color(0xFFF1D500),
    val success50: Color = Color(0xFFe9f4ec),
    val newShimmerColor: Color = Color(0xFFE6E6E6),
    val splashScreenColor: Color = Color(0xFF005baa),
    val coachMarkDimBackground: Color = Color(0xE6101F43)
)

data class AppFontsFamily(
    val bold: FontFamily = FontFamily(Font(R.font.poppins_semi_bold)),
    val regular: FontFamily = FontFamily(Font(R.font.poppins_regular)),
    val medium: FontFamily = FontFamily(Font(R.font.poppins_medium)),
    val semiBold: FontFamily = FontFamily(Font(R.font.poppins_semi_bold))
)
data class AppTypography(val fonts: AppFontsFamily = AppFontsFamily()) {
    val h0 = TextStyle(fontFamily = fonts.bold, fontSize = 28.sp)
    val h1 = TextStyle(fontFamily = fonts.semiBold, fontSize = 28.sp)
    val h2 = TextStyle(fontFamily = fonts.semiBold, fontSize = 24.sp)
    val h3 = TextStyle(fontFamily = fonts.semiBold, fontSize = 20.sp)
    val h4 = TextStyle(fontFamily = fonts.semiBold, fontSize = 18.sp)
    val h5 = TextStyle(fontFamily = fonts.semiBold, fontSize = 16.sp)
    val h6 = TextStyle(fontFamily = fonts.semiBold, fontSize = 14.sp)
    val h7 = TextStyle(fontFamily = fonts.semiBold, fontSize = 12.sp)
    val subtitle = TextStyle(fontFamily = fonts.medium, fontSize = 14.sp)
    val subtitleSmall = TextStyle(fontFamily = fonts.medium, fontSize = 12.sp)
    val CTALarge = TextStyle(fontFamily = fonts.medium, fontSize = 14.sp)
    val CTASmall = TextStyle(fontFamily = fonts.medium, fontSize = 12.sp)
    val bodyExtraSmall = TextStyle(fontFamily = fonts.regular, fontSize = 10.sp)
    val inputFieldPlaceHolder = TextStyle(fontFamily = fonts.semiBold, fontSize = 10.sp)
    val regularLabel = TextStyle(fontFamily = fonts.semiBold, fontSize = 12.sp)
    val smallLabels = TextStyle(fontFamily = fonts.semiBold, fontSize = 10.sp)

    val headerLargeB = TextStyle(fontFamily = fonts.bold, fontSize = 28.sp, fontWeight = FontWeight.W700)
    val headerLarge = TextStyle(fontFamily = fonts.semiBold, fontSize = 28.sp, fontWeight = FontWeight.W600)
    val headerRegular = TextStyle(fontFamily = fonts.semiBold, fontSize = 24.sp, fontWeight = FontWeight.W600)

    val titleXL = TextStyle(fontFamily = fonts.semiBold, fontSize = 20.sp, fontWeight = FontWeight.W600)
    val titleLarge = TextStyle(fontFamily = fonts.semiBold, fontSize = 18.sp, fontWeight = FontWeight.W600)
    val titleRegular = TextStyle(fontFamily = fonts.semiBold, fontSize = 16.sp, fontWeight = FontWeight.W600)
    val titleSmall = TextStyle(fontFamily = fonts.semiBold, fontSize = 14.sp, fontWeight = FontWeight.W600)
    val titleXS = TextStyle(fontFamily = fonts.semiBold, fontSize = 12.sp, fontWeight = FontWeight.W600)
    val titleXXS = TextStyle(fontFamily = fonts.semiBold, fontSize = 10.sp, fontWeight = FontWeight.W600)

    val labelLarge = TextStyle(fontFamily = fonts.medium, fontSize = 14.sp, fontWeight = FontWeight.W500)
    val labelRegular = TextStyle(fontFamily = fonts.medium, fontSize = 12.sp, fontWeight = FontWeight.W500)
    val labelSmall = TextStyle(fontFamily = fonts.medium, fontSize = 10.sp, fontWeight = FontWeight.W500)
    val labelXS = TextStyle(fontFamily = fonts.medium, fontSize = 8.sp, fontWeight = FontWeight.W500)

    val bodyLarge = TextStyle(fontFamily = fonts.regular, fontSize = 16.sp, fontWeight = FontWeight.W400)
    val bodyRegularB = TextStyle(fontFamily = fonts.bold, fontSize = 14.sp, fontWeight = FontWeight.W700)
    val bodyRegular = TextStyle(fontFamily = fonts.regular, fontSize = 14.sp, fontWeight = FontWeight.W400)
    val bodySmallB = TextStyle(fontFamily = fonts.semiBold, fontSize = 12.sp, fontWeight = FontWeight.W600)
    val bodySmall = TextStyle(fontFamily = fonts.regular, fontSize = 12.sp, fontWeight = FontWeight.W400)
    val bodyXS = TextStyle(fontFamily = fonts.regular, fontSize = 10.sp, fontWeight = FontWeight.W400)
    val formPlaceholder = TextStyle(fontFamily = fonts.medium, fontSize = 14.sp, fontWeight = FontWeight.W500)
    val formMessage = TextStyle(fontFamily = fonts.medium, fontSize = 10.sp, fontWeight = FontWeight.W500)
    val ctaRegularB = TextStyle(fontFamily = fonts.bold, fontSize = 14.sp, fontWeight = FontWeight.W700)
    val ctaRegular = TextStyle(fontFamily = fonts.medium, fontSize = 14.sp, fontWeight = FontWeight.W500)
    val ctaSmall = TextStyle(fontFamily = fonts.medium, fontSize = 12.sp, fontWeight = FontWeight.W500)
}

private val DarkColorScheme = darkColorScheme(
    primary = AppColors().primary,
    onPrimary = AppColors().textLight,
    secondary = AppColors().primaryDark,
    onSecondary = AppColors().textLight,
    tertiary = AppColors().primaryAccent,
    onTertiary = AppColors().textLight,
    background = AppColors().surfaceMain,
    onBackground = AppColors().textDarkV0,
    surface = AppColors().surfaceHigh,
    onSurface = AppColors().textDarkV1,
    error = AppColors().alertError,
    onError = AppColors().textLight
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors().primary,
    onPrimary = AppColors().textLight,
    secondary = AppColors().primaryDark,
    onSecondary = AppColors().textLight,
    tertiary = AppColors().primaryAccent,
    onTertiary = AppColors().textLight,
    background = AppColors().surfaceMain,
    onBackground = AppColors().textDarkV0,
    surface = AppColors().surfaceHigh,
    onSurface = AppColors().textDarkV1,
    error = AppColors().alertError,
    onError = AppColors().textLight
)

private val LocalAppColorsInstance = staticCompositionLocalOf { AppColors() }
private val LocalAppFontsFamilyInstance = staticCompositionLocalOf { AppFontsFamily() }
private val LocalAppTypographyInstance = compositionLocalOf { AppTypography() }


val MaterialTheme.appColors: AppColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColorsInstance.current

val MaterialTheme.appFonts: AppFontsFamily
    @Composable
    @ReadOnlyComposable
    get() = LocalAppFontsFamilyInstance.current


val MaterialTheme.appTypography: AppTypography
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypographyInstance.current

private fun AppTypography.toMaterialTypography(): Typography {
    return Typography(
        displayLarge = h0,
        displayMedium = h1,
        displaySmall = h2,
        headlineLarge = h3,
        headlineMedium = h4,
        headlineSmall = h5,
        titleLarge = titleLarge,
        titleMedium = titleRegular,
        titleSmall = titleSmall,
        bodyLarge = bodyLarge,
        bodyMedium = bodyRegular,
        bodySmall = bodySmall,
        labelLarge = labelLarge,
        labelMedium = labelRegular,
        labelSmall = labelSmall
    )
}



@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }
    val typography  = AppTypography().toMaterialTypography()

    CompositionLocalProvider(
        LocalAppColorsInstance provides AppColors(),
        LocalAppFontsFamilyInstance provides AppFontsFamily(),
        LocalAppTypographyInstance provides AppTypography(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}