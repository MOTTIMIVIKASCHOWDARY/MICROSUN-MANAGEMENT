package com.example.microsunmanagement.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class BananaAnalyticsVariant(
    val key: String,
    val name: String,
    val avgWeight: Float,
    val avgPrice: Float,
    val plantsPerAcre: Int
)

val BANANA_VARIANTS_ANALYTICS = listOf(
    BananaAnalyticsVariant("grand_naine", "Grand Naine (G9)", 30f, 14000f, 1000),
    BananaAnalyticsVariant("kaveri_sugantham", "Kaveri Sugantham", 32f, 16500f, 1000),
    BananaAnalyticsVariant("kaveri_haritha", "Kaveri Haritha", 35f, 15000f, 1000),
    BananaAnalyticsVariant("kaveri_saba", "Kaveri Saba", 28f, 18000f, 1000),
    BananaAnalyticsVariant("udhayam", "Udhayam", 30f, 15500f, 1000),
    BananaAnalyticsVariant("kaveri_poovan", "Kaveri Poovan", 24f, 18000f, 1000),
    BananaAnalyticsVariant("matti", "Matti", 16f, 28000f, 1200),
    BananaAnalyticsVariant("semmatti", "Semmatti", 18f, 30000f, 1200),
    BananaAnalyticsVariant("kaveri_kanchan", "Kaveri Kanchan", 26f, 20000f, 1000),
    BananaAnalyticsVariant("bhatmanohar", "Bhatmanohar", 25f, 17000f, 1000),
    BananaAnalyticsVariant("borkal_baista", "Borkal Baista", 22f, 19000f, 1000),
    BananaAnalyticsVariant("nrcb_selection_19", "NRCB Selection 19", 32f, 16000f, 1000),
    BananaAnalyticsVariant("yelakki", "Yelakki", 14f, 34000f, 1200),
    BananaAnalyticsVariant("red_banana", "Red Banana", 22f, 38000f, 1000),
    BananaAnalyticsVariant("karpooravalli", "Karpooravalli", 25f, 16000f, 1000),
    BananaAnalyticsVariant("robusta", "Robusta", 28f, 13500f, 1000),
    BananaAnalyticsVariant("dwarf_cavendish", "Dwarf Cavendish", 25f, 12000f, 1000),
    BananaAnalyticsVariant("nendran", "Nendran", 16f, 28000f, 1000),
    BananaAnalyticsVariant("njalipoovan", "Njalipoovan", 15f, 32000f, 1200),
    BananaAnalyticsVariant("safed_velchi", "Safed Velchi", 14f, 35000f, 1200),
    BananaAnalyticsVariant("kaveri_kanya", "Kaveri Kanya", 26f, 22000f, 1000),
    BananaAnalyticsVariant("monthan", "Monthan (Cooking)", 20f, 16000f, 1000),
    BananaAnalyticsVariant("hill_banana", "Hill Banana (Sirumalai)", 18f, 45000f, 1000),
    BananaAnalyticsVariant("kaveri_kalki", "Kaveri Kalki", 28f, 24000f, 1000)
)

