package com.example.microsunmanagement.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.microsunmanagement.R
import com.example.microsunmanagement.model.B2CPlatformOrder
import com.example.microsunmanagement.model.TradeContractRecord
import com.example.microsunmanagement.ui.theme.AppFontFamily
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// ==========================================
// DATA MODELS & CONSTANTS
// ==========================================

enum class TradeMode { SELL, BUY }

data class BananaVarietyItem(
    val name: String,
    val alt: String,
    val icon: String = "🍌",
    val tag: String
)

data class VerifiedBuyerOrder(
    val id: String,
    val userEmail: String = "",
    val name: String,
    val category: String,
    val avatar: String,
    val requiredVariety: String,
    val minQty: String,
    val offeredPriceTon: Double,
    val location: String,
    val paymentTerm: String,
    val verifiedTag: String,
    val grade: String,
    val tradeMode: TradeMode = TradeMode.BUY,
    val contactName: String = "",
    val phone: String = "+91 9842109876",
    val upiId: String = "",
    val imageBitmap: Bitmap? = null,
    val isUserCreated: Boolean = false
)

val BANANA_VARIETIES_24_CATALOG = listOf(
    BananaVarietyItem("Grand Naine (G9) - Export Standard", "Great Dwarf (G9)", "🍌", "Export Standard"),
    BananaVarietyItem("Robusta (Harichhal)", "Commercial Leader", "🍌", "Commercial Leader"),
    BananaVarietyItem("Nendran (Ethakkaya) - Chips Grade", "Nendran (Ethakia)", "🍌", "Chips Grade"),
    BananaVarietyItem("Red Banana (Seevazhai) - Premium", "Red Banana", "🍌", "Premium Superfood"),
    BananaVarietyItem("Poovan (Mysore)", "Traditional Table", "🍌", "Traditional Table"),
    BananaVarietyItem("Rasthali (Silk)", "Sweet Aromatic", "🍌", "Sweet Aromatic"),
    BananaVarietyItem("Yelakki (Yelakkibale)", "Cardamom (Elakki)", "🍌", "Mini Table"),
    BananaVarietyItem("Monthan (Raw Banana)", "Cooking Grade", "🍌", "Cooking Grade"),
    BananaVarietyItem("Karpuravalli", "High Sugar", "🍌", "High Sugar"),
    BananaVarietyItem("Pachanadan", "Drought Tolerant", "🍌", "Drought Tolerant"),
    BananaVarietyItem("Sirumalai Hill GI Banana", "GI Tag Certified", "🍌", "GI Tag Certified"),
    BananaVarietyItem("Giant Governor", "High Yield", "🍌", "High Yield"),
    BananaVarietyItem("Ney Poovan (Elakki Bale)", "Ghee Poovan", "🍌", "Aromatic Fragrance"),
    BananaVarietyItem("Matti Banana (Kanyakumari GI)", "Medicinal GI", "🍌", "Medicinal GI"),
    BananaVarietyItem("Champa (Desi Banana)", "Eastern Desi", "🍌", "Eastern Desi"),
    BananaVarietyItem("Srimanti", "Tissue Culture", "🍌", "Tissue Culture"),
    BananaVarietyItem("Kanthali", "Regional Favorite", "🍌", "Regional Favorite"),
    BananaVarietyItem("Dwarf Cavendish", "Global Benchmark", "🍌", "Global Benchmark"),
    BananaVarietyItem("Malbhog (Bihar Special)", "Bihar GI Special", "🍌", "Bihar GI Special"),
    BananaVarietyItem("Grand Naine Export Class A+", "Class A+ Export", "🍌", "Class A+ Export"),
    BananaVarietyItem("Virupakshi (Kodaikanal Hill)", "Kodaikanal GI", "🍌", "Kodaikanal GI"),
    BananaVarietyItem("Kamalapur Red Banana", "Karnataka GI Tag", "🍌", "Karnataka GI Tag"),
    BananaVarietyItem("Nanjanagud Rasabale", "Nanjangud Rasabal", "🍌", "Heritage GI Tag"),
    BananaVarietyItem("Chengalikodan Nendran", "Thrissur GI Tag", "🍌", "Thrissur GI Tag")
)

