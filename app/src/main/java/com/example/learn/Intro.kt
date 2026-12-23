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


private val Lavender = C.Lav
private val ORB = listOf("1494790108377-be9c29b29330", "1507003211169-0a1dd7228f2d", "1534528741775-53994a69daeb", "1531427186611-ecfd6d936c79", "1438761681033-6461ffad8d80")

@Composable fun SplashScreen(onDone: () -> Unit) {
    val logo = remember { Animatable(0f) }; val txt = remember { Animatable(0f) }; val tag = remember { Animatable(0f) }
    val orbs = remember { List(5) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        launch { logo.animateTo(1f, spring(0.5f, 140f)) }
        orbs.forEachIndexed { i, a -> launch { delay(250L + i * 150L); a.animateTo(1f, spring(0.55f, 110f)) } }
        delay(550); launch { txt.animateTo(1f, tween(500)) }
        delay(350); tag.animateTo(1f, tween(500)); delay(1200); onDone()
    }
    val spots = listOf(Triple(-118, -210, 74), Triple(112, -168, 56), Triple(-122, 158, 62), Triple(116, 206, 78), Triple(8, -278, 46))
    val bgs = listOf(C.Lav, C.Blue, C.Peach, C.Mint, C.Rose)
    Box(Modifier.fillMaxSize().background(C.Ink), contentAlignment = Alignment.Center) {
        spots.forEachIndexed { i, (x, y, s) ->
            val a = orbs[i].value
            val drift by rememberInfiniteTransition(label = "d").animateFloat(-6f, 6f, infiniteRepeatable(tween(2600 + i * 400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "dr")
            Box(Modifier.offset(x.dp, (y + drift).dp).size(s.dp).graphicsLayer { scaleX = a; scaleY = a; alpha = a }
                .clip(CircleShape).background(bgs[i])) { Photo(ux(ORB[i], 200), Modifier.fillMaxSize(), FACES[(i * 2 + 1) % FACES.size]) }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.graphicsLayer { scaleX = logo.value; scaleY = logo.value; rotationZ = (1f - logo.value) * -25f }) { LearnMark(104.dp) }
            Spacer(Modifier.height(6.dp))
            Text(buildAnnotatedString { append("Learn"); withStyle(SpanStyle(color = Lavender)) { append(".") } },
                color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp,
                modifier = Modifier.graphicsLayer { alpha = txt.value; translationY = (1f - txt.value) * 24f })
            Spacer(Modifier.height(8.dp))
            Text("Skills that move you forward", color = Color(0xFFA9A9B0), fontSize = 15.sp,
                modifier = Modifier.graphicsLayer { alpha = tag.value })
        }
    }
}

@Composable private fun Chip(icon: ImageVector, text: String, modifier: Modifier) {
    Row(modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = C.Purple, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.Ink)
    }
}

@Composable private fun Illustration(page: Int) {
    val bg = listOf(C.Lav, C.Blue, C.Mint)[page]
    Box(Modifier.fillMaxWidth().aspectRatio(0.92f).clip(RoundedCornerShape(36.dp)).background(bg)) {
        when (page) {
            0 -> { Photo(ux("1580489944761-15a19d654956", 700, 760), Modifier.fillMaxSize(), FACES[0])
                Chip(Icons.Filled.Star, "4.8 · 12.5K students", Modifier.align(Alignment.TopStart).padding(20.dp, 28.dp))
                Chip(Icons.Outlined.PlayCircle, "64 video lessons", Modifier.align(Alignment.CenterEnd).padding(end = 16.dp, top = 80.dp)) }
            1 -> { Photo(ux("1522202176988-66273c2fd55f", 700, 760, false), Modifier.fillMaxSize(), FACES[2])
                Chip(Icons.Outlined.Schedule, "Learn at your pace", Modifier.align(Alignment.TopEnd).padding(20.dp, 28.dp))
                Chip(Icons.Outlined.School, "Live mentors", Modifier.align(Alignment.CenterStart).padding(start = 16.dp, bottom = 70.dp)) }
            else -> { Photo(ux("1529626455594-4ff0802cfb7e", 700, 760), Modifier.fillMaxSize(), FACES[4])
                Chip(Icons.Outlined.WorkspacePremium, "Certificate of Completion", Modifier.align(Alignment.TopStart).padding(20.dp, 28.dp))
                Chip(Icons.Outlined.TrendingUp, "Career ready", Modifier.align(Alignment.CenterEnd).padding(end = 16.dp, top = 90.dp)) }
        }
    }
}

