package com.aylawahda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection

private val Forest = Color(0xFF176B55)
private val ForestDark = Color(0xFF10513F)
private val Mint = Color(0xFFE8F4EF)
private val Ink = Color(0xFF1E2D28)
private val Muted = Color(0xFF71817A)
private val Canvas = Color(0xFFF6F8F6)
private val Coral = Color(0xFFFF806E)
private val Blue = Color(0xFF5798E8)
private val Purple = Color(0xFF9274D8)
private val Amber = Color(0xFFE7A943)
private val Teal = Color(0xFF39AFA0)

data class Offer(
    val title: String,
    val category: String,
    val location: String,
    val detail: String,
    val emoji: String,
    val tint: Color
)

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
        Offer("كرسي مكتب بحالة ممتازة", "أثاث", "مدينة نصر، القاهرة", "محتاج يتبدل بمكتبة صغيرة أو أدوات منزلية.", "🪑", Blue),
        Offer("مجموعة كتب أطفال", "كتب وتعليم", "المعادي، القاهرة", "كتب مناسبة للأطفال من 6 إلى 10 سنوات.", "📚", Purple),
        Offer("خلاط كهربائي", "أجهزة منزلية", "الهرم، الجيزة", "يعمل بكفاءة، أبحث عن مروحة صغيرة.", "🥤", Teal),
        Offer("شنطة سفر متوسطة", "ملابس وإكسسوارات", "الدقي، الجيزة", "استخدام خفيف ونظيفة جدًا.", "🧳", Coral)
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Forest,
                onPrimary = Color.White,
                secondary = Amber,
                background = Canvas,
                surface = Color.White,
                onSurface = Ink
            )
        ) {
            Scaffold(
                containerColor = Canvas,
                bottomBar = {
                    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                        val navItems = listOf(
                            listOf("الرئيسية", Icons.Default.Home, 0, Forest),
                            listOf("أضف عرض", Icons.Default.AddCircle, 1, Coral),
                            listOf("الرسائل", Icons.Default.Forum, 2, Purple),
                            listOf("حسابي", Icons.Default.Person, 3, Blue)
                        )
                        navItems.forEach { item ->
                            val label = item[0] as String
                            val icon = item[1] as ImageVector
                            val index = item[2] as Int
                            val iconTint = item[3] as Color
                            NavigationBarItem(
                                selected = selected == index,
                                onClick = { selected = index },
                                icon = {
                                    Box(
                                        Modifier.size(36.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(iconTint.copy(alpha = if (selected == index) .18f else .10f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            icon,
                                            contentDescription = label,
                                            tint = iconTint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Forest,
                                    selectedTextColor = Forest,
                                    indicatorColor = Mint,
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                when (selected) {
                    0 -> HomeScreen(Modifier.padding(padding), search, { search = it }, offers)
                    1 -> AddOfferScreen(Modifier.padding(padding))
                    2 -> EmptyState(Modifier.padding(padding), "رسائلك هتظهر هنا", "ابدأ طلب تبادل للتواصل مع أصحاب العروض.", Icons.Default.Forum, Purple)
                    else -> EmptyState(Modifier.padding(padding), "أهلاً بيك في عائلة واحدة", "ملفك الشخصي وإعلاناتك هتكون هنا.", Icons.Default.Person, Blue)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, search: String, onSearch: (String) -> Unit, offers: List<Offer>) {
    Column(modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth()
                .background(Forest, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("عائلة واحدة", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("العطاء بيقرّبنا ❤️", color = Color(0xFFD7EEE5), fontSize = 13.sp)
                }
                Box(
                    Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = .16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.NotificationsActive, null, tint = Color(0xFFFFD166), modifier = Modifier.size(25.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("عندك زيادة؟ غيرك محتاجها.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("هات وخد… وخلي الخير داير بينا", color = Color(0xFFE1F2EB), fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = search,
                onValueChange = onSearch,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("دور على حاجة محتاجها…", color = Muted) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Forest) },
                trailingIcon = {
                    if (search.isNotEmpty()) Icon(
                        Icons.Default.Close, null, Modifier.clickable { onSearch("") }, tint = Muted
                    )
                },
                shape = RoundedCornerShape(17.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = Forest
                )
            )
        }

        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("تصفح التصنيفات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Icon(Icons.Default.GridView, null, tint = Purple, modifier = Modifier.size(20.dp))
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CategoryTile("أثاث", "🛋️", Blue)
            CategoryTile("أجهزة", "⚡", Amber)
            CategoryTile("كتب", "📚", Purple)
            CategoryTile("ملابس", "👕", Coral)
            CategoryTile("أطفال", "🧸", Teal)
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("عروض قريبة منك", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("عرض الكل", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.ChevronLeft, null, tint = Forest, modifier = Modifier.size(18.dp))
            }
        }
        val filtered = offers.filter {
            it.title.contains(search, true) || it.category.contains(search, true) || it.location.contains(search, true)
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered) { offer -> OfferCard(offer) }
            if (filtered.isEmpty()) item {
                EmptyState(Modifier.fillMaxWidth().height(210.dp), "مفيش عروض مطابقة", "جرّب كلمة بحث مختلفة.", Icons.Default.SearchOff, Amber)
            }
        }
    }
}

@Composable
private fun CategoryTile(title: String, emoji: String, tint: Color) {
    Column(
        Modifier.width(76.dp).clip(RoundedCornerShape(17.dp)).background(Color.White)
            .clickable { }.padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 22.sp)
        }
        Spacer(Modifier.height(7.dp))
        Text(title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun OfferCard(offer: Offer) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(82.dp).clip(RoundedCornerShape(17.dp)).background(offer.tint.copy(alpha = .13f)),
                contentAlignment = Alignment.Center
            ) {
                Text(offer.emoji, fontSize = 37.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(offer.tint))
                    Spacer(Modifier.width(5.dp))
                    Text(offer.category, color = offer.tint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Text(offer.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(offer.detail, color = Muted, fontSize = 11.sp, maxLines = 2)
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Coral, modifier = Modifier.size(14.dp))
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Mint), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AddBox, null, tint = Forest, modifier = Modifier.size(25.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("أضف حاجة عندك", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("خلي حاجتك سبب في فرحة حد ❤️", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("اسم الحاجة") }, leadingIcon = { Icon(Icons.Default.Edit, null, tint = Blue) }, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("وصف وتفاصيل العرض") }, leadingIcon = { Icon(Icons.Default.Description, null, tint = Purple) }, minLines = 3, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(16.dp))
        Text("اختار التصنيف", color = Ink, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("أثاث" to Blue, "أجهزة" to Amber, "كتب" to Purple, "ملابس" to Coral).forEach { (name, tint) ->
                FilterChip(
                    selected = category == name,
                    onClick = { category = name },
                    label = { Text(name) },
                    leadingIcon = {
                        Icon(
                            when (name) {
                                "أثاث" -> Icons.Default.Chair
                                "أجهزة" -> Icons.Default.Devices
                                "كتب" -> Icons.Default.MenuBook
                                else -> Icons.Default.Checkroom
                            },
                            null,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    shape = RoundedCornerShape(13.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(location, { location = it }, Modifier.fillMaxWidth(), label = { Text("المنطقة / المدينة") }, leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = Coral) }, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {},
            Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest)
        ) {
            Icon(Icons.Default.CloudUpload, null)
            Spacer(Modifier.width(9.dp))
            Text("نشر العرض", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Text("سيتم ربط نشر العروض بخدمة Cloudflare Workers بعد إعداد بيانات حسابك.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun EmptyState(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color = Forest
) {
    Column(
        modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(92.dp).clip(RoundedCornerShape(28.dp)).background(tint.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(43.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Muted, textAlign = TextAlign.Center, fontSize = 13.sp)
    }
}
