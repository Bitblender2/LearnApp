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


@Composable fun CourseCard(c: Course, store: Store, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val liked = c.id in store.wishlist
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(C.Soft).tap(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.05f).background(c.bg)) {
            Photo(ux(c.photo, 520, 500), Modifier.fillMaxSize(), c.face)
            CircleBtn(if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, { store.toggleWish(c.id) },
                Modifier.align(Alignment.TopStart).padding(10.dp), tint = if (liked) Color(0xFFE5484D) else C.Ink, size = 32.dp)
            c.tag?.let { Pill(it, C.Salmon, modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)) }
        }
        Column(Modifier.padding(12.dp)) {
            Text(c.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp)
            Spacer(Modifier.height(6.dp)); Rating(c.rating, c.students.substringBefore(' '))
        }
    }
}

@Composable private fun CardSkeleton(modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(C.Soft)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.05f).shimmer())
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth(0.9f).height(12.dp).clip(CircleShape).shimmer()); Box(Modifier.fillMaxWidth(0.5f).height(12.dp).clip(CircleShape).shimmer()) }
    }
}

@Composable private fun Featured(idx: Int, onDetails: () -> Unit) {
    val (id, title, sub) = FEATURED[idx]
    Box(Modifier.fillMaxWidth().height(196.dp).clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF111114), Color(0xFF2C1E52), Color(0xFF6A47D8))))) {
        Box(Modifier.align(Alignment.BottomEnd).fillMaxHeight().fillMaxWidth(0.56f)) {
            Photo(ux(course(id).photo, 400, 400), Modifier.fillMaxSize(), course(id).face)
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFF2A1C50), Color.Transparent), endX = 260f)))
        }
        Column(Modifier.padding(18.dp).fillMaxWidth(0.62f)) {
            Text("Featured Course", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
            Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 24.sp, modifier = Modifier.padding(top = 4.dp))
            Text(sub, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, lineHeight = 14.sp, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("Fg" to Color(0xFFF24E1E), "◎" to Color(0xFF7B61FF), "Ps" to Color(0xFF31A8FF)).forEach { (t, c) ->
                    Box(Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF15151A)), contentAlignment = Alignment.Center) { Text(t, color = c, fontSize = 12.sp, fontWeight = FontWeight.Black) } }
            }
        }
        Row(Modifier.align(Alignment.BottomStart).padding(18.dp).clip(CircleShape).background(Color.White).tap(onClick = onDetails).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Details", fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Spacer(Modifier.width(4.dp)); Icon(Icons.Filled.KeyboardDoubleArrowRight, null, Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable fun HomeTab(store: Store, nav: Nav) {
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(1000); loading = false }
    var cat by remember { mutableStateOf("All Courses") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(bottom = 96.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(buildAnnotatedString { append("Learn"); withStyle(SpanStyle(color = C.Purple)) { append(".") } }, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp, modifier = Modifier.weight(1f))
            Box(Modifier.tap { nav.push(Route.Cart) }.padding(6.dp)) {
                Icon(Icons.Outlined.ShoppingBag, "Cart", Modifier.size(28.dp))
                if (store.cart.isNotEmpty()) Box(Modifier.align(Alignment.TopEnd).size(9.dp).clip(CircleShape).background(Color(0xFFE5484D)))
            }
        }
        if (loading) { Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(196.dp).clip(RoundedCornerShape(26.dp)).shimmer()) }
        else { val pager = rememberPagerState { FEATURED.size }
            HorizontalPager(pager, contentPadding = PaddingValues(horizontal = 20.dp), pageSpacing = 12.dp) { Featured(it) { nav.push(Route.Detail(FEATURED[it].first)) } } }
        Row(Modifier.fillMaxWidth().padding(20.dp, 24.dp, 20.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Popular Courses", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text("See All  ›", fontSize = 13.sp, color = C.Ink, modifier = Modifier.tap { cat = "All Courses" })
        }
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (loading) { CardSkeleton(Modifier.weight(1f)); CardSkeleton(Modifier.weight(1f)) }
            else COURSES.slice(1..2).forEach { c -> CourseCard(c, store, Modifier.weight(1f)) { nav.push(Route.Detail(c.id)) } }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(20.dp, 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CATS.forEach { k -> val sel = k == cat
                Text(k, color = if (sel) Color.White else C.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(CircleShape).background(if (sel) C.Ink else C.Soft).tap { cat = k }.padding(horizontal = 16.dp, vertical = 10.dp)) }
        }
        val list = COURSES.filter { it.id != 0 && (cat == "All Courses" || it.cat == cat) }.drop(if (cat == "All Courses") 2 else 0)
        list.chunked(2).forEach { row ->
            Row(Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { c -> CourseCard(c, store, Modifier.weight(1f)) { nav.push(Route.Detail(c.id)) } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable private fun ResultRow(c: Course, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.Soft).tap(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)).background(c.bg)) { Photo(ux(c.photo, 200), Modifier.fillMaxSize(), c.face) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) { Text(c.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2); Text(c.by, color = C.Mute, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp)); Rating(c.rating, c.students.substringBefore(' ')) }
        Text(money(c.price), fontWeight = FontWeight.ExtraBold)
    }
}

