package com.example.microsunmanagement.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.microsunmanagement.R
import com.example.microsunmanagement.model.User
import com.example.microsunmanagement.viewmodel.AppViewModel

private val PROFILE_USER_ROLES = listOf(
    "🌾 Farmer (Agricultural Producer / Grower)",
    "🏨 Hotels & Resorts Association",
    "🍟 Chips & Snack Processors",
    "🚢 Gulf & Middle East Agro Exporters",
    "🏬 Fresh / Smart Bazaar",
    "🍲 Hotel Supply Network",
    "🛒 Verified Buyers (Bulk Trader / Wholesaler)"
)

private val PROFILE_COUNTRY_CODES = listOf(
    "🇮🇳 +91", "🇦🇪 +971", "🇸🇦 +966", "🇸🇬 +65", "🇺🇸 +1", "🇬🇧 +44"
)

// Complete 30+ States & Union Territories of India with all districts
private val INDIA_STATE_DISTRICT_MAP: Map<String, List<String>> = linkedMapOf(
    "Tamil Nadu" to listOf(
        "Trichy (Tiruchirappalli)", "Theni", "Salem", "Madurai", "Coimbatore",
        "Thanjavur", "Erode", "Tirunelveli", "Dindigul", "Karur", "Pudukkottai",
        "Kanyakumari", "Namakkal", "Dharmapuri", "Cuddalore", "Vellore", "Tirupathur",
        "Ramanathapuram", "Thoothukudi", "Virudhunagar", "Nilgiris", "Tiruvannamalai",
        "Villupuram", "Kanchipuram", "Chengalpattu", "Tiruvallur", "Chennai"
    ),
    "Andhra Pradesh" to listOf(
        "Anantapur", "Kurnool", "Kadapa (YSR)", "Guntur", "Krishna", "East Godavari",
        "West Godavari", "Prakasam", "Nellore (SPSR)", "Chittoor", "Visakhapatnam",
        "Vizianagaram", "Srikakulam", "Nandyal", "Eluru", "Bapatla", "Palnadu", "Tirupati"
    ),
    "Maharashtra" to listOf(
        "Jalgaon", "Solapur", "Pune", "Nanded", "Kolhapur", "Ahmednagar", "Nashik",
        "Thane", "Sangli", "Satara", "Chhatrapati Sambhajinagar (Aurangabad)", "Latur",
        "Parbhani", "Yavatmal", "Nagpur", "Akola", "Amravati", "Buldhana", "Wardha"
    ),
    "Karnataka" to listOf(
        "Mysore (Mysuru)", "Mandya", "Bangalore Rural", "Bangalore Urban", "Chamarajanagar",
        "Belagavi", "Tumkur", "Chitradurga", "Davanagere", "Hassan", "Shimoga (Shivamogga)",
        "Udupi", "Uttara Kannada", "Dakshina Kannada", "Bellary (Ballari)", "Kolar", "Bagalkot"
    ),
    "Kerala" to listOf(
        "Thrissur", "Palakkad", "Wayanad", "Thiruvananthapuram", "Ernakulam (Kochi)",
        "Kozhikode", "Kannur", "Kasaragod", "Malappuram", "Idukki", "Kottayam",
        "Alappuzha", "Kollam", "Pathanamthitta"
    ),
    "Gujarat" to listOf(
        "Anand", "Bharuch", "Vadodara", "Surat", "Navsari", "Valsad", "Kheda",
        "Ahmedabad", "Gandhinagar", "Bhavnagar", "Junagadh", "Rajkot", "Mehsana", "Patan"
    ),
    "Telangana" to listOf(
        "Khammam", "Nizamabad", "Hyderabad", "Rangareddy", "Medak", "Karimnagar",
        "Warangal", "Nalgonda", "Mahbubnagar", "Adilabad", "Suryapet", "Siddipet", "Jagtial"
    ),
    "Bihar" to listOf(
        "Vaishali", "Hajipur", "Bhagalpur", "Patna", "Muzaffarpur", "Samastipur",
        "Begusarai", "Katihar", "Purnia", "Darbhanga", "Gaya", "Nalanda", "Saran (Chhapra)"
    ),
    "Uttar Pradesh" to listOf(
        "Gorakhpur", "Varanasi", "Maharajganj", "Kushinagar", "Deoria", "Ayodhya",
        "Basti", "Lakhimpur Kheri", "Barabanki", "Lucknow", "Kanpur", "Prayagraj",
        "Bareilly", "Meerut", "Agra", "Aligarh", "Jhansi", "Saharanpur", "Moradabad"
    ),
    "West Bengal" to listOf(
        "Nadia", "Hooghly", "North 24 Parganas", "South 24 Parganas", "Murshidabad",
        "Birbhum", "Purba Bardhaman", "Paschim Bardhaman", "Malda", "Jalpaiguri", "Darjeeling", "Howrah"
    ),
    "Assam" to listOf(
        "Kamrup (Guwahati)", "Barpeta", "Goalpara", "Nagaon", "Sonitpur", "Jorhat",
        "Dibrugarh", "Cachar (Silchar)", "Tinsukia", "Darrang", "Bongaigaon", "Morigaon"
    ),
    "Odisha" to listOf(
        "Cuttack", "Khordha (Bhubaneswar)", "Ganjam", "Puri", "Baleswar", "Bhadrak",
        "Sambalpur", "Balangir", "Koraput", "Angul", "Jajpur", "Mayurbhanj"
    ),
    "Madhya Pradesh" to listOf(
        "Burhanpur", "Khandwa", "Khargone", "Barwani", "Indore", "Dhar",
        "Hoshangabad (Narmadapuram)", "Bhopal", "Ujjain", "Jabalpur", "Gwalior", "Satna", "Rewa"
    ),
    "Rajasthan" to listOf(
        "Banswara", "Chittorgarh", "Jaipur", "Kota", "Udaipur", "Jodhpur",
        "Alwar", "Ajmer", "Bikaner", "Sikar", "Bhilwara", "Sri Ganganagar", "Pali"
    ),
    "Punjab" to listOf(
        "Abohar", "Bathinda", "Ludhiana", "Amritsar", "Jalandhar", "Patiala",
        "Hoshiarpur", "Firozpur", "Sangrur", "Moga", "Pathankot", "Gurdaspur"
    ),
    "Haryana" to listOf(
        "Yamunanagar", "Sirsa", "Karnal", "Hisar", "Ambala", "Rohtak",
        "Panipat", "Sonipat", "Gurugram", "Faridabad", "Kurukshetra", "Fatehabad"
    ),
    "Chhattisgarh" to listOf(
        "Raipur", "Bilaspur", "Durg", "Rajnandgaon", "Bastar (Jagdalpur)", "Korba", "Raigarh", "Dhamtari"
    ),
    "Jharkhand" to listOf(
        "Ranchi", "Jamshedpur (East Singhbhum)", "Dhanbad", "Bokaro", "Hazaribagh", "Deoghar", "Dumka"
    ),
    "Himachal Pradesh" to listOf(
        "Shimla", "Kangra (Dharamshala)", "Mandi", "Solan", "Kullu", "Una", "Chamba", "Hamirpur"
    ),
    "Uttarakhand" to listOf(
        "Dehradun", "Haridwar", "Nainital", "Udham Singh Nagar", "Almora", "Pauri Garhwal"
    ),
    "Goa" to listOf(
        "North Goa (Panaji)", "South Goa (Margao)"
    ),
    "Tripura" to listOf(
        "West Tripura (Agartala)", "South Tripura", "Gomati", "Dhalai", "North Tripura"
    ),
    "Meghalaya" to listOf(
        "East Khasi Hills (Shillong)", "West Garo Hills (Tura)", "Ri Bhoi", "West Khasi Hills"
    ),
    "Manipur" to listOf(
        "Imphal East", "Imphal West", "Bishnupur", "Churachandpur", "Thoubal"
    ),
    "Mizoram" to listOf(
        "Aizawl", "Lunglei", "Champhai", "Kolasib", "Serchhip"
    ),
    "Nagaland" to listOf(
        "Kohima", "Dimapur", "Mokokchung", "Tuensang", "Wokha"
    ),
    "Arunachal Pradesh" to listOf(
        "Papum Pare (Itanagar)", "Changlang", "West Kameng", "East Siang (Pasighat)"
    ),
    "Sikkim" to listOf(
        "East Sikkim (Gangtok)", "West Sikkim (Gyalshing)", "South Sikkim (Namchi)", "North Sikkim (Mangan)"
    ),
    "Delhi NCR" to listOf(
        "New Delhi", "North Delhi", "South Delhi", "West Delhi", "East Delhi", "Central Delhi"
    ),
    "Jammu & Kashmir" to listOf(
        "Srinagar", "Jammu", "Anantnag", "Baramulla", "Udhampur", "Kathua", "Pulwama"
    ),
    "Ladakh" to listOf(
        "Leh", "Kargil"
    ),
    "Puducherry" to listOf(
        "Puducherry", "Karaikal", "Mahe", "Yanam"
    )
)

