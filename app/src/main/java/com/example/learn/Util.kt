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
import coil3.compose.SubcomposeAsyncImage


object C {
    val Ink = Color(0xFF0D0D0F); val Mute = Color(0xFF8A8A8E); val Soft = Color(0xFFF4F4F5); val Line = Color(0xFFE7E7EA)
    val Lav = Color(0xFFD5C4F7); val Blue = Color(0xFFC9D9F6); val Peach = Color(0xFFFAD9C3); val Mint = Color(0xFFC6EBD0)
    val Rose = Color(0xFFFBD3DF); val Sun = Color(0xFFFBEBB5); val Salmon = Color(0xFFF5A99C); val Green = Color(0xFFC5EBC8)
    val Purple = Color(0xFF6D4AE0); val Star = Color(0xFFFFB800)
}

fun money(d: Double) = "$" + String.format("%.2f", d)

fun Modifier.shimmer(): Modifier = composed {
    val t = rememberInfiniteTransition(label = "sh")
    val x by t.animateFloat(-1f, 2f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "x")
    this.background(Brush.horizontalGradient(listOf(Color(0xFFEDEDEF), Color(0xFFF8F8F9), Color(0xFFEDEDEF)),
        startX = x * 700f, endX = x * 700f + 700f))
}

fun Modifier.tap(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.96f else 1f, spring(0.6f, 500f), label = "tap")
    val h = LocalHapticFeedback.current
    this.graphicsLayer { scaleX = sc; scaleY = sc }
        .clickable(src, null, enabled = enabled) { h.performHapticFeedback(HapticFeedbackType.ContextClick); onClick() }
}

@Composable fun CircleBtn(icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, bg: Color = Color.White,
                          tint: Color = C.Ink, size: Dp = 40.dp, desc: String? = null) {
    Box(modifier.size(size).clip(CircleShape).background(bg).tap(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, desc, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable fun BlackButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                            loading: Boolean = false, bg: Color = C.Ink, fg: Color = Color.White) {
    Box(modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(20.dp)).background(if (enabled) bg else C.Line)
        .tap(enabled = enabled && !loading, onClick = onClick), contentAlignment = Alignment.Center) {
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = fg, strokeWidth = 2.5.dp)
        else Text(text, color = fg, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable fun Pill(text: String, bg: Color, fg: Color = C.Ink, modifier: Modifier = Modifier) {
    Text(text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        modifier = modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable fun Rating(rating: Float, students: String, size: TextUnit = 12.sp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, null, tint = C.Star, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text(rating.toString(), fontSize = size, fontWeight = FontWeight.Bold, color = C.Ink)
        Spacer(Modifier.width(4.dp))
        Text("($students)", fontSize = size, color = C.Mute)
    }
}

@Composable fun Field(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier,
                      icon: ImageVector? = null, password: Boolean = false, keyboard: KeyboardType = KeyboardType.Text) {
    var show by remember { mutableStateOf(false) }
    val trail: (@Composable () -> Unit)? = if (password) {
        { IconButton({ show = !show }) { Icon(if (show) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null, tint = C.Mute) } }
    } else null
    TextField(value, onChange, modifier.fillMaxWidth(),
        placeholder = { Text(hint, color = C.Mute) },
        leadingIcon = icon?.let { ic -> @Composable { Icon(ic, null, tint = C.Mute) } },
        trailingIcon = trail,
        visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true, shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = TextFieldDefaults.colors(focusedContainerColor = C.Soft, unfocusedContainerColor = C.Soft,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, cursorColor = C.Ink,
            focusedTextColor = C.Ink, unfocusedTextColor = C.Ink))
}

/** The Learn. mark: a rounded L with a lavender full stop. */
@Composable fun LearnMark(size: Dp, bg: Color = Color.Transparent, fg: Color = Color.White, dot: Color = C.Lav) {
    Canvas(Modifier.size(size)) {
        val u = this.size.minDimension / 108f
        if (bg != Color.Transparent) drawRoundRect(bg, cornerRadius = CornerRadius(26f * u))
        withTransform({ scale(u, u, Offset.Zero); translate(-4f, 0f) }) {
            val p = Path().apply { moveTo(43.5f, 36f); lineTo(43.5f, 70.5f); lineTo(58f, 70.5f) }
            drawPath(p, fg, style = Stroke(11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(dot, 5.5f, Offset(72f, 70.5f))
        }
    }
}

@Composable fun GoogleG(size: Dp = 22.dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.minDimension; val w = s * 0.2f; val r = Rect(w / 2, w / 2, s - w / 2, s - w / 2)
        fun arc(c: Color, a: Float, sw: Float) = drawArc(c, a, sw, false, r.topLeft, r.size, style = Stroke(w))
        arc(Color(0xFFEA4335), 215f, 80f); arc(Color(0xFFFBBC05), 135f, 80f)
        arc(Color(0xFF34A853), 55f, 80f); arc(Color(0xFF4285F4), -40f, 95f)
        drawLine(Color(0xFF4285F4), Offset(s / 2, s / 2), Offset(s - w / 2, s / 2), w)
    }
}

fun ux(id: String, w: Int = 600, h: Int = w, faces: Boolean = true) =
    "https://images.unsplash.com/photo-$id?w=$w&h=$h&fit=crop" + (if (faces) "&crop=faces" else "") + "&q=75&auto=format"
fun yt(id: String) = "https://img.youtube.com/vi/$id/mqdefault.jpg"

/** Remote photo with shimmer while loading; falls back to the illustrated portrait if it can't load. */
@Composable fun Photo(url: String, modifier: Modifier = Modifier, fallback: Face? = null) {
    SubcomposeAsyncImage(model = url, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop,
        loading = { Box(Modifier.fillMaxSize().shimmer()) },
        error = { Box(Modifier.fillMaxSize().background(C.Soft)) { if (fallback != null) Portrait(fallback, Modifier.fillMaxSize()) } })
}
