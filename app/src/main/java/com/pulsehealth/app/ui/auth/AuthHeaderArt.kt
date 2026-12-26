package com.pulsehealth.app.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val AuthCanvasBackground = Color(0xFFF7F7F5)
internal val AuthCardSurface = Color(0xFFFFFFFF)
internal val AuthHairlineBorder = Color(0xFFECEAE4)
internal val AuthPrimaryInk = Color(0xFF141413)
internal val AuthSecondaryInk = Color(0xFF6B6A65)
internal val AuthMutedInk = Color(0xFF8E8D87)
internal val AuthPulseAccent = Color(0xFFFF5A26)
internal val AuthSuccessGreen = Color(0xFF1E7E4E)
internal val AuthErrorRed = Color(0xFFD14343)

/**
 * Compact, calm Pulse brand header mark matching the warm off-white editorial surface.
 */
@Composable
fun PulseBrandHeaderArt(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val badgeSize = if (compact) 36.dp else 44.dp
    val wordmarkSize = if (compact) 19.sp else 22.sp

    Row(
        modifier = modifier
            .clearAndSetSemantics { contentDescription = "Pulse" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(badgeSize)
                .clip(RoundedCornerShape(12.dp))
                .background(AuthCardSurface)
                .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(if (compact) 20.dp else 24.dp)
                    .padding(1.dp)
            ) {
                val w = size.width
                val h = size.height
                val pulsePath = Path().apply {
                    moveTo(0f, h * 0.54f)
                    lineTo(w * 0.24f, h * 0.54f)
                    lineTo(w * 0.39f, h * 0.24f)
                    lineTo(w * 0.55f, h * 0.78f)
                    lineTo(w * 0.70f, h * 0.44f)
                    lineTo(w * 0.82f, h * 0.54f)
                    lineTo(w, h * 0.54f)
                }
                drawPath(
                    path = pulsePath,
                    color = AuthPulseAccent,
                    style = Stroke(
                        width = w * 0.11f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawCircle(
                    color = AuthPrimaryInk,
                    radius = w * 0.085f,
                    center = Offset(w * 0.88f, h * 0.22f)
                )
            }
        }

        Text(
            text = "Pulse",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = wordmarkSize,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp
            ),
            color = AuthPrimaryInk,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