val INITIAL_VERIFIED_BUYERS = listOf(
    VerifiedBuyerOrder(
        id = "b1",
        name = "Reliance Fresh / Smart Bazaar",
        category = "Supermarket",
        avatar = "🏬",
        requiredVariety = "Grand Naine (G9) - Export Standard",
        minQty = "3.0 Tons",
        offeredPriceTon = 39500.0,
        location = "Koyambedu Hub, Chennai / Bengaluru",
        paymentTerm = "⚡ 100% Instant Escrow upon Quality Inspection",
        verifiedTag = "Verified Retail Giant",
        grade = "Grade A+ (Supermarket)",
        contactName = "Reliance Procurement Officer",
        phone = "+91 9842109876",
        tradeMode = TradeMode.BUY
    ),
    VerifiedBuyerOrder(
        id = "b2",
        name = "BigBasket Direct Procure",
        category = "Supermarket",
        avatar = "🛒",
        requiredVariety = "Robusta (Harichhal)",
        minQty = "2.0 Tons",
        offeredPriceTon = 36800.0,
        location = "Whitefield, Bengaluru & Hyderabad",
        paymentTerm = "⚡ Same Day Bank Transfer",
        verifiedTag = "Verified E-Grocery",
        grade = "Grade A",
        contactName = "BigBasket Sourcing Lead",
        phone = "+91 9823012345",
        tradeMode = TradeMode.BUY
    ),
    VerifiedBuyerOrder(
        id = "b3",
        name = "Hotels & Resorts Association (ITC & Taj)",
        category = "Hotel Chain",
        avatar = "🏨",
        requiredVariety = "Red Banana (Seevazhai) - Premium",
        minQty = "0.5 Tons",
        offeredPriceTon = 62000.0,
        location = "Trichy & Madurai / Chennai",
        paymentTerm = "⚡ Advance 50% + 50% on Loading",
        verifiedTag = "5-Star Hospitality",
        grade = "Grade A+ Premium",
        contactName = "ITC / Taj Executive Chef",
        phone = "+91 9712345678",
        tradeMode = TradeMode.BUY
    ),
    VerifiedBuyerOrder(
        id = "b4",
        name = "Kerala Banana Chips & Snack Processors",
        category = "Processing",
        avatar = "🍟",
        requiredVariety = "Nendran (Ethakkaya) - Chips Grade",
        minQty = "5.0 Tons",
        offeredPriceTon = 48500.0,
        location = "Thrissur & Palakkad, Kerala",
        paymentTerm = "⚡ Direct UPI Escrow Payout",
        verifiedTag = "Export Snack Factory",
        grade = "Chips Grade A",
        contactName = "Kerala Processing Plant Manager",
        phone = "+91 9447123890",
        tradeMode = TradeMode.BUY
    ),
    VerifiedBuyerOrder(
        id = "b5",
        name = "Saravana Bhavan Hotel Supply Network",
        category = "Hotel Chain",
        avatar = "🍲",
        requiredVariety = "Poovan (Mysore)",
        minQty = "1.5 Tons",
        offeredPriceTon = 34000.0,
        location = "Coimbatore & Trichy",
        paymentTerm = "⚡ Direct Bank Escrow",
        verifiedTag = "Chain Restaurant",
        grade = "Fresh Grade A",
        contactName = "Saravana Bhavan Supply Head",
        phone = "+91 9940123456",
        tradeMode = TradeMode.BUY
    ),
    VerifiedBuyerOrder(
        id = "b6",
        name = "Gulf & Middle East Agro Exporters Ltd",
        category = "Exporter",
        avatar = "🚢",
        requiredVariety = "Grand Naine (G9) - Export Standard",
        minQty = "10.0 Tons",
        offeredPriceTon = 42000.0,
        location = "JNPT Mumbai / Tuticorin Port",
        paymentTerm = "⚡ Letter of Credit / Instant Bank Transfer",
        verifiedTag = "Certified Exporter",
        grade = "Export Class A+",
        contactName = "Gulf Agro Export Director",
        phone = "+91 9820098765",
        tradeMode = TradeMode.BUY
    )
)

val ALL_16_STATES_B2C = listOf(
    "Tamil Nadu (Trichy / Koyambedu Hub)",
    "Karnataka (Bengaluru / Mysuru Hub)",
    "Telangana (Hyderabad Kothapet Hub)",
    "Andhra Pradesh (Guntur / Vijayawada)",
    "Maharashtra (Solapur / Jalgaon / Mumbai)",
    "Kerala (Kochi / Trivandrum)",
    "Gujarat (Surat / Vadodara)",
    "West Bengal (Kolkata Koley)",
    "Uttar Pradesh (Lucknow / Varanasi)",
    "Bihar (Patna / Hajipur)",
    "Madhya Pradesh (Indore / Burhanpur)",
    "Odisha (Bhubaneswar / Cuttack)",
    "Assam & North East (Guwahati)",
    "Punjab & Haryana (Ludhiana / Karnal)",
    "Rajasthan (Jaipur / Kota)",
    "Delhi NCR (Azadpur Hub)"
)

val USER_ROLES_LIST = listOf(
    "🌾 Farmer (Agricultural Producer / Grower)",
    "🏨 Hotels & Resorts Association (ITC & Taj)",
    "🍟 Chips & Snack Processors",
    "🚢 Gulf & Middle East Agro Exporters",
    "🏬 Fresh / Smart Bazaar (Reliance Retail)",
    "🍲 Hotel Supply Network (Saravana Bhavan)",
    "🛒 Verified Buyers (Bulk Trader / Wholesaler)"
)

val QUALITY_GRADES_LIST = listOf(
    "Grade A+ (Export Premium - Organic)",
    "Grade A (Supermarket Ready)",
    "Grade B (Hotel / Food Processing Grade)"
)

private fun formatRupee(amount: Double): String {
    return try {
        val format = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
        format.maximumFractionDigits = 0
        format.format(amount).replace("INR", "₹").trim()
    } catch (e: Exception) {
        "₹ ${amount.toInt()}"
    }
}

