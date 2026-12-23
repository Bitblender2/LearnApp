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


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

enum class Phase { Splash, Onboarding, Login, App }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(getSharedPreferences("learn", MODE_PRIVATE))
        val go = intent.getStringExtra("go")
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = C.Ink)) { Surface(Modifier.fillMaxSize(), color = Color.White) { LearnApp(store, go) } } }
    }
}

@Composable fun LearnApp(store: Store, go: String?) {
    var phase by remember { mutableStateOf(when (go) { null, "splash" -> Phase.Splash; "onboarding" -> Phase.Onboarding; "login" -> Phase.Login; else -> Phase.App }) }
    val nav = remember { Nav() }
    LaunchedEffect(Unit) {
        when (go) { "search" -> nav.tab = 1; "wish" -> nav.tab = 2; "profile" -> nav.tab = 3
            "detail" -> nav.push(Route.Detail(0)); "player" -> nav.push(Route.Player(0)); "courses" -> nav.push(Route.MyCourses)
            "cart" -> { store.add(CartItem(0, 0, 1)); store.add(CartItem(4, 1, 1)); nav.push(Route.Cart) }
            "checkout" -> { store.add(CartItem(0, 0, 1)); nav.push(Route.Checkout) }
            "success" -> { store.add(CartItem(0, 1, 1)); store.complete("Credit / Debit Card"); nav.push(Route.Success) } }
    }
    Crossfade(phase, animationSpec = tween(450), label = "phase") { ph ->
        when (ph) {
            Phase.Splash -> SplashScreen { phase = if (store.loggedIn) Phase.App else if (store.onboarded) Phase.Login else Phase.Onboarding }
            Phase.Onboarding -> OnboardingScreen { store.onboarded = true; phase = Phase.Login }
            Phase.Login -> LoginScreen(store) { phase = Phase.App }
            Phase.App -> AppShell(store, nav) { store.loggedIn = false; nav.reset(); nav.tab = 0; phase = Phase.Login }
        }
    }
}

@Composable fun AppShell(store: Store, nav: Nav, onLogout: () -> Unit) {
    BackHandler(nav.stack.isNotEmpty() || nav.tab != 0) { nav.pop() }
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxSize()) {
            when (nav.tab) { 0 -> HomeTab(store, nav); 1 -> SearchTab(nav); 2 -> WishTab(store, nav); else -> ProfileTab(store, nav, onLogout) }
            TabBar(nav, Modifier.align(Alignment.BottomCenter))
        }
        var last by remember { mutableIntStateOf(0) }
        val top = nav.stack.lastOrNull(); val pushing = nav.stack.size >= last; last = nav.stack.size
        AnimatedContent(top, Modifier.fillMaxSize(), label = "ov", transitionSpec = {
            if (pushing) (slideInHorizontally(tween(320)) { it } togetherWith slideOutHorizontally(tween(320)) { -it / 4 })
            else (slideInHorizontally(tween(320)) { -it / 4 } togetherWith slideOutHorizontally(tween(320)) { it })
        }) { r ->
            when (r) {
                null -> Spacer(Modifier.fillMaxSize())
                is Route.Detail -> DetailScreen(r.id, store, nav); is Route.Player -> PlayerScreen(r.id, r.idx, nav)
                Route.Cart -> CartScreen(store, nav); Route.Checkout -> CheckoutScreen(store, nav)
                Route.Success -> SuccessScreen(store, nav); Route.MyCourses -> MyCoursesScreen(store, nav)
            }
        }
    }
}
