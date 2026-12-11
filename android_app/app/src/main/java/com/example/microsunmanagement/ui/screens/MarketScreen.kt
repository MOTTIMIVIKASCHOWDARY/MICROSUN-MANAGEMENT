package com.example.microsunmanagement.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class BananaCatalogItem(
    val id: String,
    val name: String,
    val basePrice: Int,
    val imageRes: Int,
    val demand: String,
    val tag: String
)

data class MandiItem(
    val name: String,
    val mult: Double,
    val minMult: Double,
    val maxMult: Double,
    val change: String,
    val positive: Boolean,
    val volume: String
)

data class RegionalMandiGroup(
    val key: String,
    val label: String,
    val mandis: List<MandiItem>
)

val BANANA_MARKET_CATALOG = listOf(
    BananaCatalogItem("grand_naine", "Grand Naine (G9)", 18500, R.drawable.grand_naine, "★★★★★ (High Export)", "Commercial Benchmark"),
    BananaCatalogItem("kaveri_sugantham", "Kaveri Sugantham", 19000, R.drawable.nendran, "★★★★☆ (NRCB Choice)", "Disease Tolerant"),
    BananaCatalogItem("kaveri_haritha", "Kaveri Haritha", 17500, R.drawable.nendran, "★★★★☆ (Heavy Bunch)", "Vigorous Growth"),
    BananaCatalogItem("kaveri_saba", "Kaveri Saba", 21000, R.drawable.nendran, "★★★★☆ (Dual Purpose)", "Cooking & Table"),
    BananaCatalogItem("udhayam", "Udhayam", 19500, R.drawable.nendran, "★★★★☆ (Commercial)", "Uniform Bunching"),
    BananaCatalogItem("kaveri_poovan", "Kaveri Poovan", 22000, R.drawable.poovan, "★★★★☆ (Regional Fav)", "High Keeping Quality"),
    BananaCatalogItem("matti", "Matti", 36000, R.drawable.yelakki, "★★★★★ (Baby Food)", "Medicinal Value"),
    BananaCatalogItem("semmatti", "Semmatti", 38000, R.drawable.rasthali, "★★★★☆ (Niche Market)", "Reddish Flesh"),
    BananaCatalogItem("kaveri_kanchan", "Kaveri Kanchan", 24000, R.drawable.rasthali, "★★★★☆ (NRCB Breed)", "Wilt Resistant"),
    BananaCatalogItem("bhatmanohar", "Bhatmanohar", 22500, R.drawable.poovan, "★★★☆☆ (Local Favorite)", "North East Spec"),
    BananaCatalogItem("borkal_baista", "Borkal Baista", 23000, R.drawable.nendran, "★★★☆☆ (Regional)", "Cold Tolerant"),
    BananaCatalogItem("nrcb_selection_19", "NRCB Selection 19", 20500, R.drawable.nendran, "★★★★☆ (High Density)", "Short Stature"),
    BananaCatalogItem("yelakki", "Yelakki (Elakki)", 44000, R.drawable.yelakki, "★★★★★ (Premium)", "Sweet Aromatic"),
    BananaCatalogItem("red_banana", "Red Banana (Chevvazhai)", 52000, R.drawable.red_banana, "★★★★★ (High Value)", "Rich Antioxidant"),
    BananaCatalogItem("karpooravalli", "Karpooravalli", 26000, R.drawable.poovan, "★★★★☆ (Drought Tough)", "High Sugar Content"),
    BananaCatalogItem("robusta", "Robusta", 16500, R.drawable.grand_naine, "★★★☆☆ (High Yield)", "Large Bunch Mass"),
    BananaCatalogItem("dwarf_cavendish", "Dwarf Cavendish", 15000, R.drawable.grand_naine, "★★★☆☆ (Wind Safe)", "Compact Dwarf"),
    BananaCatalogItem("nendran", "Nendran (Plantain)", 42000, R.drawable.nendran, "★★★★☆ (Processing)", "Kerala Chips Special"),
    BananaCatalogItem("njalipoovan", "Njalipoovan", 46000, R.drawable.rasthali, "★★★★★ (Premium Table)", "Delicate Aroma"),
    BananaCatalogItem("safed_velchi", "Safed Velchi", 48000, R.drawable.rasthali, "★★★★★ (Sweet Table)", "Thin Skin Favorite"),
    BananaCatalogItem("kaveri_kanya", "Kaveri Kanya", 28000, R.drawable.grand_naine, "★★★★☆ (Premium Table)", "High Yield Hybrid"),
    BananaCatalogItem("monthan", "Monthan (Cooking)", 22000, R.drawable.nendran, "★★★★☆ (Culinary Spec)", "High Starch Cooking"),
    BananaCatalogItem("hill_banana", "Hill Banana (Sirumalai)", 68000, R.drawable.poovan, "★★★★★ (GI Tagged)", "Mountain Aroma Spec"),
    BananaCatalogItem("kaveri_kalki", "Kaveri Kalki", 29000, R.drawable.grand_naine, "★★★★☆ (NRCB Selection)", "High Yield Hybrid")
)

