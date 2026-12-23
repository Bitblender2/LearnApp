package com.example.learn

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.text.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.hapticfeedback.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.layout.*
import kotlinx.coroutines.*


data class Face(val skin: Color, val hair: Color, val style: Int, val shirt: Color,
                val glasses: Boolean = false, val headphones: Boolean = false, val beard: Boolean = false, val laptop: Boolean = false)

/** Illustrated head-and-shoulders portrait drawn in a 100x100 unit square, bottom aligned. */
@Composable fun Portrait(face: Face, modifier: Modifier = Modifier, zoom: Float = 1.3f) {
    Canvas(modifier.clipToBounds()) {
        val zoom = zoom.coerceAtMost(1.15f)
        val u = minOf(size.width, size.height) / 100f
        val left = (size.width - 100f * u) / 2f; val top = size.height - 100f * u
        withTransform({ translate(left, top); scale(u, u, Offset.Zero); scale(zoom, zoom, Offset(50f, 100f)) }) {
            val skin = face.skin; val shade = lerp(skin, Color.Black, 0.12f); val hair = face.hair
            val dark = Color(0xFF241917)
            // back hair
            when (face.style) {
                2 -> drawRoundRect(hair, Offset(30f, 22f), Size(40f, 64f), CornerRadius(18f))
                3 -> drawCircle(hair, 25f, Offset(50f, 37f))
                0 -> drawCircle(hair, 9f, Offset(50f, 13f))
            }
            // shoulders + neck
            drawRoundRect(face.shirt, Offset(12f, 72f), Size(76f, 70f), CornerRadius(28f))
            drawRect(shade, Offset(44f, 54f), Size(12f, 22f))
            drawOval(shade, Offset(41f, 68f), Size(18f, 10f))
            // ears + head
            drawCircle(skin, 3.2f, Offset(35.2f, 44f)); drawCircle(skin, 3.2f, Offset(64.8f, 44f))
            drawOval(skin, Offset(35f, 22f), Size(30f, 38f))
            if (face.beard) {
                drawOval(hair, Offset(35f, 47f), Size(30f, 19f))
                drawOval(skin, Offset(43f, 51f), Size(14f, 8f))
            }
            // front hair
            when (face.style) {
                1 -> drawOval(hair, Offset(33.5f, 19.5f), Size(33f, 17f))
                0 -> { drawOval(hair, Offset(33.5f, 20f), Size(33f, 18f)); drawRoundRect(hair, Offset(33f, 28f), Size(4.5f, 18f), CornerRadius(2f)) }
                2 -> { drawOval(hair, Offset(33f, 19.5f), Size(34f, 19f))
                    drawRoundRect(hair, Offset(32.5f, 28f), Size(5f, 36f), CornerRadius(2.5f)); drawRoundRect(hair, Offset(62.5f, 28f), Size(5f, 36f), CornerRadius(2.5f)) }
                3 -> drawOval(hair, Offset(30f, 13f), Size(40f, 24f))
            }
            // face
            drawCircle(dark, 1.4f, Offset(44.5f, 45f)); drawCircle(dark, 1.4f, Offset(55.5f, 45f))
            drawLine(hair, Offset(41.5f, 41f), Offset(47.5f, 40.6f), 1.1f, StrokeCap.Round)
            drawLine(hair, Offset(52.5f, 40.6f), Offset(58.5f, 41f), 1.1f, StrokeCap.Round)
            drawLine(shade, Offset(50f, 46f), Offset(49.2f, 50.5f), 1f, StrokeCap.Round)
            drawArc(Color(0xFF9A4A4A), 25f, 130f, false, Offset(45.5f, 49f), Size(9f, 6f), style = Stroke(1.2f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFE8776F).copy(alpha = 0.22f), 3f, Offset(40.5f, 50f)); drawCircle(Color(0xFFE8776F).copy(alpha = 0.22f), 3f, Offset(59.5f, 50f))
            if (face.glasses) {
                val st = Stroke(1.4f)
                drawRoundRect(Color(0xFF1B1B1D), Offset(38f, 41f), Size(10f, 8.5f), CornerRadius(3f), style = st)
                drawRoundRect(Color(0xFF1B1B1D), Offset(52f, 41f), Size(10f, 8.5f), CornerRadius(3f), style = st)
                drawLine(Color(0xFF1B1B1D), Offset(48f, 44.5f), Offset(52f, 44.5f), 1.4f)
            }
            if (face.headphones) {
                drawArc(Color(0xFFF2F2F2), 180f, 180f, false, Offset(32f, 12f), Size(36f, 40f), style = Stroke(2.4f, cap = StrokeCap.Round))
                drawRoundRect(Color(0xFFF2F2F2), Offset(29.5f, 40f), Size(6.5f, 12f), CornerRadius(3.2f))
                drawRoundRect(Color(0xFFF2F2F2), Offset(64f, 40f), Size(6.5f, 12f), CornerRadius(3.2f))
            }
            if (face.laptop) {
                drawRoundRect(Color(0xFFB4B7BF), Offset(21f, 77f), Size(58f, 50f), CornerRadius(3.5f))
                drawRoundRect(Color(0xFF8F939C), Offset(21f, 77f), Size(58f, 50f), CornerRadius(3.5f), style = Stroke(1f))
                drawCircle(Color(0xFFD6D8DD), 2.6f, Offset(50f, 94f))
            }
        }
    }
}

