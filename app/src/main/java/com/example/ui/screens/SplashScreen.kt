package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.AnimatedThemeBackground
import com.example.ui.theme.GameTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    theme: GameTheme,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
        delay(1850L)
        onFinished()
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "splash_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.84f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("splash_screen")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
    ) {
        AnimatedThemeBackground(theme = theme)

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(alpha)
                .scale(scale)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(118.dp)) {
                val w = size.width
                val h = size.height
                val outer = Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.94f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.94f)
                    lineTo(w * 0.06f, h * 0.5f)
                    close()
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(theme.accentPrimary.copy(alpha = 0.34f), Color.Transparent)
                    ),
                    radius = w * 0.64f
                )
                drawPath(
                    path = outer,
                    brush = Brush.linearGradient(
                        listOf(theme.accentPrimary, theme.accentSecondary)
                    ),
                    style = Stroke(width = 6f)
                )
                // Interlocking AstraStack T-tetromino crystal blocks inside the diamond
                val cell = w * 0.145f
                val gap = cell * 0.14f
                val baseX = w * 0.5f - cell * 1.5f - gap
                val baseY = h * 0.5f - cell * 0.45f
                val blocks = listOf(
                    Offset(baseX + cell + gap, baseY - cell - gap) to theme.accentSecondary,
                    Offset(baseX, baseY) to theme.accentPrimary,
                    Offset(baseX + cell + gap, baseY) to theme.highlightGold,
                    Offset(baseX + (cell + gap) * 2f, baseY) to theme.accentTertiary
                )
                blocks.forEach { (topLeft, col) ->
                    drawRoundRect(
                        color = col,
                        topLeft = topLeft,
                        size = androidx.compose.ui.geometry.Size(cell, cell),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.22f, cell * 0.22f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(topLeft.x + cell * 0.16f, topLeft.y + cell * 0.14f),
                        size = androidx.compose.ui.geometry.Size(cell * 0.68f, cell * 0.22f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.1f, cell * 0.1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ASTRASTACK",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                color = theme.textPrimary,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "CHRONIQUES DE L'ANNEAU • 2026",
                style = MaterialTheme.typography.labelLarge,
                color = theme.accentPrimary,
                letterSpacing = 2.6.sp
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ekho_creator_logo),
                contentDescription = "Logo ekho.re",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.creator_signature),
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary.copy(alpha = 0.92f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Jeu Hors-Ligne • v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelMedium,
                color = theme.accentPrimary.copy(alpha = 0.8f)
            )
        }
    }
}