private val PROFILE_BANANA_VARIETIES = listOf(
    "Grand Naine (G9)", "Robusta (Harichhal)", "Nendran (Ethakkaya)",
    "Red Banana (Seevazhai)", "Poovan (Mysore)", "Rasthali (Silk)",
    "Yelakki (Yelakkibale)", "Monthan (Raw Banana)", "Karpuravalli",
    "Pachanadan", "Sirumalai Hill Banana", "Giant Governor",
    "Ney Poovan", "Matti Banana", "Champa Banana", "Srimanti",
    "Kanthali", "Dwarf Cavendish", "Malbhog", "Grand Naine Class A+",
    "Virupakshi", "Kamalapur Red Banana", "Nanjanagud Rasabale", "Chengalikodan Nendran"
)

private val PROFILE_SOIL_TYPES = listOf(
    "Red Loamy Soil", "Clay Loam (High Retention)", "Sandy Loam (Optimal Drainage)",
    "Alluvial Soil (River Basin)", "Black Cotton Soil (Regur)", "Red Laterite Soil"
)

private val PROFILE_IRRIGATION_TYPES = listOf(
    "Automated Precision Drip", "Canal Gravity Flow",
    "Solar Borewell Pump", "Overhead Micro-Sprinkler"
)

private val PROFILE_GI_TAGS = listOf(
    "Sirumalai Hill GI Tag Certified", "Virupakshi (Kodaikanal Hill) GI Tag",
    "Kamalapur Red GI Tag", "Nanjanagud Rasabale GI Tag",
    "Chengalikodan Nendran GI Tag", "Commercial Non-GI Grade"
)

