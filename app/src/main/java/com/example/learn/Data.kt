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


data class Course(val id: Int, val title: String, val by: String, val rating: Float, val students: String, val price: Double,
                  val was: Double, val cat: String, val tag: String?, val bg: Color, val face: Face, val hours: Int, val lessons: Int,
                  val about: String, val photo: String, val hero: String, val videos: List<String>)

val ME = "1500648767791-00dcc994a43e"
val SCENES = listOf("1498050108023-c5249f4df085", "1522202176988-66273c2fd55f", "1488190211105-8b0e65b80b4e", "1531482615713-2afd69097998")
val VIDEOS = mapOf(
    "c9Wg6Cb_YlU" to "UI / UX Design Tutorial – Wireframe, Mockup & Design in Figma",
    "jk1T0CdLxwU" to "Intro to Figma – Beginners guide to Figma Basics",
    "ysEN5RaKOlA" to "Learn web development as an absolute beginner",
    "qz0aGYrrlhU" to "HTML Tutorial for Beginners: HTML Crash Course",
    "PkZNo7MFNFg" to "Learn JavaScript – Full Course for Beginners",
    "3PHXvlpOkf4" to "Build 15 JavaScript Projects – Vanilla JavaScript Course",
    "rfscVS0vtbw" to "Learn Python – Full Course for Beginners",
    "kqtD5dpn9C8" to "Python for Beginners – Learn Coding with Python in 1 Hour",
    "EExSSotojVI" to "Learn Kotlin Programming – Full Course for Beginners",
    "F9UC9DY-vIU" to "Kotlin Course – Tutorial for Beginners",
)

val COURSES = listOf(
    Course(0, "UI/UX Design Fundamentals", "Amina Okafor", 4.8f, "12.5K students", 24.50, 49.0, "Design", "Bestseller", C.Lav, FACES[0], 18, 64,
        "Learn design from scratch and build real-world projects with hands-on guidance.",
        "1580489944761-15a19d654956", "1515378791036-0648a3ef77b2", listOf("c9Wg6Cb_YlU", "jk1T0CdLxwU")),
    Course(1, "UI/UX Design Complete Course", "Amina Okafor", 4.8f, "12.5K", 24.50, 49.0, "Design", "Bestseller", C.Lav, FACES[0], 32, 120,
        "From research and wireframes to polished, developer-ready prototypes.",
        "1573496359142-b8d87734a5a2", "1522202176988-66273c2fd55f", listOf("jk1T0CdLxwU", "c9Wg6Cb_YlU")),
    Course(2, "Web Development Bootcamp", "Daniel Mensah", 4.7f, "9.2K", 29.0, 58.0, "Development", null, C.Blue, FACES[1], 46, 210,
        "HTML, CSS, JavaScript and modern frameworks. Ship five production projects.",
        "1507003211169-0a1dd7228f2d", "1498050108023-c5249f4df085", listOf("ysEN5RaKOlA", "qz0aGYrrlhU", "PkZNo7MFNFg")),
    Course(3, "Digital Marketing Mastery", "Sofia Alvarez", 4.6f, "7.1K", 19.0, 38.0, "Marketing", null, C.Peach, FACES[2], 21, 88,
        "SEO, paid ads, email and analytics, explained with live campaigns.",
        "1534528741775-53994a69daeb", "1531482615713-2afd69097998", listOf("3PHXvlpOkf4", "ysEN5RaKOlA")),
    Course(4, "Data Science with Python", "Dr. Kwame Boateng", 4.9f, "15.3K", 34.50, 69.0, "Data", "Bestseller", C.Mint, FACES[3], 54, 240,
        "Pandas, visualisation and machine learning with real datasets.",
        "1506794778202-cad84cf45f1d", "1517694712202-14dd9538aa97", listOf("rfscVS0vtbw", "kqtD5dpn9C8")),
    Course(5, "Mobile Apps with Kotlin", "Lina Park", 4.8f, "6.4K", 27.0, 54.0, "Development", "New", C.Rose, FACES[4], 29, 112,
        "Build beautiful Android apps with Jetpack Compose and Material 3.",
        "1544005313-94ddf0286df2", "1498050108023-c5249f4df085", listOf("EExSSotojVI", "F9UC9DY-vIU")),
    Course(6, "Product Management Essentials", "Marcus Bell", 4.5f, "4.8K", 22.0, 44.0, "Business", null, C.Sun, FACES[5], 16, 58,
        "Discovery, roadmaps and shipping the right thing, with templates.",
        "1560250097-0b93528c311a", "1542744173-8e7e53415bb0", listOf("jk1T0CdLxwU", "ysEN5RaKOlA")),
    Course(7, "Brand & Graphic Design", "Elena Rossi", 4.7f, "5.6K", 21.0, 42.0, "Design", null, C.Blue, FACES[6], 20, 74,
        "Logos, type and colour systems that make brands memorable.",
        "1531427186611-ecfd6d936c79", "1488190211105-8b0e65b80b4e", listOf("c9Wg6Cb_YlU", "jk1T0CdLxwU")),
)
val CATS = listOf("All Courses", "Design", "Development", "Business", "Marketing", "Data")
val PLANS = listOf("Self-Paced", "Lifetime Access", "Mentorship")
val PLAN_MULT = listOf(1.0, 1.6, 2.4)
val FEATURED = listOf(
    Triple(0, "UI/UX Design\nFundamentals", "Learn design from industry experts and build real projects."),
    Triple(4, "Data Science\nwith Python", "Turn raw data into decisions with hands-on notebooks."),
    Triple(5, "Mobile Apps\nwith Kotlin", "Ship your first Compose app in a weekend."),
)
data class CartItem(val courseId: Int, val plan: Int, val qty: Int)
data class Order(val no: String, val total: Double, val method: String, val items: Int, val date: String)

