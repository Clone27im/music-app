package echo.music.iad1tya.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.LoreColors
import kotlinx.coroutines.delay

/**
 * Lightweight, zero-stutter LORE splash overlay. Uses a single GPU-composited alpha
 * animation so cold startup stays completely smooth.
 */
@Composable
fun LaunchIntro(onFinished: () -> Unit, modifier: Modifier = Modifier) {
  val currentOnFinished by rememberUpdatedState(onFinished)
  val alphaAnim = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    alphaAnim.animateTo(1f, animationSpec = tween(220, easing = FastOutSlowInEasing))
    delay(420L)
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
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier =
        Modifier.padding(horizontal = 32.dp).graphicsLayer {
          alpha = alphaAnim.value
          val s = 0.94f + 0.06f * alphaAnim.value
          scaleX = s
          scaleY = s
        },
    ) {
      Image(
        painter = painterResource(R.drawable.lore_brand_icon),
        contentDescription = "LORE",
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(144.dp).clip(RoundedCornerShape(32.dp)),
      )
      Spacer(modifier = Modifier.height(22.dp))
      Text(
        text = "L O R E",
        style =
          MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 8.sp,
          ),
        color = LoreColors.TextPrimary,
      )
    }
  }
}