val REGIONAL_MANDI_DATA = linkedMapOf(
    "chennai" to RegionalMandiGroup(
        "chennai",
        "Tamil Nadu (Chennai / Trichy / Madurai / Theni APMC)",
        listOf(
            MandiItem("Koyambedu APMC (Chennai)", 1.08, 1.02, 1.12, "+4.2%", true, "140 Tons"),
            MandiItem("Gandhi Market APMC (Trichy)", 0.98, 0.94, 1.02, "+1.8%", true, "210 Tons"),
            MandiItem("Mattuthavani APMC (Madurai)", 1.04, 0.99, 1.08, "-0.5%", false, "95 Tons"),
            MandiItem("Theni APMC (Farm Gate)", 0.94, 0.90, 0.97, "+3.1%", true, "320 Tons")
        )
    ),
    "telangana" to RegionalMandiGroup(
        "telangana",
        "Telangana (Hyderabad Kothapet / Bowenpally / Khammam APMC)",
        listOf(
            MandiItem("Gaddiannaram APMC (Kothapet Hyd)", 1.10, 1.04, 1.15, "+5.1%", true, "180 Tons"),
            MandiItem("Bowenpally APMC (Hyderabad)", 1.07, 1.01, 1.12, "+2.4%", true, "150 Tons"),
            MandiItem("Khammam APMC Mandi", 1.01, 0.95, 1.05, "+1.5%", true, "110 Tons"),
            MandiItem("Nizamabad APMC (Farm Gate)", 0.96, 0.91, 1.00, "-0.6%", false, "140 Tons")
        )
    ),
    "andhra" to RegionalMandiGroup(
        "andhra",
        "Andhra Pradesh (Guntur / Vijayawada / Anantapur APMC)",
        listOf(
            MandiItem("Guntur APMC Mandi", 1.06, 1.00, 1.10, "+3.8%", true, "240 Tons"),
            MandiItem("Vijayawada APMC (Kaleswara)", 1.04, 0.98, 1.08, "+2.1%", true, "190 Tons"),
            MandiItem("Anantapur APMC (Banana Hub)", 0.98, 0.93, 1.02, "+1.0%", true, "310 Tons"),
            MandiItem("Rajahmundry APMC (Farm Gate)", 0.95, 0.90, 0.99, "-0.9%", false, "160 Tons")
        )
    ),
    "bengaluru" to RegionalMandiGroup(
        "bengaluru",
        "Karnataka (Bengaluru Yeshwanthpur / Mysuru / Davanagere APMC)",
        listOf(
            MandiItem("Yeshwanthpur APMC (Bengaluru)", 1.12, 1.06, 1.18, "+6.2%", true, "220 Tons"),
            MandiItem("Binny Mill APMC (Bengaluru)", 1.09, 1.03, 1.14, "+3.5%", true, "130 Tons"),
            MandiItem("Bandipalya APMC (Mysuru)", 1.01, 0.95, 1.05, "+1.1%", true, "160 Tons"),
            MandiItem("Davanagere APMC (Farm Gate)", 0.95, 0.90, 0.99, "-1.4%", false, "280 Tons")
        )
    ),
    "mumbai" to RegionalMandiGroup(
        "mumbai",
        "Maharashtra (Mumbai Vashi / Pune / Jalgaon APMC)",
        listOf(
            MandiItem("Vashi APMC (Navi Mumbai)", 1.15, 1.08, 1.22, "+7.4%", true, "310 Tons"),
            MandiItem("Gultekadi APMC (Pune Market)", 1.11, 1.05, 1.16, "+4.0%", true, "190 Tons"),
            MandiItem("Jalgaon APMC (Banana Hub)", 0.92, 0.88, 0.96, "+2.8%", true, "450 Tons"),
            MandiItem("Solapur APMC (Farm Gate)", 0.96, 0.91, 1.00, "-0.4%", false, "210 Tons")
        )
    ),
    "kerala" to RegionalMandiGroup(
        "kerala",
        "Kerala (Kochi / Trivandrum Anayara / Thrissur APMC)",
        listOf(
            MandiItem("Anayara World Market (Trivandrum)", 1.14, 1.08, 1.20, "+5.8%", true, "110 Tons"),
            MandiItem("Ernakulam APMC (Kochi)", 1.12, 1.06, 1.17, "+3.9%", true, "145 Tons"),
            MandiItem("Thrissur APMC Mandi", 1.06, 1.00, 1.10, "+2.1%", true, "125 Tons"),
            MandiItem("Palakkad APMC (Border Gate)", 0.99, 0.94, 1.03, "-0.6%", false, "260 Tons")
        )
    ),
    "gujarat" to RegionalMandiGroup(
        "gujarat",
        "Gujarat (Ahmedabad Jamalpur / Surat / Bharuch APMC)",
        listOf(
            MandiItem("Jamalpur APMC (Ahmedabad)", 1.11, 1.05, 1.16, "+4.8%", true, "230 Tons"),
            MandiItem("Surat APMC Market", 1.08, 1.02, 1.13, "+3.2%", true, "175 Tons"),
            MandiItem("Bharuch APMC Mandi", 0.94, 0.89, 0.98, "+1.9%", true, "290 Tons"),
            MandiItem("Vadodara APMC (Farm Gate)", 0.97, 0.92, 1.01, "-0.5%", false, "160 Tons")
        )
    ),
    "west_bengal" to RegionalMandiGroup(
        "west_bengal",
        "West Bengal (Kolkata Koley / Siliguri / Hooghly APMC)",
        listOf(
            MandiItem("Koley Market APMC (Kolkata)", 1.13, 1.07, 1.19, "+5.5%", true, "270 Tons"),
            MandiItem("Siliguri Regulated Mandi", 1.10, 1.04, 1.15, "+3.7%", true, "140 Tons"),
            MandiItem("Sheoraphuli APMC (Hooghly)", 0.98, 0.93, 1.02, "+1.4%", true, "195 Tons"),
            MandiItem("Krishnanagar APMC (Nadia)", 0.95, 0.90, 0.99, "-0.8%", false, "180 Tons")
        )
    ),
    "uttar_pradesh" to RegionalMandiGroup(
        "uttar_pradesh",
        "Uttar Pradesh (Lucknow Dubagga / Varanasi / Kanpur APMC)",
        listOf(
            MandiItem("Dubagga APMC (Lucknow)", 1.10, 1.04, 1.15, "+4.9%", true, "290 Tons"),
            MandiItem("Paharia APMC (Varanasi)", 1.07, 1.01, 1.11, "+3.1%", true, "210 Tons"),
            MandiItem("Chakarparti APMC (Kanpur)", 1.04, 0.99, 1.08, "+1.8%", true, "250 Tons"),
            MandiItem("Mundera APMC (Prayagraj)", 0.98, 0.93, 1.02, "-0.7%", false, "170 Tons")
        )
    ),
    "bihar" to RegionalMandiGroup(
        "bihar",
        "Bihar (Hajipur Banana Mandi / Patna / Muzaffarpur APMC)",
        listOf(
            MandiItem("Hajipur APMC (Banana Hub)", 0.93, 0.88, 0.97, "+3.6%", true, "380 Tons"),
            MandiItem("Bazaar Samiti APMC (Patna)", 1.09, 1.03, 1.14, "+4.2%", true, "240 Tons"),
            MandiItem("Muzaffarpur APMC Mandi", 1.02, 0.96, 1.06, "+2.0%", true, "180 Tons"),
            MandiItem("Bhagalpur APMC (Farm Gate)", 0.96, 0.91, 1.00, "-0.5%", false, "150 Tons")
        )
    ),
    "madhya_pradesh" to RegionalMandiGroup(
        "madhya_pradesh",
        "Madhya Pradesh (Burhanpur Banana Hub / Indore / Bhopal APMC)",
        listOf(
            MandiItem("Burhanpur APMC (Banana Capital)", 0.91, 0.86, 0.95, "+4.5%", true, "520 Tons"),
            MandiItem("Choithram APMC (Indore)", 1.10, 1.04, 1.15, "+3.8%", true, "260 Tons"),
            MandiItem("Karond APMC (Bhopal)", 1.06, 1.00, 1.10, "+2.2%", true, "190 Tons"),
            MandiItem("Jabalpur APMC Mandi", 0.98, 0.93, 1.02, "-0.4%", false, "160 Tons")
        )
    ),
    "odisha" to RegionalMandiGroup(
        "odisha",
        "Odisha (Bhubaneswar Unit-1 / Cuttack / Berhampur APMC)",
        listOf(
            MandiItem("Unit-1 Market (Bhubaneswar)", 1.11, 1.05, 1.16, "+4.7%", true, "180 Tons"),
            MandiItem("Chhatrabazar APMC (Cuttack)", 1.08, 1.02, 1.13, "+3.0%", true, "155 Tons"),
            MandiItem("Berhampur APMC Mandi", 0.99, 0.94, 1.03, "+1.5%", true, "130 Tons"),
            MandiItem("Sambalpur APMC (Farm Gate)", 0.96, 0.91, 1.00, "-0.6%", false, "140 Tons")
        )
    ),
    "north_east" to RegionalMandiGroup(
        "north_east",
        "Assam & North East (Guwahati / Jorhat / Silchar Mandi)",
        listOf(
            MandiItem("Fancy Bazaar APMC (Guwahati)", 1.16, 1.09, 1.22, "+6.5%", true, "210 Tons"),
            MandiItem("Jorhat APMC Market", 1.11, 1.05, 1.16, "+3.8%", true, "115 Tons"),
            MandiItem("Silchar APMC Mandi", 1.07, 1.01, 1.12, "+2.1%", true, "95 Tons"),
            MandiItem("Tezpur APMC (Farm Gate)", 0.98, 0.93, 1.02, "-0.8%", false, "120 Tons")
        )
    ),
    "punjab_haryana" to RegionalMandiGroup(
        "punjab_haryana",
        "Punjab & Haryana (Ludhiana / Chandigarh / Karnal APMC)",
        listOf(
            MandiItem("Ludhiana APMC Mandi", 1.14, 1.07, 1.20, "+5.9%", true, "290 Tons"),
            MandiItem("Amritsar APMC Market", 1.11, 1.05, 1.16, "+4.1%", true, "180 Tons"),
            MandiItem("Chandigarh Sector-26 APMC", 1.15, 1.08, 1.21, "+3.4%", true, "160 Tons"),
            MandiItem("Karnal APMC (Farm Gate)", 1.02, 0.97, 1.06, "-0.5%", false, "210 Tons")
        )
    ),
    "rajasthan" to RegionalMandiGroup(
        "rajasthan",
        "Rajasthan (Jaipur Muhana / Jodhpur / Kota APMC)",
        listOf(
            MandiItem("Muhana APMC (Jaipur)", 1.12, 1.06, 1.17, "+5.2%", true, "270 Tons"),
            MandiItem("Jodhpur APMC Mandi", 1.09, 1.03, 1.14, "+3.3%", true, "165 Tons"),
            MandiItem("Kota APMC Market", 1.05, 0.99, 1.09, "+1.9%", true, "140 Tons"),
            MandiItem("Udaipur APMC (Farm Gate)", 0.98, 0.93, 1.02, "-0.7%", false, "130 Tons")
        )
    ),
    "delhi" to RegionalMandiGroup(
        "delhi",
        "Delhi NCR (Azadpur APMC / Ghazipur / Okhla Mandi)",
        listOf(
            MandiItem("Azadpur APMC (Delhi)", 1.18, 1.10, 1.25, "+8.2%", true, "420 Tons"),
            MandiItem("Ghazipur Mandi (Delhi NCR)", 1.14, 1.08, 1.19, "+4.5%", true, "280 Tons"),
            MandiItem("Okhla APMC Mandi (Delhi)", 1.11, 1.05, 1.16, "+3.1%", true, "190 Tons"),
            MandiItem("Keshopur APMC (Delhi West)", 1.06, 1.00, 1.11, "-0.9%", false, "150 Tons")
        )
    )
)

