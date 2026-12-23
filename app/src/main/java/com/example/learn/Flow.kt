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
import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.ui.viewinterop.AndroidView


@Composable fun DetailScreen(id: Int, store: Store, nav: Nav) {
    val c = course(id); var plan by remember { mutableIntStateOf(0) }; var qty by remember { mutableIntStateOf(1) }
    val liked = id in store.wishlist; val price = c.price * PLAN_MULT[plan]; val was = c.was * PLAN_MULT[plan]
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(340.dp)) {
                Photo(ux(c.hero, 900, 800, false), Modifier.fillMaxSize(), c.face); Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.2f)))))
                Box(Modifier.align(Alignment.Center).padding(end = 40.dp).size(64.dp).clip(CircleShape).background(Color.White).tap { nav.push(Route.Player(id, 0)) }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, "Preview", Modifier.size(34.dp)) }
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    CircleBtn(Icons.AutoMirrored.Filled.ArrowBack, { nav.pop() }, desc = "Back"); CircleBtn(Icons.Outlined.Share, {}, desc = "Share") }
                Column(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp).padding(top = 50.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf(c.hero) + SCENES).forEach { Photo(ux(it, 120, 120, false), Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).border(1.5.dp, Color.White, RoundedCornerShape(10.dp))) } }
            }
            Column(Modifier.offset(y = (-26).dp).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(Color.White).padding(horizontal = 20.dp, vertical = 20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { c.tag?.let { Pill(it, C.Salmon) }; Pill("Discount 30%", C.Green) }
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.Top) {
                    Text(c.title, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), lineHeight = 26.sp)
                    Icon(if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, null, Modifier.size(28.dp).tap { store.toggleWish(id) }, tint = if (liked) Color(0xFFE5484D) else C.Ink) }
                Text(c.about, color = C.Mute, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 6.dp))
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = C.Star, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp))
                    Text("${c.rating}", fontWeight = FontWeight.Bold); Text("  (${c.students})", color = C.Mute, fontSize = 13.sp) }
                Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    listOf(Icons.Outlined.Schedule to "${c.hours}h", Icons.Outlined.PlayCircle to "${c.lessons} lessons", Icons.Outlined.WorkspacePremium to "Certificate").forEach { (ic, t) ->
                        Row(verticalAlignment = Alignment.CenterVertically) { Icon(ic, null, Modifier.size(18.dp), tint = C.Mute); Spacer(Modifier.width(4.dp)); Text(t, fontSize = 12.sp, color = C.Mute) } } }
                Row(Modifier.padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Select Learning Plan", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("Plan Guide", fontSize = 12.sp, textDecoration = TextDecoration.Underline) }
                Row(Modifier.padding(top = 12.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PLANS.forEachIndexed { i, p -> val sel = i == plan
                        Text(p, color = if (sel) Color.White else C.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clip(RoundedCornerShape(14.dp))
                            .background(if (sel) C.Ink else Color.White).border(1.dp, if (sel) C.Ink else C.Line, RoundedCornerShape(14.dp)).tap { plan = i }.padding(horizontal = 18.dp, vertical = 14.dp)) } }
                Row(Modifier.padding(top = 20.dp).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) { Text("Qty", fontWeight = FontWeight.Bold); Spacer(Modifier.height(8.dp))
                        Row(Modifier.clip(CircleShape).border(1.dp, C.Line, CircleShape).padding(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircleBtn(Icons.Filled.Remove, { if (qty > 1) qty-- }, bg = C.Soft, size = 38.dp); Text("$qty", Modifier.widthIn(min = 44.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                            CircleBtn(Icons.Filled.Add, { qty++ }, bg = C.Soft, size = 38.dp) } }
                    Column(horizontalAlignment = Alignment.End) { Text("Total price", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(money(was * qty), color = C.Mute, fontSize = 13.sp, textDecoration = TextDecoration.LineThrough)
                        Text(money(price * qty), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold) } }
                Text("What you'll learn", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.padding(top = 28.dp, bottom = 8.dp))
                listOf("Research users and define real problems", "Design flows, wireframes and prototypes", "Build a polished portfolio case study", "Hand off cleanly to developers").forEach {
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) { Icon(Icons.Filled.CheckCircle, null, Modifier.size(20.dp), tint = C.Purple); Spacer(Modifier.width(10.dp)); Text(it, fontSize = 14.sp) } }
                Text("Curriculum", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
                c.videos.forEachIndexed { i, v -> Row(Modifier.fillMaxWidth().tap { nav.push(Route.Player(id, i)) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(96.dp, 54.dp).clip(RoundedCornerShape(12.dp))) { Photo(yt(v), Modifier.fillMaxSize())
                        Icon(Icons.Filled.PlayCircle, null, Modifier.align(Alignment.Center).size(26.dp), tint = Color.White) }
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text("${i + 1}. ${VIDEOS[v]}", fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis); Text("Free preview · YouTube", fontSize = 11.sp, color = C.Mute) } } }
                Spacer(Modifier.height(30.dp))
            }
        }
        Box(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(20.dp, 8.dp, 20.dp, 12.dp)) {
            BlackButton("Enroll Now", { store.add(CartItem(id, plan, qty)); nav.push(Route.Checkout) }) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable fun PlayerScreen(id: Int, startIdx: Int, nav: Nav) {
    val c = course(id); var cur by remember { mutableIntStateOf(startIdx.coerceIn(0, c.videos.lastIndex)) }
    val vid = c.videos[cur]
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxWidth().background(Color.Black).statusBarsPadding()) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                key(vid) {
                    AndroidView(factory = { ctx -> WebView(ctx).apply {
                        settings.javaScriptEnabled = true; settings.domStorageEnabled = true; settings.mediaPlaybackRequiresUserGesture = false
                        webChromeClient = WebChromeClient(); setBackgroundColor(android.graphics.Color.BLACK)
                        loadUrl("https://www.youtube.com/embed/$vid?autoplay=1&playsinline=1&rel=0&origin=https://${ctx.packageName}", mapOf("Referer" to "https://${ctx.packageName}")) } },
                        modifier = Modifier.fillMaxSize(), onRelease = { it.destroy() })
                }
            }
            CircleBtn(Icons.Filled.KeyboardArrowDown, { nav.pop() }, Modifier.padding(12.dp), bg = Color.White.copy(alpha = 0.9f), size = 36.dp, desc = "Close")
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text(VIDEOS[vid] ?: c.title, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, lineHeight = 24.sp)
            val ctx = LocalContext.current
            Row(Modifier.padding(top = 14.dp).clip(CircleShape).background(Color(0xFFFFE9E9)).tap {
                ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com/watch?v=$vid"))) }
                .padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PlayCircle, null, Modifier.size(20.dp), tint = Color(0xFFE5303A)); Spacer(Modifier.width(8.dp))
                Text("Open in YouTube", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFB4232C)) }
            Row(Modifier.padding(top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(c.bg)) { Photo(ux(c.photo, 120), Modifier.fillMaxSize(), c.face) }; Spacer(Modifier.width(10.dp))
                Column { Text(c.by, fontWeight = FontWeight.SemiBold); Text(c.title, color = C.Mute, fontSize = 12.sp) } }
            Text("Up next", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp, bottom = 6.dp))
            c.videos.forEachIndexed { i, v -> Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (i == cur) C.Soft else Color.White).tap { cur = i }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(104.dp, 58.dp).clip(RoundedCornerShape(12.dp))) { Photo(yt(v), Modifier.fillMaxSize()) }
                Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(VIDEOS[v] ?: "", fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(if (i == cur) "Now playing" else "YouTube", color = if (i == cur) C.Purple else C.Mute, fontSize = 11.sp) } } }
        }
    }
}

