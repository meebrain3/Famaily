package com.aylawahda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection

private val Forest = Color(0xFF176B55)
private val Mint = Color(0xFFE8F4EF)
private val Ink = Color(0xFF1E2D28)
private val Muted = Color(0xFF71817A)
private val Canvas = Color(0xFFF7F9F7)

data class Offer(val title: String, val category: String, val location: String, val detail: String, val emoji: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AylaWahdaApp() }
    }
}

@Composable
fun AylaWahdaApp() {
    var selected by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    val offers = listOf(
        Offer("كرسي مكتب بحالة ممتازة", "أثاث", "مدينة نصر، القاهرة", "محتاج يتبدل بمكتبة صغيرة أو أدوات منزلية.", "🪑"),
        Offer("مجموعة كتب أطفال", "كتب وتعليم", "المعادي، القاهرة", "كتب مناسبة للأطفال من 6 إلى 10 سنوات.", "📚"),
        Offer("خلاط كهربائي", "أجهزة منزلية", "الهرم، الجيزة", "يعمل بكفاءة، أبحث عن مروحة صغيرة.", "🥤"),
        Offer("شنطة سفر متوسطة", "ملابس وإكسسوارات", "الدقي، الجيزة", "استخدام خفيف ونظيفة جدًا.", "🧳")
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(primary = Forest, secondary = Color(0xFFD39A48), background = Canvas, surface = Color.White)
        ) {
            Scaffold(
                containerColor = Canvas,
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(selected == 0, { selected = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("الرئيسية") })
                        NavigationBarItem(selected == 1, { selected = 1 }, icon = { Icon(Icons.Default.AddCircle, null) }, label = { Text("أضف عرض") })
                        NavigationBarItem(selected == 2, { selected = 2 }, icon = { Icon(Icons.Default.Forum, null) }, label = { Text("الرسائل") })
                        NavigationBarItem(selected == 3, { selected = 3 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("حسابي") })
                    }
                }
            ) { padding ->
                when (selected) {
                    0 -> HomeScreen(Modifier.padding(padding), search, { search = it }, offers)
                    1 -> AddOfferScreen(Modifier.padding(padding))
                    2 -> EmptyState(Modifier.padding(padding), "رسائلك هتظهر هنا", "ابدأ طلب تبادل للتواصل مع أصحاب العروض.", Icons.Default.Forum)
                    else -> EmptyState(Modifier.padding(padding), "أهلاً بيك في عائلة واحدة", "ملفك الشخصي وإعلاناتك هتكون هنا.", Icons.Default.Person)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, search: String, onSearch: (String) -> Unit, offers: List<Offer>) {
    Column(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Forest).padding(horizontal = 20.dp, vertical = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("عائلة واحدة", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("العطاء بيقرّبنا ❤️", color = Color(0xFFD7EEE5), fontSize = 13.sp)
                }
                Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.NotificationsNone, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("عندك زيادة؟ غيرك محتاجها.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("هات وخد… وخلي الخير داير بينا", color = Color(0xFFE1F2EB), fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("دور على حاجة محتاجها…") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (search.isNotEmpty()) Icon(Icons.Default.Close, null, Modifier.clickable { onSearch("") }) },
                shape = RoundedCornerShape(16.dp), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                )
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("عروض قريبة منك", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Text("عرض الكل", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        val filtered = offers.filter { it.title.contains(search, true) || it.category.contains(search, true) || it.location.contains(search, true) }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered) { offer -> OfferCard(offer) }
            if (filtered.isEmpty()) item { Text("مفيش عروض مطابقة للبحث حاليًا.", color = Muted, modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center) }
        }
    }
}

@Composable
private fun OfferCard(offer: Offer) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(82.dp).clip(RoundedCornerShape(16.dp)).background(Mint), contentAlignment = Alignment.Center) {
                Text(offer.emoji, fontSize = 37.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(offer.category, color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(offer.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(offer.detail, color = Muted, fontSize = 11.sp, maxLines = 2)
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Muted, modifier = Modifier.size(13.dp))
                    Text(offer.location, color = Muted, fontSize = 10.sp)
                }
            }
            Icon(Icons.Default.ChevronLeft, null, tint = Muted)
        }
    }
}

@Composable
private fun AddOfferScreen(modifier: Modifier) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("أثاث") }
    var location by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("أضف حاجة عندك", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("يمكن تكون هي بالضبط اللي حد تاني محتاجها.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("اسم الحاجة") }, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("وصف وتفاصيل العرض") }, minLines = 3, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(12.dp))
        Text("التصنيف", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("أثاث", "أجهزة", "كتب", "ملابس").forEach {
                FilterChip(selected = category == it, onClick = { category = it }, label = { Text(it) })
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(location, { location = it }, Modifier.fillMaxWidth(), label = { Text("المنطقة / المدينة") }, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(20.dp))
        Button(onClick = {}, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("نشر العرض")
        }
        Text("سيتم ربط نشر العروض بخدمة Cloudflare Workers بعد إعداد بيانات حسابك.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun EmptyState(modifier: Modifier, title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(Mint), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Forest, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Muted, textAlign = TextAlign.Center, fontSize = 13.sp)
    }
}
