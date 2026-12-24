package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.model.EmotionMode
import com.example.data.model.ReactorState
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TitaniumWhite
import kotlinx.coroutines.delay

@Composable
fun CinematicBootOverlay(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(true) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(1150, easing = FastOutSlowInEasing))
        delay(180)
        visible = false
        delay(280)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(260))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(32.dp)
            ) {
                HologramCore(
                    state = ReactorState.THINKING,
                    emotion = EmotionMode.NORMAL,
                    micLevel = progress.value * 0.4f,
                    modifier = Modifier.size(190.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "ULTRON",
                    style = MaterialTheme.typography.displayLarge,
                    color = TitaniumWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "INITIALIZING NEURAL CORE • LOCAL ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = LaserCrimson
                )
                Spacer(modifier = Modifier.height(18.dp))
                LinearProgressIndicator(
                    progress = { progress.value },
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = LaserCrimson,
                    trackColor = LaserCrimson.copy(alpha = 0.18f)
                )
            }
        }
    }
}
