package echo.music.iad1tya.ui.theme

import android.content.Context
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.size.Precision

/**
 * Central LORE Design System tokens: colors, spacing, radii, elevation, icon sizes,
 * cached Coil image requests, and snappy press-feedback modifiers.
 */
object LoreColors {
  val Background = Color(0xFF071013)
  val Surface = Color(0xFF0D1B20)
  val SurfaceElevated = Color(0xFF13262D)
  val SurfaceBright = Color(0xFF19333C)
  val Border = Color(0xFF1E3942)
  val BorderSubtle = Color(0xFF152930)
  val AccentAmber = Color(0xFFF07B3F)
  val AccentTeal = Color(0xFF5CC2CC)
  val TextPrimary = Color(0xFFF5F8F9)
  val TextSecondary = Color(0xFF9CB3BA)
  val TextMuted = Color(0xFF688088)
  val SkeletonBase = Color(0xFF0E1D22)
  val SkeletonHighlight = Color(0xFF172F37)
}

object LoreSpacing {
  val xs = 4.dp
  val sm = 8.dp
  val md = 12.dp
  val lg = 16.dp
  val xl = 24.dp
  val xxl = 32.dp
}

object LoreRadius {
  val sm = 8.dp
  val md = 12.dp
  val lg = 16.dp
  val xl = 22.dp
  val pill = 999.dp
}

object LoreElevation {
  val none = 0.dp
  val card = 2.dp
  val sheet = 8.dp
}

object LoreIconSize {
  val sm = 16.dp
  val md = 22.dp
  val lg = 28.dp
}

@Composable
fun rememberLorePlaceholderPainter(): ColorPainter = remember {
  ColorPainter(LoreColors.SkeletonBase)
}

@Composable
fun rememberLoreImageRequest(
  data: Any?,
  sizePx: Int? = null,
  context: Context = LocalContext.current,
): ImageRequest =
  remember(data, sizePx, context) {
    ImageRequest.Builder(context)
      .data(data)
      .memoryCachePolicy(CachePolicy.ENABLED)
      .diskCachePolicy(CachePolicy.ENABLED)
      .networkCachePolicy(CachePolicy.ENABLED)
      .precision(Precision.INEXACT)
      .apply {
        if (sizePx != null && sizePx > 0) {
          size(sizePx)
        }
      }
      .build()
  }

/**
 * Fast, responsive press-scale + optional haptic feedback for buttons, cards, and list rows.
 */
fun Modifier.lorePressFeedback(
  enabled: Boolean = true,
  pressedScale: Float = 0.97f,
  withHaptic: Boolean = false,
  onClick: () -> Unit,
): Modifier = composed {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val haptic = LocalHapticFeedback.current
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) pressedScale else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.85f),
      label = "lorePressScale",
    )
  this.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }.clickable(
    interactionSource = interactionSource,
    indication = LocalIndication.current,
    enabled = enabled,
    onClick = {
      if (withHaptic) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
      }
      onClick()
    },
  )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun Modifier.loreCombinedPressFeedback(
  enabled: Boolean = true,
  pressedScale: Float = 0.97f,
  onLongClick: (() -> Unit)? = null,
  onClick: () -> Unit,
): Modifier = composed {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) pressedScale else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.85f),
      label = "loreCombinedPressScale",
    )
  this.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }.combinedClickable(
    interactionSource = interactionSource,
    indication = LocalIndication.current,
    enabled = enabled,
    onLongClick = onLongClick,
    onClick = onClick,
  )
}
