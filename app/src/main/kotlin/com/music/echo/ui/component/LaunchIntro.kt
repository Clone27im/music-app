package echo.music.iad1tya.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.LoreColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Creative, lightweight Jetpack Compose animated splash screen for LORE.
 * Features pulsing acoustic rings, ambient teal-to-amber glow, the max-resolution
 * LORE emblem, and animated typography. Tapping or pressing Back skips immediately.
 */
@Composable
fun LaunchIntro(onFinished: () -> Unit, modifier: Modifier = Modifier) {
  val currentOnFinished by rememberUpdatedState(onFinished)

  val logoScale = remember { Animatable(0.78f) }
  val logoAlpha = remember { Animatable(0f) }
  val ringPulse = remember { Animatable(0f) }
  val textAlpha = remember { Animatable(0f) }
  val textOffsetY = remember { Animatable(18f) }
  val barProgress = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    launch {
      logoAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
    }
    launch {
      logoScale.animateTo(
        1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
      )
    }
    launch {
      ringPulse.animateTo(1f, animationSpec = tween(1450, easing = FastOutSlowInEasing))
    }
    launch {
      delay(220L)
      launch { textAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing)) }
      launch { textOffsetY.animateTo(0f, animationSpec = tween(450, easing = FastOutSlowInEasing)) }
    }
    launch {
      barProgress.animateTo(1f, animationSpec = tween(1450, easing = LinearEasing))
    }

    delay(1550L)
    currentOnFinished()
  }

  BackHandler(onBack = { currentOnFinished() })

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(LoreColors.Background)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { currentOnFinished() },
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Ambient LORE teal-to-amber radial glow + expanding acoustic contour rings
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height * 0.44f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                LoreColors.AccentAmber.copy(alpha = 0.22f * logoAlpha.value),
                Color.Transparent,
              ),
            center = Offset(size.width * 0.85f, size.height * 0.14f),
            radius = size.maxDimension * 0.6f,
          ),
        radius = size.maxDimension * 0.6f,
        center = Offset(size.width * 0.85f, size.height * 0.14f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                LoreColors.AccentTeal.copy(alpha = 0.16f * logoAlpha.value),
                Color.Transparent,
              ),
            center = center,
            radius = size.minDimension * 0.55f,
          ),
        radius = size.minDimension * 0.55f,
        center = center,
      )

      val baseRadius = size.minDimension * 0.24f
      val ringCount = 3
      for (i in 0 until ringCount) {
        val phase = ((ringPulse.value + i * 0.28f) % 1f)
        val radius = baseRadius + phase * size.minDimension * 0.30f
        val alpha = (1f - phase) * 0.32f * logoAlpha.value
        val color = if (i % 2 == 0) LoreColors.AccentAmber else LoreColors.AccentTeal
        drawCircle(
          color = color.copy(alpha = alpha),
          radius = radius,
          center = center,
          style = Stroke(width = 2.dp.toPx()),
        )
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 32.dp),
    ) {
      Image(
        painter = painterResource(R.drawable.lore_brand_icon),
        contentDescription = "LORE",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(168.dp)
            .graphicsLayer {
              scaleX = logoScale.value
              scaleY = logoScale.value
              alpha = logoAlpha.value
            }
            .clip(RoundedCornerShape(38.dp)),
      )

      Spacer(modifier = Modifier.height(28.dp))

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.graphicsLayer {
            alpha = textAlpha.value
            translationY = textOffsetY.value
          },
      ) {
        Text(
          text = "L O R E",
          style =
            MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 8.sp,
            ),
          color = LoreColors.TextPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "YOUR SOUND, YOUR WORLD",
          style =
            MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 2.4.sp,
              fontWeight = FontWeight.Medium,
            ),
          color = LoreColors.TextSecondary,
        )
      }
    }

    // Sleek bottom progress accent bar
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(bottom = 56.dp)
          .width(110.dp)
          .height(3.dp)
          .clip(CircleShape)
          .background(LoreColors.SurfaceBright),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(barProgress.value.coerceIn(0f, 1f))
            .height(3.dp)
            .clip(CircleShape)
            .background(
              Brush.horizontalGradient(
                listOf(LoreColors.AccentTeal, LoreColors.AccentAmber),
              ),
            ),
      )
    }
  }
}