fun formatIndianCurrency(amount: Double): String {
    val rounded = amount.roundToLong()
    val isNegative = rounded < 0
    val absVal = abs(rounded).toString()
    if (absVal.length <= 3) {
        return (if (isNegative) "-₹" else "₹") + absVal
    }
    val lastThree = absVal.substring(absVal.length - 3)
    val remaining = absVal.substring(0, absVal.length - 3)
    val sb = StringBuilder()
    var count = 0
    for (i in remaining.length - 1 downTo 0) {
        sb.append(remaining[i])
        count++
        if (count == 2 && i != 0) {
            sb.append(",")
            count = 0
        }
    }
    val formatted = sb.reverse().toString() + "," + lastThree
    return (if (isNegative) "-₹" else "₹") + formatted
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {}
) {
    val selectedVariantName by viewModel.selectedVariant.collectAsState()

    // Find initial variant matching AppViewModel selection
    var selectedVariantKey by remember {
        val initial = BANANA_VARIANTS_ANALYTICS.find {
            selectedVariantName.contains(it.name, ignoreCase = true) || it.name.contains(selectedVariantName, ignoreCase = true)
        }?.key ?: "grand_naine"
        mutableStateOf(initial)
    }

    var farmAcresInput by remember { mutableStateOf("5") }
    var variantDropdownExpanded by remember { mutableStateOf(false) }

    val currentVariant = BANANA_VARIANTS_ANALYTICS.find { it.key == selectedVariantKey } ?: BANANA_VARIANTS_ANALYTICS[0]

    // Sliders for Yield & Revenue Forecast (matching web_app/analytics.js)
    var plantCount by remember { mutableFloatStateOf(5000f) }
    var bunchWeight by remember { mutableFloatStateOf(30f) }
    var pricePerTon by remember { mutableFloatStateOf(14000f) }

    // Sliders for Expenses (matching web_app/analytics.js)
    var fertCost by remember { mutableFloatStateOf(75000f) }
    var pestCost by remember { mutableFloatStateOf(30000f) }
    var rentCost by remember { mutableFloatStateOf(25000f) }
    var laborCost by remember { mutableFloatStateOf(100000f) }
    var waterCost by remember { mutableFloatStateOf(15000f) }
    var miscCost by remember { mutableFloatStateOf(10000f) }

    // Update defaults when variant changes
    fun applyVariantDefaults(variant: BananaAnalyticsVariant, acres: Float) {
        bunchWeight = variant.avgWeight
        pricePerTon = variant.avgPrice
        plantCount = (acres * variant.plantsPerAcre)
    }

    // Core Agronomic Math Formulas from web_app/analytics.js
    val totalCost = (fertCost + pestCost + rentCost + laborCost + waterCost + miscCost).toDouble()
    val totalYieldTons = ((plantCount * bunchWeight) / 1000.0)
    val grossRevenue = totalYieldTons * pricePerTon.toDouble()
    val netProfit = grossRevenue - totalCost
    val roiPct = if (totalCost > 0) ((netProfit / totalCost) * 100.0) else 0.0
    val costPerPlant = if (plantCount > 0) (totalCost / plantCount.toDouble()) else 0.0

    val scrollState = rememberScrollState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val blackTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF000000),
        unfocusedTextColor = Color(0xFF000000),
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White.copy(alpha = 0.95f),
        focusedBorderColor = Color(0xFF16532B),
        unfocusedBorderColor = Color(0xFFCBD5E1),
        cursorColor = Color(0xFF16532B),
        focusedPlaceholderColor = Color(0xFF94A3B8),
        unfocusedPlaceholderColor = Color(0xFF94A3B8)
    )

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
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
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

            // MAIN SCROLLABLE CONTENT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. MASTER HEADER CARD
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
                            text = "📈 YEXA AI",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Predict yield outputs, manage budgets, and optimize ROI",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 2. KPI OVERVIEW PANEL (4 Cards with exact top accent colors from web_app/analytics.css)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // KPI 1: Total Cost (Red Accent Top)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column {
                            // Top Red Accent Line
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFFE53935)))
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Cost", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(formatIndianCurrency(totalCost), fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFFE53935))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("₹${costPerPlant.roundToLong()} / plant", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1D4ED8))
                            }
                        }
                    }

                    // KPI 2: Estimated Yield (Banana Yellow Accent Top)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column {
                            // Top Yellow Accent Line
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFFFBBF24)))
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Estimated Yield", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(String.format("%.1f T", totalYieldTons), fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF0284C7))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${bunchWeight.toInt()} kg / plant", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1D4ED8))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // KPI 3: Net Profit (Green Accent Top)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column {
                            // Top Green Accent Line
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF4CAF50)))
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Net Profit", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    formatIndianCurrency(netProfit),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = if (netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    if (netProfit >= 0) "🟢 Favorable Profit" else "⚠️ Operating Loss",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = if (netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                    }

                    // KPI 4: Return on Investment (ROI) (Gradient Accent Top)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column {
                            // Top Gradient Accent Line
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF16532B)))
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Return on Investment", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(String.format("%.1f%%", roiPct), fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF16532B))
                                Spacer(modifier = Modifier.height(6.dp))
                                // ROI Fill Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFFE2E8F0))
                                ) {
                                    val fillFraction = min(1f, max(0f, (roiPct / 200.0).toFloat()))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fillFraction)
                                            .fillMaxHeight()
                                            .background(if (roiPct >= 0) Color(0xFF16532B) else Color(0xFFDC2626))
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. YIELD & REVENUE FORECAST CONTROLS (Form Board)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                    border = BorderStroke(1.dp, Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Yield & Revenue Forecast",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Selection Group: Variant & Land Area
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Banana Variant
                            Column(modifier = Modifier.weight(1.3f)) {
                                Text("Banana Variant", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.5.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .clickable { variantDropdownExpanded = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = currentVariant.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF000000),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF16532B))
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = variantDropdownExpanded,
                                        onDismissRequest = { variantDropdownExpanded = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.85f)
                                            .background(Color.White)
                                    ) {
                                        BANANA_VARIANTS_ANALYTICS.forEach { variant ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = variant.name,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.SansSerif,
                                                        color = Color(0xFF000000)
                                                    )
                                                },
                                                onClick = {
                                                    selectedVariantKey = variant.key
                                                    variantDropdownExpanded = false
                                                    val acres = farmAcresInput.toFloatOrNull() ?: 5f
                                                    applyVariantDefaults(variant, acres)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Farming Land (Acres)
                            Column(modifier = Modifier.weight(0.9f)) {
                                Text("Land (Acres)", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = farmAcresInput,
                                    onValueChange = { input ->
                                        farmAcresInput = input
                                        val acres = input.toFloatOrNull() ?: 1f
                                        plantCount = (acres * currentVariant.plantsPerAcre)
                                    },
                                    placeholder = { Text("5", fontFamily = FontFamily.SansSerif, color = Color(0xFF94A3B8)) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = blackTextFieldColors,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Sliders with Value Badges
                        // 1. Number of Plants
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Number of Plants", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF16532B).copy(alpha = 0.15f)) {
                                Text(plantCount.roundToLong().toString(), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF16532B), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Slider(
                            value = plantCount,
                            onValueChange = { plantCount = it },
                            valueRange = 100f..15000f,
                            steps = 149,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF16532B), activeTrackColor = Color(0xFF16532B))
                        )

                        // 2. Bunch Weight
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Bunch Weight (kg / Plant)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF16532B).copy(alpha = 0.15f)) {
                                Text("${String.format("%.1f", bunchWeight)} kg", fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF16532B), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Slider(
                            value = bunchWeight,
                            onValueChange = { bunchWeight = it },
                            valueRange = 5f..45f,
                            steps = 80,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF16532B), activeTrackColor = Color(0xFF16532B))
                        )

                        // 3. Market Price
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Market Price (₹ / Ton)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF16532B).copy(alpha = 0.15f)) {
                                Text(formatIndianCurrency(pricePerTon.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF16532B), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Slider(
                            value = pricePerTon,
                            onValueChange = { pricePerTon = it },
                            valueRange = 3000f..45000f,
                            steps = 168,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF16532B), activeTrackColor = Color(0xFF16532B))
                        )
                    }
                }

                // 4. INTERACTIVE EXPENSE BREAKS (6 Sliders)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                    border = BorderStroke(1.dp, Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Interactive Expense Breaks",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // 1. Fertilizer Cost
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Fertilizer Cost (₹)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Text(formatIndianCurrency(fertCost.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF0066FF))
                        }
                        Slider(
                            value = fertCost,
                            onValueChange = { fertCost = it },
                            valueRange = 0f..500000f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF0066FF), activeTrackColor = Color(0xFF0066FF))
                        )

                        // 2. Pesticide Cost
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Pesticide Cost (₹)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Text(formatIndianCurrency(pestCost.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFFE65100))
                        }
                        Slider(
                            value = pestCost,
                            onValueChange = { pestCost = it },
                            valueRange = 0f..300000f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFFE65100), activeTrackColor = Color(0xFFE65100))
                        )

                        // 3. Machinery Rentals
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Machinery Rentals (₹)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Text(formatIndianCurrency(rentCost.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF9C27B0))
                        }
                        Slider(
                            value = rentCost,
                            onValueChange = { rentCost = it },
                            valueRange = 0f..200000f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF9C27B0), activeTrackColor = Color(0xFF9C27B0))
                        )

                        // 4. Labor / Manpower
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Labor / Manpower (₹)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Text(formatIndianCurrency(laborCost.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF2E7D32))
                        }
                        Slider(
                            value = laborCost,
                            onValueChange = { laborCost = it },
                            valueRange = 0f..600000f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF2E7D32), activeTrackColor = Color(0xFF2E7D32))
                        )

                        // 5. Irrigation & Water
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Irrigation & Water (₹)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Text(formatIndianCurrency(waterCost.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF008080))
                        }
                        Slider(
                            value = waterCost,
                            onValueChange = { waterCost = it },
                            valueRange = 0f..150000f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF008080), activeTrackColor = Color(0xFF008080))
                        )

                        // 6. Other Overhead
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Other Overhead Expenses (₹)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                            Text(formatIndianCurrency(miscCost.toDouble()), fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFFF57F17))
                        }
                        Slider(
                            value = miscCost,
                            onValueChange = { miscCost = it },
                            valueRange = 0f..100000f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFFF57F17), activeTrackColor = Color(0xFFF57F17))
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Reset Defaults Button
                        Button(
                            onClick = {
                                selectedVariantKey = "grand_naine"
                                farmAcresInput = "5"
                                plantCount = 5000f
                                bunchWeight = 30f
                                pricePerTon = 14000f
                                fertCost = 75000f
                                pestCost = 30000f
                                rentCost = 25000f
                                laborCost = 100000f
                                waterCost = 15000f
                                miscCost = 10000f
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text("Reset Defaults", fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color.White)
                        }
                    }
                }

                // 5. BUDGET & REVENUE VISUALIZER BAR CHART
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                    border = BorderStroke(1.dp, Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Budget & Revenue Visualizer",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Visual Bar Chart (matching web_app roiChart)
                        val maxBarValue = max(grossRevenue, max(totalCost, max(0.0, netProfit))) * 1.15
                        val bars = listOf(
                            Triple("Total Investment", totalCost, Color(0xFFF44336)),
                            Triple("Gross Revenue", grossRevenue, Color(0xFF2196F3)),
                            Triple("Net Profit", max(0.0, netProfit), Color(0xFF4CAF50))
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            bars.forEach { (label, value, barColor) ->
                                val heightFraction = if (maxBarValue > 0) (value / maxBarValue).toFloat() else 0f
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = formatIndianCurrency(value),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .fillMaxHeight(max(0.08f, heightFraction))
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(barColor)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF334155),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. EXPENSE BREAKDOWN SHARE RING CHART
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                    border = BorderStroke(1.dp, Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Expense Breakdown Share",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val expenseItems = listOf(
                            Triple("Fertilizers", fertCost.toDouble(), Color(0xFF0066FF)),
                            Triple("Pesticides", pestCost.toDouble(), Color(0xFFE65100)),
                            Triple("Rentals", rentCost.toDouble(), Color(0xFF9C27B0)),
                            Triple("Labor", laborCost.toDouble(), Color(0xFF2E7D32)),
                            Triple("Water", waterCost.toDouble(), Color(0xFF008080)),
                            Triple("Overhead", miscCost.toDouble(), Color(0xFFF57F17))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Doughnut Canvas Chart (matching web_app expenseChart)
                            Box(
                                modifier = Modifier
                                    .size(130.dp)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 26f
                                    var startAngle = -90f

                                    if (totalCost > 0) {
                                        expenseItems.forEach { (_, amount, sliceColor) ->
                                            val sweepAngle = (amount / totalCost).toFloat() * 360f
                                            if (sweepAngle > 0) {
                                                drawArc(
                                                    color = sliceColor,
                                                    startAngle = startAngle,
                                                    sweepAngle = sweepAngle,
                                                    useCenter = false,
                                                    style = Stroke(width = strokeWidth)
                                                )
                                                startAngle += sweepAngle
                                            }
                                        }
                                    } else {
                                        drawCircle(
                                            color = Color(0xFFCBD5E1),
                                            style = Stroke(width = strokeWidth)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("TOTAL", fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B))
                                    Text(
                                        text = formatIndianCurrency(totalCost),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                }
                            }

                            // Color-Coded Legend
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                expenseItems.forEach { (name, amount, dotColor) ->
                                    val pct = if (totalCost > 0) (amount / totalCost * 100.0) else 0.0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = name,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF1E293B)
                                            )
                                        }

                                        Text(
                                            text = "${String.format("%.0f%%", pct)} (${formatIndianCurrency(amount)})",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
}