@Composable fun CartScreen(store: Store, nav: Nav) {
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { CircleBtn(Icons.AutoMirrored.Filled.ArrowBack, { nav.pop() }, bg = C.Soft)
            Text("My Cart", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 14.dp)) }
        if (store.cart.isEmpty()) Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(100.dp).clip(CircleShape).background(C.Soft), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.ShoppingBag, null, Modifier.size(42.dp), tint = C.Mute) }
            Text("Your cart is empty", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 16.dp)); Text("Find a course you love and enroll.", color = C.Mute)
            Spacer(Modifier.height(20.dp)); Box(Modifier.width(200.dp)) { BlackButton("Browse courses", { nav.pop() }) }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                store.cart.toList().forEachIndexed { i, it -> val c = course(it.courseId)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(C.Soft).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)).background(c.bg)) { Photo(ux(c.photo, 200), Modifier.fillMaxSize(), c.face) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) { Text(c.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2); Text(PLANS[it.plan], color = C.Mute, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp)); Row(verticalAlignment = Alignment.CenterVertically) {
                                CircleBtn(Icons.Filled.Remove, { if (it.qty > 1) store.cart[i] = it.copy(qty = it.qty - 1) else store.cart.removeAt(i) }, bg = Color.White, size = 28.dp)
                                Text("${it.qty}", Modifier.widthIn(min = 30.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                                CircleBtn(Icons.Filled.Add, { store.cart[i] = it.copy(qty = it.qty + 1) }, bg = Color.White, size = 28.dp)
                                Spacer(Modifier.weight(1f)); Text(money(unit(it) * it.qty), fontWeight = FontWeight.ExtraBold) } }
                    } }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(1.dp, C.Line, RoundedCornerShape(18.dp)).padding(start = 14.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocalOffer, null, tint = C.Mute); BasicTextField(store.promo, { store.promo = it }, Modifier.weight(1f).padding(14.dp), singleLine = true,
                        textStyle = TextStyle(fontSize = 15.sp), decorationBox = { f -> if (store.promo.isEmpty()) Text("Promo code (try LEARN10)", color = C.Mute); f() })
                    if (store.discount > 0) Pill("Applied", C.Green, modifier = Modifier.padding(end = 8.dp)) }
            }
            Summary(store, "Checkout") { nav.push(Route.Checkout) }
        }
    }
}