private val PROFILE_ORGANIC_CERTS = listOf(
    "APEDA Certified Organic Producer", "Export Class A+ Standard",
    "Zero Budget Natural Farming (ZBNF)", "Global GAP Certified"
)

private val PROFILE_PACKAGING_STANDARDS = listOf(
    "Export Corrugated Cartons (13.5 Kg)", "Returnable Plastic Crates (20 Kg)", "Raw Bunch Loose Loading"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val user by viewModel.currentUser.collectAsState()
    val allB2COrders by viewModel.b2cOrders.collectAsState()
    val tradeContracts by viewModel.tradeContracts.collectAsState()

    // 4 Core Studio Tabs: 0=Personal, 1=Land, 2=Escrow, 3=Alerts
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("👨‍🌾 Personal", "🌾 Land", "💳 Escrow", "🔔 Alerts")

    // Form states synced with user
    var name by remember(user) { mutableStateOf(user.name) }
    var userRole by remember(user) { mutableStateOf(user.role.ifBlank { PROFILE_USER_ROLES[0] }) }
    var selectedCountryCode by remember { mutableStateOf("🇮🇳 +91") }
    var phone by remember(user) { mutableStateOf(user.phone) }
    
    // State & District state
    val defaultStateName = if (INDIA_STATE_DISTRICT_MAP.keys.any { user.state.contains(it, true) }) {
        INDIA_STATE_DISTRICT_MAP.keys.first { user.state.contains(it, true) }
    } else "Tamil Nadu"
    var state by remember(user) { mutableStateOf(defaultStateName) }

    val currentDistricts = INDIA_STATE_DISTRICT_MAP[state] ?: listOf("Trichy (Tiruchirappalli)", "Madurai", "Salem")
    var district by remember(user, state) {
        val initialDist = currentDistricts.firstOrNull { user.district.contains(it, true) } ?: currentDistricts.firstOrNull() ?: "Trichy (Tiruchirappalli)"
        mutableStateOf(initialDist)
    }

    var farmSize by remember(user) { mutableStateOf(user.farmSize.ifBlank { "12.5" }) }
    var primaryVariety by remember(user) { mutableStateOf(user.primaryVariety.ifBlank { PROFILE_BANANA_VARIETIES[0] }) }
    var soilType by remember(user) { mutableStateOf(user.soilType.ifBlank { PROFILE_SOIL_TYPES[0] }) }
    var irrigationType by remember(user) { mutableStateOf(user.irrigationType.ifBlank { PROFILE_IRRIGATION_TYPES[0] }) }
    var plantingDate by remember(user) { mutableStateOf(user.plantingDate.ifBlank { "2025-10-15" }) }
    var harvestDate by remember(user) { mutableStateOf(user.harvestDate.ifBlank { "2026-08-01" }) }

    var upi by remember(user) { mutableStateOf(user.upi.ifBlank { "ramu.farmer@upi" }) }
    var bankAcc by remember(user) { mutableStateOf(user.bankAcc.ifBlank { "918237465012" }) }
    var ifscCode by remember(user) { mutableStateOf(user.ifscCode.ifBlank { "SBIN0004812" }) }
    var bankName by remember(user) { mutableStateOf(user.bankName.ifBlank { "State Bank of India - Trichy Main" }) }

    var giTag by remember(user) { mutableStateOf(user.giTag.ifBlank { PROFILE_GI_TAGS[0] }) }
    var organicCert by remember(user) { mutableStateOf(user.organicCert.ifBlank { PROFILE_ORGANIC_CERTS[0] }) }
    var fssai by remember(user) { mutableStateOf(user.fssai.ifBlank { "10020042000123" }) }
    var packagingStandard by remember(user) { mutableStateOf(user.packagingStandard.ifBlank { PROFILE_PACKAGING_STANDARDS[0] }) }

    var smsAlerts by remember(user) { mutableStateOf(user.smsAlerts) }
    var buyerAlerts by remember(user) { mutableStateOf(user.buyerAlerts) }
    var escrowAlerts by remember(user) { mutableStateOf(user.escrowAlerts) }

    // Dropdown Dialog state helpers
    var showRolePicker by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showStatePicker by remember { mutableStateOf(false) }
    var showDistrictPicker by remember { mutableStateOf(false) }
    var showVarietyPicker by remember { mutableStateOf(false) }
    var showSoilPicker by remember { mutableStateOf(false) }
    var showIrrigationPicker by remember { mutableStateOf(false) }
    var showGiPicker by remember { mutableStateOf(false) }
    var showOrganicPicker by remember { mutableStateOf(false) }
    var showPackagingPicker by remember { mutableStateOf(false) }

    // Dialog state
    var showSavedModal by remember { mutableStateOf(false) }
    var showAgriPassModal by remember { mutableStateOf(false) }

    // Filter user's activity safely (avoid empty string matching every item)
    val myOrders = allB2COrders.filter {
        (user.email.isNotBlank() && it.userEmail.equals(user.email, ignoreCase = true)) ||
        (user.name.isNotBlank() && it.contactName.contains(user.name, ignoreCase = true)) ||
        (user.phone.isNotBlank() && it.phone.contains(user.phone))
    }
    val myContracts = tradeContracts.filter {
        (
            (user.email.isNotBlank() && it.userId.equals(user.email, ignoreCase = true)) ||
            (user.name.isNotBlank() && it.counterparty.contains(user.name, ignoreCase = true)) ||
            (user.phone.isNotBlank() && it.counterparty.contains(user.phone)) ||
            user.role == "Admin"
        ) && !it.status.contains("CANCELLED")
    }
    val completedDeals = myContracts.filter {
        it.status.contains("COMPLETED") || it.status.contains("DISBURSED") || it.status.contains("SETTLED")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🧑‍🌾 Farmer Profile & Settings",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 10.dp, end = 6.dp)) {
                        com.example.microsunmanagement.ui.components.HubBackButton(
                            onClick = { onNavigate(com.example.microsunmanagement.navigation.Routes.MAIN_HUB) },
                            size = 38.dp
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Logout",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1B5E20),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Full-screen background image matching web app (bg.png)
            androidx.compose.foundation.Image(
                painter = painterResource(id = R.drawable.bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Semi-transparent overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A).copy(alpha = 0.55f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ==========================================
                // 1. HERO PROFILE AVATAR & IDENTITY BADGE
                // ==========================================
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, Color(0xFF2E7D32).copy(alpha = 0.6f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 3D Farmer Avatar with Camera Badge
                        Box(contentAlignment = Alignment.BottomEnd) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(id = R.drawable.img_3d_farmer),
                                contentDescription = "Profile Photo",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDCFCE7)),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF16A34A),
                                border = BorderStroke(2.dp, Color.White),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("📷", fontSize = 9.sp)
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.ifBlank { "Ramu" },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF0F172A),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🌾 ${userRole.substringBefore("(").trim()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF15803D)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF16A34A).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "TIER-1",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF16A34A),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "📍 $state • 📏 $farmSize Ac",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF475569),
                                maxLines = 1
                            )
                        }

                        // Agri-Pass Action Button
                        Button(
                            onClick = { showAgriPassModal = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text("📄 PASS", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color.White)
                        }
                    }
                }

                // ==========================================
                // 2. TOP 4 HERO GLASS STAT CARDS
                // ==========================================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroStatCard(
                        modifier = Modifier.weight(1f),
                        value = user.farmerId.ifBlank { "IND-TN-98421" },
                        label = "FARMER ID",
                        accentColor = Color(0xFF16A34A)
                    )
                    HeroStatCard(
                        modifier = Modifier.weight(1f),
                        value = "$farmSize Ac",
                        label = "PLANTATION",
                        accentColor = Color(0xFF0284C7)
                    )
                    HeroStatCard(
                        modifier = Modifier.weight(1f),
                        value = "4.9 ⭐",
                        label = "ESCROW",
                        accentColor = Color(0xFFD97706)
                    )
                    HeroStatCard(
                        modifier = Modifier.weight(1f),
                        value = "Active '26",
                        label = "INSURANCE",
                        accentColor = Color(0xFF7C3AED)
                    )
                }

                // ==========================================
                // 3. 5-TAB STUDIO NAVIGATION PILL BAR
                // ==========================================
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White.copy(alpha = 0.92f),
                    contentColor = Color(0xFF16A34A),
                    edgePadding = 6.dp,
                    indicator = {},
                    divider = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .padding(bottom = 12.dp)
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFF16A34A) else Color.Transparent,
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .clickable { selectedTab = index }
                        ) {
                            Text(
                                text = title,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
                                color = if (isSelected) Color.White else Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // ==========================================
                // 4. TAB CONTENT CONTAINER (White-Glass Studio Card)
                // ==========================================
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        when (selectedTab) {
                            0 -> {
                                // TAB 1: Personal & Contact
                                SectionHeader("👨‍🌾 PERSONAL & ENTERPRISE CREDENTIALS")

                                ProfileInputField(
                                    label = "👤 FULL NAME / ENTERPRISE TITLE",
                                    value = name,
                                    onValueChange = { name = it },
                                    placeholder = "e.g. Ramu"
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                ProfilePickerField(
                                    label = "🌾 ROLE / ENTITY CATEGORY",
                                    value = userRole,
                                    onClick = { showRolePicker = true }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text("📱 MOBILE NUMBER & COUNTRY CODE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155), fontFamily = FontFamily.SansSerif)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFF1F5F9),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .width(90.dp)
                                            .height(52.dp)
                                            .clickable { showCountryPicker = true }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(selectedCountryCode, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF0F172A))
                                        }
                                    }
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        placeholder = { Text("9842109876", fontSize = 13.sp, color = Color.Gray, fontFamily = FontFamily.SansSerif) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = profileTextFieldColors()
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                ProfilePickerField(
                                    label = "📍 FARM LOCATION STATE (30+ STATES & UTS)",
                                    value = state,
                                    onClick = { showStatePicker = true }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                ProfilePickerField(
                                    label = "🗺️ DISTRICT & TEHSIL / MANDAL",
                                    value = district,
                                    onClick = { showDistrictPicker = true }
                                )
                            }

                            1 -> {
                                // TAB 2: Land & Plantation
                                SectionHeader("🌾 LAND RECORDS & CROP SPECIFICATIONS")

                                ProfileInputField(
                                    label = "📏 FARM PLANTATION SIZE (ACRES)",
                                    value = farmSize,
                                    onValueChange = { farmSize = it },
                                    placeholder = "e.g. 12.5"
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                ProfilePickerField(
                                    label = "🍌 PRIMARY BANANA VARIETY (24 VARIETIES)",
                                    value = primaryVariety,
                                    onClick = { showVarietyPicker = true }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProfilePickerField(
                                        modifier = Modifier.weight(1f),
                                        label = "🪴 SOIL TYPE",
                                        value = soilType,
                                        onClick = { showSoilPicker = true }
                                    )
                                    ProfilePickerField(
                                        modifier = Modifier.weight(1f),
                                        label = "💧 IRRIGATION",
                                        value = irrigationType,
                                        onClick = { showIrrigationPicker = true }
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProfileInputField(
                                        modifier = Modifier.weight(1f),
                                        label = "📅 PLANTING DATE",
                                        value = plantingDate,
                                        onValueChange = { plantingDate = it },
                                        placeholder = "YYYY-MM-DD"
                                    )
                                    ProfileInputField(
                                        modifier = Modifier.weight(1f),
                                        label = "🔮 HARVEST READINESS",
                                        value = harvestDate,
                                        onValueChange = { harvestDate = it },
                                        placeholder = "YYYY-MM-DD"
                                    )
                                }
                            }

                            2 -> {
                                // TAB 3: Escrow & Bank Payout
                                SectionHeader("💳 ESCROW & DIRECT BANK PAYOUT HUB")

                                ProfileInputField(
                                    label = "⚡ DIRECT UPI ID (FOR INSTANT P2P TRANSFERS)",
                                    value = upi,
                                    onValueChange = { upi = it },
                                    placeholder = "e.g. ramu.farmer@upi"
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                ProfileInputField(
                                    label = "🏦 BANK ACCOUNT NUMBER",
                                    value = bankAcc,
                                    onValueChange = { bankAcc = it },
                                    placeholder = "e.g. 918237465012"
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProfileInputField(
                                        modifier = Modifier.weight(1f),
                                        label = "🏛️ BANK IFSC CODE",
                                        value = ifscCode,
                                        onValueChange = { ifscCode = it },
                                        placeholder = "SBIN0004812"
                                    )
                                    ProfileInputField(
                                        modifier = Modifier.weight(1.3f),
                                        label = "🏬 BANK & BRANCH NAME",
                                        value = bankName,
                                        onValueChange = { bankName = it },
                                        placeholder = "SBI Trichy Main"
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF0FDF4),
                                    border = BorderStroke(1.5.dp, Color(0xFF16A34A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("🔒", fontSize = 22.sp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Escrow Direct Payout: ACTIVE",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF15803D)
                                            )
                                            Text(
                                                text = "100% Funds Protected by RBI Compliant Escrow Partner Gateway",
                                                fontSize = 9.5.sp,
                                                fontFamily = FontFamily.SansSerif,
                                                color = Color(0xFF475569)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF16A34A)
                                        ) {
                                            Text(
                                                text = "TIER-1",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            3 -> {
                                // TAB 4: Alerts & SMS Intel
                                SectionHeader("🔔 REAL-TIME SMS & APP INTEL ALERTS")

                                AlertToggleRow(
                                    title = "⚡ Live SMS & WhatsApp Advisories",
                                    subtitle = "Instant weather warnings, pest attacks & harvest guidance",
                                    checked = smsAlerts,
                                    onCheckedChange = { smsAlerts = it }
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE2E8F0))

                                AlertToggleRow(
                                    title = "🛒 Direct Buyer Requirement Alerts",
                                    subtitle = "Real-time alerts when exporters or bulk buyers post orders",
                                    checked = buyerAlerts,
                                    onCheckedChange = { buyerAlerts = it }
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE2E8F0))

                                AlertToggleRow(
                                    title = "💳 Escrow Payout & Payment Notifications",
                                    subtitle = "Instant confirmations on deal deposits and bank disbursements",
                                    checked = escrowAlerts,
                                    onCheckedChange = { escrowAlerts = it }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Single Full-Width Save Profile Button (No reset button)
                        Button(
                            onClick = {
                                val updated = user.copy(
                                    name = name,
                                    phone = phone,
                                    farmSize = farmSize,
                                    soilType = soilType,
                                    upi = upi,
                                    state = state,
                                    district = district,
                                    role = userRole,
                                    primaryVariety = primaryVariety,
                                    irrigationType = irrigationType,
                                    plantingDate = plantingDate,
                                    harvestDate = harvestDate,
                                    bankAcc = bankAcc,
                                    ifscCode = ifscCode,
                                    bankName = bankName,
                                    giTag = giTag,
                                    organicCert = organicCert,
                                    fssai = fssai,
                                    packagingStandard = packagingStandard,
                                    smsAlerts = smsAlerts,
                                    buyerAlerts = buyerAlerts,
                                    escrowAlerts = escrowAlerts
                                )
                                viewModel.updateFullUserProfile(updated)
                                showSavedModal = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("💾 SAVE MASTER PROFILE", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color.White)
                        }
                    }
                }

                // ==========================================
                // 5. REAL-TIME ACCOUNT ACTIVITY & DEALS (Polished White Glass Card)
                // ==========================================
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("📊", fontSize = 16.sp)
                                Text(
                                    text = "LIVE ACCOUNT ACTIVITY",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF15803D)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF16A34A).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${myOrders.size + myContracts.size} ACTIVE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 1. My Active B2C Listings
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("📦", fontSize = 13.sp)
                                        Text("Active B2C Produce Listings", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontFamily = FontFamily.SansSerif)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF0284C7).copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "${myOrders.size} Live",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0284C7),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (myOrders.isEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("No active B2C harvest orders posted yet.", fontSize = 10.5.sp, color = Color.Gray, fontFamily = FontFamily.SansSerif)
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    myOrders.forEach { ord ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(ord.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontFamily = FontFamily.SansSerif)
                                                    Text("🍌 ${ord.requiredVariety} • ${ord.minQty} • ₹${ord.offeredPriceTon.toInt()}/Ton", fontSize = 10.sp, color = Color(0xFF15803D), fontFamily = FontFamily.SansSerif)
                                                    Text("📍 ${ord.location}", fontSize = 9.5.sp, color = Color(0xFF64748B), fontFamily = FontFamily.SansSerif)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        viewModel.deleteB2COrder(ord.id)
                                                        Toast.makeText(context, "Listing deleted", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Executed & Active Trade Contracts with Completion Confirmation
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("🤝", fontSize = 13.sp)
                                        Text("Escrow Trade Contracts", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontFamily = FontFamily.SansSerif)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF16A34A).copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "${completedDeals.size} Done",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF15803D),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (myContracts.isEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("No trade contracts or inquiries yet.", fontSize = 10.5.sp, color = Color.Gray, fontFamily = FontFamily.SansSerif)
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    myContracts.forEach { tc ->
                                        val isCompleted = tc.status.contains("COMPLETED") || tc.status.contains("DISBURSED") || tc.status.contains("SETTLED")
                                        val isCancelled = tc.status.contains("CANCELLED")
                                        val isPending = !isCompleted && !isCancelled

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, if (isCompleted) Color(0xFF10B981) else if (isCancelled) Color(0xFFEF4444) else Color(0xFFF59E0B)),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(tc.contractId, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7), fontFamily = FontFamily.SansSerif)
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = if (isCompleted) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                                                        ) {
                                                            Text(
                                                                text = if (isCompleted) "✅ COMPLETED" else "⏳ PENDING DEAL",
                                                                fontSize = 8.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                fontFamily = FontFamily.SansSerif,
                                                                color = if (isCompleted) Color(0xFF15803D) else Color(0xFFD97706),
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        if (isCompleted) {
                                                            IconButton(
                                                                onClick = {
                                                                    viewModel.adminDeleteContract(tc.contractId)
                                                                    Toast.makeText(context, "Contract removed from activity", Toast.LENGTH_SHORT).show()
                                                                },
                                                                modifier = Modifier.size(24.dp)
                                                            ) {
                                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
                                                            }
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text("🏢 Trader: ${tc.counterparty}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontFamily = FontFamily.SansSerif)
                                                Text("🍌 ${tc.varietyName} • ${tc.volume} • ${tc.agreedPrice}", fontSize = 10.sp, color = Color(0xFF475569), fontFamily = FontFamily.SansSerif)
                                                Text("💵 Escrow Value: ${tc.totalEscrow}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), fontFamily = FontFamily.SansSerif)

                                                if (isPending) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color(0xFFFEFCE8),
                                                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(modifier = Modifier.padding(8.dp)) {
                                                            Text(
                                                                text = "❓ Finalized this deal with ${tc.counterparty}?",
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                fontFamily = FontFamily.SansSerif,
                                                                color = Color(0xFF92400E)
                                                            )
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Button(
                                                                    onClick = {
                                                                        viewModel.userConfirmDeal(tc.contractId, true)
                                                                        Toast.makeText(context, "✅ Deal confirmed & marked completed!", Toast.LENGTH_SHORT).show()
                                                                    },
                                                                    modifier = Modifier.weight(1f).height(32.dp),
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                                                    contentPadding = PaddingValues(0.dp)
                                                                ) {
                                                                    Text("✅ YES, COMPLETED", fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color.White)
                                                                }
                                                                OutlinedButton(
                                                                    onClick = {
                                                                        viewModel.userConfirmDeal(tc.contractId, false)
                                                                        Toast.makeText(context, "Trade contract cancelled & removed", Toast.LENGTH_SHORT).show()
                                                                    },
                                                                    modifier = Modifier.weight(1f).height(32.dp),
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                                                    border = BorderStroke(1.dp, Color(0xFFEF4444)),
                                                                    contentPadding = PaddingValues(0.dp)
                                                                ) {
                                                                    Text("❌ CANCEL", fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFFEF4444))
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
                        }
                    }
                }

                // 6. Master Admin Control Center Button (if Admin)
                if (user.role == "Admin") {
                    Button(
                        onClick = { onNavigate(com.example.microsunmanagement.navigation.Routes.ADMIN_DASHBOARD) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                    ) {
                        Text("🛡️ OPEN MASTER ADMIN CONTROL CENTER", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color.Black)
                    }
                }

                // 7. Account Logout Button
                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LOGOUT ACCOUNT",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White
                    )
                }
            }
        }
    }

    // ==========================================
    // 6. DIALOGS & MODAL PICKERS
    // ==========================================

    // Success Confirmation Modal with Full Updated Details Summary
    if (showSavedModal) {
        Dialog(onDismissRequest = { showSavedModal = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF16A34A)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("✅", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Profile Updated & Synced Live!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = Color(0xFF15803D),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "All farm parameters & escrow accounts are active",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Updated Specs Summary Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AgriPassDetailRow("👤 Farmer Name:", name.ifBlank { "Ramu" }, isHighlight = true)
                            AgriPassDetailRow("🌾 Category:", userRole.substringBefore("(").trim())
                            AgriPassDetailRow("📱 Mobile:", "$selectedCountryCode $phone")
                            AgriPassDetailRow("📍 Location:", "$district, $state")
                            AgriPassDetailRow("📏 Plantation:", "$farmSize Acres")
                            AgriPassDetailRow("🍌 Variety:", primaryVariety)
                            AgriPassDetailRow("🪴 Soil & Water:", "$soilType • $irrigationType")
                            AgriPassDetailRow("⚡ Direct UPI:", upi, isHighlight = true)
                            AgriPassDetailRow("🏦 Bank Payout:", "$bankName (A/C: $bankAcc)")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showSavedModal = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                    ) {
                        Text("👍 OK, GOT IT", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color.White)
                    }
                }
            }
        }
    }

    // Official Digital Agri-Pass Passport Certificate Modal (Best UI & Design)
    if (showAgriPassModal) {
        Dialog(onDismissRequest = { showAgriPassModal = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF15803D)),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // 1. Top Government Emblem & Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🇮🇳", fontSize = 24.sp)
                            Column {
                                Text(
                                    text = "MICROSUN AGRI-PASS",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF14532D),
                                    maxLines = 1
                                )
                                Text(
                                    text = "Verified Producer Identity Credential",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF64748B),
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF16A34A),
                            modifier = Modifier.wrapContentSize()
                        ) {
                            Text(
                                text = "TIER-1",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Identity Passport Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Farmer Avatar & Name Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    androidx.compose.foundation.Image(
                                        painter = painterResource(id = R.drawable.img_3d_farmer),
                                        contentDescription = "Farmer Photo",
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFDCFCE7)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF16A34A),
                                        border = BorderStroke(1.5.dp, Color.White),
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("✓", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = name.ifBlank { "Ramu" },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF0F172A),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "UID: ${user.farmerId.ifBlank { "IND-TN-98421098" }}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF15803D),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Role: ${userRole.substringBefore("(").trim()}",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF475569),
                                        maxLines = 1
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 2.dp))

                            // Grid Matrix of Farm Credentials
                            AgriPassDetailRow("📱 Contact Phone:", "$selectedCountryCode $phone")
                            AgriPassDetailRow("📍 State:", state)
                            AgriPassDetailRow("🗺️ District / Mandal:", district)
                            AgriPassDetailRow("📏 Plantation Land:", "$farmSize Acres")
                            AgriPassDetailRow("🍌 Cultivar Variety:", primaryVariety)
                            AgriPassDetailRow("🪴 Soil Type:", soilType)
                            AgriPassDetailRow("💧 Irrigation Facility:", irrigationType)
                            AgriPassDetailRow("📅 Planting / Harvest:", "$plantingDate → $harvestDate")

                            HorizontalDivider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 2.dp))

                            // Escrow Direct Payout Strip
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF0FDF4),
                                border = BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("⚡ Verified Escrow Direct Payout", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), fontFamily = FontFamily.SansSerif)
                                    Text("💳 UPI: $upi", fontSize = 9.sp, color = Color(0xFF0F172A), fontFamily = FontFamily.SansSerif, maxLines = 1)
                                    Text("🏦 $bankName • A/C: $bankAcc", fontSize = 8.5.sp, color = Color(0xFF475569), fontFamily = FontFamily.SansSerif, maxLines = 1)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cryptographic Security Seal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🔒", fontSize = 12.sp)
                        Text(
                            text = "SHA-256 Digitally Signed by RBI Escrow Gateway",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF15803D)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                Toast.makeText(context, "🖨️ Digital Agri-Pass Ready to Export / Print", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                        ) {
                            Text("🖨️ PRINT / PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { showAgriPassModal = false },
                            modifier = Modifier
                                .weight(0.8f)
                                .height(38.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("CLOSE", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
                        }
                    }
                }
            }
        }
    }

    // Modal Pickers for Dropdowns
    if (showRolePicker) {
        SimpleListPickerModal(
            title = "👤 SELECT USER ROLE / ENTITY",
            options = PROFILE_USER_ROLES,
            selected = userRole,
            onSelect = { userRole = it; showRolePicker = false },
            onDismiss = { showRolePicker = false }
        )
    }

    if (showCountryPicker) {
        SimpleListPickerModal(
            title = "📱 SELECT COUNTRY CODE",
            options = PROFILE_COUNTRY_CODES,
            selected = selectedCountryCode,
            onSelect = { selectedCountryCode = it; showCountryPicker = false },
            onDismiss = { showCountryPicker = false }
        )
    }

    if (showStatePicker) {
        SimpleListPickerModal(
            title = "📍 SELECT FARM STATE (ALL INDIA)",
            options = INDIA_STATE_DISTRICT_MAP.keys.toList(),
            selected = state,
            onSelect = { selectedState ->
                state = selectedState
                val dists = INDIA_STATE_DISTRICT_MAP[selectedState] ?: emptyList()
                district = dists.firstOrNull() ?: "Central District"
                showStatePicker = false
            },
            onDismiss = { showStatePicker = false }
        )
    }

    if (showDistrictPicker) {
        SimpleListPickerModal(
            title = "🗺️ SELECT DISTRICT IN $state",
            options = INDIA_STATE_DISTRICT_MAP[state] ?: listOf("Central District"),
            selected = district,
            onSelect = { district = it; showDistrictPicker = false },
            onDismiss = { showDistrictPicker = false }
        )
    }

    if (showVarietyPicker) {
        SimpleListPickerModal(
            title = "🍌 SELECT PRIMARY BANANA VARIETY",
            options = PROFILE_BANANA_VARIETIES,
            selected = primaryVariety,
            onSelect = { primaryVariety = it; showVarietyPicker = false },
            onDismiss = { showVarietyPicker = false }
        )
    }

    if (showSoilPicker) {
        SimpleListPickerModal(
            title = "🪴 SELECT SOIL TYPE",
            options = PROFILE_SOIL_TYPES,
            selected = soilType,
            onSelect = { soilType = it; showSoilPicker = false },
            onDismiss = { showSoilPicker = false }
        )
    }

    if (showIrrigationPicker) {
        SimpleListPickerModal(
            title = "💧 SELECT IRRIGATION FACILITY",
            options = PROFILE_IRRIGATION_TYPES,
            selected = irrigationType,
            onSelect = { irrigationType = it; showIrrigationPicker = false },
            onDismiss = { showIrrigationPicker = false }
        )
    }

    if (showGiPicker) {
        SimpleListPickerModal(
            title = "🏷️ SELECT GI TAG STATUS",
            options = PROFILE_GI_TAGS,
            selected = giTag,
            onSelect = { giTag = it; showGiPicker = false },
            onDismiss = { showGiPicker = false }
        )
    }

    if (showOrganicPicker) {
        SimpleListPickerModal(
            title = "🌱 SELECT ORGANIC CERTIFICATION",
            options = PROFILE_ORGANIC_CERTS,
            selected = organicCert,
            onSelect = { organicCert = it; showOrganicPicker = false },
            onDismiss = { showOrganicPicker = false }
        )
    }

    if (showPackagingPicker) {
        SimpleListPickerModal(
            title = "📦 SELECT PACKAGING STANDARD",
            options = PROFILE_PACKAGING_STANDARDS,
            selected = packagingStandard,
            onSelect = { packagingStandard = it; showPackagingPicker = false },
            onDismiss = { showPackagingPicker = false }
        )
    }
}