/** Soft "room" backdrop for hero images. */
@Composable fun Room(modifier: Modifier = Modifier, a: Color = Color(0xFFE9DCCB), b: Color = Color(0xFFC9B9A4), content: @Composable BoxScope.() -> Unit) {
    Box(modifier) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(a, b)))
            val w = size.width; val h = size.height
            drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(w * 0.64f, h * 0.12f), Size(w * 0.14f, h * 0.2f), CornerRadius(6f))
            drawRoundRect(Color.White.copy(alpha = 0.4f), Offset(w * 0.8f, h * 0.2f), Size(w * 0.1f, h * 0.14f), CornerRadius(6f))
            drawCircle(Color(0xFF6F8F5E).copy(alpha = 0.75f), w * 0.1f, Offset(w * 0.1f, h * 0.72f))
            drawCircle(Color(0xFF58774A).copy(alpha = 0.8f), w * 0.07f, Offset(w * 0.04f, h * 0.62f))
            drawRect(Color(0xFFB08A62), Offset(0f, h * 0.84f), Size(w * 0.32f, h * 0.16f))
        }
        content()
    }
}

@Composable fun AppThumb(kind: Int, modifier: Modifier = Modifier) {
    val bgs = listOf(Color(0xFF2B2B33), Color(0xFFEFEFF3), Color(0xFF1C1C22), Color(0xFFF3EEE2), Color(0xFFE6DDF8))
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(bgs[kind % 5]), contentAlignment = Alignment.Center) {
        when (kind % 5) {
            0 -> Portrait(FACES[0], Modifier.fillMaxSize(), 1.1f)
            1 -> Icon(Icons.Outlined.Dashboard, null, tint = C.Mute, modifier = Modifier.fillMaxSize(0.55f))
            2 -> Text("Fg", color = Color(0xFFF24E1E), fontWeight = FontWeight.Black, fontSize = 13.sp)
            3 -> Icon(Icons.Outlined.Description, null, tint = Color(0xFF9A8F78), modifier = Modifier.fillMaxSize(0.55f))
            else -> Icon(Icons.Outlined.WorkspacePremium, null, tint = C.Purple, modifier = Modifier.fillMaxSize(0.6f))
        }
    }
}

val SK = listOf(Color(0xFFF1C9A5), Color(0xFFE0AC84), Color(0xFFC68B63), Color(0xFF8D5A3B), Color(0xFFF6D3B8))
val HR = listOf(Color(0xFF1E1B1A), Color(0xFF4A2E1F), Color(0xFF2B1A12), Color(0xFF6B4A2B))
val FACES = listOf(
    Face(SK[0], HR[0], 0, Color(0xFF1A1A1D), glasses = true, laptop = true),
    Face(SK[1], HR[0], 1, Color(0xFF3B4C6B), glasses = true),
    Face(SK[2], HR[1], 2, Color(0xFFF1F1F1), headphones = true),
    Face(SK[3], HR[0], 1, Color(0xFF2E5C46), glasses = true, beard = true),
    Face(SK[4], HR[2], 0, Color(0xFFB6467A)),
    Face(SK[2], HR[0], 3, Color(0xFF7A6A2E)),
    Face(SK[0], HR[3], 2, Color(0xFF5B4BD0), laptop = true),
    Face(SK[1], HR[2], 1, Color(0xFF2B2B33), beard = true),
)