fun course(id: Int) = COURSES.first { it.id == id }
fun unit(i: CartItem) = course(i.courseId).price * PLAN_MULT[i.plan]

class Store(val prefs: android.content.SharedPreferences) {
    val wishlist = mutableStateListOf(1, 4)
    val cart = mutableStateListOf<CartItem>()
    val progress = mutableStateMapOf(2 to 0.35f, 4 to 0.8f)
    var order by mutableStateOf<Order?>(null)
    var name by mutableStateOf("Alex Morgan")
    var email by mutableStateOf("alex.morgan@gmail.com")
    var promo by mutableStateOf("")
    val subtotal get() = cart.sumOf { unit(it) * it.qty }
    val discount get() = if (promo.equals("LEARN10", true)) subtotal * 0.1 else 0.0
    val total get() = subtotal - discount
    fun toggleWish(id: Int) { if (id in wishlist) wishlist.remove(id) else wishlist.add(id) }
    fun add(item: CartItem) {
        val i = cart.indexOfFirst { it.courseId == item.courseId && it.plan == item.plan }
        if (i >= 0) cart[i] = cart[i].copy(qty = cart[i].qty + item.qty) else cart.add(item)
    }
    fun complete(method: String) {
        order = Order("LRN-" + (100000 + (System.currentTimeMillis() % 900000)), total, method, cart.sumOf { it.qty },
            java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.US).format(java.util.Date()))
        cart.forEach { progress.putIfAbsent(it.courseId, 0f) }
        cart.clear(); promo = ""
    }
    var onboarded: Boolean get() = prefs.getBoolean("onboarded", false); set(v) { prefs.edit().putBoolean("onboarded", v).apply() }
    var loggedIn: Boolean get() = prefs.getBoolean("in", false); set(v) { prefs.edit().putBoolean("in", v).apply() }
}

sealed interface Route {
    data class Detail(val id: Int) : Route
    data class Player(val id: Int, val idx: Int = 0) : Route
    data object Cart : Route
    data object Checkout : Route
    data object Success : Route
    data object MyCourses : Route
}

class Nav {
    val stack = mutableStateListOf<Route>()
    var tab by mutableIntStateOf(0)
    fun push(r: Route) { stack.add(r) }
    fun pop() { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) else if (tab != 0) tab = 0 }
    fun reset() { stack.clear() }
}