@Composable private fun Summary(store: Store, label: String, loading: Boolean = false, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(C.Soft).navigationBarsPadding().padding(20.dp)) {
        Row { Text("Subtotal", color = C.Mute, modifier = Modifier.weight(1f)); Text(money(store.subtotal), fontWeight = FontWeight.SemiBold) }
        if (store.discount > 0) Row(Modifier.padding(top = 6.dp)) { Text("Promo LEARN10", color = C.Mute, modifier = Modifier.weight(1f)); Text("-" + money(store.discount), color = Color(0xFF1E8E3E), fontWeight = FontWeight.SemiBold) }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = C.Line)
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Total", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f)); Text(money(store.total), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp) }
        Spacer(Modifier.height(16.dp)); BlackButton(label, onClick, loading = loading)
    }
}

@Composable fun CheckoutScreen(store: Store, nav: Nav) {
    var method by remember { mutableIntStateOf(0) }; var busy by remember { mutableStateOf(false) }
    var num by remember { mutableStateOf("4242 4242 4242 4242") }; var nm by remember { mutableStateOf(store.name) }
    var exp by remember { mutableStateOf("12/28") }; var cvv by remember { mutableStateOf("123") }
    val names = listOf("Credit / Debit Card", "Google Pay", "PayPal")
    LaunchedEffect(busy) { if (busy) { delay(1900); store.complete(names[method]); nav.reset(); nav.push(Route.Success) } }
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().imePadding()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { CircleBtn(Icons.AutoMirrored.Filled.ArrowBack, { nav.pop() }, bg = C.Soft)
            Text("Checkout", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 14.dp)) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text("Order summary", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))
            store.cart.forEach { it -> val c = course(it.courseId)
                Row(Modifier.padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(c.bg)) { Photo(ux(c.photo, 200), Modifier.fillMaxSize(), c.face) }; Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(c.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1); Text("${PLANS[it.plan]} · x${it.qty}", color = C.Mute, fontSize = 12.sp) }
                    Text(money(unit(it) * it.qty), fontWeight = FontWeight.Bold) } }
            Text("Payment method", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 14.dp, bottom = 10.dp))
            listOf(Icons.Outlined.CreditCard, Icons.Outlined.AccountBalanceWallet, Icons.Outlined.Payments).forEachIndexed { i, ic ->
                val sel = method == i
                Row(Modifier.padding(bottom = 10.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(if (sel) 2.dp else 1.dp, if (sel) C.Ink else C.Line, RoundedCornerShape(18.dp)).tap { method = i }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(ic, null); Spacer(Modifier.width(12.dp)); Text(names[i], fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (sel) C.Ink else C.Line, CircleShape).padding(4.dp)) { if (sel) Box(Modifier.fillMaxSize().clip(CircleShape).background(C.Ink)) } } }
            AnimatedVisibility(method == 0) { Column {
                Box(Modifier.fillMaxWidth().aspectRatio(1.7f).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF111114), Color(0xFF3A2A73)))).padding(20.dp)) {
                    Icon(Icons.Outlined.Contactless, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd))
                    Box(Modifier.align(Alignment.TopStart).size(40.dp, 30.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFFE8C872)))
                    Text("•••• •••• •••• " + num.filter { it.isDigit() }.takeLast(4).padStart(4, '•'), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, modifier = Modifier.align(Alignment.CenterStart))
                    Row(Modifier.align(Alignment.BottomStart).fillMaxWidth()) { Text(nm.uppercase(), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, modifier = Modifier.weight(1f)); Text(exp, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp) } }
                Spacer(Modifier.height(14.dp))
                Field(num, { num = it.filter { ch -> ch.isDigit() || ch == ' ' }.take(19) }, "Card number", icon = Icons.Outlined.CreditCard, keyboard = KeyboardType.Number)
                Spacer(Modifier.height(10.dp)); Field(nm, { nm = it }, "Name on card", icon = Icons.Outlined.Person); Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Field(exp, { exp = it.take(5) }, "MM/YY", Modifier.weight(1f), keyboard = KeyboardType.Number); Field(cvv, { cvv = it.take(4) }, "CVV", Modifier.weight(1f), password = true, keyboard = KeyboardType.NumberPassword) }
                Spacer(Modifier.height(10.dp)) } }
            Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Lock, null, Modifier.size(16.dp), tint = C.Mute); Spacer(Modifier.width(6.dp)); Text("Payments are encrypted and secure (demo UI).", color = C.Mute, fontSize = 12.sp) }
            Spacer(Modifier.height(10.dp))
        }
        Summary(store, "Pay " + money(store.total), busy) { busy = true }
    }
}