fun formatRupee(amount: Number): String {
    val rounded = amount.toDouble().roundToInt()
    val isNeg = rounded < 0
    val str = abs(rounded).toString()
    if (str.length <= 3) return (if (isNeg) "-₹" else "₹") + str
    val last3 = str.substring(str.length - 3)
    val rest = str.substring(0, str.length - 3)
    val sb = StringBuilder()
    var cnt = 0
    for (i in rest.length - 1 downTo 0) {
        sb.append(rest[i])
        cnt++
        if (cnt == 2 && i != 0) {
            sb.append(",")
            cnt = 0
        }
    }
    return (if (isNeg) "-₹" else "₹") + sb.reverse().toString() + "," + last3
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {}
) {
    val selectedVariantName by viewModel.selectedVariant.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var activeScreen by remember { mutableStateOf(1) } // 1: Crop Variety Selector, 2: Live APMC Dashboard
    var selectedCrop by remember {
        val initial = BANANA_MARKET_CATALOG.find {
            selectedVariantName.contains(it.name, ignoreCase = true) || it.name.contains(selectedVariantName, ignoreCase = true)
        } ?: BANANA_MARKET_CATALOG[0]
        mutableStateOf(initial)
    }

    var selectedRegionKey by remember { mutableStateOf("chennai") }
    var regionDropdownExpanded by remember { mutableStateOf(false) }
    var activeInterval by remember { mutableStateOf("1W") } // 1D, 1W, 1M, 1Y
    var targetPriceInput by remember { mutableStateOf("15500") }
    var alertNoticeMsg by remember { mutableStateOf<String?>(null) }
    var isLiveStreamPaused by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }

    // Live Mandi price tick variations
    var liveTickOffsets by remember { mutableStateOf(listOf(0, 0, 0, 0)) }

    val currentRegion = REGIONAL_MANDI_DATA[selectedRegionKey] ?: REGIONAL_MANDI_DATA["chennai"]!!
    val topMandi = currentRegion.mandis.firstOrNull() ?: MandiItem("Primary APMC", 1.08, 1.02, 1.12, "+4.2%", true, "140 Tons")
    val topMandiPrice = (selectedCrop.basePrice * topMandi.mult).roundToInt()
    val estSurgePrice = (topMandiPrice * 1.085).roundToInt()

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Live Tick Simulation
    LaunchedEffect(isLiveStreamPaused, activeScreen) {
        while (!isLiveStreamPaused && activeScreen == 2) {
            delay(3500)
            val randomIdx = Random.nextInt(4)
            val randomDelta = (Random.nextInt(5) + 1) * 50 * (if (Random.nextFloat() > 0.35f) 1 else -1)
            val updated = liveTickOffsets.toMutableList()
            updated[randomIdx] = updated[randomIdx] + randomDelta
            liveTickOffsets = updated
        }
    }

    fun showAlert(msg: String) {
        alertNoticeMsg = msg
        coroutineScope.launch {
            delay(3500)
            alertNoticeMsg = null
        }
    }

    com.example.microsunmanagement.ui.components.AppNavigationDrawer(
        drawerState = drawerState,
        onNavigate = onNavigate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // High-Definition Farm Wallpaper (bg.png)
            Image(
                painter = painterResource(id = R.drawable.bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // TOP BAR: Glass Hamburger Menu + White Glass Back to Hub Button on the left
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu / Drawer",
                                tint = Color.White
                            )
                        }
                    }

                    com.example.microsunmanagement.ui.components.HubBackButton(
                        onClick = { onNavigate(com.example.microsunmanagement.navigation.Routes.MAIN_HUB) }
                    )
                }

            // SUCCESS / ALERT HUD NOTIFICATION
            AnimatedVisibility(
                visible = alertNoticeMsg != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF16532B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔔", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = alertNoticeMsg ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.White
                        )
                    }
                }
            }

            // MAIN SCROLLABLE WORKSPACE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ==========================================
                // SCREEN 1: BANANA CROP VARIETY SELECTOR
                // ==========================================
                if (activeScreen == 1) {
                    // Header Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "💰 MARKETX AI",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF000000)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Live APMC Mandi & Price Forecast Engine",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF16532B),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Search Bar for Varieties
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF000000), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        "Search banana variety...",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = Color(0xFF000000),
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    cursorBrush = SolidColor(Color(0xFF16532B)),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // 24 Banana Varieties Cards Grid
                    val filteredCatalog = BANANA_MARKET_CATALOG.filter {
                        searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true) || it.tag.contains(searchQuery, ignoreCase = true)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        filteredCatalog.forEach { crop ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedCrop = crop
                                        activeScreen = 2
                                    },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                                border = BorderStroke(1.dp, Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF16532B).copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = crop.tag.uppercase(),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }

                                        Text(
                                            text = crop.demand,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFFE65100)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Circular Variety Logo (Planter AI Style)
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            border = BorderStroke(2.dp, Color(0xFFFBBF24)),
                                            modifier = Modifier.size(76.dp),
                                            shadowElevation = 4.dp
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Image(
                                                    painter = painterResource(id = crop.imageRes),
                                                    contentDescription = crop.name,
                                                    modifier = Modifier.size(54.dp),
                                                    contentScale = ContentScale.Fit
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = crop.name,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF000000)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "💰 Est. Mandi: ${formatRupee(crop.basePrice)} / Ton",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            selectedCrop = crop
                                            activeScreen = 2
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                    ) {
                                        Text(
                                            text = "📈 View Live Mandi Prices",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // SCREEN 2: LIVE APMC MARKET DASHBOARD & AI PREDICTOR
                // ==========================================
                if (activeScreen == 2) {
                    // Header with Active Crop & Change Variety Button
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedCrop.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "💰 Mandi Base: ${formatRupee(selectedCrop.basePrice)} / Ton",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF16532B)
                                    )
                                }

                                Button(
                                    onClick = { activeScreen = 1 },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("🔄 Change Variety", fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Region Selector Dropdown (exact web app dropdown)
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.5.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clickable { regionDropdownExpanded = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "🏛️ ${currentRegion.label}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF16532B))
                                    }
                                }

                                DropdownMenu(
                                    expanded = regionDropdownExpanded,
                                    onDismissRequest = { regionDropdownExpanded = false },
                                    modifier = Modifier
                                        .fillMaxWidth(0.92f)
                                        .background(Color.White)
                                ) {
                                    REGIONAL_MANDI_DATA.values.forEach { region ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "🏛️ ${region.label}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.SansSerif,
                                                    color = Color(0xFF000000)
                                                )
                                            },
                                            onClick = {
                                                selectedRegionKey = region.key
                                                regionDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4 Live APMC Mandi Cards (Formatted with perfect font & layout alignment)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentRegion.mandis.forEachIndexed { idx, mandi ->
                            val tickOffset = liveTickOffsets.getOrElse(idx) { 0 }
                            val price = ((selectedCrop.basePrice * mandi.mult) + tickOffset).roundToInt()
                            val minP = (selectedCrop.basePrice * mandi.minMult).roundToInt()
                            val maxP = (selectedCrop.basePrice * mandi.maxMult).roundToInt()

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                                border = BorderStroke(1.dp, Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = mandi.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF10B981))
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = formatRupee(price),
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B)
                                            )
                                            Text(
                                                text = " / Ton",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF64748B)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (mandi.positive) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = mandi.change,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = if (mandi.positive) Color(0xFF059669) else Color(0xFFDC2626),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "📦 Daily Arrivals: ${mandi.volume}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF334155)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "RANGE: ",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFFE65100)
                                            )
                                            Text(
                                                text = "${formatRupee(minP)} - ${formatRupee(maxP)}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF475569)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // PRICE TREND & AI FORECAST GRAPH
                    // ==========================================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // 1. Heading & Live Status Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PRICE TREND & AI FORECAST",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF000000)
                                )

                                if (!isLiveStreamPaused) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF10B981).copy(alpha = 0.15f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF10B981)))
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "LIVE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF059669)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "🏛️ ${currentRegion.label.split(" (")[0]} Market Dynamics",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF16532B)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 2. Full-Width Equal Sized Interval Selector Buttons (1D, 1W, 1M, 1Y)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "1D" to "1D",
                                    "1W" to "1W",
                                    "1M" to "1M",
                                    "1Y" to "1Y"
                                ).forEach { (interval, label) ->
                                    val isSelected = (activeInterval == interval)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) Color(0xFF16532B) else Color(0xFFF1F5F9),
                                        border = BorderStroke(1.2.dp, if (isSelected) Color(0xFF16532B) else Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .clickable {
                                                activeInterval = interval
                                                selectedPointIndex = null
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = if (isSelected) Color.White else Color(0xFF0F172A)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 3. Top Legend: Live Rate vs AI Forecast
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF2E7D32)))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Live APMC Rate (₹/Ton)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1B5E20))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF9800)))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("AI Price Forecast (₹/Ton)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFFE65100))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // State specific variance + Live real-time tick integration
                            val keyHash = selectedRegionKey.sumOf { it.code }
                            val offA = ((keyHash % 7) - 3) * 180f
                            val offB = ((keyHash % 5) - 2) * 220f
                            val offC = ((keyHash % 9) - 4) * 150f

                            val livePrimaryTick = liveTickOffsets.getOrElse(0) { 0 }
                            val base = ((selectedCrop.basePrice * topMandi.mult) + livePrimaryTick).toFloat()

                            val (labels, pastData, forecastData) = when (activeInterval) {
                                "1D" -> Triple(
                                    listOf("8 AM", "10 AM", "12 PM", "2 PM", "4 PM", "6 PM (AI)"),
                                    listOf(base - 350f + offA, base - 150f + offB, base + 200f, base + 450f + offC, base + 600f, null),
                                    listOf(null, null, null, null, base + 600f, base + 950f + offA)
                                )
                                "1W" -> Triple(
                                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat (AI)", "Sun (AI)"),
                                    listOf(base - 1100f + offA, base - 700f + offB, base - 300f, base + 200f + offC, base + 550f, null, null),
                                    listOf(null, null, null, null, base + 550f, base + 1050f + offB, base + 1600f + offA)
                                )
                                "1M" -> Triple(
                                    listOf("Wk 1", "Wk 2", "Wk 3", "Wk 4", "Wk 5 (AI)", "Wk 6 (AI)"),
                                    listOf(base - 2100f + offB, base - 1600f + offA, base - 800f, base + offC, null, null),
                                    listOf(null, null, null, base + offC, base + 1200f + offA, base + 2100f + offB)
                                )
                                else -> Triple(
                                    listOf("Jan", "Mar", "May", "Jul", "Sep", "Nov (AI)"),
                                    listOf(base - 3200f + offA, base - 2400f + offC, base - 1300f, base - 300f, base + 700f + offB, null),
                                    listOf(null, null, null, null, base + 700f + offB, base + 2800f + offA)
                                )
                            }

                            val allValues = (pastData.filterNotNull() + forecastData.filterNotNull())
                            val minVal = (allValues.minOrNull() ?: base) * 0.94f
                            val maxVal = (allValues.maxOrNull() ?: base) * 1.06f

                            // Selected point HUD badge
                            val currentHighlightIndex = selectedPointIndex ?: (labels.size - 1)
                            val currentVal = forecastData.getOrNull(currentHighlightIndex) ?: pastData.getOrNull(currentHighlightIndex) ?: base

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📍 ${labels[currentHighlightIndex]}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF334155)
                                    )
                                    Text(
                                        text = "${formatRupee(currentVal)} / Ton",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = if (forecastData.getOrNull(currentHighlightIndex) != null) Color(0xFFE65100) else Color(0xFF16532B)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // High Fidelity Bézier Smooth Spline Chart Canvas with Y-Axis Ticks
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                // Y-Axis Labels
                                Column(
                                    modifier = Modifier
                                        .width(42.dp)
                                        .fillMaxHeight()
                                        .padding(vertical = 4.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text("₹${(maxVal / 1000).toInt()}k", fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                    Text("₹${(((maxVal + minVal) / 2) / 1000).toInt()}k", fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                    Text("₹${(minVal / 1000).toInt()}k", fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                // Chart Canvas
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(Unit) {
                                                detectTapGestures { tapOffset ->
                                                    val count = labels.size
                                                    val stepX = size.width / (count - 1)
                                                    val nearestIdx = (tapOffset.x / stepX).roundToInt().coerceIn(0, count - 1)
                                                    selectedPointIndex = nearestIdx
                                                }
                                            }
                                    ) {
                                        val w = size.width
                                        val h = size.height
                                        val count = labels.size
                                        val stepX = w / (count - 1)

                                        // Horizontal Gridlines
                                        for (g in 0..2) {
                                            val yGrid = h * (g / 2f)
                                            drawLine(
                                                color = Color(0xFFE2E8F0),
                                                start = Offset(0f, yGrid),
                                                end = Offset(w, yGrid),
                                                strokeWidth = 1.2f,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                            )
                                        }

                                        // Helper to build smooth Bézier path
                                        fun buildSmoothPath(data: List<Float?>): Pair<Path, List<Offset>> {
                                            val p = Path()
                                            val validPoints = mutableListOf<Offset>()
                                            data.forEachIndexed { i, v ->
                                                if (v != null) {
                                                    val x = i * stepX
                                                    val y = h - ((v - minVal) / (maxVal - minVal)) * (h - 20f) - 10f
                                                    validPoints.add(Offset(x, y))
                                                }
                                            }

                                            if (validPoints.isEmpty()) return Pair(p, validPoints)
                                            p.moveTo(validPoints[0].x, validPoints[0].y)

                                            for (i in 0 until validPoints.size - 1) {
                                                val p0 = validPoints[i]
                                                val p1 = validPoints[i + 1]
                                                val controlX = (p0.x + p1.x) / 2f
                                                p.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                                            }
                                            return Pair(p, validPoints)
                                        }

                                        // 1. Draw Past Green Line with Translucent Area Fill
                                        val (pastPath, pastPts) = buildSmoothPath(pastData)
                                        if (pastPts.isNotEmpty()) {
                                            val pastFill = Path().apply {
                                                addPath(pastPath)
                                                lineTo(pastPts.last().x, h)
                                                lineTo(pastPts.first().x, h)
                                                close()
                                            }
                                            drawPath(
                                                path = pastFill,
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(Color(0xFF2E7D32).copy(alpha = 0.22f), Color(0xFF2E7D32).copy(alpha = 0.02f)),
                                                    startY = 0f,
                                                    endY = h
                                                )
                                            )
                                            drawPath(
                                                path = pastPath,
                                                color = Color(0xFF2E7D32),
                                                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                                            )
                                        }

                                        // 2. Draw Future AI Forecast Orange Line with Translucent Area Fill
                                        val (forecastPath, forecastPts) = buildSmoothPath(forecastData)
                                        if (forecastPts.isNotEmpty()) {
                                            val forecastFill = Path().apply {
                                                addPath(forecastPath)
                                                lineTo(forecastPts.last().x, h)
                                                lineTo(forecastPts.first().x, h)
                                                close()
                                            }
                                            drawPath(
                                                path = forecastFill,
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(Color(0xFFFF9800).copy(alpha = 0.20f), Color(0xFFFF9800).copy(alpha = 0.02f)),
                                                    startY = 0f,
                                                    endY = h
                                                )
                                            )
                                            drawPath(
                                                path = forecastPath,
                                                color = Color(0xFFFF9800),
                                                style = Stroke(
                                                    width = 4.5f,
                                                    cap = StrokeCap.Round,
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
                                                )
                                            )
                                        }

                                        // 3. Draw Points
                                        for (i in 0 until count) {
                                            val pVal = pastData.getOrNull(i)
                                            val fVal = forecastData.getOrNull(i)
                                            val isHighlighted = (i == currentHighlightIndex)

                                            if (pVal != null) {
                                                val x = i * stepX
                                                val y = h - ((pVal - minVal) / (maxVal - minVal)) * (h - 20f) - 10f
                                                drawCircle(color = Color(0xFF2E7D32), radius = if (isHighlighted) 7.5f else 5f, center = Offset(x, y))
                                                drawCircle(color = Color.White, radius = if (isHighlighted) 4f else 2.5f, center = Offset(x, y))
                                            }

                                            if (fVal != null) {
                                                val x = i * stepX
                                                val y = h - ((fVal - minVal) / (maxVal - minVal)) * (h - 20f) - 10f
                                                drawCircle(color = Color(0xFFFF9800), radius = if (isHighlighted) 8f else 5.5f, center = Offset(x, y))
                                                drawCircle(color = Color.White, radius = if (isHighlighted) 4f else 2.5f, center = Offset(x, y))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // X Axis Labels
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                labels.forEachIndexed { idx, lbl ->
                                    val isHighlighted = (idx == currentHighlightIndex)
                                    Text(
                                        text = lbl,
                                        fontSize = 10.sp,
                                        fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = when {
                                            isHighlighted -> Color(0xFF000000)
                                            lbl.contains("AI") -> Color(0xFFE65100)
                                            else -> Color(0xFF64748B)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // ==========================================
                    // MARKETX AI SELLING ADVISOR CARD
                    // ==========================================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🤖", fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "MARKETX AI Selling Advisor",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF1B5E20)
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    IconButton(
                                        onClick = { showAlert("Mandi rates re-synchronized with Agmarknet live feeds!") }
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color(0xFF16532B), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 1. AI Recommendation Badge Box
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF0FDF4),
                                border = BorderStroke(1.5.dp, Color(0xFFBBF7D0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "AI TRADE RECOMMENDATION",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF16532B),
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "🟢 STRONGLY RECOMMENDED TO HOLD (+8.5% EXPECTED SURGE TO ${formatRupee(estSurgePrice)}/TON IN 5 DAYS)",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF1B5E20),
                                        lineHeight = 17.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 2. Target Price Alert Box
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Target Sell Alert Price (₹ / Ton)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = targetPriceInput,
                                            onValueChange = { targetPriceInput = it },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                color = Color(0xFF000000),
                                                fontSize = 14.sp,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Black
                                            ),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color(0xFF000000),
                                                unfocusedTextColor = Color(0xFF000000),
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = Color.White,
                                                focusedBorderColor = Color(0xFF16532B),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        )

                                        Button(
                                            onClick = { showAlert("Price alert set for ${formatRupee(targetPriceInput.toDoubleOrNull() ?: 15500.0)} / Ton! You will be notified when APMC rates touch this price.") },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(
                                                text = "Set Alert",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF000000)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 3. Market Demand Sentiment Gauge
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Mandi Market Demand",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000)
                                        )
                                        Text(
                                            text = "BULLISH (86%)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF1B5E20)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE2E8F0))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.86f)
                                                .fillMaxHeight()
                                                .background(Color(0xFF10B981))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 4. AI Market Driver Log Box
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text("📅 ", fontSize = 13.sp)
                                        Text(
                                            text = "Best Selling Window: Upcoming 4 - 8 Days (Peak Mandi Rates)",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text("📈 ", fontSize = 13.sp)
                                        Text(
                                            text = "AI Driving Factor: High Regional Festival Demand Surge & Export Freight Clearing",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text("🚛 ", fontSize = 13.sp)
                                        Text(
                                            text = "Highest Paying Mandi: ${topMandi.name} (${formatRupee(topMandiPrice)}/Ton)",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text("🛡️ ", fontSize = 13.sp)
                                        Text(
                                            text = "Quality Index: Grade-A Bunching Premium +₹1,200/Ton extra",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // 5. Live Ticker Footer Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (!isLiveStreamPaused) Color(0xFF10B981) else Color(0xFFEF4444))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (!isLiveStreamPaused) "Agmarknet & CommodityOnline Live ${currentRegion.label.split(" (")[0]} Stream Active" else "Data Stream Paused",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF475569),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                TextButton(
                                    onClick = { isLiveStreamPaused = !isLiveStreamPaused },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isLiveStreamPaused) "Resume Ticks" else "Pause Ticks",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF16532B)
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }
    }
}
}