// ==========================================
// MAIN SCREEN COMPOSABLE
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun B2CSellingScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Trade Mode (SELL / BUY)
    val currentUser by viewModel.currentUser.collectAsState()
    val allPlatformOrders by viewModel.b2cOrders.collectAsState()

    var currentTradeMode by remember { mutableStateOf(TradeMode.SELL) }

    // Form Inputs auto-synced with user's account details
    var selectedRole by remember { mutableStateOf(USER_ROLES_LIST[0]) }
    var contactPersonName by remember(currentUser) { mutableStateOf(currentUser.name.ifBlank { "Ramu (Farmer)" }) }
    var selectedCountryCode by remember { mutableStateOf("🇮🇳 +91") }
    var mobileNumber by remember(currentUser) { mutableStateOf(currentUser.phone.ifBlank { "9842109876" }) }
    var userEmailInput by remember(currentUser) { mutableStateOf(currentUser.email.ifBlank { "ramu.farmer@microsun.ai" }) }
    var userUpiId by remember(currentUser) { mutableStateOf(currentUser.upi.ifBlank { "${currentUser.phone.replace("+91", "").trim()}@upi" }) }

    var selectedVariety by remember { mutableStateOf(BANANA_VARIETIES_24_CATALOG[0]) }
    var selectedGrade by remember { mutableStateOf(QUALITY_GRADES_LIST[0]) }
    var quantityTons by remember { mutableStateOf("5.0") }
    var directPriceTon by remember { mutableStateOf("38500") }

    val sellLogisticsOptions = listOf(
        "🚜 Farmgate Pickup (Buyer Logistics Arranged)",
        "🚛 Farmer Self-Transport to Hub (+₹1,200/Ton Bonus)",
        "❄️ Express Cold Chain Refrigerated Container",
        "📦 Doorstep Delivery to Buyer Warehouse"
    )
    val buyLogisticsOptions = listOf(
        "🚛 Buyer Arranged Truck Pickup at Farmgate",
        "🏬 Direct Delivery to Supermarket / Factory Warehouse",
        "❄️ Refrigerated Cold Storage Transit Container",
        "🚢 Port / Export Dock Direct Container Delivery"
    )

    var selectedLogistics by remember { mutableStateOf(sellLogisticsOptions[0]) }
    var harvestDate by remember { mutableStateOf("2026-09-02") }
    var selectedState by remember { mutableStateOf(ALL_16_STATES_B2C[0]) }

    // Photo Upload State
    var attachedPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= 28) {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                }
                attachedPhotoBitmap = bitmap
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Live Persistent Buyers & Orders List mapped from ViewModel & Database
    val buyersList = remember(allPlatformOrders) {
        allPlatformOrders.map { po ->
            VerifiedBuyerOrder(
                id = po.id,
                userEmail = po.userEmail,
                name = po.name,
                category = po.category,
                avatar = po.avatar,
                requiredVariety = po.requiredVariety,
                minQty = po.minQty,
                offeredPriceTon = po.offeredPriceTon,
                location = po.location,
                paymentTerm = po.paymentTerm,
                verifiedTag = po.verifiedTag,
                grade = po.grade,
                tradeMode = if (po.isSellOffer) TradeMode.SELL else TradeMode.BUY,
                contactName = po.contactName,
                phone = po.phone,
                upiId = po.upiId.ifBlank {
                    if (po.userEmail.isNotBlank() && !po.userEmail.contains("admin")) "${po.userEmail.split("@")[0]}@upi" else "${po.phone.replace("[^0-9]".toRegex(), "")}@upi"
                },
                isUserCreated = po.isUserCreated
            )
        }
    }

    var selectedFilterCategory by remember { mutableStateOf("ALL") }

    // Clean Modal Dialog States (Zero dark popup menus)
    var showVarietyModal by remember { mutableStateOf(false) }
    var showRoleModal by remember { mutableStateOf(false) }
    var showStateModal by remember { mutableStateOf(false) }
    var showGradeModal by remember { mutableStateOf(false) }
    var showLogisticsModal by remember { mutableStateOf(false) }
    var showCountryCodeModal by remember { mutableStateOf(false) }
    var showReceiptModal by remember { mutableStateOf(false) }
    var latestReceiptData by remember { mutableStateOf<VerifiedBuyerOrder?>(null) }
    var showFulfillmentModal by remember { mutableStateOf(false) }
    var fulfillmentTargetBuyer by remember { mutableStateOf<VerifiedBuyerOrder?>(null) }

    // Filtered Buyers List with robust category and user listing matching
    val filteredBuyers = remember(buyersList, selectedFilterCategory, currentUser.email) {
        when (selectedFilterCategory) {
            "ALL" -> buyersList
            "MY_LISTINGS" -> buyersList.filter { it.isUserCreated || it.contactName.contains(currentUser.name, true) || it.phone.contains(currentUser.phone) }
            else -> buyersList.filter { it.category.contains(selectedFilterCategory, ignoreCase = true) || it.name.contains(selectedFilterCategory, ignoreCase = true) }
        }
    }

    com.example.microsunmanagement.ui.components.AppNavigationDrawer(
        drawerState = drawerState,
        onNavigate = onNavigate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full Screen Background (bg.png)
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
                // Top Bar with 3-line Glass Hamburger Menu (☰) + White Glass Back to Hub Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Side Bar Menu",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    com.example.microsunmanagement.ui.components.HubBackButton(
                        onClick = { onNavigate(com.example.microsunmanagement.navigation.Routes.MAIN_HUB) },
                        size = 44.dp
                    )
                }

                // Main Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                // ==========================================
                // 1. PAGE HEADER BANNER
                // ==========================================
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📦 B2C PRODUCE SELLING",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = AppFontFamily,
                            color = Color(0xFF000000),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Direct Farmgate Marketplace — 0% APMC Broker Commission",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFontFamily,
                            color = Color(0xFF16532B),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // ==========================================
                // 2. 4 LIVE PLATFORM STATS CARDS
                // ==========================================
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatGlassCard(
                            value = "₹ 36.50/Kg",
                            label = "Avg B2C Price",
                            accentColor = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                        StatGlassCard(
                            value = "1,420+ Tons",
                            label = "Buyer Demand",
                            accentColor = Color(0xFF1565C0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatGlassCard(
                            value = "+18.5% Profit",
                            label = "vs APMC Brokers",
                            accentColor = Color(0xFFE65100),
                            modifier = Modifier.weight(1f)
                        )
                        StatGlassCard(
                            value = "⚡ Instant Escrow",
                            label = "UPI / Bank Payout",
                            accentColor = Color(0xFF6A1B9A),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ==========================================
                // 3. TOP STUDIO CARD: CREATE HARVEST / BUY ORDER
                // ==========================================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.90f)),
                        border = BorderStroke(1.5.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Studio Title
                            Text(
                                text = if (currentTradeMode == TradeMode.SELL) "🚜 CREATE DIRECT B2C HARVEST" else "🛒 POST DIRECT BUYING REQUIREMENT",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = AppFontFamily,
                                color = Color(0xFF000000),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Dual Switching Toggle: SELL vs BUY
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // SELL Button
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (currentTradeMode == TradeMode.SELL) Color(0xFF2E7D32) else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clickable {
                                            currentTradeMode = TradeMode.SELL
                                            selectedLogistics = sellLogisticsOptions[0]
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "🚜 SELL HARVEST",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = AppFontFamily,
                                            color = if (currentTradeMode == TradeMode.SELL) Color.White else Color(0xFF0F172A)
                                        )
                                    }
                                }

                                // BUY Button
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (currentTradeMode == TradeMode.BUY) Color(0xFF1565C0) else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clickable {
                                            currentTradeMode = TradeMode.BUY
                                            selectedLogistics = buyLogisticsOptions[0]
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "🛒 BUY PRODUCE",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = AppFontFamily,
                                            color = if (currentTradeMode == TradeMode.BUY) Color.White else Color(0xFF0F172A)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Field 1: User Role (Zero dark dropdown)
                            Text("👤 WHO YOU ARE (SELECT ROLE)", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFE8F5E9),
                                border = BorderStroke(1.5.dp, Color(0xFF2E7D32)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRoleModal = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedRole,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AppFontFamily,
                                        color = Color(0xFF000000),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF2E7D32))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 2: Name of Seller / Buyer
                            Text(
                                text = if (currentTradeMode == TradeMode.SELL) "📝 NAME OF SELLER" else "📝 NAME OF BUYER",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = AppFontFamily,
                                color = Color(0xFF000000)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = contactPersonName,
                                onValueChange = { contactPersonName = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2E7D32),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = Color(0xFF000000),
                                    unfocusedTextColor = Color(0xFF000000),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = Color(0xFF000000)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 3: Mobile Number & Country Code
                            Text("📱 MOBILE NUMBER (COUNTRY CODE)", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Country Code Selector
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(50.dp)
                                        .clickable { showCountryCodeModal = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(selectedCountryCode, fontSize = 11.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                    }
                                }

                                // Mobile Number Input
                                OutlinedTextField(
                                    value = mobileNumber,
                                    onValueChange = { mobileNumber = it },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF2E7D32),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF000000),
                                        unfocusedTextColor = Color(0xFF000000),
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White
                                    ),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AppFontFamily,
                                        color = Color(0xFF000000)
                                    ),
                                    singleLine = true
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 3.5: Contact Email Address
                            Text("✉️ DIRECT CONTACT EMAIL", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = userEmailInput,
                                onValueChange = { userEmailInput = it },
                                placeholder = { Text("e.g. yourname@gmail.com", fontSize = 11.sp, fontFamily = AppFontFamily, color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2E7D32),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = Color(0xFF000000),
                                    unfocusedTextColor = Color(0xFF000000),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = Color(0xFF000000)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 4: Banana Crop Variety Trigger
                            Text("🍌 BANANA CROP VARIETY (24 VARIETIES)", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, Color(0xFF2E7D32)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showVarietyModal = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(selectedVariety.icon, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = selectedVariety.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF000000),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(selectedVariety.tag, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = AppFontFamily, color = Color(0xFF2E7D32))
                                        }
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 5: Quality Grade & Quantity Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Quality Grade
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text("HARVEST GRADE", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .clickable { showGradeModal = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = when {
                                                    selectedGrade.contains("Grade A+") -> "Grade A+ (Export)"
                                                    selectedGrade.contains("Grade A") -> "Grade A (Retail)"
                                                    else -> "Grade B (Processing)"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = AppFontFamily,
                                                color = Color(0xFF000000)
                                            )
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                        }
                                    }
                                }

                                // Quantity Input (Tons)
                                Column(modifier = Modifier.weight(0.8f)) {
                                    Text("QTY (TONS)", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = quantityTons,
                                        onValueChange = { quantityTons = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF2E7D32),
                                            unfocusedBorderColor = Color(0xFFCBD5E1),
                                            focusedTextColor = Color(0xFF000000),
                                            unfocusedTextColor = Color(0xFF000000),
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White
                                        ),
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = AppFontFamily,
                                            color = Color(0xFF000000)
                                        ),
                                        singleLine = true
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 6: Direct Price (₹/Ton)
                            Text(
                                text = if (currentTradeMode == TradeMode.SELL) "💰 DIRECT PRICE (₹ / TON)" else "💰 TARGET BUYING PRICE (₹ / TON)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = AppFontFamily,
                                color = Color(0xFF000000)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = directPriceTon,
                                onValueChange = { directPriceTon = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2E7D32),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = Color(0xFF000000),
                                    unfocusedTextColor = Color(0xFF000000),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = Color(0xFF000000)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 6.5: Direct UPI ID for Payment Transfers
                            Text("💳 YOUR UPI ID (FOR DIRECT PAYMENT TRANSFERS)", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = userUpiId,
                                onValueChange = { userUpiId = it },
                                placeholder = { Text("e.g. yourname@upi / mobile@okhdfcbank", fontSize = 11.sp, fontFamily = AppFontFamily, color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2E7D32),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedTextColor = Color(0xFF000000),
                                    unfocusedTextColor = Color(0xFF000000),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = Color(0xFF000000)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 7: Logistics Mode (Zero dark dropdown)
                            Text("🚚 LOGISTICS & PICKUP OPTION", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showLogisticsModal = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedLogistics,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AppFontFamily,
                                        color = Color(0xFF000000),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Field 8: State Location (Zero dark dropdown)
                            Text("📍 LOCATION STATE (16 STATES)", fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showStateModal = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedState,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AppFontFamily,
                                        color = Color(0xFF000000),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Field 9: Photo Upload Option
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { photoPickerLauncher.launch("image/*") }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (attachedPhotoBitmap != null) "📸 Harvest Photo Attached (Tap to change)" else "📷 Attach Harvest Photo / Video (Optional)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = AppFontFamily,
                                            color = Color(0xFF000000)
                                        )
                                    }
                                    if (attachedPhotoBitmap != null) {
                                        Image(
                                            bitmap = attachedPhotoBitmap!!.asImageBitmap(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Submit Button
                            Button(
                                onClick = {
                                    val qtyDbl = quantityTons.toDoubleOrNull() ?: 5.0
                                    val priceDbl = directPriceTon.toDoubleOrNull() ?: 38500.0
                                    val orderId = "ORD-${(100000..999999).random()}"
                                    val cleanNum = mobileNumber.replace("[^0-9]".toRegex(), "").let {
                                        if (it.startsWith("91") && it.length > 10) it.substring(2) else it
                                    }
                                    val fullPhone = "$selectedCountryCode $cleanNum"

                                    val effectiveEmail = userEmailInput.ifBlank { currentUser.email }
                                    val newOrder = VerifiedBuyerOrder(
                                        id = orderId,
                                        userEmail = effectiveEmail,
                                        name = if (currentTradeMode == TradeMode.SELL) "Harvest Batch: $selectedRole" else "Buying Order: $selectedRole",
                                        category = if (currentTradeMode == TradeMode.SELL) "Farmer Live Offer" else "Buyer Requirement",
                                        avatar = if (currentTradeMode == TradeMode.SELL) "🌾" else "🛒",
                                        requiredVariety = selectedVariety.name,
                                        minQty = "$qtyDbl Tons",
                                        offeredPriceTon = priceDbl,
                                        location = "$selectedState ($selectedLogistics)",
                                        paymentTerm = "⚡ Direct UPI: $userUpiId | Contact: $contactPersonName ($fullPhone)",
                                        verifiedTag = if (currentTradeMode == TradeMode.SELL) "FARMER LISTED LIVE" else "BUYER ORDER LIVE",
                                        grade = selectedGrade,
                                        tradeMode = currentTradeMode,
                                        contactName = contactPersonName,
                                        phone = fullPhone,
                                        upiId = userUpiId,
                                        imageBitmap = attachedPhotoBitmap,
                                        isUserCreated = true
                                    )

                                    val newPlatformOrder = B2CPlatformOrder(
                                        id = orderId,
                                        userEmail = effectiveEmail,
                                        name = if (currentTradeMode == TradeMode.SELL) "Harvest Batch: $selectedRole" else "Buying Order: $selectedRole",
                                        category = if (currentTradeMode == TradeMode.SELL) "Farmer Live Offer" else "Buyer Requirement",
                                        avatar = if (currentTradeMode == TradeMode.SELL) "🌾" else "🛒",
                                        requiredVariety = selectedVariety.name,
                                        minQty = "$qtyDbl Tons",
                                        offeredPriceTon = priceDbl,
                                        location = "$selectedState ($selectedLogistics)",
                                        paymentTerm = "⚡ Direct UPI: $userUpiId | Contact: $contactPersonName ($fullPhone)",
                                        verifiedTag = if (currentTradeMode == TradeMode.SELL) "FARMER LISTED LIVE" else "BUYER ORDER LIVE",
                                        grade = selectedGrade,
                                        isSellOffer = (currentTradeMode == TradeMode.SELL),
                                        contactName = contactPersonName,
                                        phone = fullPhone,
                                        upiId = userUpiId,
                                        isUserCreated = true,
                                        createdAt = System.currentTimeMillis()
                                    )

                                    viewModel.postB2COrder(newPlatformOrder)
                                    latestReceiptData = newOrder
                                    showReceiptModal = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentTradeMode == TradeMode.SELL) Color(0xFF2E7D32) else Color(0xFF1565C0)
                                )
                            ) {
                                Text(
                                    text = if (currentTradeMode == TradeMode.SELL) "🚀 PUBLISH BATCH TO VERIFIED BUYERS" else "🛒 POST DIRECT BUYING REQUIREMENT",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = AppFontFamily,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // 4. MARKETPLACE FILTER BAR
                // ==========================================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
                        border = BorderStroke(1.dp, Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "🛒 LIVE VERIFIED REQUIREMENTS (${filteredBuyers.size} ACTIVE)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = AppFontFamily,
                                color = Color(0xFF000000)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Horizontal Filter Chips with sleek LazyRow
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val filterCategories = listOf(
                                    "ALL" to "All",
                                    "Supermarket" to "Retail",
                                    "Hotel Chain" to "Hotels",
                                    "Processing" to "Snacks",
                                    "Exporter" to "Exports",
                                    "Farmer Live Offer" to "Farmers"
                                )
                                items(filterCategories) { (catKey, catLabel) ->
                                    val isSelected = (selectedFilterCategory == catKey)
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isSelected) Color(0xFF16532B) else Color(0xFFF1F5F9),
                                        border = BorderStroke(1.dp, if (isSelected) Color(0xFF16532B) else Color(0xFFCBD5E1)),
                                        modifier = Modifier.clickable { selectedFilterCategory = catKey }
                                    ) {
                                        Text(
                                            text = catLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = AppFontFamily,
                                            color = if (isSelected) Color.White else Color(0xFF0F172A),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // 5. BUYERS CARDS LIST
                // ==========================================
                items(filteredBuyers) { buyer ->
                    BuyerMarketCard(
                        buyer = buyer,
                        onExecuteTrade = {
                            fulfillmentTargetBuyer = buyer
                            showFulfillmentModal = true
                        },
                        onDialContact = { phone ->
                            try {
                                val cleanNum = phone.replace("[^0-9+]".toRegex(), "")
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNum"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }
            }
        }
    }

    // ==========================================
    // 6. CLEAN WHITE GLASS SELECTION MODALS
    // ==========================================

    // Variety Modal (24 Varieties)
    if (showVarietyModal) {
        VarietyPickerModal(
            currentSelected = selectedVariety,
            onSelect = {
                selectedVariety = it
                showVarietyModal = false
            },
            onDismiss = { showVarietyModal = false }
        )
    }

    // Role Selector Modal
    if (showRoleModal) {
        SimpleListSelectionModal(
            title = "👤 SELECT USER ROLE",
            options = USER_ROLES_LIST,
            selectedOption = selectedRole,
            onSelect = { role ->
                selectedRole = role
                contactPersonName = when {
                    role.contains("Farmer") -> "Ramu (Farmer)"
                    role.contains("Reliance") || role.contains("Fresh") -> "Reliance Procurement Officer"
                    role.contains("Hotels") -> "ITC / Taj Group Executive Chef"
                    role.contains("Chips") -> "Kerala Banana Processing Manager"
                    role.contains("Gulf") -> "Gulf Trade Export Director"
                    else -> "Verified Trading Member"
                }
                showRoleModal = false
            },
            onDismiss = { showRoleModal = false }
        )
    }

    // State Selector Modal (16 States with Search)
    if (showStateModal) {
        StatePickerModal(
            currentSelected = selectedState,
            onSelect = {
                selectedState = it
                showStateModal = false
            },
            onDismiss = { showStateModal = false }
        )
    }

    // Grade Selector Modal
    if (showGradeModal) {
        SimpleListSelectionModal(
            title = "🌾 HARVEST QUALITY GRADE",
            options = QUALITY_GRADES_LIST,
            selectedOption = selectedGrade,
            onSelect = {
                selectedGrade = it
                showGradeModal = false
            },
            onDismiss = { showGradeModal = false }
        )
    }

    // Logistics Selector Modal
    if (showLogisticsModal) {
        val currentOptions = if (currentTradeMode == TradeMode.SELL) sellLogisticsOptions else buyLogisticsOptions
        SimpleListSelectionModal(
            title = "🚚 LOGISTICS & PICKUP OPTION",
            options = currentOptions,
            selectedOption = selectedLogistics,
            onSelect = {
                selectedLogistics = it
                showLogisticsModal = false
            },
            onDismiss = { showLogisticsModal = false }
        )
    }

    // Country Code Selector Modal
    if (showCountryCodeModal) {
        SimpleListSelectionModal(
            title = "🌐 SELECT COUNTRY CODE",
            options = listOf("🇮🇳 +91", "🇦🇪 +971", "🇸🇦 +966", "🇸🇬 +65", "🇺🇸 +1", "🇬🇧 +44"),
            selectedOption = selectedCountryCode,
            onSelect = {
                selectedCountryCode = it
                showCountryCodeModal = false
            },
            onDismiss = { showCountryCodeModal = false }
        )
    }

    // ==========================================
    // 7. ORDER PLACED RECEIPT MODAL
    // ==========================================
    if (showReceiptModal && latestReceiptData != null) {
        val data = latestReceiptData!!
        val qtyDbl = data.minQty.replace(" Tons", "").toDoubleOrNull() ?: 5.0
        val totalVal = formatRupee(qtyDbl * data.offeredPriceTon)

        Dialog(onDismissRequest = { showReceiptModal = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF2E7D32)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎉", fontSize = 38.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (data.tradeMode == TradeMode.SELL) "HARVEST BATCH LISTED LIVE!" else "DIRECT BUYING ORDER PLACED!",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = AppFontFamily,
                        color = Color(0xFF1B5E20),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Your transaction is live on the B2C Marketplace",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFontFamily,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ReceiptRow("🆔 Order Ref ID:", data.id)
                            ReceiptRow("👤 Role / Entity:", data.name)
                            ReceiptRow("📱 Contact Person:", "${data.contactName} (${data.phone})")
                            ReceiptRow("🍌 Banana Variety:", data.requiredVariety)
                            ReceiptRow("📦 Order Quantity:", "${data.minQty} (${data.grade})")
                            ReceiptRow("💰 Direct Rate:", "${formatRupee(data.offeredPriceTon)} / Ton")
                            ReceiptRow("💵 TOTAL ORDER VALUE:", totalVal, isHighlight = true)
                            ReceiptRow("🚚 Logistics:", data.location)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFC8E6C9),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "⚡ STATUS: Live on B2C Marketplace & 100% Escrow Guaranteed",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = AppFontFamily,
                                    color = Color(0xFF1B5E20),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showReceiptModal = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("✅ VIEW LIVE ORDER ON MARKETPLACE", fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color.White)
                    }
                }
            }
        }
    }

    // ==========================================
    // 8. DIRECT TRADE DEAL & PAYMENT CONNECTION HUB
    // ==========================================
    if (showFulfillmentModal && fulfillmentTargetBuyer != null) {
        val target = fulfillmentTargetBuyer!!
        val qtyDbl = target.minQty.replace(" Tons", "").toDoubleOrNull() ?: 5.0
        val totalVal = formatRupee(qtyDbl * target.offeredPriceTon)
        val contractId = "DEAL-${(100000..999999).random()}"
        val targetEmail = target.userEmail.ifBlank { "trader.central@microsun.ai" }
        val targetUpi = target.upiId.ifBlank { "9842109876@upi" }

        LaunchedEffect(contractId) {
            val contractRecord = TradeContractRecord(
                contractId = contractId,
                userId = target.userEmail.ifBlank { currentUser.email },
                counterparty = if (currentUser.name.isNotBlank()) "${currentUser.name} (${currentUser.phone})" else "Verified Direct Trader (${currentUser.phone})",
                varietyName = target.requiredVariety,
                volume = target.minQty,
                agreedPrice = "${formatRupee(target.offeredPriceTon)} / Ton",
                totalEscrow = totalVal,
                status = "PENDING CONFIRMATION",
                deliveryLocation = target.location,
                timestamp = System.currentTimeMillis()
            )
            viewModel.addTradeContract(contractRecord)
        }

        Dialog(onDismissRequest = { showFulfillmentModal = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF16A34A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("⚡", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "DIRECT TRADE & PAYMENT HUB",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = AppFontFamily,
                        color = Color(0xFF15803D),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Connect directly with trader via Email, Phone & UPI",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFontFamily,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 1. Trader Details Box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("👤 TRADER / LISTING OWNER", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF64748B))
                            Text("🏢 ${target.name} (${target.category})", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                            Text("👤 Contact: ${target.contactName}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            Text("📱 Phone: ${target.phone}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                            Text("✉️ Email: $targetEmail", fontSize = 10.5.sp, color = Color(0xFF2563EB))
                            Text("💳 UPI ID: $targetUpi", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2. Deal Details & Valuations
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ReceiptRow("🆔 Deal Ref:", contractId)
                            ReceiptRow("🍌 Banana Cultivar:", target.requiredVariety)
                            ReceiptRow("📦 Quantity Lot:", target.minQty)
                            ReceiptRow("💰 Agreed Price:", "${formatRupee(target.offeredPriceTon)} / Ton")
                            ReceiptRow("💵 TOTAL DEAL VALUE:", totalVal, isHighlight = true)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("⚡ INSTANT DIRECT ACTIONS", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF334155))
                    Spacer(modifier = Modifier.height(6.dp))

                    // Action 1: Send Trade Email
                    Button(
                        onClick = {
                            try {
                                val cleanNum = mobileNumber.replace("[^0-9]".toRegex(), "").let {
                                    if (it.startsWith("91") && it.length > 10) it.substring(2) else it
                                }
                                val senderEmail = userEmailInput.ifBlank { currentUser.email }
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$targetEmail")
                                    putExtra(Intent.EXTRA_SUBJECT, "🍌 MICROSUN Direct Trade Deal: Finalize ${target.requiredVariety} - Ref $contractId")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Hello ${target.contactName},\n\nI have selected your listing on MICROSUN and wish to finalize the trade deal!\n\n📋 DEAL DETAILS:\n• Deal Reference: $contractId\n• Cultivar: ${target.requiredVariety}\n• Quantity: ${target.minQty}\n• Agreed Price: ${formatRupee(target.offeredPriceTon)} / Ton\n• Total Deal Value: $totalVal\n\n👤 MY CONTACT DETAILS:\n• Name: $contactPersonName\n• Phone: $selectedCountryCode $cleanNum\n• Email: $senderEmail\n• Location: $selectedState\n\nPlease confirm availability and confirm 'YES, DEAL COMPLETED' on your MICROSUN app once finalized!"
                                    )
                                }
                                context.startActivity(Intent.createChooser(emailIntent, "Send Trade Email..."))
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Direct Email Offer", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Action 2: Direct Call on Phone
                    Button(
                        onClick = {
                            try {
                                val cleanNum = target.phone.replace("[^0-9+]".toRegex(), "")
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNum"))
                                context.startActivity(dialIntent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Call", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call Trader Directly", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Action 3: Direct UPI Payment
                    Button(
                        onClick = {
                            try {
                                val upiUri = Uri.parse("upi://pay?pa=$targetUpi&pn=${Uri.encode(target.contactName)}&am=5000&cu=INR&tn=Banana%20Advance%20Token")
                                val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
                                context.startActivity(Intent.createChooser(upiIntent, "Pay via UPI (GPay / PhonePe / Paytm)..."))
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = "UPI", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pay via UPI (GPay / PhonePe)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TextButton(
                        onClick = { showFulfillmentModal = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("✕ Close", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}
}

// ==========================================
// SUB-COMPONENTS & DIALOGS
// ==========================================

@Composable
fun StatGlassCard(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(68.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = AppFontFamily,
                color = accentColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                fontFamily = AppFontFamily,
                color = Color(0xFF000000),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BuyerMarketCard(
    buyer: VerifiedBuyerOrder,
    onExecuteTrade: () -> Unit,
    onDialContact: (String) -> Unit
) {
    val isBuyMode = (buyer.tradeMode == TradeMode.BUY)
    val cardBorder = if (buyer.isUserCreated) Color(0xFF16A34A) else if (isBuyMode) Color(0xFF1565C0).copy(alpha = 0.5f) else Color(0xFF2E7D32).copy(alpha = 0.5f)
    val badgeBg = if (isBuyMode) Color(0xFF1565C0) else Color(0xFF2E7D32)
    val tagColor = if (isBuyMode) Color(0xFF0D47A1) else Color(0xFF1B5E20)
    val tagBg = if (buyer.isUserCreated) Color(0xFFDCFCE7) else if (isBuyMode) Color(0xFFE3F2FD) else Color(0xFFE8F5E9)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.90f)),
        border = BorderStroke(1.8.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Avatar, Name, Verified Tag, Price Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = tagBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(buyer.avatar, fontSize = 20.sp)
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buyer.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = AppFontFamily,
                        color = Color(0xFF000000),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = tagBg
                    ) {
                        Text(
                            text = if (buyer.isUserCreated) "👤 MY ACTIVE POSTING" else buyer.verifiedTag,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = AppFontFamily,
                            color = if (buyer.isUserCreated) Color(0xFF15803D) else tagColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = "₹ ${(buyer.offeredPriceTon / 1000).toInt()}/Kg",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = AppFontFamily,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details 2-Column Grid Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🌾 VARIETY", fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF64748B))
                            Text(buyer.requiredVariety, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = tagColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("📦 ORDER VOLUME", fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF64748B))
                            Text("${buyer.minQty} (${buyer.grade})", fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("📍 LOCATION", fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF64748B))
                            Text(buyer.location.split(" (")[0], fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = AppFontFamily, color = Color(0xFF000000), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🚚 LOGISTICS", fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF64748B))
                            Text(if (buyer.location.contains("(")) buyer.location.split("(")[1].replace(")", "") else "Direct Express", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = AppFontFamily, color = Color(0xFF000000), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Contact & Phone Row
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("👤 ${buyer.contactName}", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("📱 ${buyer.phone}", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AppFontFamily, color = tagColor)
                            }
                            IconButton(
                                onClick = { onDialContact(buyer.phone) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Button
            Button(
                onClick = onExecuteTrade,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = badgeBg)
            ) {
                Text(
                    text = if (isBuyMode) "⚡ DIRECT SELL TO BUYER (${formatRupee(buyer.offeredPriceTon)}/TON)" else "🛒 DIRECT BUY OFFER (${formatRupee(buyer.offeredPriceTon)}/TON)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = AppFontFamily,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun VarietyPickerModal(
    currentSelected: BananaVarietyItem,
    onSelect: (BananaVarietyItem) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredVarieties = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            BANANA_VARIETIES_24_CATALOG
        } else {
            BANANA_VARIETIES_24_CATALOG.filter {
                it.name.contains(searchQuery, ignoreCase = true) || it.tag.contains(searchQuery, ignoreCase = true) || it.alt.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(2.dp, Color(0xFF2E7D32)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.80f)
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🍌 SELECT BANANA VARIETY (24)", fontSize = 13.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("🔍 Search by variety name or GI tag...", fontSize = 11.sp, fontFamily = AppFontFamily) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2E7D32),
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedTextColor = Color(0xFF000000),
                        unfocusedTextColor = Color(0xFF000000),
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC)
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = AppFontFamily),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Compact Varieties List (No vertical stretching)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredVarieties) { variety ->
                        val isSelected = (variety.name == currentSelected.name)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFE8F5E9) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.2.dp, if (isSelected) Color(0xFF2E7D32) else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable { onSelect(variety) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(variety.icon, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = variety.name,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = AppFontFamily,
                                            color = Color(0xFF000000),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = variety.alt,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = AppFontFamily,
                                            color = Color(0xFF64748B),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) Color(0xFF2E7D32) else Color(0xFFE2E8F0)
                                ) {
                                    Text(
                                        text = variety.tag,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = AppFontFamily,
                                        color = if (isSelected) Color.White else Color(0xFF16532B),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

@Composable
fun StatePickerModal(
    currentSelected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredStates = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            ALL_16_STATES_B2C
        } else {
            ALL_16_STATES_B2C.filter { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(2.dp, Color(0xFF2E7D32)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📍 SELECT STATE LOCATION (16)", fontSize = 13.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("🔍 Search state / mandi hub...", fontSize = 11.sp, fontFamily = AppFontFamily) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2E7D32),
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedTextColor = Color(0xFF000000),
                        unfocusedTextColor = Color(0xFF000000),
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC)
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = AppFontFamily),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredStates) { stateItem ->
                        val isSelected = (stateItem == currentSelected)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFE8F5E9) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.2.dp, if (isSelected) Color(0xFF2E7D32) else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable { onSelect(stateItem) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stateItem,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = if (isSelected) Color(0xFF1B5E20) else Color(0xFF000000),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleListSelectionModal(
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(2.dp, Color(0xFF2E7D32)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Black, fontFamily = AppFontFamily, color = Color(0xFF000000))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.heightIn(max = 360.dp)
                ) {
                    items(options) { opt ->
                        val isSelected = (opt == selectedOption)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFE8F5E9) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.2.dp, if (isSelected) Color(0xFF2E7D32) else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable { onSelect(opt) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = if (isSelected) Color(0xFF1B5E20) else Color(0xFF000000),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = AppFontFamily,
            color = Color(0xFF475569)
        )
        Text(
            text = value,
            fontSize = if (isHighlight) 12.5.sp else 11.sp,
            fontWeight = FontWeight.Black,
            fontFamily = AppFontFamily,
            color = if (isHighlight) Color(0xFF1B5E20) else Color(0xFF000000),
            textAlign = TextAlign.End
        )
    }
}
