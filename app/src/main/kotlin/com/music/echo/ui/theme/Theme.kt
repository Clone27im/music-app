package echo.music.iad1tya.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import echo.music.iad1tya.constants.AppFont
import echo.music.iad1tya.constants.SelectedFontKey
import echo.music.iad1tya.utils.rememberPreference

val DefaultThemeColor = LoreColors.AccentAmber

private fun loreColorScheme(darkTheme: Boolean): ColorScheme =
  if (darkTheme) {
    darkColorScheme(
      primary = LoreColors.AccentAmber,
      onPrimary = Color(0xFF1A0B02),
      primaryContainer = Color(0xFF472412),
      onPrimaryContainer = Color(0xFFFFD6C2),
      secondary = LoreColors.AccentTeal,
      onSecondary = Color(0xFF041D20),
      secondaryContainer = Color(0xFF173D42),
      onSecondaryContainer = Color(0xFFC5EFF3),
      tertiary = Color(0xFFF2A06B),
      onTertiary = Color(0xFF241003),
      tertiaryContainer = Color(0xFF3E2212),
      onTertiaryContainer = Color(0xFFFFDFCC),
      background = LoreColors.Background,
      onBackground = LoreColors.TextPrimary,
      surface = LoreColors.Background,
      onSurface = LoreColors.TextPrimary,
      surfaceVariant = LoreColors.SurfaceBright,
      onSurfaceVariant = LoreColors.TextSecondary,
      surfaceDim = Color(0xFF070F11),
      surfaceBright = Color(0xFF162B31),
      surfaceContainerLowest = Color(0xFF070E10),
      surfaceContainerLow = LoreColors.Surface,
      surfaceContainer = LoreColors.SurfaceElevated,
      surfaceContainerHigh = Color(0xFF183037),
      surfaceContainerHighest = Color(0xFF1F3B43),
      outline = Color(0xFF35535B),
      outlineVariant = LoreColors.Border,
    )
  } else {
    lightColorScheme(
      primary = Color(0xFFD06228),
      onPrimary = Color.White,
      primaryContainer = Color(0xFFFFDBCA),
      onPrimaryContainer = Color(0xFF3A1604),
      secondary = Color(0xFF2B7A84),
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFC5EFF3),
      onSecondaryContainer = Color(0xFF041D20),
      background = Color(0xFFF3F7F8),
      onBackground = Color(0xFF0B1618),
      surface = Color(0xFFF3F7F8),
      onSurface = Color(0xFF0B1618),
      surfaceVariant = Color(0xFFDCE7EA),
      onSurfaceVariant = Color(0xFF425960),
      surfaceContainerLowest = Color.White,
      surfaceContainerLow = Color(0xFFECF2F4),
      surfaceContainer = Color(0xFFE4ECEE),
      surfaceContainerHigh = Color(0xFFDCE6E9),
      surfaceContainerHighest = Color(0xFFD3E0E4),
      outline = Color(0xFF6B848B),
      outlineVariant = Color(0xFFBCCBD0),
    )
  }

@Composable
fun echomusicTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  pureBlack: Boolean = false,
  isMonochrome: Boolean = false,
  isNothingTheme: Boolean = false,
  isCyberpunkTheme: Boolean = false,
  themeColor: Color = DefaultThemeColor,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val selectedFontValue by rememberPreference(SelectedFontKey, AppFont.SYSTEM.value)
  val customFontPathValue by rememberPreference(echo.music.iad1tya.constants.CustomFontPathKey, "")

  val brandFont =
    remember(selectedFontValue, customFontPathValue) {
      when (AppFont.fromValue(selectedFontValue)) {
        AppFont.SYSTEM -> FontFamily.Default
        AppFont.GOOGLE_SANS -> GoogleSansFontFamily
        AppFont.SANS_FLEX -> SansFlexFontFamily
        AppFont.OUTFIT -> OutfitFontFamily
        AppFont.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
        AppFont.CUSTOM -> {
          try {
            if (customFontPathValue.isNotEmpty() && java.io.File(customFontPathValue).exists()) {
              val typeface = android.graphics.Typeface.createFromFile(customFontPathValue)
              FontFamily(androidx.compose.ui.text.font.Typeface(typeface))
            } else {
              FontFamily.Default
            }
          } catch (e: Exception) {
            FontFamily.Default
          }
        }
      }
    }

  val useLoreBrandTheme =
    !isNothingTheme &&
      !isCyberpunkTheme &&
      !isMonochrome &&
      themeColor == DefaultThemeColor

  val baseColorScheme =
    if (isCyberpunkTheme) {
      remember(darkTheme) { cyberpunkColorScheme(darkTheme) }
    } else if (isNothingTheme) {
      remember(darkTheme) { nothingColorScheme(darkTheme) }
    } else if (isMonochrome) {
      val dynamicMono =
        rememberDynamicColorScheme(
          seedColor = Color(0xFF808080),
          isDark = darkTheme,
          specVersion = ColorSpec.SpecVersion.SPEC_2025,
          style = PaletteStyle.Monochrome,
        )
      remember(dynamicMono) { dynamicMono.toGrayscaleColorScheme() }
    } else if (useLoreBrandTheme) {
      remember(darkTheme) { loreColorScheme(darkTheme) }
    } else {
      rememberDynamicColorScheme(
        seedColor = themeColor,
        isDark = darkTheme,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = PaletteStyle.TonalSpot,
      )
    }

  val colorScheme =
    remember(
      baseColorScheme,
      pureBlack,
      darkTheme,
      isMonochrome,
      isNothingTheme,
      isCyberpunkTheme,
    ) {
      if (!isNothingTheme && !isCyberpunkTheme && darkTheme && pureBlack) {
        baseColorScheme.pureBlack(true)
      } else {
        baseColorScheme
      }
    }

  val nothingTokens =
    remember(darkTheme) {
      if (darkTheme) NothingDarkTokens else NothingLightTokens
    }
  val cyberpunkTokens =
    remember(darkTheme) {
      if (darkTheme) CyberpunkDarkTokens else CyberpunkLightTokens
    }

  val activeTypography =
    remember(isNothingTheme, isCyberpunkTheme, brandFont) {
      when {
        isCyberpunkTheme -> cyberpunkTypography()
        isNothingTheme -> nothingTypography()
        else -> getTypography(brandFont)
      }
    }

  val activeShapes =
    when {
      isCyberpunkTheme -> remember { cyberpunkShapes() }
      isNothingTheme -> remember { nothingShapes() }
      else ->
        MaterialTheme.shapes.copy(
          extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        )
    }

  CompositionLocalProvider(
    LocalIsNothingTheme provides isNothingTheme,
    LocalNothingTokens provides nothingTokens,
    LocalIsCyberpunkTheme provides isCyberpunkTheme,
    LocalCyberpunkTokens provides cyberpunkTokens,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = activeTypography,
      shapes = activeShapes,
      content = content,
    )
  }
}