@Composable fun OnboardingScreen(onDone: () -> Unit) {
    val pager = rememberPagerState { 3 }; val scope = rememberCoroutineScope()
    val titles = listOf("Learn from the best", "Study your way", "Earn real credentials")
    val subs = listOf("Industry experts teach design, code and business through real projects.",
        "Short video lessons, mentors and a plan that fits your schedule, anywhere.",
        "Finish courses, collect certificates and show employers what you can do.")
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) { LearnMark(30.dp, C.Ink); Spacer(Modifier.width(8.dp)); Text("Learn.", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp) }
            Spacer(Modifier.weight(1f))
            Text("Skip", color = C.Mute, fontWeight = FontWeight.Medium, modifier = Modifier.tap(onClick = onDone).padding(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        HorizontalPager(pager, Modifier.weight(1f), pageSpacing = 16.dp) { p ->
            Column { Illustration(p); Spacer(Modifier.height(28.dp))
                Text(titles[p], fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = C.Ink, letterSpacing = (-0.5).sp)
                Spacer(Modifier.height(10.dp))
                Text(subs[p], fontSize = 16.sp, color = C.Mute, lineHeight = 23.sp) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    val w by animateDpAsState(if (pager.currentPage == i) 28.dp else 8.dp, spring(0.7f, 400f), label = "dot")
                    Box(Modifier.height(8.dp).width(w).clip(CircleShape).background(if (pager.currentPage == i) C.Ink else C.Line))
                }
            }
            Box(Modifier.height(56.dp).clip(RoundedCornerShape(20.dp)).background(C.Ink).tap {
                if (pager.currentPage == 2) onDone() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }.padding(horizontal = 28.dp), contentAlignment = Alignment.Center) {
                Text(if (pager.currentPage == 2) "Get Started" else "Next", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun LoginScreen(store: Store, onLogin: () -> Unit) {
    var signUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }; var pass by remember { mutableStateOf("") }; var nm by remember { mutableStateOf("") }
    var sheet by remember { mutableStateOf(false) }; var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun go() { busy = true; scope.launch { delay(1100); store.loggedIn = true; onLogin() } }
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(24.dp)) {
        Spacer(Modifier.height(12.dp)); LearnMark(56.dp, C.Ink)
        Spacer(Modifier.height(24.dp))
        Text(if (signUp) "Create your account" else "Welcome back", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
        Spacer(Modifier.height(6.dp))
        Text(if (signUp) "Start learning in under a minute." else "Log in to pick up where you left off.", color = C.Mute, fontSize = 16.sp)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(20.dp)).border(1.dp, C.Line, RoundedCornerShape(20.dp)).tap { sheet = true },
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            GoogleG(); Spacer(Modifier.width(12.dp)); Text("Continue with Google", fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { HorizontalDivider(Modifier.weight(1f), color = C.Line)
            Text("  or with email  ", color = C.Mute, fontSize = 13.sp); HorizontalDivider(Modifier.weight(1f), color = C.Line) }
        Spacer(Modifier.height(20.dp))
        if (signUp) { Field(nm, { nm = it }, "Full name", icon = Icons.Outlined.Person); Spacer(Modifier.height(12.dp)) }
        Field(email, { email = it }, "Email address", icon = Icons.Outlined.Email, keyboard = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        Field(pass, { pass = it }, "Password", icon = Icons.Outlined.Lock, password = true)
        if (!signUp) Text("Forgot password?", Modifier.align(Alignment.End).padding(top = 12.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(24.dp))
        BlackButton(if (signUp) "Create account" else "Log in", { if (nm.isNotBlank()) store.name = nm; go() }, loading = busy && !sheet)
        Spacer(Modifier.weight(1f, false).height(24.dp))
        Row(Modifier.align(Alignment.CenterHorizontally).tap { signUp = !signUp }, verticalAlignment = Alignment.CenterVertically) {
            Text(if (signUp) "Already have an account? " else "New here? ", color = C.Mute)
            Text(if (signUp) "Log in" else "Create an account", fontWeight = FontWeight.Bold)
        }
        Text("By continuing you agree to our Terms and Privacy Policy.", color = C.Mute, fontSize = 11.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
    }
    if (sheet) ModalBottomSheet({ if (!busy) sheet = false }, containerColor = Color.White, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 28.dp).navigationBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) { GoogleG(28.dp); Spacer(Modifier.width(12.dp))
                Column { Text("Choose an account", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("to continue to Learn.", color = C.Mute, fontSize = 13.sp) } }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.Soft).tap { busy = true; go() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(C.Lav)) { Photo(ux(ME, 120), Modifier.fillMaxSize(), FACES[7]) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) { Text(store.name, fontWeight = FontWeight.SemiBold); Text(store.email, color = C.Mute, fontSize = 13.sp) }
                if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = C.Ink)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.PersonAdd, null, Modifier.size(44.dp).padding(10.dp), tint = C.Mute); Spacer(Modifier.width(12.dp)); Text("Use another account", fontWeight = FontWeight.Medium)
            }
        }
    }
}
