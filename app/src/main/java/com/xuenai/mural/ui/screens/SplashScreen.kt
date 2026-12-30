package com.xuenai.mural.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.tooling.preview.Preview
import com.xuenai.mural.ui.components.BrandLockup
import com.xuenai.mural.ui.components.BrandLockupStyle
import com.xuenai.mural.ui.components.SplashXuanBackground
import com.xuenai.mural.ui.theme.MuralTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoAdvanceMillis: Long = 1800L
) {
    val entrance = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        if (autoAdvanceMillis > 0L) {
            delay(autoAdvanceMillis)
            onFinished()
        }
    }

    SplashXuanBackground(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onFinished
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Places lotus center near ~43% of screen height as in the reference design
            Spacer(modifier = Modifier.weight(0.38f))
            BrandLockup(
                style = BrandLockupStyle.Splash,
                modifier = Modifier
                    .alpha(entrance.value)
                    .scale(0.96f + 0.04f * entrance.value)
            )
            Spacer(modifier = Modifier.weight(0.48f))
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SplashScreenPreview() {
    MuralTheme {
        SplashScreen(onFinished = {}, autoAdvanceMillis = 0L)
    }
}