@Composable fun SearchTab(nav: Nav) {
    var q by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()).padding(bottom = 96.dp)) {
        Text("Search", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 12.dp))
        Field(q, { q = it }, "Courses, topics, instructors", icon = Icons.Outlined.Search)
        Spacer(Modifier.height(20.dp))
        val res = COURSES.filter { it.id != 0 && q.isNotBlank() && (it.title.contains(q, true) || it.by.contains(q, true) || it.cat.contains(q, true)) }
        if (q.isBlank()) {
            Text("Recent", fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("UI/UX", "Python", "Figma", "Kotlin").forEach { t ->
                Text(t, fontSize = 13.sp, modifier = Modifier.clip(CircleShape).background(C.Soft).tap { q = t }.padding(14.dp, 9.dp)) } }
            Spacer(Modifier.height(24.dp)); Text("Trending now", fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(Modifier.height(10.dp))
            COURSES.sortedByDescending { it.rating }.filter { it.id != 0 }.take(4).forEachIndexed { i, c ->
                Row(Modifier.fillMaxWidth().tap { nav.push(Route.Detail(c.id)) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", fontWeight = FontWeight.Black, fontSize = 22.sp, color = C.Line, modifier = Modifier.width(34.dp))
                    Column(Modifier.weight(1f)) { Text(c.title, fontWeight = FontWeight.SemiBold); Text(c.cat, color = C.Mute, fontSize = 12.sp) }
                    Icon(Icons.Outlined.TrendingUp, null, tint = C.Purple) } }
        } else if (res.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(top = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.SearchOff, null, Modifier.size(56.dp), tint = C.Line); Text("No results for \"$q\"", color = C.Mute, modifier = Modifier.padding(top = 8.dp)) }
        } else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { res.forEach { c -> ResultRow(c) { nav.push(Route.Detail(c.id)) } } }
    }
}

@Composable fun WishTab(store: Store, nav: Nav) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()).padding(bottom = 96.dp)) {
        Text("Favorites", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 12.dp))
        val items = store.wishlist.map { course(it) }
        if (items.isEmpty()) Column(Modifier.fillMaxWidth().padding(top = 90.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(C.Soft), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.FavoriteBorder, null, Modifier.size(40.dp), tint = C.Mute) }
            Text("No favorites yet", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 16.dp))
            Text("Tap the heart on any course to save it here.", color = C.Mute, modifier = Modifier.padding(top = 4.dp))
        } else items.chunked(2).forEach { row ->
            Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { c -> CourseCard(c, store, Modifier.weight(1f)) { nav.push(Route.Detail(c.id)) } }; if (row.size == 1) Spacer(Modifier.weight(1f)) } }
    }
}

@Composable private fun SettingRow(icon: ImageVector, title: String, sub: String? = null, trailing: @Composable () -> Unit = { Icon(Icons.Filled.ChevronRight, null, tint = C.Mute) }, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().tap(onClick = onClick).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(C.Soft), contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(22.dp)) }
        Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold); sub?.let { Text(it, color = C.Mute, fontSize = 12.sp) } }
        trailing()
    }
}

@Composable fun ProfileTab(store: Store, nav: Nav, onLogout: () -> Unit) {
    var notif by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()).padding(bottom = 96.dp)) {
        Text("Profile", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(76.dp).clip(CircleShape).background(C.Lav)) { Photo(ux(ME, 200), Modifier.fillMaxSize(), FACES[7]) }
            Spacer(Modifier.width(16.dp)); Column(Modifier.weight(1f)) { Text(store.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold); Text(store.email, color = C.Mute, fontSize = 13.sp) }
            CircleBtn(Icons.Outlined.Edit, {}, bg = C.Soft)
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(store.progress.size.toString() to "Courses", "46h" to "Learned", "2" to "Certificates").forEach { (v, l) ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(C.Soft).padding(14.dp)) { Text(v, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold); Text(l, color = C.Mute, fontSize = 12.sp) } }
        }
        Spacer(Modifier.height(12.dp))
        SettingRow(Icons.Outlined.School, "My Courses", "${store.progress.size} in progress") { nav.push(Route.MyCourses) }
        SettingRow(Icons.Outlined.ShoppingBag, "My Cart", "${store.cart.size} items") { nav.push(Route.Cart) }
        SettingRow(Icons.Outlined.CreditCard, "Payment Methods", "Visa •••• 4242")
        SettingRow(Icons.Outlined.Notifications, "Notifications", trailing = { Switch(notif, { notif = it }, colors = SwitchDefaults.colors(checkedTrackColor = C.Ink, checkedThumbColor = Color.White)) }) { notif = !notif }
        SettingRow(Icons.Outlined.Info, "Help & Support")
        SettingRow(Icons.AutoMirrored.Outlined.Logout, "Log out", trailing = {}) { onLogout() }
    }
}

@Composable fun TabBar(nav: Nav, modifier: Modifier) {
    val icons = listOf(Icons.Filled.Home to Icons.Outlined.Home, Icons.Filled.Search to Icons.Outlined.Search,
        Icons.Filled.Favorite to Icons.Outlined.FavoriteBorder, Icons.Filled.Person to Icons.Outlined.Person)
    Column(modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = C.Line.copy(alpha = 0.6f))
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(64.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            icons.forEachIndexed { i, (f, o) -> val sel = nav.tab == i
                val sc by animateFloatAsState(if (sel) 1.12f else 1f, spring(0.5f, 400f), label = "t")
                Box(Modifier.weight(1f).fillMaxHeight().tap { nav.tab = i }, contentAlignment = Alignment.Center) {
                    Icon(if (sel) f else o, null, Modifier.size(28.dp).graphicsLayer { scaleX = sc; scaleY = sc }, tint = if (sel) C.Ink else Color(0xFF55555A)) } }
        }
    }
}
