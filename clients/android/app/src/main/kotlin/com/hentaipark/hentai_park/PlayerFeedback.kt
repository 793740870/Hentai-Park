package com.hentaipark.hentai_park

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

internal sealed interface GestureHint {
    data class Speed(val speed: Float) : GestureHint
    data class Seek(val forward: Boolean, val stepMs: Long, val targetMs: Long, val durationMs: Long, val dragging: Boolean) : GestureHint
    data class Brightness(val percent: Int) : GestureHint
    data class Volume(val percent: Int) : GestureHint
}

@Composable
internal fun rememberGestureHint(): MutableState<GestureHint?> {
    val hint = remember { mutableStateOf<GestureHint?>(null) }
    LaunchedEffect(hint.value) {
        val current = hint.value
        if (current is GestureHint.Seek && !current.dragging) {
            delay(700)
            if (hint.value == current) hint.value = null
        }
    }
    return hint
}

@Composable
private fun HintPill(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .background(Color.Black.copy(alpha = 0.68f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
internal fun GestureHintOverlay(
    hint: GestureHint?,
    prefs: ReaderPreferences,
    modifier: Modifier = Modifier,
    topOffsetDp: Int = 12,
) {
    if (hint == null) return
    when (hint) {
        is GestureHint.Speed -> {
            val speed = if (hint.speed % 1f == 0f) hint.speed.toInt().toString() else hint.speed.toString()
            Box(modifier, contentAlignment = Alignment.TopCenter) {
                HintPill(Modifier.padding(top = topOffsetDp.dp)) {
                    Text(
                        prefs.tr("{speed} 倍速播放中", mapOf("speed" to speed)),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        is GestureHint.Seek -> if (hint.dragging) {
            val sign = if (hint.forward) "+" else "-"
            val progress = if (hint.durationMs > 0L) (hint.targetMs.toFloat() / hint.durationMs).coerceIn(0f, 1f) else 0f
            Box(modifier, contentAlignment = Alignment.Center) {
                HintPill {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "${videoTime(hint.targetMs)} / ${videoTime(hint.durationMs)}  ($sign${videoTime(hint.stepMs)})",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            textAlign = TextAlign.Center,
                        )
                        HudBar(progress = progress, modifier = Modifier.width(156.dp))
                    }
                }
            }
        } else {
            val seconds = ((hint.stepMs.coerceAtLeast(0) + 500) / 1000).toString()
            Box(modifier, contentAlignment = if (hint.forward) Alignment.CenterEnd else Alignment.CenterStart) {
                HintPill(Modifier.padding(horizontal = 32.dp)) {
                    Text(
                        prefs.tr(
                            if (hint.forward) "快进 {seconds} 秒" else "快退 {seconds} 秒",
                            mapOf("seconds" to seconds),
                        ),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        is GestureHint.Brightness -> {
            val pct = hint.percent.coerceIn(0, 100)
            Box(modifier, contentAlignment = Alignment.Center) {
                HintPill {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(painterResource(R.drawable.video_brightness), null, Modifier.size(18.dp), tint = Color.White)
                        HudBar(progress = pct / 100f, modifier = Modifier.width(96.dp))
                        Text(
                            "$pct%",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }

        is GestureHint.Volume -> {
            val pct = hint.percent.coerceIn(0, 100)
            Box(modifier, contentAlignment = Alignment.Center) {
                HintPill {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(painterResource(R.drawable.video_volume), null, Modifier.size(18.dp), tint = Color.White)
                        HudBar(progress = pct / 100f, modifier = Modifier.width(96.dp))
                        Text(
                            "$pct%",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudBar(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(4.dp)
            .background(Color.White.copy(alpha = 0.28f), RoundedCornerShape(2.dp)),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(Color.White, RoundedCornerShape(2.dp)),
        )
    }
}
