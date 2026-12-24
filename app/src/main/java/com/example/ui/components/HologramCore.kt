package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.model.EmotionMode
import com.example.data.model.ReactorState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MoltenEmber
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.SignalGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated 3D-inspired crimson holographic AI reactor core rendered purely with Canvas.
 * Features counter-rotating orbital rings, ticking telemetry arc, audio-reactive waveform,
 * drifting energy particles, and faceted photonic nucleus.
 */
@Composable
fun HologramCore(
    state: ReactorState,
    emotion: EmotionMode,
    micLevel: Float,
    modifier: Modifier = Modifier,
    onTapCore: () -> Unit = {}
) {
    val accent = remember(state, emotion) {
        when (state) {
            ReactorState.LISTENING -> CyberCyan
            ReactorState.THINKING -> MoltenEmber
            ReactorState.SUCCESS -> SignalGreen
            ReactorState.ERROR -> ScarletAlert
            ReactorState.SPEAKING, ReactorState.IDLE -> Color(emotion.glowHex)
        }
    }

    val transition = rememberInfiniteTransition(label = "ultron_core_anim")
    val spinSlow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (state == ReactorState.THINKING) 3600 else 12000, easing = LinearEasing)
        ),
        label = "spin_slow"
    )
    val spinFast by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (state == ReactorState.SPEAKING) 2800 else 6500, easing = LinearEasing)
        ),
        label = "spin_fast"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing)
        ),
        label = "particles"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onTapCore)
            .semantics { contentDescription = "ULTRON Holographic Core, status ${state.label}" }
            .testTag("ultron_hologram_core"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) / 2f
            val boost = (micLevel * 0.18f) + if (state == ReactorState.SPEAKING) 0.10f else 0f
            val activeScale = (pulse + boost).coerceAtMost(1.25f)

            // 1. Deep radial bloom atmosphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.34f),
                        accent.copy(alpha = 0.11f),
                        ObsidianBlack.copy(alpha = 0f)
                    ),
                    center = Offset(cx, cy),
                    radius = r * 0.98f * activeScale.coerceAtMost(1.06f)
                ),
                radius = r,
                center = Offset(cx, cy)
            )

            // 2. Orbiting crimson particle cloud (pseudo-3D depth ellipses)
            for (i in 0 until 24) {
                val theta = particlePhase + (i * (2f * PI.toFloat() / 24f))
                val ringTilt = if (i % 2 == 0) 0.42f else 0.78f
                val orbitR = r * (0.64f + (i % 4) * 0.075f)
                val px = cx + cos(theta) * orbitR
                val py = cy + sin(theta) * orbitR * ringTilt
                val depthAlpha = (0.35f + 0.65f * ((sin(theta) + 1f) / 2f)).coerceIn(0.2f, 0.95f)
                val dotSize = (1.6f + (i % 3) * 0.9f) * (r / 150f)
                drawCircle(
                    color = if (i % 5 == 0) Color.White.copy(alpha = depthAlpha * 0.7f) else accent.copy(alpha = depthAlpha * 0.85f),
                    radius = dotSize.coerceAtLeast(1.8f),
                    center = Offset(px, py)
                )
            }

            // 3. Outer segmented telemetry ring
            val outerR = r * 0.88f
            rotate(degrees = spinSlow, pivot = Offset(cx, cy)) {
                val stroke = Stroke(width = 3.5f, cap = StrokeCap.Round)
                val arcSize = Size(outerR * 2f, outerR * 2f)
                val topLeft = Offset(cx - outerR, cy - outerR)
                drawArc(accent.copy(alpha = 0.85f), 0f, 65f, false, topLeft, arcSize, style = stroke)
                drawArc(accent.copy(alpha = 0.35f), 90f, 40f, false, topLeft, arcSize, style = stroke)
                drawArc(accent.copy(alpha = 0.90f), 155f, 80f, false, topLeft, arcSize, style = stroke)
                drawArc(accent.copy(alpha = 0.45f), 260f, 70f, false, topLeft, arcSize, style = stroke)

                // Micro tick marks
                for (deg in 0 until 360 step 15) {
                    val rad = Math.toRadians(deg.toDouble())
                    val innerTick = outerR - if (deg % 45 == 0) 14f else 7f
                    drawLine(
                        color = accent.copy(alpha = if (deg % 45 == 0) 0.75f else 0.28f),
                        start = Offset(cx + (cos(rad) * innerTick).toFloat(), cy + (sin(rad) * innerTick).toFloat()),
                        end = Offset(cx + (cos(rad) * (outerR - 2f)).toFloat(), cy + (sin(rad) * (outerR - 2f)).toFloat()),
                        strokeWidth = if (deg % 45 == 0) 2.5f else 1.2f
                    )
                }
            }

            // 4. Secondary counter-rotating ring
            val midR = r * 0.69f
            rotate(degrees = spinFast, pivot = Offset(cx, cy)) {
                val arcSize = Size(midR * 2f, midR * 2f)
                val topLeft = Offset(cx - midR, cy - midR)
                val stroke = Stroke(width = 5f, cap = StrokeCap.Butt)
                drawArc(accent.copy(alpha = 0.95f), 20f, 90f, false, topLeft, arcSize, style = stroke)
                drawArc(accent.copy(alpha = 0.30f), 130f, 55f, false, topLeft, arcSize, style = stroke)
                drawArc(accent.copy(alpha = 0.95f), 210f, 95f, false, topLeft, arcSize, style = stroke)
                drawArc(Color.White.copy(alpha = 0.45f), 325f, 20f, false, topLeft, arcSize, style = stroke)
            }

            // 5. Audio-reactive concentric waveform ring
            val waveBaseR = r * 0.54f
            val wavePath = Path()
            val samples = 64
            val waveAmp = (r * 0.025f) + (r * 0.09f * micLevel) +
                if (state == ReactorState.SPEAKING) r * 0.045f else if (state == ReactorState.LISTENING) r * 0.035f else 0f
            for (i in 0..samples) {
                val frac = i.toFloat() / samples
                val ang = frac * 2f * PI.toFloat()
                val ripple = sin(ang * 8f + particlePhase * 3f) * cos(ang * 3f - particlePhase * 2f)
                val wr = waveBaseR + ripple * waveAmp
                val wx = cx + cos(ang) * wr
                val wy = cy + sin(ang) * wr
                if (i == 0) wavePath.moveTo(wx, wy) else wavePath.lineTo(wx, wy)
            }
            wavePath.close()
            drawPath(wavePath, color = accent.copy(alpha = 0.65f), style = Stroke(width = 2.4f))

            // 6. Faceted hexagonal photonic core
            val hexR = r * 0.33f * activeScale.coerceAtMost(1.08f)
            val hexPath = Path()
            for (k in 0 until 6) {
                val rad = Math.toRadians((60 * k - 30).toDouble())
                val hx = cx + (cos(rad) * hexR).toFloat()
                val hy = cy + (sin(rad) * hexR).toFloat()
                if (k == 0) hexPath.moveTo(hx, hy) else hexPath.lineTo(hx, hy)
            }
            hexPath.close()
            drawPath(
                path = hexPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), accent.copy(alpha = 0.9f), accent.copy(alpha = 0.25f)),
                    center = Offset(cx, cy),
                    radius = hexR * 1.1f
                )
            )
            drawPath(hexPath, color = accent, style = Stroke(width = 3f))

            // Inner metallic ring frame
            drawCircle(
                color = ObsidianBlack.copy(alpha = 0.55f),
                radius = hexR * 0.62f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = accent.copy(alpha = 0.9f),
                radius = hexR * 0.62f,
                center = Offset(cx, cy),
                style = Stroke(width = 2f)
            )

            // Crisp corner targeting brackets
            val bLen = r * 0.14f
            val m = r * 0.06f
            val bColor = accent.copy(alpha = 0.4f)
            // Top-left
            drawLine(bColor, Offset(m, m), Offset(m + bLen, m), 2f)
            drawLine(bColor, Offset(m, m), Offset(m, m + bLen), 2f)
            // Top-right
            drawLine(bColor, Offset(w - m, m), Offset(w - m - bLen, m), 2f)
            drawLine(bColor, Offset(w - m, m), Offset(w - m, m + bLen), 2f)
            // Bottom-left
            drawLine(bColor, Offset(m, h - m), Offset(m + bLen, h - m), 2f)
            drawLine(bColor, Offset(m, h - m), Offset(m, h - m - bLen), 2f)
            // Bottom-right
            drawLine(bColor, Offset(w - m, h - m), Offset(w - m - bLen, h - m), 2f)
            drawLine(bColor, Offset(w - m, h - m), Offset(w - m, h - m - bLen), 2f)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "ULTRON",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f)
            )
            Text(
                text = state.label,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}
