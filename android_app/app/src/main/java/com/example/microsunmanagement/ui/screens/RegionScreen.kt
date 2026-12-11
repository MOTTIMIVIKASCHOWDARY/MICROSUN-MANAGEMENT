package com.example.microsunmanagement.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.data.AgronomicSuitabilityReport
import com.example.microsunmanagement.data.ClimateEngine
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.launch

data class BananaVariantItem(
    val id: String,
    val name: String,
    val imageRes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {}
) {
    // 21 Master Banana Variants from Web App & Reference Image
    val variants = listOf(
        BananaVariantItem("grand_naine", "Grand Naine (G9)", R.drawable.grand_naine),
        BananaVariantItem("kaveri_sugantham", "Kaveri Sugantham", R.drawable.rasthali),
        BananaVariantItem("kaveri_haritha", "Kaveri Haritha", R.drawable.yelakki),
        BananaVariantItem("kaveri_saba", "Kaveri Saba", R.drawable.nendran),
        BananaVariantItem("udhayam", "Udhayam", R.drawable.nendran),
        BananaVariantItem("kaveri_poovan", "Kaveri Poovan", R.drawable.poovan),
        BananaVariantItem("matti", "Matti", R.drawable.yelakki),
        BananaVariantItem("semmatti", "Semmatti", R.drawable.rasthali),
        BananaVariantItem("kaveri_kanchan", "Kaveri Kanchan", R.drawable.rasthali),
        BananaVariantItem("bhatmanohar", "Bhatmanohar", R.drawable.poovan),
        BananaVariantItem("borkal_baista", "Borkal Baista", R.drawable.nendran),
        BananaVariantItem("nrcb_selection_19", "NRCB Selection 19", R.drawable.nendran),
        BananaVariantItem("yelakki", "Yelakki (Ney Poovan)", R.drawable.yelakki),
        BananaVariantItem("red_banana", "Red Banana (Sevvazhai)", R.drawable.red_banana),
        BananaVariantItem("karpooravalli", "Karpooravalli", R.drawable.poovan),
        BananaVariantItem("robusta", "Robusta", R.drawable.grand_naine),
        BananaVariantItem("dwarf_cavendish", "Dwarf Cavendish", R.drawable.grand_naine),
        BananaVariantItem("nendran", "Nendran", R.drawable.nendran),
        BananaVariantItem("njalipoovan", "Njalipoovan", R.drawable.rasthali),
        BananaVariantItem("safed_velchi", "Safed Velchi", R.drawable.rasthali),
        BananaVariantItem("kaveri_kanya", "Kaveri Kanya", R.drawable.grand_naine)
    )

    var selectedVariant by remember { mutableStateOf(variants[0]) }
    var currentStep by remember { mutableIntStateOf(1) } // 1: Variant Selection, 2: Regional Suitability Advisor

    // Region step state (empty by default so user picks fresh values)
    var selectedState by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableStateOf("") }
    var suitabilityReport by remember { mutableStateOf<AgronomicSuitabilityReport?>(null) }

    val scrollState = rememberScrollState()

    // Complete India States & Districts mapping matching web app
    val stateDistrictMap = mapOf(
        "Tamil Nadu" to listOf(
            "Trichy (Tiruchirappalli)", "Theni", "Salem", "Madurai", "Coimbatore",
            "Thanjavur", "Erode", "Tirunelveli", "Dindigul", "Karur", "Pudukkottai",
            "Kanyakumari", "Namakkal", "Dharmapuri", "Cuddalore", "Vellore", "Tirupathur",
            "Ramanathapuram", "Thoothukudi", "Virudhunagar", "Nilgiris"
        ),
        "Maharashtra" to listOf(
            "Jalgaon", "Pune", "Nanded", "Solapur", "Kolhapur", "Ahmednagar",
            "Nashik", "Thane", "Sangli", "Satara", "Aurangabad", "Latur", "Parbhani", "Yavatmal"
        ),
        "Karnataka" to listOf(
            "Mysore", "Mandya", "Bangalore Rural", "Chamarajanagar", "Belagavi",
            "Tumkur", "Chitradurga", "Davanagere", "Hassan", "Shimoga", "Udupi",
            "Uttara Kannada", "Dakshina Kannada", "Bellary"
        ),
        "Andhra Pradesh" to listOf(
            "Kadapa", "Kurnool", "Anantapur", "East Godavari", "West Godavari",
            "Guntur", "Krishna", "Prakasam", "Nellore", "Chittoor", "Visakhapatnam", "Vizianagaram"
        ),
        "Kerala" to listOf(
            "Thrissur", "Palakkad", "Wayanad", "Thiruvananthapuram", "Ernakulam",
            "Kozhikode", "Kannur", "Kasaragod", "Malappuram", "Idukki", "Kottayam", "Alappuzha", "Kollam"
        ),
        "Gujarat" to listOf(
            "Bharuch", "Vadodara", "Surat", "Anand", "Navsari",
            "Valsad", "Kheda", "Ahmedabad", "Gandhinagar", "Bhavnagar"
        ),
        "Telangana" to listOf(
            "Hyderabad", "Rangareddy", "Medak", "Nizamabad", "Karimnagar", "Warangal", "Khammam", "Nalgonda"
        ),
        "Bihar" to listOf(
            "Vaishali", "Bhagalpur", "Hajipur", "Patna", "Muzaffarpur", "Samastipur", "Begusarai", "Katihar", "Purnia"
        ),
        "Uttar Pradesh" to listOf(
            "Gorakhpur", "Maharajganj", "Kushinagar", "Deoria", "Varanasi", "Ayodhya", "Basti", "Lakhimpur Kheri", "Barabanki"
        ),
        "West Bengal" to listOf(
            "Nadia", "Hooghly", "North 24 Parganas", "Murshidabad", "Birbhum", "Burdwan", "Malda", "Jalpaiguri"
        ),
        "Assam" to listOf(
            "Kamrup", "Goalpara", "Nagaon", "Sonitpur", "Jorhat", "Dibrugarh", "Cachar", "Barpeta"
        ),
        "Odisha" to listOf(
            "Ganjam", "Cuttack", "Puri", "Baleswar", "Bhadrak", "Khordha", "Sambalpur"
        ),
        "Madhya Pradesh" to listOf(
            "Burhanpur", "Khandwa", "Khargone", "Barwani", "Indore", "Dhar", "Hoshangabad"
        )
    )

    val states = stateDistrictMap.keys.toList()
    val availableDistricts = stateDistrictMap[selectedState] ?: emptyList()
    val months = ClimateEngine.months

    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }

    val isFormReady = selectedState.isNotEmpty() && selectedDistrict.isNotEmpty() && selectedMonth.isNotEmpty()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    com.example.microsunmanagement.ui.components.AppNavigationDrawer(
        drawerState = drawerState,
        onNavigate = onNavigate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Fullscreen HD Farm Background (bg.png extends edge-to-edge behind status bar)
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
                // Transparent Top Bar with Glass Back / Menu Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.35f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(onClick = {
                                if (currentStep == 2) currentStep = 1 else scope.launch { drawerState.open() }
                            }) {
                                Icon(
                                    imageVector = if (currentStep == 2) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Menu,
                                    contentDescription = "Menu / Back",
                                    tint = Color.White
                                )
                            }
                        }

                        com.example.microsunmanagement.ui.components.HubBackButton(
                            onClick = { onNavigate(com.example.microsunmanagement.navigation.Routes.MAIN_HUB) }
                        )
                    }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌱 ", fontSize = 16.sp)
                    Text(
                        text = "PLANTER AI",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.size(40.dp))
            }

            // STEP 1: SELECT BANANA VARIANT (Exact Match to media_1788013290770.jpg)
            if (currentStep == 1) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Select Banana Variant",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16532B)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Choose the crop variant you are farming",
                                fontSize = 12.sp,
                                color = Color(0xFF475569)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // 3-Column Grid of 21 Banana Variants
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                items(variants) { item ->
                                    val isSelected = selectedVariant.id == item.id
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) Color(0xFF10B981).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.7f),
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) Color(0xFF16532B) else Color.White.copy(alpha = 0.9f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedVariant = item }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.9f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    painter = painterResource(id = item.imageRes),
                                                    contentDescription = item.name,
                                                    modifier = Modifier.size(36.dp),
                                                    contentScale = ContentScale.Fit
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Text(
                                                text = item.name,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                color = if (isSelected) Color(0xFF16532B) else Color(0xFF1E293B),
                                                textAlign = TextAlign.Center,
                                                lineHeight = 13.sp,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Bottom Continue Button (Golden Yellow)
                            Button(
                                onClick = { currentStep = 2 },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))
                            ) {
                                Text(
                                    text = "Continue",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }
                        }
                    }
                }
            } else {
                // STEP 2: SELECT YOUR FARMING REGION & REPORT (Matches media_1788014084088.jpg & Web App 100%)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Select Your Farming Region",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16532B),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "We will check if your selected variant suits this climate.",
                                fontSize = 12.sp,
                                color = Color(0xFF334155),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Selected Crop Pill Badge (Exact match to media_1788014084088.jpg)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, Color(0xFF16532B).copy(alpha = 0.35f)),
                                modifier = Modifier.clickable { currentStep = 1 }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Selected Crop: ${selectedVariant.name}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF16532B)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // 3 Selectors (State, District, Planting Month)
                            // Selector 1: State
                            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                                Text("State", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF16532B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.75f),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable { stateExpanded = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (selectedState.isNotEmpty()) selectedState else "Select State",
                                                fontSize = 13.sp,
                                                color = if (selectedState.isNotEmpty()) Color(0xFF0F172A) else Color(0xFF64748B)
                                            )
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF16532B))
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = stateExpanded,
                                        onDismissRequest = { stateExpanded = false },
                                        modifier = Modifier
                                            .heightIn(max = 280.dp)
                                            .background(Color.White)
                                    ) {
                                        states.forEach { s ->
                                            DropdownMenuItem(
                                                text = { Text(s, color = Color(0xFF0F172A), fontSize = 13.sp) },
                                                onClick = {
                                                    selectedState = s
                                                    selectedDistrict = ""
                                                    stateExpanded = false
                                                    suitabilityReport = null
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Selector 2: District
                            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                                Text("District", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF16532B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.75f),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable {
                                                if (selectedState.isNotEmpty()) districtExpanded = true
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (selectedDistrict.isNotEmpty()) selectedDistrict else if (selectedState.isNotEmpty()) "Select District" else "Select State First",
                                                fontSize = 13.sp,
                                                color = if (selectedDistrict.isNotEmpty()) Color(0xFF0F172A) else Color(0xFF64748B)
                                            )
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF16532B))
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = districtExpanded,
                                        onDismissRequest = { districtExpanded = false },
                                        modifier = Modifier
                                            .heightIn(max = 280.dp)
                                            .background(Color.White)
                                    ) {
                                        availableDistricts.forEach { d ->
                                            DropdownMenuItem(
                                                text = { Text(d, color = Color(0xFF0F172A), fontSize = 13.sp) },
                                                onClick = {
                                                    selectedDistrict = d
                                                    districtExpanded = false
                                                    suitabilityReport = null
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Selector 3: Planting Month
                            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
                                Text("Planting Month", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF16532B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.75f),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable { monthExpanded = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (selectedMonth.isNotEmpty()) selectedMonth else "Select Month",
                                                fontSize = 13.sp,
                                                color = if (selectedMonth.isNotEmpty()) Color(0xFF0F172A) else Color(0xFF64748B)
                                            )
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF16532B))
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = monthExpanded,
                                        onDismissRequest = { monthExpanded = false },
                                        modifier = Modifier
                                            .heightIn(max = 280.dp)
                                            .background(Color.White)
                                    ) {
                                        months.forEach { m ->
                                            DropdownMenuItem(
                                                text = { Text(m, color = Color(0xFF0F172A), fontSize = 13.sp) },
                                                onClick = {
                                                    selectedMonth = m
                                                    monthExpanded = false
                                                    suitabilityReport = null
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Analyze Suitability Button
                            Button(
                                onClick = {
                                    viewModel.updateSelectedVariant(selectedVariant.name)
                                    viewModel.updateSelectedRegion(selectedState, selectedDistrict, selectedMonth)
                                    suitabilityReport = ClimateEngine.calculateSuitability(
                                        variantName = selectedVariant.name,
                                        state = selectedState,
                                        district = selectedDistrict,
                                        month = selectedMonth
                                    )
                                },
                                enabled = isFormReady,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF16532B),
                                    disabledContainerColor = Color.White.copy(alpha = 0.35f),
                                    disabledContentColor = Color(0xFF64748B).copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    text = "Analyze Suitability",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFormReady) Color.White else Color(0xFF64748B).copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    // COMPLETE 8-PART AI-SUITABILITY REPORT (Only displayed after clicking Analyze Suitability)
                    AnimatedVisibility(
                        visible = suitabilityReport != null,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        suitabilityReport?.let { res ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 18.dp)
                            ) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(26.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.94f)),
                                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        // 1. Header with Responsive Clean Decision Badge (NO squishing or word breaks)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "AI-SUITABILITY REPORT",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF0F172A),
                                                letterSpacing = 0.5.sp,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = res.badgeColor
                                            ) {
                                                Text(
                                                    text = res.decision,
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // 2. Visual Score Meter (Option A)
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = Color(0xFFF1F5F9),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("${res.score}%", fontSize = 32.sp, fontWeight = FontWeight.Black, color = res.badgeColor)
                                                    Text("Suitability Score", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                                }
                                                Spacer(modifier = Modifier.width(16.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        "Regional Historical Match: ${res.score}% Optimal Alignment based on 10-Yr Data",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF334155),
                                                        lineHeight = 15.sp
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    LinearProgressIndicator(
                                                        progress = { res.score / 100f },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(8.dp)
                                                            .clip(RoundedCornerShape(4.dp)),
                                                        color = res.badgeColor,
                                                        trackColor = Color(0xFFCBD5E1)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))

                                        // 3. 3 Key Agronomic Reasons (Option B)
                                        Text(
                                            text = "💡 Why This Variety Suits Your Region (10-Year AI Analysis):",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Reason 1: Thermal
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF8FAFC),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("🌡️", fontSize = 16.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("1. Thermal & Climate Match", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                }
                                                Text(
                                                    res.reasonClimate,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF475569),
                                                    modifier = Modifier.padding(top = 4.dp),
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }

                                        // Reason 2: Water
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF8FAFC),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("💧", fontSize = 16.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("2. Water & Rainfall History", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                }
                                                Text(
                                                    res.reasonWater,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF475569),
                                                    modifier = Modifier.padding(top = 4.dp),
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }

                                        // Reason 3: Regional Track
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF8FAFC),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("🌾", fontSize = 16.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("3. Regional Cultivation Track", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                }
                                                Text(
                                                    res.reasonHistory,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF475569),
                                                    modifier = Modifier.padding(top = 4.dp),
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }

                                        // 4. Planting Month Assessment & Alternative
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF8FAFC),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("📅 Planting Month Assessment", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                Text(
                                                    res.reasonMonth,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF475569),
                                                    modifier = Modifier.padding(top = 4.dp),
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF8FAFC),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("✨ Recommended Alternative Variety", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                Text(
                                                    res.alternative,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF475569),
                                                    modifier = Modifier.padding(top = 4.dp),
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }

                                        // 5. Varietal Crop & Nutrition Profile + Custom 6-Stage Timeline
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF1F5F9),
                                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    text = "📋 Varietal Crop & Nutrition Profile:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("• Variety Name: ${selectedVariant.name}", fontSize = 11.sp, color = Color(0xFF334155))
                                                Text("• Crop Duration: ${res.durationText} | Yield: ${res.yieldText}", fontSize = 11.sp, color = Color(0xFF334155))
                                                Text("• Climate Belt: ${res.climateType}", fontSize = 11.sp, color = Color(0xFF334155))
                                                Text("• Agronomist Advisory: ${res.advisory}", fontSize = 11.sp, color = Color(0xFF334155), modifier = Modifier.padding(top = 2.dp))

                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = "📅 Custom Growth Stage Calendar (Planting in $selectedMonth):",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF16532B)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                res.growthStages.forEach { st ->
                                                    Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                                        Text(
                                                            text = "${st.stageNumber}. ${st.stageName} (${st.timePeriod})",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0F172A)
                                                        )
                                                        Text(
                                                            text = st.description,
                                                            fontSize = 10.5.sp,
                                                            color = Color(0xFF475569)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // 6. Final Decision Box
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF16532B).copy(alpha = 0.12f),
                                            border = BorderStroke(1.5.dp, Color(0xFF16532B)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = "Final Agronomist Decision:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF16532B)
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = res.verdict,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF16532B)
                                                )
                                            }
                                        }

                                        // 7. Disclaimer Note
                                        Text(
                                            text = "Note: This recommendation evaluates 10-year historical climate data and regional agricultural history. Always follow proper soil management and drip irrigation schedules.",
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF64748B),
                                            modifier = Modifier.padding(bottom = 14.dp)
                                        )

                                        // 8. Final Continue Action Button
                                        Button(
                                            onClick = {
                                                viewModel.updateSelectedVariant(selectedVariant.name)
                                                if (selectedState.isNotEmpty() && selectedDistrict.isNotEmpty() && selectedMonth.isNotEmpty()) {
                                                    viewModel.updateSelectedRegion(selectedState, selectedDistrict, selectedMonth)
                                                }
                                                onBack()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))
                                        ) {
                                            Text(
                                                text = "Save & Return to Main Hub",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1E293B)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
}
