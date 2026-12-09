package com.example.microsunmanagement.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.model.B2CPlatformOrder
import com.example.microsunmanagement.model.CultivarFloorRate
import com.example.microsunmanagement.model.Equipment
import com.example.microsunmanagement.model.ManpowerCrew
import com.example.microsunmanagement.model.TradeContractRecord
import com.example.microsunmanagement.model.User
import com.example.microsunmanagement.ui.theme.AppFontFamily
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.adminUsersList.collectAsState()
    val allB2COrders by viewModel.b2cOrders.collectAsState()
    val allEquipment by viewModel.equipmentList.collectAsState()
    val allWorkers by viewModel.workersList.collectAsState()
    val allContracts by viewModel.tradeContracts.collectAsState()
    val platformAdvisory by viewModel.platformAdvisory.collectAsState()

    var selectedAdminTab by remember { mutableStateOf("USERS") } // "USERS", "B2C_ORDERS", "EQUIPMENT", "WORKERS", "MSP", "CONTRACTS"
    var userSearchQuery by remember { mutableStateOf("") }
    var expandedUserEmail by remember { mutableStateOf<String?>(null) }

    // Dialog States
    var showEditUserDialog by remember { mutableStateOf<User?>(null) }
    var showAddUserDialog by remember { mutableStateOf(false) }
    var showEditAdvisoryDialog by remember { mutableStateOf(false) }
    var showAddEquipmentDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showEditRateDialog by remember { mutableStateOf<CultivarFloorRate?>(null) }
    var showAddEscrowDialog by remember { mutableStateOf(false) }

    var mspSearchQuery by remember { mutableStateOf("") }
    var mspCategoryFilter by remember { mutableStateOf("ALL") }

    val all24CultivarsState = remember {
        mutableStateListOf(
            CultivarFloorRate("Grand Naine (G9)", "AAA Cavendish", "Commercial Dessert", "₹38.50 / Kg", "₹35 - ₹44 / Kg", "Maharashtra, Gujarat, TN, AP"),
            CultivarFloorRate("Robusta / Harichhal", "AAA Semi-Tall", "Commercial Dessert", "₹32.00 / Kg", "₹28 - ₹36 / Kg", "Tamil Nadu, Karnataka, Maharashtra"),
            CultivarFloorRate("Dwarf Cavendish / Basrai", "AAA Dwarf", "Commercial Dessert", "₹30.00 / Kg", "₹26 - ₹34 / Kg", "Maharashtra, Gujarat, Bihar"),
            CultivarFloorRate("Rasthali / Silk / Malbhog", "AAB Dessert", "Commercial Dessert", "₹75.00 / Kg", "₹70 - ₹85 / Kg", "Tamil Nadu, Kerala, Bihar, WB"),
            CultivarFloorRate("Poovan / Mysore / Champa", "AAB Mysore", "Commercial Dessert", "₹42.00 / Kg", "₹38 - ₹48 / Kg", "Tamil Nadu, Kerala, Andhra Pradesh"),
            CultivarFloorRate("Yelakki / Ney Poovan", "AB Diploid", "Commercial Dessert", "₹85.00 / Kg", "₹78 - ₹95 / Kg", "Karnataka, Tamil Nadu, Kerala"),
            CultivarFloorRate("Safed Velchi", "AB Ney Poovan", "Commercial Dessert", "₹65.00 / Kg", "₹60 - ₹72 / Kg", "Maharashtra, Gujarat"),
            CultivarFloorRate("Karpooravalli / Kanthali", "ABB Pisang Awak", "Commercial Dessert", "₹36.00 / Kg", "₹32 - ₹42 / Kg", "Tamil Nadu, Kerala, Andhra Pradesh"),
            CultivarFloorRate("Njalipoovan", "AB Indigenous", "Commercial Dessert", "₹70.00 / Kg", "₹65 - ₹78 / Kg", "Kerala, Tamil Nadu"),
            CultivarFloorRate("Nendran (Kerala Chips Grade)", "AAB Plantain", "Processing & Cooking", "₹68.00 / Kg", "₹62 - ₹78 / Kg", "Kerala, Tamil Nadu"),
            CultivarFloorRate("Monthan / Kanchkela", "ABB Culinary", "Processing & Cooking", "₹28.00 / Kg", "₹24 - ₹32 / Kg", "Tamil Nadu, Andhra Pradesh, WB"),
            CultivarFloorRate("Kaveri Saba", "ABB Dual Purpose", "Processing & Cooking", "₹34.00 / Kg", "₹30 - ₹38 / Kg", "NRCB Elite, Southern States"),
            CultivarFloorRate("Borkal Baista", "ABB Cooking", "Processing & Cooking", "₹32.00 / Kg", "₹28 - ₹36 / Kg", "Assam, North-East India"),
            CultivarFloorRate("Red Banana / Sevvazhai", "AAA Red", "Premium & Medicinal", "₹95.00 / Kg", "₹88 - ₹115 / Kg", "Tamil Nadu, Kerala"),
            CultivarFloorRate("Matti Banana (GI Tag)", "AA Baby Scented", "Premium & Medicinal", "₹90.00 / Kg", "₹85 - ₹105 / Kg", "Kanyakumari GI, Tamil Nadu"),
            CultivarFloorRate("Semmatti / Red Matti", "AA Rare Medicinal", "Premium & Medicinal", "₹110.00 / Kg", "₹100 - ₹130 / Kg", "South Tamil Nadu, Kerala"),
            CultivarFloorRate("Bhatmanohar", "AAB Scented", "Premium & Medicinal", "₹48.00 / Kg", "₹44 - ₹55 / Kg", "North-East, West Bengal"),
            CultivarFloorRate("Kaveri Haritha (NRCB)", "AAA High Yield", "ICAR-NRCB Elite", "₹40.00 / Kg", "₹36 - ₹45 / Kg", "National Release"),
            CultivarFloorRate("Kaveri Sugantham (NRCB)", "AB Fragrant", "ICAR-NRCB Elite", "₹60.00 / Kg", "₹55 - ₹68 / Kg", "National Release"),
            CultivarFloorRate("Kaveri Poovan (NRCB)", "AAB Virus Tolerant", "ICAR-NRCB Elite", "₹45.00 / Kg", "₹40 - ₹50 / Kg", "National Release"),
            CultivarFloorRate("Kaveri Kanchan (NRCB)", "AAB High TSS", "ICAR-NRCB Elite", "₹50.00 / Kg", "₹46 - ₹56 / Kg", "National Release"),
            CultivarFloorRate("Kaveri Kanya (NRCB)", "AAA Export Quality", "ICAR-NRCB Elite", "₹42.00 / Kg", "₹38 - ₹48 / Kg", "National Release"),
            CultivarFloorRate("Udhayam (NRCB)", "AAB High Density", "ICAR-NRCB Elite", "₹35.00 / Kg", "₹30 - ₹40 / Kg", "Tamil Nadu, Maharashtra"),
            CultivarFloorRate("NRCB Selection 19", "AAA Semi-Dwarf", "ICAR-NRCB Elite", "₹38.00 / Kg", "₹34 - ₹42 / Kg", "National Release")
        )
    }

    LaunchedEffect(Unit) {
        viewModel.loadAllUsersForAdmin()
    }

    val filteredUsers = remember(allUsers, userSearchQuery) {
        if (userSearchQuery.isBlank()) {
            allUsers
        } else {
            allUsers.filter {
                it.name.contains(userSearchQuery, ignoreCase = true) ||
                it.phone.contains(userSearchQuery) ||
                it.email.contains(userSearchQuery, ignoreCase = true) ||
                it.state.contains(userSearchQuery, ignoreCase = true) ||
                it.role.contains(userSearchQuery, ignoreCase = true)
            }
        }
    }

    val filteredCultivars = remember(mspSearchQuery, mspCategoryFilter, all24CultivarsState.size) {
        all24CultivarsState.filter { item ->
            val matchesSearch = mspSearchQuery.isBlank() ||
                item.name.contains(mspSearchQuery, ignoreCase = true) ||
                item.scientificGroup.contains(mspSearchQuery, ignoreCase = true) ||
                item.majorStates.contains(mspSearchQuery, ignoreCase = true) ||
                item.category.contains(mspSearchQuery, ignoreCase = true)
            val matchesCat = (mspCategoryFilter == "ALL") || (item.category == mspCategoryFilter)
            matchesSearch && matchesCat
        }
    }

    val adminFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFFF8FAFC),
        unfocusedContainerColor = Color(0xFFF8FAFC),
        focusedBorderColor = Color(0xFF16A34A),
        unfocusedBorderColor = Color(0xFFCBD5E1),
        focusedTextColor = Color(0xFF0F172A),
        unfocusedTextColor = Color(0xFF0F172A),
        focusedLabelColor = Color(0xFF16A34A),
        unfocusedLabelColor = Color(0xFF64748B)
    )

    Box(modifier = Modifier.fillMaxSize()) {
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
            // ==========================================
            // TOP ADMIN BAR
            // ==========================================
            Surface(
                shape = RoundedCornerShape(0.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.96f),
                border = BorderStroke(1.dp, Color(0xFF1E293B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🛡️ ", fontSize = 14.sp)
                            Text(
                                text = "MASTER ADMIN CONTROL",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = AppFontFamily,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "🟢 Realtime Database Sync Active • Cloud Firestore",
                            fontSize = 9.5.sp,
                            fontFamily = AppFontFamily,
                            color = Color(0xFF4ADE80)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f))
                        ) {
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // ==========================================
            // EMERGENCY PLATFORM BROADCAST ADVISORY
            // ==========================================
            Surface(
                shape = RoundedCornerShape(0.dp),
                color = Color(0xFFB45309).copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📢 ", fontSize = 13.sp)
                        Text(
                            text = platformAdvisory,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.clickable { showEditAdvisoryDialog = true }
                    ) {
                        Text(
                            text = "✏️ Broadcast",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // ==========================================
            // SCROLLABLE ADMIN VIEW
            // ==========================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. EXECUTIVE KPI OVERVIEW GRID (Fixed "LIVE" wrap bug)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                        border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📊 NATIONAL REAL-TIME METRICS",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = AppFontFamily,
                                    color = Color(0xFF0F172A)
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Text(
                                        text = "● LIVE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF16A34A),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AdminKpiTile(
                                    label = "Registered\nUsers",
                                    value = "${allUsers.size}",
                                    icon = "👥",
                                    color = Color(0xFF2563EB),
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiTile(
                                    label = "Active B2C\nPostings",
                                    value = "${allB2COrders.size}",
                                    icon = "📦",
                                    color = Color(0xFF16A34A),
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiTile(
                                    label = "Machinery\nFleet",
                                    value = "${allEquipment.size}",
                                    icon = "🚜",
                                    color = Color(0xFFD97706),
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiTile(
                                    label = "Workers &\nCrews",
                                    value = "${allWorkers.size}",
                                    icon = "👥",
                                    color = Color(0xFF0284C7),
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiTile(
                                    label = "Escrow\nDeals",
                                    value = "${allContracts.size}",
                                    icon = "🤝",
                                    color = Color(0xFF7C3AED),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 2. ADMIN NAVIGATION TABS (Including Workers & Crews)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.94f)),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "USERS" to "👥 Users (${allUsers.size})",
                                "B2C_ORDERS" to "📦 B2C Orders (${allB2COrders.size})",
                                "EQUIPMENT" to "🚜 Machinery (${allEquipment.size})",
                                "WORKERS" to "👥 Workers & Crews (${allWorkers.size})",
                                "MSP" to "📈 Base Floor Rates",
                                "CONTRACTS" to "🤝 Escrow Deals (${allContracts.size})"
                            ).forEach { (tabKey, tabLabel) ->
                                val isSelected = (selectedAdminTab == tabKey)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0xFFF59E0B) else Color(0xFF1E293B),
                                    modifier = Modifier.clickable { selectedAdminTab = tabKey }
                                ) {
                                    Text(
                                        text = tabLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AppFontFamily,
                                        color = if (isSelected) Color(0xFF0F172A) else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 1: USERS & FARMERS DIRECTORY
                // ==========================================
                if (selectedAdminTab == "USERS") {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color(0xFF16A34A),
                                    modifier = Modifier.size(18.dp)
                                )
                                OutlinedTextField(
                                    value = userSearchQuery,
                                    onValueChange = { userSearchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = "Search name, phone, email, state, role...",
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    },
                                    trailingIcon = {
                                        if (userSearchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { userSearchQuery = "" },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "Clear",
                                                    tint = Color(0xFF64748B),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                Button(
                                    onClick = { showAddUserDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add",
                                        modifier = Modifier.size(14.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Add",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (filteredUsers.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🌱 No users registered yet", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("New users will appear here in real-time as they sign up or are added.", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                        }
                    }

                    items(filteredUsers) { person ->
                        val isExpanded = (expandedUserEmail == person.email)
                        val personB2COrders = allB2COrders.filter {
                            it.userEmail.equals(person.email, true) ||
                            it.contactName.contains(person.name, true) ||
                            it.phone.contains(person.phone)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = when {
                                                person.role.contains("Admin", true) -> Color(0xFFFEF3C7)
                                                person.role.contains("Buyer", true) -> Color(0xFFEFF6FF)
                                                else -> Color(0xFFE8F5E9)
                                            },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = when {
                                                        person.role.contains("Admin", true) -> "🛡️"
                                                        person.role.contains("Buyer", true) -> "🏢"
                                                        else -> "🌾"
                                                    },
                                                    fontSize = 18.sp
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = person.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = person.email,
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF64748B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when {
                                            person.role.contains("Admin", true) -> Color(0xFFFEF3C7)
                                            person.role.contains("Buyer", true) -> Color(0xFFDBEAFE)
                                            else -> Color(0xFFDCFCE7)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                person.role.contains("Admin", true) -> Color(0xFFFDE68A)
                                                person.role.contains("Buyer", true) -> Color(0xFF93C5FD)
                                                else -> Color(0xFF86EFAC)
                                            }
                                        )
                                    ) {
                                        Text(
                                            text = person.role,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                person.role.contains("Admin", true) -> Color(0xFFB45309)
                                                person.role.contains("Buyer", true) -> Color(0xFF1D4ED8)
                                                else -> Color(0xFF15803D)
                                            },
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1.3f).padding(end = 4.dp)) {
                                            Text("📍 Location", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                            Text(
                                                text = person.state,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Column(modifier = Modifier.weight(0.9f).padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("🚜 Farm Size", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                            Text(
                                                text = "${person.farmSize} Ac",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f).padding(start = 4.dp), horizontalAlignment = Alignment.End) {
                                            Text("🌱 Soil Class", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                            Text(
                                                text = person.soilType,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            expandedUserEmail = if (isExpanded) null else person.email
                                        }
                                    ) {
                                        Text(
                                            text = "📦 Orders (${personB2COrders.size}) ${if (isExpanded) "▲" else "▼"}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (personB2COrders.isNotEmpty()) Color(0xFF16A34A) else Color.Gray
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (person.phone.isNotEmpty()) {
                                            IconButton(
                                                onClick = {
                                                    try {
                                                        val clean = person.phone.replace("[^0-9+]".toRegex(), "")
                                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
                                                    } catch (_: Exception) {}
                                                },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                                            }
                                        }

                                        IconButton(
                                            onClick = { showEditUserDialog = person },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                                        }

                                        IconButton(
                                            onClick = { viewModel.adminDeleteUser(person.email) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    if (personB2COrders.isEmpty()) {
                                        Text("No active B2C postings for this user.", fontSize = 10.sp, color = Color.Gray)
                                    } else {
                                        personB2COrders.forEach { ord ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFF1F5F9),
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("🍌 ${ord.requiredVariety} • ${ord.minQty}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                                        Text("💰 ₹${ord.offeredPriceTon.toInt()}/Ton • ${ord.location}", fontSize = 9.sp, color = Color(0xFF475569))
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.deleteB2COrder(ord.id) },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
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

                // ==========================================
                // TAB 2: B2C PRODUCE ORDERS MODERATION
                // ==========================================
                if (selectedAdminTab == "B2C_ORDERS") {
                    items(allB2COrders) { ord ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            border = BorderStroke(1.2.dp, if (ord.isSellOffer) Color(0xFF16A34A) else Color(0xFF2563EB))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(ord.avatar, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(ord.name, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                            Text(ord.verifiedTag, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF1E293B)
                                    ) {
                                        Text(
                                            text = "₹${(ord.offeredPriceTon / 1000).toInt()}/Kg",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text("🍌 Variety: ${ord.requiredVariety} (${ord.grade})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text("📦 Volume: ${ord.minQty} • 📍 ${ord.location}", fontSize = 10.5.sp, color = Color(0xFF475569))
                                Text("👤 Contact: ${ord.contactName} (${ord.phone})", fontSize = 10.5.sp, color = Color(0xFF2563EB))

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { viewModel.adminVerifyB2COrder(ord.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("✅ Verify Order", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    OutlinedButton(
                                        onClick = { viewModel.deleteB2COrder(ord.id) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Remove", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 3: RENTROX MACHINERY FLEET CONTROL
                // ==========================================
                if (selectedAdminTab == "EQUIPMENT") {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🚜 Machinery & Implements Fleet", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Button(
                                onClick = { showAddEquipmentDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("+ Add Machine", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(allEquipment) { eq ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            border = BorderStroke(1.2.dp, Color(0xFFCBD5E1))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🚜 ${eq.name}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                    Text("Category: ${eq.category} • 📍 ${eq.location}", fontSize = 10.5.sp, color = Color.Gray)
                                    Text("Rate: ₹${eq.ratePerHour.toInt()}/hr • Phone: ${eq.ownerPhone}", fontSize = 10.5.sp, color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (eq.available) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                        modifier = Modifier.clickable { viewModel.adminToggleEquipmentStatus(eq.id) }
                                    ) {
                                        Text(
                                            text = if (eq.available) "🟢 AVAILABLE" else "🔴 ON HIRE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (eq.available) Color(0xFF15803D) else Color(0xFFB91C1C),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    IconButton(
                                        onClick = { viewModel.adminDeleteEquipment(eq.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 4: WORKERS & LABOR CREWS MANAGEMENT
                // ==========================================
                if (selectedAdminTab == "WORKERS") {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👥 Field Workers & Specialized Gangs", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Button(
                                onClick = { showAddWorkerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("+ Add Worker Crew", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(allWorkers) { crew ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            border = BorderStroke(1.2.dp, Color(0xFFCBD5E1))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("👥 ${crew.name}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                        Text("Gang Size: ${crew.size} • 📍 ${crew.categoryName}", fontSize = 10.5.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (crew.available) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                        modifier = Modifier.clickable { viewModel.adminToggleWorkerStatus(crew.id) }
                                    ) {
                                        Text(
                                            text = if (crew.available) "🟢 READY" else "🔴 ENGAGED",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (crew.available) Color(0xFF15803D) else Color(0xFFB91C1C),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("🌱 Specialty: ${crew.specialty}", fontSize = 10.sp, color = Color(0xFF475569))
                                Text("💰 Wage: ₹${crew.rate} / ${crew.unit} • Leader: ${crew.leader} (${crew.phone})", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            try {
                                                val clean = crew.phone.replace("[^0-9+]".toRegex(), "")
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
                                            } catch (_: Exception) {}
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                                    }

                                    IconButton(
                                        onClick = { viewModel.adminDeleteWorker(crew.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 5: BASE FLOOR BENCHMARK RATES (All 24 Indian & NRCB Cultivars)
                // ==========================================
                if (selectedAdminTab == "MSP") {
                    // 1. Header & Luxury Search & Category Controls Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("📈 ", fontSize = 16.sp)
                                            Text(
                                                text = "National Base Floor Rates",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF0F172A)
                                            )
                                        }
                                        Text(
                                            text = "Official Mandi & ICAR-NRCB baseline procurement rates (All 24 Varieties)",
                                            fontSize = 10.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFDCFCE7),
                                        border = BorderStroke(1.dp, Color(0xFF86EFAC))
                                    ) {
                                        Text(
                                            text = "${filteredCultivars.size} Cultivars",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = AppFontFamily,
                                            color = Color(0xFF15803D),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Luxury Search Bar with Leading & Trailing Icons
                                OutlinedTextField(
                                    value = mspSearchQuery,
                                    onValueChange = { mspSearchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = "Search by variety, genome or state (e.g. G9, Nendran, Red, Matti)...",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = Color(0xFF16A34A),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (mspSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { mspSearchQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "Clear",
                                                    tint = Color(0xFF64748B),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = Color(0xFF16A34A),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Category Filter Chips with Active Badges
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "ALL" to "All Varieties (24)",
                                        "Commercial Dessert" to "🍌 Dessert (9)",
                                        "Processing & Cooking" to "🍳 Cooking / Chips (4)",
                                        "Premium & Medicinal" to "👑 Premium / GI (4)",
                                        "ICAR-NRCB Elite" to "🔬 ICAR-NRCB Elite (7)"
                                    ).forEach { (catKey, catLabel) ->
                                        val isSelected = (mspCategoryFilter == catKey)
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (isSelected) Color(0xFF16A34A) else Color(0xFFF1F5F9),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) Color(0xFF15803D) else Color(0xFFE2E8F0)
                                            ),
                                            modifier = Modifier.clickable { mspCategoryFilter = catKey }
                                        ) {
                                            Text(
                                                text = catLabel,
                                                fontSize = 10.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else Color(0xFF334155),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Individual Cultivar Cards with High-End Layout & Edit Functionality
                    if (filteredCultivars.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🔍", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("No banana varieties match '$mspSearchQuery'", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                                    Text("Try searching with another keyword or category filter", fontSize = 11.sp, color = Color(0xFF64748B))
                                }
                            }
                        }
                    } else {
                        items(filteredCultivars) { cv ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.97f)),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    // Row 1: Emoji, Cultivar Name, Genome Pill & Category Badge
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = when {
                                                    cv.category.contains("Dessert") -> "🍌"
                                                    cv.category.contains("Processing") -> "🍳"
                                                    cv.category.contains("Premium") -> "👑"
                                                    else -> "🔬"
                                                },
                                                fontSize = 20.sp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = cv.name,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = AppFontFamily,
                                                    color = Color(0xFF0F172A)
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = Color(0xFFE0F2FE)
                                                    ) {
                                                        Text(
                                                            text = cv.scientificGroup,
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0369A1),
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                                        )
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = when {
                                                            cv.category.contains("Dessert") -> Color(0xFFFEF3C7)
                                                            cv.category.contains("Processing") -> Color(0xFFFFEDD5)
                                                            cv.category.contains("Premium") -> Color(0xFFF3E8FF)
                                                            else -> Color(0xFFDCFCE7)
                                                        }
                                                    ) {
                                                        Text(
                                                            text = cv.category,
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = when {
                                                                cv.category.contains("Dessert") -> Color(0xFFB45309)
                                                                cv.category.contains("Processing") -> Color(0xFFC2410C)
                                                                cv.category.contains("Premium") -> Color(0xFF7E22CE)
                                                                else -> Color(0xFF15803D)
                                                            },
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Info Block: Mandi Trading Range & Producing States
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "📊 Prevailing Mandi Range",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF64748B)
                                                )
                                                Text(
                                                    text = cv.mandiRange,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "📍 Major Growing States",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF64748B)
                                                )
                                                Text(
                                                    text = cv.majorStates,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFF475569),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Bottom Action Row: Official Floor Rate Badge + Edit Rate Button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "OFFICIAL BASE FLOOR MSP",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF15803D),
                                                letterSpacing = 0.5.sp
                                            )
                                            Text(
                                                text = cv.baseFloorPrice,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF15803D)
                                            )
                                        }

                                        Button(
                                            onClick = { showEditRateDialog = cv },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(12.dp), tint = Color.White)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Edit Rate",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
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
                // TAB 6: ESCROW TRADE DEALS & AUDIT LEDGER
                // ==========================================
                if (selectedAdminTab == "CONTRACTS") {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("🤝 ", fontSize = 16.sp)
                                            Text(
                                                text = "National Escrow Trust Vault",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF0F172A)
                                            )
                                        }
                                        Text(
                                            text = "Zero-default payment vault securing bulk harvest deals",
                                            fontSize = 10.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }

                                    Button(
                                        onClick = { showAddEscrowDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Lock Deal", modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("+ Lock Deal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    if (allContracts.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🤝", fontSize = 32.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("No Trade Contracts Executed Yet", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    Text("Executed escrow agreements and locked buyer payments appear here in realtime.", fontSize = 10.5.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                                }
                            }
                        }
                    } else {
                        items(allContracts) { tc ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.97f)),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    // Row 1: Contract ID, Escrow Amount & Status Badge
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = tc.contractId,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF2563EB)
                                            )
                                            Text(
                                                text = tc.totalEscrow,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF15803D)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = when (tc.status) {
                                                "DISBURSED TO FARMER" -> Color(0xFFDCFCE7)
                                                "IN TRANSIT" -> Color(0xFFDBEAFE)
                                                else -> Color(0xFFFEF3C7)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                when (tc.status) {
                                                    "DISBURSED TO FARMER" -> Color(0xFF86EFAC)
                                                    "IN TRANSIT" -> Color(0xFF93C5FD)
                                                    else -> Color(0xFFFDE68A)
                                                }
                                            )
                                        ) {
                                            Text(
                                                text = when (tc.status) {
                                                    "DISBURSED TO FARMER" -> "✅ DISBURSED"
                                                    "IN TRANSIT" -> "🚚 IN TRANSIT"
                                                    else -> "🔒 IN ESCROW VAULT"
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = when (tc.status) {
                                                    "DISBURSED TO FARMER" -> Color(0xFF15803D)
                                                    "IN TRANSIT" -> Color(0xFF1D4ED8)
                                                    else -> Color(0xFFB45309)
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Info Block
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("🏢 Wholesale Buyer: ${tc.counterparty}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                            Text("🍌 Crop: ${tc.varietyName} (${tc.volume}) @ ${tc.agreedPrice}", fontSize = 10.sp, color = Color(0xFF475569))
                                            Text("📍 Delivery Hub: ${tc.deliveryLocation}", fontSize = 9.5.sp, color = Color(0xFF64748B))
                                            Text("👤 Farmer Account: ${tc.userId}", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Action Row: Status Transitions & Termination
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (tc.status == "LOCKED IN ESCROW") {
                                                Button(
                                                    onClick = { viewModel.adminUpdateContractStatus(tc.contractId, "IN TRANSIT") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                                    shape = RoundedCornerShape(6.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Text("🚚 Mark In Transit", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                            } else if (tc.status == "IN TRANSIT") {
                                                Button(
                                                    onClick = { viewModel.adminUpdateContractStatus(tc.contractId, "DISBURSED TO FARMER") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                                    shape = RoundedCornerShape(6.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Text("⚡ Disburse to Farmer", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                            } else {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFF1F5F9)
                                                ) {
                                                    Text("✅ Completed & Audited", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                }
                                            }
                                        }

                                        IconButton(
                                            onClick = { viewModel.adminDeleteContract(tc.contractId) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Contract", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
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

    // ==========================================
    // DIALOG 1: EDIT USER DETAILS (Clean white styling)
    // ==========================================
    showEditUserDialog?.let { userToEdit ->
        var editName by remember { mutableStateOf(userToEdit.name) }
        var editPhone by remember { mutableStateOf(userToEdit.phone) }
        var editFarmSize by remember { mutableStateOf(userToEdit.farmSize) }
        var editSoilType by remember { mutableStateOf(userToEdit.soilType) }
        var editState by remember { mutableStateOf(userToEdit.state) }
        var editRole by remember { mutableStateOf(userToEdit.role) }

        AlertDialog(
            onDismissRequest = { showEditUserDialog = null },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = { Text("✏️ Edit User Details", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Full Name") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("Phone Number") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editFarmSize, onValueChange = { editFarmSize = it }, label = { Text("Farm Size (Acres)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editSoilType, onValueChange = { editSoilType = it }, label = { Text("Soil Type") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editState, onValueChange = { editState = it }, label = { Text("State / District") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editRole, onValueChange = { editRole = it }, label = { Text("Role (Farmer/Buyer/Admin)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = userToEdit.copy(
                            name = editName,
                            phone = editPhone,
                            farmSize = editFarmSize,
                            soilType = editSoilType,
                            state = editState,
                            role = editRole
                        )
                        viewModel.adminUpdateUser(updated)
                        showEditUserDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("💾 Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditUserDialog = null }) { Text("Cancel", color = Color(0xFF64748B)) }
            }
        )
    }

    // ==========================================
    // DIALOG 2: REGISTER NEW USER / FARMER (Clean white styling)
    // ==========================================
    if (showAddUserDialog) {
        var newName by remember { mutableStateOf("") }
        var newEmail by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var newFarmSize by remember { mutableStateOf("5.0") }
        var newSoilType by remember { mutableStateOf("Red Loamy Soil") }
        var newState by remember { mutableStateOf("Tamil Nadu (Trichy)") }
        var newRole by remember { mutableStateOf("Farmer") }

        AlertDialog(
            onDismissRequest = { showAddUserDialog = false },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = { Text("👤 Register New Farmer / User", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Full Name") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newEmail, onValueChange = { newEmail = it }, label = { Text("Email Address") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("Mobile Phone") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newFarmSize, onValueChange = { newFarmSize = it }, label = { Text("Farm Size (Acres)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newState, onValueChange = { newState = it }, label = { Text("State / Region") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotEmpty() && newEmail.isNotEmpty()) {
                            val newUser = User(
                                name = newName,
                                email = newEmail,
                                phone = newPhone,
                                farmSize = newFarmSize,
                                soilType = newSoilType,
                                state = newState,
                                upi = "$newEmail@upi",
                                role = newRole,
                                isLoggedIn = true
                            )
                            viewModel.adminRegisterNewFarmer(newUser)
                            showAddUserDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("Register User", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddUserDialog = false }) { Text("Cancel", color = Color(0xFF64748B)) }
            }
        )
    }

    // ==========================================
    // DIALOG 3: BROADCAST ADVISORY ALERT (Clean white styling & dark high-contrast text)
    // ==========================================
    if (showEditAdvisoryDialog) {
        var advisoryText by remember { mutableStateOf(platformAdvisory) }

        AlertDialog(
            onDismissRequest = { showEditAdvisoryDialog = false },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📢 ", fontSize = 18.sp)
                    Text("Broadcast Platform Advisory", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Publish real-time advisory alert across all farmer & buyer devices:", fontSize = 12.sp, color = Color(0xFF475569))
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = advisoryText,
                        onValueChange = { advisoryText = it },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        maxLines = 4,
                        colors = adminFieldColors
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePlatformAdvisory(advisoryText)
                        showEditAdvisoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309))
                ) {
                    Text("🚀 Publish Broadcast", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAdvisoryDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // ==========================================
    // DIALOG 4: ADD MACHINERY / FLEET ASSET (Clean white styling)
    // ==========================================
    if (showAddEquipmentDialog) {
        var eqName by remember { mutableStateOf("") }
        var eqCategory by remember { mutableStateOf("Heavy Machinery") }
        var eqRate by remember { mutableStateOf("750") }
        var eqLocation by remember { mutableStateOf("Trichy Hub") }
        var eqPhone by remember { mutableStateOf("9876543210") }

        AlertDialog(
            onDismissRequest = { showAddEquipmentDialog = false },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = { Text("🚜 Add Machinery to Rentrox", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = eqName, onValueChange = { eqName = it }, label = { Text("Machine Name (e.g. John Deere 5050D)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eqCategory, onValueChange = { eqCategory = it }, label = { Text("Category") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eqRate, onValueChange = { eqRate = it }, label = { Text("Hourly Rate (₹)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eqLocation, onValueChange = { eqLocation = it }, label = { Text("Location Hub") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eqPhone, onValueChange = { eqPhone = it }, label = { Text("Owner Phone") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (eqName.isNotEmpty()) {
                            val newEq = Equipment(
                                id = "eq_${System.currentTimeMillis()}",
                                name = eqName,
                                category = eqCategory,
                                ratePerHour = eqRate.toDoubleOrNull() ?: 750.0,
                                location = eqLocation,
                                available = true,
                                ownerPhone = eqPhone
                            )
                            viewModel.adminAddEquipment(newEq)
                            showAddEquipmentDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                ) {
                    Text("Add to Fleet", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEquipmentDialog = false }) { Text("Cancel", color = Color(0xFF64748B)) }
            }
        )
    }

    // ==========================================
    // DIALOG 5: ADD WORKERS & LABOR CREW (Clean white styling)
    // ==========================================
    if (showAddWorkerDialog) {
        var wName by remember { mutableStateOf("") }
        var wCategory by remember { mutableStateOf("Harvesting") }
        var wSize by remember { mutableStateOf("4 Skilled Cutters") }
        var wRate by remember { mutableStateOf("1200") }
        var wUnit by remember { mutableStateOf("day") }
        var wLeader by remember { mutableStateOf("") }
        var wPhone by remember { mutableStateOf("9876543210") }
        var wSpecialty by remember { mutableStateOf("Bunch cutting & foam crate loading") }

        AlertDialog(
            onDismissRequest = { showAddWorkerDialog = false },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = { Text("👥 Add Workers / Labor Gang", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = wName, onValueChange = { wName = it }, label = { Text("Crew Name (e.g. Master Harvesting Gang)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wCategory, onValueChange = { wCategory = it }, label = { Text("Operation Category") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wSize, onValueChange = { wSize = it }, label = { Text("Crew Size (e.g. 5 Workers)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wRate, onValueChange = { wRate = it }, label = { Text("Daily Wage Rate (₹)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wLeader, onValueChange = { wLeader = it }, label = { Text("Gang Leader Name") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wPhone, onValueChange = { wPhone = it }, label = { Text("Contact Phone") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wSpecialty, onValueChange = { wSpecialty = it }, label = { Text("Skill / Specialty") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (wName.isNotEmpty()) {
                            val newCrew = ManpowerCrew(
                                id = "w_${System.currentTimeMillis()}",
                                name = wName,
                                categoryName = wCategory,
                                size = wSize,
                                rate = wRate.toIntOrNull() ?: 1200,
                                unit = wUnit,
                                leader = if (wLeader.isNotEmpty()) wLeader else "Gang Leader",
                                phone = wPhone,
                                specialty = wSpecialty,
                                available = true
                            )
                            viewModel.adminAddWorker(newCrew)
                            showAddWorkerDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Add Crew to Fleet", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWorkerDialog = false }) { Text("Cancel", color = Color(0xFF64748B)) }
            }
        )
    }

    // ==========================================
    // DIALOG 6: EDIT CULTIVAR BASE FLOOR RATE
    // ==========================================
    showEditRateDialog?.let { cvToEdit ->
        var editPrice by remember(cvToEdit) { mutableStateOf(cvToEdit.baseFloorPrice) }
        var editRange by remember(cvToEdit) { mutableStateOf(cvToEdit.mandiRange) }

        AlertDialog(
            onDismissRequest = { showEditRateDialog = null },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🍌 ", fontSize = 20.sp)
                    Text(
                        text = "Edit Floor Rate: ${cvToEdit.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Adjust official Mandi baseline procurement rate and prevailing price band:",
                        fontSize = 11.5.sp,
                        color = Color(0xFF475569)
                    )
                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { editPrice = it },
                        label = { Text("Base Floor Price (e.g. ₹40.00 / Kg)") },
                        colors = adminFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editRange,
                        onValueChange = { editRange = it },
                        label = { Text("Prevailing Mandi Range (e.g. ₹36 - ₹45 / Kg)") },
                        colors = adminFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idx = all24CultivarsState.indexOfFirst { it.name == cvToEdit.name }
                        if (idx != -1) {
                            all24CultivarsState[idx] = cvToEdit.copy(baseFloorPrice = editPrice, mandiRange = editRange)
                        }
                        showEditRateDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("💾 Save Rate", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditRateDialog = null }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // ==========================================
    // DIALOG 7: LOCK NEW ESCROW AGREEMENT
    // ==========================================
    if (showAddEscrowDialog) {
        var cId by remember { mutableStateOf("ESC-TN-2026-${(100..999).random()}") }
        var cUser by remember { mutableStateOf("ramu.farmer@microsun.ai") }
        var cBuyer by remember { mutableStateOf("National Fresh Agro Exports Ltd") }
        var cVariety by remember { mutableStateOf("Grand Naine (G9)") }
        var cVolume by remember { mutableStateOf("10.0 Tons") }
        var cRate by remember { mutableStateOf("₹42,000 / Ton") }
        var cTotal by remember { mutableStateOf("₹4,20,000") }
        var cLocation by remember { mutableStateOf("Trichy Central APMC Hub") }

        AlertDialog(
            onDismissRequest = { showAddEscrowDialog = false },
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A),
            textContentColor = Color(0xFF0F172A),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🤝 ", fontSize = 20.sp)
                    Text("Lock New Escrow Agreement", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = cId, onValueChange = { cId = it }, label = { Text("Contract ID") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cBuyer, onValueChange = { cBuyer = it }, label = { Text("Wholesale Buyer / Exporter") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cUser, onValueChange = { cUser = it }, label = { Text("Farmer Email / Account") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cVariety, onValueChange = { cVariety = it }, label = { Text("Banana Cultivar") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cVolume, onValueChange = { cVolume = it }, label = { Text("Deal Volume (e.g. 10.0 Tons)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cRate, onValueChange = { cRate = it }, label = { Text("Agreed Rate (e.g. ₹42,000 / Ton)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cTotal, onValueChange = { cTotal = it }, label = { Text("Total Escrow Protected (₹)") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cLocation, onValueChange = { cLocation = it }, label = { Text("Delivery Mandi / Port Hub") }, colors = adminFieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newContract = TradeContractRecord(
                            contractId = cId,
                            userId = cUser,
                            counterparty = cBuyer,
                            varietyName = cVariety,
                            volume = cVolume,
                            agreedPrice = cRate,
                            totalEscrow = cTotal,
                            status = "LOCKED IN ESCROW",
                            deliveryLocation = cLocation
                        )
                        viewModel.adminAddTradeContract(newContract)
                        showAddEscrowDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) {
                    Text("🔒 Lock Funds in Escrow", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEscrowDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }
}

@Composable
fun AdminKpiTile(
    label: String,
    value: String,
    icon: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = color)
            Text(label, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}