fun Bitmap.extractThemeColor(): Color {
  val colorsToPopulation =
    Palette.from(this).maximumColorCount(8).generate().swatches.associate {
      it.rgb to it.population
    }
  val rankedColors = Score.score(colorsToPopulation)
  return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
  val extractedColors =
    Palette.from(this).maximumColorCount(64).generate().swatches.associate {
      it.rgb to it.population
    }

  val orderedColors =
    Score.score(extractedColors, 2, 0xff4285f4.toInt(), true).sortedByDescending {
      Color(it).luminance()
    }

  return if (orderedColors.size >= 2) listOf(Color(orderedColors[0]), Color(orderedColors[1]))
  else listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

fun ColorScheme.pureBlack(apply: Boolean) =
  if (apply)
    copy(
      surface = Color.Black,
      background = Color.Black,
      surfaceContainerLowest = Color.Black,
      surfaceContainerLow = Color(0xFF0C0C0C),
      surfaceContainer = Color(0xFF141414),
      surfaceContainerHigh = Color(0xFF1B1B1B),
      surfaceContainerHighest = Color(0xFF222222),
    )
  else this

fun ColorScheme.toGrayscaleColorScheme(): ColorScheme {
  fun convert(color: Color): Color {
    val hsl = FloatArray(3)
    androidx.core.graphics.ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = 0f
    return Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl)).copy(alpha = color.alpha)
  }

  return copy(
    primary = convert(primary),
    onPrimary = convert(onPrimary),
    primaryContainer = convert(primaryContainer),
    onPrimaryContainer = convert(onPrimaryContainer),
    inversePrimary = convert(inversePrimary),
    secondary = convert(secondary),
    onSecondary = convert(onSecondary),
    secondaryContainer = convert(secondaryContainer),
    onSecondaryContainer = convert(onSecondaryContainer),
    tertiary = convert(tertiary),
    onTertiary = convert(onTertiary),
    tertiaryContainer = convert(tertiaryContainer),
    onTertiaryContainer = convert(onTertiaryContainer),
    background = convert(background),
    onBackground = convert(onBackground),
    surface = convert(surface),
    onSurface = convert(onSurface),
    surfaceVariant = convert(surfaceVariant),
    onSurfaceVariant = convert(onSurfaceVariant),
    surfaceTint = convert(surfaceTint),
    inverseSurface = convert(inverseSurface),
    inverseOnSurface = convert(inverseOnSurface),
    error = convert(error),
    onError = convert(onError),
    errorContainer = convert(errorContainer),
    onErrorContainer = convert(onErrorContainer),
    outline = convert(outline),
    outlineVariant = convert(outlineVariant),
    scrim = convert(scrim),
    surfaceBright = convert(surfaceBright),
    surfaceDim = convert(surfaceDim),
    surfaceContainer = convert(surfaceContainer),
    surfaceContainerHigh = convert(surfaceContainerHigh),
    surfaceContainerHighest = convert(surfaceContainerHighest),
    surfaceContainerLow = convert(surfaceContainerLow),
    surfaceContainerLowest = convert(surfaceContainerLowest),
  )
}

val ColorSaver =
  object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)

    override fun SaverScope.save(value: Color): Int = value.toArgb()
  }