// ==========================================
// REUSABLE HELPER UI COMPONENTS
// ==========================================

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif,
        color = Color(0xFF15803D),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun HeroStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.95f),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = accentColor, maxLines = 1)
            Text(label, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B), maxLines = 1)
        }
    }
}

@Composable
private fun ProfileInputField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column(modifier = modifier) {
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155), fontFamily = FontFamily.SansSerif)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 12.sp, color = Color.Gray, fontFamily = FontFamily.SansSerif) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = profileTextFieldColors()
        )
    }
}

@Composable
private fun ProfilePickerField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155),
            fontFamily = FontFamily.SansSerif,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable { onClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AlertToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF0F172A))
            Text(subtitle, fontSize = 9.5.sp, fontFamily = FontFamily.SansSerif, color = Color(0xFF64748B))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF16A34A),
                uncheckedThumbColor = Color(0xFF94A3B8),
                uncheckedTrackColor = Color(0xFFE2E8F0)
            )
        )
    }
}

@Composable
private fun AgriPassDetailRow(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.SansSerif,
            color = Color(0xFF475569),
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            color = if (isHighlight) Color(0xFF15803D) else Color(0xFF0F172A),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1
        )
    }
}

@Composable
private fun SimpleListPickerModal(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredOptions = remember(searchQuery, options) {
        if (searchQuery.isBlank()) options
        else options.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color(0xFF16A34A)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxHeight(0.75f)
            ) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color(0xFF15803D),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (options.size > 8) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("🔍 Search option...", fontSize = 11.sp, fontFamily = FontFamily.SansSerif) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = profileTextFieldColors()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    filteredOptions.forEach { opt ->
                        val isSelected = opt.equals(selected, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFDCFCE7) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFF16A34A) else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(opt) }
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = FontFamily.SansSerif,
                                    color = if (isSelected) Color(0xFF15803D) else Color(0xFF1E293B)
                                )
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("CANCEL", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
                }
            }
        }
    }
}

@Composable
private fun profileTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF16A34A),
    unfocusedBorderColor = Color(0xFFCBD5E1),
    focusedTextColor = Color(0xFF0F172A),
    unfocusedTextColor = Color(0xFF0F172A),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color(0xFFF8FAFC)
)