@Composable fun SuccessScreen(store: Store, nav: Nav) {
    val sc = remember { Animatable(0f) }; LaunchedEffect(Unit) { sc.animateTo(1f, spring(0.45f, 120f)) }
    val o = store.order
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(120.dp).graphicsLayer { scaleX = sc.value; scaleY = sc.value }.clip(CircleShape).background(C.Mint), contentAlignment = Alignment.Center) {
            Box(Modifier.size(78.dp).clip(CircleShape).background(C.Ink), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(44.dp)) } }
        Text("Payment successful", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 24.dp))
        Text("You're enrolled. Happy learning!", color = C.Mute, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(24.dp))
        if (o != null) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(C.Soft).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Order" to o.no, "Date" to o.date, "Courses" to "${o.items}", "Paid with" to o.method).forEach { (k, v) -> Row { Text(k, color = C.Mute, modifier = Modifier.weight(1f)); Text(v, fontWeight = FontWeight.SemiBold) } }
            HorizontalDivider(color = C.Line); Row { Text("Total paid", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text(money(o.total), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp) } }
        Spacer(Modifier.weight(1f))
        BlackButton("Start Learning", { nav.reset(); nav.push(Route.MyCourses) }); Spacer(Modifier.height(10.dp))
        BlackButton("Back to Home", { nav.reset(); nav.tab = 0 }, bg = C.Soft, fg = C.Ink)
    }
}

@Composable fun MyCoursesScreen(store: Store, nav: Nav) {
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { CircleBtn(Icons.AutoMirrored.Filled.ArrowBack, { nav.pop() }, bg = C.Soft)
            Text("My Courses", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 14.dp)) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            store.progress.entries.toList().forEach { (id, p) -> val c = course(id)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(C.Soft).tap { nav.push(Route.Player(id, 0)) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)).background(c.bg)) { Photo(ux(c.photo, 200), Modifier.fillMaxSize(), c.face) }; Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(c.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2); Text(c.by, color = C.Mute, fontSize = 12.sp); Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(progress = { p }, Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = C.Ink, trackColor = Color.White)
                        Text(if (p == 0f) "Not started" else "${(p * 100).toInt()}% complete", color = C.Mute, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)) }
                    Icon(Icons.Filled.PlayCircle, null, Modifier.size(34.dp)) } }
            Spacer(Modifier.height(20.dp))
        }
    }
}
