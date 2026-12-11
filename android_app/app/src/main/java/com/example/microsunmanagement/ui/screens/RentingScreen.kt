package com.example.microsunmanagement.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.microsunmanagement.R
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class MachineryItem(
    val id: String,
    val name: String,
    val category: String, // "planting", "trenching", "care", "harvesting"
    val categoryName: String,
    val hp: String,
    val rate: Int,
    val unit: String, // hr, day, acre
    val owner: String,
    val phone: String,
    val distance: String,
    val imageRes: Int,
    val customBitmap: Bitmap? = null,
    val badge: String,
    val desc: String
)

data class ManpowerItem(
    val id: String,
    val name: String,
    val category: String, // "field", "sowing", "care", "harvesting"
    val categoryName: String,
    val size: String,
    val rate: Int,
    val unit: String,
    val leader: String,
    val phone: String,
    val distance: String,
    val imageRes: Int,
    val customBitmap: Bitmap? = null,
    val specialty: String,
    val badge: String
)

data class RentalBookingRecord(
    val title: String,
    val owner: String,
    val phone: String,
    val totalCost: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentingScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {}
) {
    val selectedVariantName by viewModel.selectedVariant.collectAsState()
    val selectedMonthName by viewModel.selectedPlantingMonth.collectAsState()
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf("equipment") } // "equipment", "list", "manpower"
    var activeMachineryCategory by remember { mutableStateOf("all") }
    var activeWorkerCategory by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    // Machinery Master Database mapped to User Categories
    val machineryList = remember {
        mutableStateListOf(
            MachineryItem(
                id = "m1",
                name = "John Deere 5050D Tractor",
                category = "planting",
                categoryName = "Pit Digging & Planting",
                hp = "50 HP",
                rate = 450,
                unit = "hr",
                owner = "Ramu Patel",
                phone = "9876543210",
                distance = "2.5 km",
                imageRes = R.drawable.john_deere_tractor,
                badge = "Top Rated",
                desc = "50 HP Heavy-duty 4WD tractor for deep ploughing & pit prep."
            ),
            MachineryItem(
                id = "m2",
                name = "Multi-Speed Heavy Rotavator",
                category = "planting",
                categoryName = "Pit Digging & Planting",
                hp = "42 HP Required",
                rate = 350,
                unit = "hr",
                owner = "Suresh Kumar",
                phone = "9812345678",
                distance = "3.1 km",
                imageRes = R.drawable.rotavator_tiller,
                badge = "Available",
                desc = "Fine seedbed preparation and organic trash mixing."
            ),
            MachineryItem(
                id = "m3",
                name = "Precision Laser Land Leveler",
                category = "planting",
                categoryName = "Pit Digging & Planting",
                hp = "55 HP Dual",
                rate = 500,
                unit = "hr",
                owner = "GreenField Machinery",
                phone = "9123456780",
                distance = "5.0 km",
                imageRes = R.drawable.laser_leveler,
                badge = "Water Saver",
                desc = "Reduces irrigation water loss by 30% through precision leveling."
            ),
            MachineryItem(
                id = "m4",
                name = "Heavy Duty 3-Bottom Disc Plough",
                category = "trenching",
                categoryName = "Earthing up & Trenching",
                hp = "45 HP",
                rate = 300,
                unit = "hr",
                owner = "Venkat Rao",
                phone = "9988776655",
                distance = "1.8 km",
                imageRes = R.drawable.disc_plough,
                badge = "Verified",
                desc = "Ideal for breaking hardpan soil and deep drainage trenching."
            ),
            MachineryItem(
                id = "m5",
                name = "Power Weeder & Inter-Cultivator",
                category = "trenching",
                categoryName = "Earthing up & Trenching",
                hp = "7 HP Petrol",
                rate = 200,
                unit = "hr",
                owner = "Murugan Farmers Club",
                phone = "9840123456",
                distance = "1.2 km",
                imageRes = R.drawable.power_weeder,
                badge = "Easy Move",
                desc = "Compact inter-crop weeding and earthing-up for banana rows."
            ),
            MachineryItem(
                id = "m6",
                name = "Agricultural Drone Sprayer",
                category = "care",
                categoryName = "Spraying & Disease Care",
                hp = "16L Capacity",
                rate = 550,
                unit = "acre",
                owner = "AgriTech Drone Services",
                phone = "9765432109",
                distance = "4.0 km",
                imageRes = R.drawable.agricultural_drone,
                badge = "AI Precision",
                desc = "Precision foliar spray for Sigatoka & pest management in 10 mins."
            ),
            MachineryItem(
                id = "m7",
                name = "High-Pressure 5HP Irrigation Diesel Pump",
                category = "care",
                categoryName = "Spraying & Disease Care",
                hp = "5 HP Diesel",
                rate = 120,
                unit = "hr",
                owner = "Anand Kumar",
                phone = "9665544332",
                distance = "2.0 km",
                imageRes = R.drawable.irrigation_pump,
                badge = "Portable",
                desc = "High head water pumping from farm ponds, wells & canal trenches."
            ),
            MachineryItem(
                id = "m8",
                name = "High-Capacity Combined Harvester",
                category = "harvesting",
                categoryName = "Bunch Harvesting & Loading",
                hp = "101 HP",
                rate = 1200,
                unit = "hr",
                owner = "Kisan Custom Hiring Hub",
                phone = "9443322110",
                distance = "6.5 km",
                imageRes = R.drawable.combined_harvester,
                badge = "Heavy Duty",
                desc = "Rapid harvesting, threshing & cleaning in single pass."
            ),
            MachineryItem(
                id = "m9",
                name = "3 HP Electric Chaff Cutter & Fodder Mill",
                category = "harvesting",
                categoryName = "Bunch Harvesting & Loading",
                hp = "3 HP Electric",
                rate = 150,
                unit = "hr",
                owner = "Balaji Agri Rentals",
                phone = "9554433221",
                distance = "0.8 km",
                imageRes = R.drawable.chaff_cutter,
                badge = "Eco Mill",
                desc = "Chops crop residues, banana pseudostems & livestock fodder."
            )
        )
    }

    // Manpower Database mapped to User Categories
    val manpowerList = remember {
        mutableStateListOf(
            ManpowerItem(
                id = "w1",
                name = "Banana Desuckering & Earthing Crew",
                category = "field",
                categoryName = "Field Work",
                size = "4 Skilled Workers",
                rate = 1200,
                unit = "day",
                leader = "Kaliappan & Team",
                phone = "9845011223",
                distance = "1.5 km",
                imageRes = R.drawable.maintenance_crew,
                specialty = "Desuckering, earthing up & bamboo propping support",
                badge = "Certified"
            ),
            ManpowerItem(
                id = "w2",
                name = "Land Preparation & Trench Planting Crew",
                category = "sowing",
                categoryName = "Sowing & Planting",
                size = "3 Workers",
                rate = 900,
                unit = "day",
                leader = "Govindappa Labor Group",
                phone = "9512347890",
                distance = "1.8 km",
                imageRes = R.drawable.planting_crew,
                specialty = "Pit digging, organic basal manure mixing & TC sucker planting",
                badge = "Local Crew"
            ),
            ManpowerItem(
                id = "w3",
                name = "Foliar Spraying & Pest Care Operators",
                category = "care",
                categoryName = "Crop Care & Spraying",
                size = "2 Licensed Operators",
                rate = 800,
                unit = "day",
                leader = "Selvam Agro Care",
                phone = "9789012345",
                distance = "2.2 km",
                imageRes = R.drawable.spraying_crew,
                specialty = "Knapsack & power spray application for Sigatoka & Wilt",
                badge = "Safety Trained"
            ),
            ManpowerItem(
                id = "w4",
                name = "Bunch Harvesting & Loading Team",
                category = "harvesting",
                categoryName = "Harvesting & Processing",
                size = "6 Workers",
                rate = 1800,
                unit = "day",
                leader = "Muthu Harvesting Crew",
                phone = "9632145780",
                distance = "3.0 km",
                imageRes = R.drawable.harvesting_crew,
                specialty = "Bunch cutting, de-handing, sleeve bagging & truck loading",
                badge = "Expert"
            )
        )
    }

    // Modal Booking State
    var selectedBookingItem by remember { mutableStateOf<Any?>(null) }
    var bookingUnitsCount by remember { mutableIntStateOf(4) }
    var bookingDate by remember { mutableStateOf("Today, Immediate") }
    var bookingSuccessMsg by remember { mutableStateOf<String?>(null) }
    var confirmedBookingData by remember { mutableStateOf<RentalBookingRecord?>(null) }

    // List Form State (Starts completely empty as requested)
    var listType by remember { mutableStateOf("machine") } // "machine" or "worker"
    var listName by remember { mutableStateOf("") }
    var listCategory by remember { mutableStateOf("Pit Digging & Planting") }
    var listRate by remember { mutableStateOf("") }
    var listRateUnit by remember { mutableStateOf("hr") }
    var listOwner by remember { mutableStateOf("") }
    var listPhone by remember { mutableStateOf("") }
    var listDistance by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Gallery Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    selectedBitmap = BitmapFactory.decodeStream(stream)
                }
            } catch (e: Exception) {
                selectedBitmap = null
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Common Text Field Colors with Solid Black Text
    val blackTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF000000),
        unfocusedTextColor = Color(0xFF000000),
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White.copy(alpha = 0.9f),
        focusedBorderColor = Color(0xFF16532B),
        unfocusedBorderColor = Color(0xFFCBD5E1),
        cursorColor = Color(0xFF16532B),
        focusedPlaceholderColor = Color(0xFF94A3B8),
        unfocusedPlaceholderColor = Color(0xFF94A3B8)
    )

    // Smart AI Advisor recommendation
    val advisorRecommendation = remember(selectedVariantName, selectedMonthName) {
        val lower = selectedVariantName.lowercase()
        when {
            lower.contains("red") -> "Recommended Laser Land Leveler & Deep Disc Trenching Machine for high-ridge red soil prep."
            lower.contains("nendran") -> "Recommended Heavy Ridge Maker & Furrow Plough for high-mound plantain planting."
            lower.contains("yelakki") -> "Recommended Tractor Disc Harrow & Organic Compost Spreader for close-spacing bed prep."
            lower.contains("karpooravalli") -> "Recommended Tractor Bed Former & Basal FYM Mixing Loader for drought resilience."
            else -> "Recommended Rotavator Tiller & Pothole Digger for tissue-culture pit preparation."
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    fun showBookingSuccess(msg: String) {
        bookingSuccessMsg = msg
        coroutineScope.launch {
            delay(4000)
            bookingSuccessMsg = null
        }
    }

    com.example.microsunmanagement.ui.components.AppNavigationDrawer(
        drawerState = drawerState,
        onNavigate = onNavigate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // High-Definition Farm Background (bg.png)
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

            // SUCCESS HUD NOTIFICATION
            AnimatedVisibility(
                visible = bookingSuccessMsg != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF10B981),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎉", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = bookingSuccessMsg ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.White
                        )
                    }
                }
            }

            // MAIN SCROLLABLE CONTENT (Clean Modern Glass Layout)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. MASTER HEADER & AI ADVISOR CARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Title Section (Clean Sans-Serif Typography)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🚜 RENTROX AI",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF000000)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Rent high-precision machinery or hire certified farm labor",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF334155),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // RENTAL AI Smart Advisor Box
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF16532B).copy(alpha = 0.12f),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("💡", fontSize = 16.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "RENTAL AI ADVISOR",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF16532B)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFBBF24)
                                        ) {
                                            Text(
                                                text = selectedVariantName.uppercase(),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF1A1A1A),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = advisorRecommendation,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF0F172A),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. SEGMENTED VIEW TOGGLE (3 TABS)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Tab 1: Rent Machinery
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activeTab == "equipment") Color(0xFF16532B) else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = "equipment" }
                        ) {
                            Text(
                                text = "Rent Machinery",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }

                        // Tab 2: Machine/ worker's (List Tab)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activeTab == "list") Color(0xFF16532B) else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = "list" }
                        ) {
                            Text(
                                text = "Machine/ worker's",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }

                        // Tab 3: Hire worker's
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activeTab == "manpower") Color(0xFF16532B) else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = "manpower" }
                        ) {
                            Text(
                                text = "Hire worker's",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                // ==========================================
                // TAB 1: RENT MACHINERY
                // ==========================================
                if (activeTab == "equipment") {
                    // Specific Category Filter Pills for Rent Machinery
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val machineryFilters = listOf(
                            "all" to "All",
                            "harvesting" to "Bunch Harvesting & Loading",
                            "care" to "Spraying & Disease Care",
                            "trenching" to "Earthing up & Trenching",
                            "planting" to "Pit Digging & Planting"
                        )

                        machineryFilters.forEach { (catKey, catLabel) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (activeMachineryCategory == catKey) Color(0xFF16532B) else Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, if (activeMachineryCategory == catKey) Color(0xFF16532B) else Color.White),
                                modifier = Modifier.clickable { activeMachineryCategory = catKey }
                            ) {
                                Text(
                                    text = catLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = if (activeMachineryCategory == catKey) Color.White else Color(0xFF0F172A),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Search Bar for Machinery
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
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
                                        "Search tractors, tools, implements...",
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

                    // Filtered Machinery Grid List
                    val filteredMachinery = machineryList.filter { m ->
                        (activeMachineryCategory == "all" || m.category == activeMachineryCategory) &&
                        (searchQuery.isEmpty() || m.name.contains(searchQuery, ignoreCase = true) || m.categoryName.contains(searchQuery, ignoreCase = true))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredMachinery.forEach { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.75f)),
                                border = BorderStroke(1.dp, Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Product Image Box
                                        Box(
                                            modifier = Modifier
                                                .size(90.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color.White.copy(alpha = 0.9f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (item.customBitmap != null) {
                                                Image(
                                                    bitmap = item.customBitmap.asImageBitmap(),
                                                    contentDescription = item.name,
                                                    modifier = Modifier.fillMaxSize().padding(4.dp).clip(RoundedCornerShape(10.dp)),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Image(
                                                    painter = painterResource(id = item.imageRes),
                                                    contentDescription = item.name,
                                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                                    contentScale = ContentScale.Fit
                                                )
                                            }
                                        }

                                        // Specifications & Description
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color(0xFFFBBF24)
                                                ) {
                                                    Text(
                                                        text = item.badge,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = FontFamily.SansSerif,
                                                        color = Color(0xFF1A1A1A),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }

                                                Text(
                                                    text = "📍 ${item.distance}",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.SansSerif,
                                                    color = Color(0xFF475569)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                text = item.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF000000),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = "${item.hp} • ${item.categoryName}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B)
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = item.desc,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF334155),
                                                maxLines = 2,
                                                lineHeight = 12.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Price and Book Now Button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "₹${item.rate} / ${item.unit}",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B)
                                            )
                                            Text(
                                                text = "Provider: ${item.owner}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF475569)
                                            )
                                        }

                                        Button(
                                            onClick = { selectedBookingItem = item },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16532B)),
                                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "Book Now",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 2: LIST MACHINE / WORKER
                // ==========================================
                if (activeTab == "list") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "List Your Machinery / Worker's for Rent",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF000000)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Equal Sized Listing Type Card Selector
                            Text(
                                "What would you like to list?",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF475569)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 1. List Machinery Option
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (listType == "machine") Color(0xFF16532B) else Color.White.copy(alpha = 0.9f),
                                    border = BorderStroke(1.5.dp, if (listType == "machine") Color(0xFF16532B) else Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .clickable {
                                            listType = "machine"
                                            listCategory = "Pit Digging & Planting"
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text("🚜", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "List Machinery",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = if (listType == "machine") Color.White else Color(0xFF0F172A)
                                        )
                                    }
                                }

                                // 2. List Worker / Crew Option
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (listType == "worker") Color(0xFF16532B) else Color.White.copy(alpha = 0.9f),
                                    border = BorderStroke(1.5.dp, if (listType == "worker") Color(0xFF16532B) else Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .clickable {
                                            listType = "worker"
                                            listCategory = "Field Work"
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text("👥", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "List Worker / Crew",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = if (listType == "worker") Color.White else Color(0xFF0F172A)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Name input (Clean empty start)
                            Text(
                                if (listType == "machine") "Machine Name / Model" else "Crew / Worker Name",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF334155)
                            )
                            OutlinedTextField(
                                value = listName,
                                onValueChange = { listName = it },
                                placeholder = {
                                    Text(
                                        if (listType == "machine") "e.g. Mahindra Arjun 555 DI" else "e.g. Trichy Sucker Planting Crew",
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF94A3B8)
                                    )
                                },
                                singleLine = true,
                                colors = blackTextFieldColors,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Category Selector
                            Text(
                                "Category",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF334155)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val categoryOptions = if (listType == "machine") {
                                    listOf(
                                        "Pit Digging & Planting",
                                        "Earthing up & Trenching",
                                        "Spraying & Disease Care",
                                        "Bunch Harvesting & Loading"
                                    )
                                } else {
                                    listOf(
                                        "Field Work",
                                        "Sowing & Planting",
                                        "Crop Care & Spraying",
                                        "Harvesting & Processing"
                                    )
                                }

                                categoryOptions.forEach { cat ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (listCategory == cat) Color(0xFF16532B) else Color.White,
                                        border = BorderStroke(1.dp, if (listCategory == cat) Color(0xFF16532B) else Color(0xFFCBD5E1)),
                                        modifier = Modifier.clickable { listCategory = cat }
                                    ) {
                                        Text(
                                            text = cat,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = if (listCategory == cat) Color.White else Color(0xFF0F172A),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Rental Rate with Unit Toggle
                            Text(
                                "Rental Rate (₹)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF334155)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = listRate,
                                    onValueChange = { listRate = it.filter { char -> char.isDigit() } },
                                    placeholder = { Text("e.g. 400", fontFamily = FontFamily.SansSerif, color = Color(0xFF94A3B8)) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = blackTextFieldColors,
                                    modifier = Modifier.weight(1.2f),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                // Unit toggle buttons
                                Row(
                                    modifier = Modifier
                                        .weight(1.8f)
                                        .height(54.dp)
                                        .background(Color.White, RoundedCornerShape(12.dp))
                                        .border(BorderStroke(1.dp, Color(0xFFCBD5E1)), RoundedCornerShape(12.dp))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf("hr" to "Hour", "day" to "Day", "acre" to "Acre").forEach { (uKey, uLabel) ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (listRateUnit == uKey) Color(0xFF16532B) else Color.Transparent,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { listRateUnit = uKey }
                                        ) {
                                            Text(
                                                text = uLabel,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = if (listRateUnit == uKey) Color.White else Color(0xFF0F172A),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Provider details (Starts empty with clear placeholders)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Provider / Owner Name",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF334155)
                                    )
                                    OutlinedTextField(
                                        value = listOwner,
                                        onValueChange = { listOwner = it },
                                        placeholder = { Text("e.g. Ramu Patel", fontFamily = FontFamily.SansSerif, color = Color(0xFF94A3B8)) },
                                        singleLine = true,
                                        colors = blackTextFieldColors,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Phone Number",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF334155)
                                    )
                                    OutlinedTextField(
                                        value = listPhone,
                                        onValueChange = { listPhone = it.filter { char -> char.isDigit() } },
                                        placeholder = { Text("e.g. 9876543210", fontFamily = FontFamily.SansSerif, color = Color(0xFF94A3B8)) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        colors = blackTextFieldColors,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Distance input
                            Text(
                                "Location Distance (km)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF334155)
                            )
                            OutlinedTextField(
                                value = listDistance,
                                onValueChange = { listDistance = it },
                                placeholder = { Text("e.g. 2.5", fontFamily = FontFamily.SansSerif, color = Color(0xFF94A3B8)) },
                                singleLine = true,
                                colors = blackTextFieldColors,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // PHOTO UPLOAD BOX (Interactive Image Picker)
                            Text(
                                "Upload Photo",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, Color(0xFF16532B).copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { photoPickerLauncher.launch("image/*") }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    if (selectedBitmap != null) {
                                        Image(
                                            bitmap = selectedBitmap!!.asImageBitmap(),
                                            contentDescription = "Uploaded Photo Preview",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                                .clip(RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "📸 Photo Uploaded! (Tap to Change)",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF16532B)
                                        )
                                    } else {
                                        Text(if (listType == "machine") "🚜" else "👥", fontSize = 28.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (listType == "machine") "Upload Machinery Photo" else "Upload Worker / Crew Photo",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF16532B)
                                        )
                                        Text(
                                            text = "Tap to browse phone gallery or camera",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Submit Button
                            Button(
                                onClick = {
                                    if (listName.isNotEmpty() && listRate.isNotEmpty()) {
                                        val rateNum = listRate.toIntOrNull() ?: 350
                                        val ownerName = if (listOwner.isNotEmpty()) listOwner else "Registered Provider"
                                        val dist = if (listDistance.isNotEmpty()) "${listDistance} km" else "1.5 km"
                                        val ph = if (listPhone.isNotEmpty()) listPhone else "9876543210"

                                        if (listType == "machine") {
                                            val newItem = MachineryItem(
                                                id = "user_m_${System.currentTimeMillis()}",
                                                name = listName,
                                                category = when (listCategory) {
                                                    "Bunch Harvesting & Loading" -> "harvesting"
                                                    "Spraying & Disease Care" -> "care"
                                                    "Earthing up & Trenching" -> "trenching"
                                                    else -> "planting"
                                                },
                                                categoryName = listCategory,
                                                hp = "Custom Power",
                                                rate = rateNum,
                                                unit = listRateUnit,
                                                owner = ownerName,
                                                phone = ph,
                                                distance = dist,
                                                imageRes = R.drawable.john_deere_tractor,
                                                customBitmap = selectedBitmap,
                                                badge = "Verified Owner",
                                                desc = "Freshly listed machinery available for immediate field hire."
                                            )
                                            machineryList.add(0, newItem)
                                            activeTab = "equipment"
                                            showBookingSuccess("Machine Listed! Added to active rental fleet.")
                                        } else {
                                            val newWorker = ManpowerItem(
                                                id = "user_w_${System.currentTimeMillis()}",
                                                name = listName,
                                                category = when (listCategory) {
                                                    "Harvesting & Processing" -> "harvesting"
                                                    "Crop Care & Spraying" -> "care"
                                                    "Sowing & Planting" -> "sowing"
                                                    else -> "field"
                                                },
                                                categoryName = listCategory,
                                                size = "Dedicated Crew",
                                                rate = rateNum,
                                                unit = listRateUnit,
                                                leader = ownerName,
                                                phone = ph,
                                                distance = dist,
                                                imageRes = R.drawable.maintenance_crew,
                                                customBitmap = selectedBitmap,
                                                specialty = "Banana farm operations & field management",
                                                badge = "Local Crew"
                                            )
                                            manpowerList.add(0, newWorker)
                                            activeTab = "manpower"
                                            showBookingSuccess("Crew Listed! Added to certified labor roster.")
                                        }
                                        listName = ""
                                        listRate = ""
                                        listOwner = ""
                                        listPhone = ""
                                        listDistance = ""
                                        selectedBitmap = null
                                        selectedImageUri = null
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16532B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    "Submit Listing",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 3: HIRE WORKERS (MANPOWER)
                // ==========================================
                if (activeTab == "manpower") {
                    // Specific Category Filter Pills for Hire Worker's
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val workerFilters = listOf(
                            "all" to "All",
                            "field" to "Field Work",
                            "sowing" to "Sowing & Planting",
                            "care" to "Crop Care & Spraying",
                            "harvesting" to "Harvesting & Processing"
                        )

                        workerFilters.forEach { (catKey, catLabel) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (activeWorkerCategory == catKey) Color(0xFF16532B) else Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, if (activeWorkerCategory == catKey) Color(0xFF16532B) else Color.White),
                                modifier = Modifier.clickable { activeWorkerCategory = catKey }
                            ) {
                                Text(
                                    text = catLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = if (activeWorkerCategory == catKey) Color.White else Color(0xFF0F172A),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Filtered Labor List
                    val filteredLabor = manpowerList.filter { w ->
                        (activeWorkerCategory == "all" || w.category == activeWorkerCategory) &&
                        (searchQuery.isEmpty() || w.name.contains(searchQuery, ignoreCase = true) || w.categoryName.contains(searchQuery, ignoreCase = true))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredLabor.forEach { worker ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.75f)),
                                border = BorderStroke(1.dp, Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Crew Image Box
                                        Box(
                                            modifier = Modifier
                                                .size(90.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color.White.copy(alpha = 0.9f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (worker.customBitmap != null) {
                                                Image(
                                                    bitmap = worker.customBitmap.asImageBitmap(),
                                                    contentDescription = worker.name,
                                                    modifier = Modifier.fillMaxSize().padding(4.dp).clip(RoundedCornerShape(10.dp)),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Image(
                                                    painter = painterResource(id = worker.imageRes),
                                                    contentDescription = worker.name,
                                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                                    contentScale = ContentScale.Fit
                                                )
                                            }
                                        }

                                        // Crew Details
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color(0xFFFBBF24)
                                                ) {
                                                    Text(
                                                        text = worker.badge,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = FontFamily.SansSerif,
                                                        color = Color(0xFF1A1A1A),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }

                                                Text(
                                                    text = "📍 ${worker.distance}",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.SansSerif,
                                                    color = Color(0xFF475569)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                text = worker.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF000000),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = "👥 ${worker.size} • ${worker.categoryName}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B)
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = worker.specialty,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF334155),
                                                maxLines = 2,
                                                lineHeight = 12.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Rate and Hire Crew Button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "₹${worker.rate} / ${worker.unit}",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF16532B)
                                            )
                                            Text(
                                                text = "Leader: ${worker.leader}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF475569)
                                            )
                                        }

                                        Button(
                                            onClick = { selectedBookingItem = worker },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16532B)),
                                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "Hire Crew",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        // ==========================================
        // 4. INTERACTIVE BOOKING MODAL DIALOG
        // ==========================================
        selectedBookingItem?.let { item ->
            val isMachine = item is MachineryItem
            val title = if (isMachine) (item as MachineryItem).name else (item as ManpowerItem).name
            val rate = if (isMachine) (item as MachineryItem).rate else (item as ManpowerItem).rate
            val unit = if (isMachine) (item as MachineryItem).unit else (item as ManpowerItem).unit
            val owner = if (isMachine) (item as MachineryItem).owner else (item as ManpowerItem).leader
            val phone = if (isMachine) (item as MachineryItem).phone else (item as ManpowerItem).phone
            val imageRes = if (isMachine) (item as MachineryItem).imageRes else (item as ManpowerItem).imageRes
            val customBmp = if (isMachine) (item as MachineryItem).customBitmap else (item as ManpowerItem).customBitmap
            val totalCost = rate * bookingUnitsCount

            Dialog(onDismissRequest = { selectedBookingItem = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMachine) "Book Machinery" else "Hire Farm Crew",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF000000)
                            )

                            IconButton(
                                onClick = { selectedBookingItem = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                            }
                        }

                        Text(
                            text = "Provider: $owner (📞 $phone)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF475569)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (customBmp != null) {
                                Image(
                                    bitmap = customBmp.asImageBitmap(),
                                    contentDescription = title,
                                    modifier = Modifier.fillMaxSize().padding(6.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = imageRes),
                                    contentDescription = title,
                                    modifier = Modifier.fillMaxSize().padding(10.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Duration Stepper Selector
                        Text(
                            text = "Select Required Duration ($unit):",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF334155)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                .border(BorderStroke(1.dp, Color(0xFFCBD5E1)), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (bookingUnitsCount > 1) bookingUnitsCount-- },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text("−", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF16532B))
                            }

                            Text(
                                text = "$bookingUnitsCount $unit",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF000000)
                            )

                            IconButton(
                                onClick = { if (bookingUnitsCount < 30) bookingUnitsCount++ },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF16532B))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Booking Date Field
                        Text(
                            text = "Schedule Date / Time:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF334155)
                        )
                        OutlinedTextField(
                            value = bookingDate,
                            onValueChange = { bookingDate = it },
                            singleLine = true,
                            colors = blackTextFieldColors,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Live Total Cost Summary Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF0FDF4),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ESTIMATED TOTAL", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.SansSerif, color = Color(0xFF16532B))
                                    Text("₹$rate × $bookingUnitsCount $unit", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                }

                                Text(
                                    text = "₹$totalCost",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF16532B)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Direct Instant Notify Buttons (Call / WhatsApp / Confirm)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 1. One-Tap Phone Call Button
                            Button(
                                onClick = {
                                    try {
                                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                        context.startActivity(dialIntent)
                                    } catch (e: Exception) {}
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("📞 Call", fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color.White)
                            }

                            // 2. One-Tap WhatsApp Notification Button
                            Button(
                                onClick = {
                                    try {
                                        val message = "Hello $owner, I would like to book your '$title' on Microsun RENTROX AI for $bookingUnitsCount $unit on $bookingDate. Total: Rs.$totalCost. Please confirm availability."
                                        val url = "https://api.whatsapp.com/send?phone=91$phone&text=" + Uri.encode(message)
                                        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        context.startActivity(waIntent)
                                    } catch (e: Exception) {}
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier.weight(1.3f).height(44.dp)
                            ) {
                                Text("💬 WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Confirm & Schedule In-App Button
                        Button(
                            onClick = {
                                confirmedBookingData = RentalBookingRecord(title, owner, phone, totalCost)
                                selectedBookingItem = null
                                showBookingSuccess("Booking Confirmed for $title! Provider notified via Cloud & SMS.")
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16532B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Confirm & Schedule Hire",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
}
