package com.example.microsunmanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.microsunmanagement.data.ClimateEngine
import com.example.microsunmanagement.data.FirebaseRepository
import com.example.microsunmanagement.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class AppViewModel(
    private val firebaseRepo: FirebaseRepository = FirebaseRepository()
) : ViewModel() {

    private val _currentUser = MutableStateFlow(
        User(
            name = "",
            email = "",
            phone = "",
            farmSize = "",
            soilType = "",
            state = "",
            upi = "",
            role = "Farmer",
            isLoggedIn = false
        )
    )
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _userWalletBalance = MutableStateFlow(250000.0) // ₹2,50,000 active trade credit
    val userWalletBalance: StateFlow<Double> = _userWalletBalance.asStateFlow()

    fun topUpWallet(amount: Double) {
        _userWalletBalance.value += amount
    }

    fun withdrawWallet(amount: Double): Boolean {
        return if (_userWalletBalance.value >= amount) {
            _userWalletBalance.value -= amount
            true
        } else false
    }

    private val _adminUsersList = MutableStateFlow<List<User>>(emptyList())
    val adminUsersList: StateFlow<List<User>> = _adminUsersList.asStateFlow()

    private var currentUserListener: com.google.firebase.firestore.ListenerRegistration? = null

    fun attachUserProfileListener(email: String) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank()) return
        currentUserListener?.remove()
        currentUserListener = firebaseRepo.listenToUserProfile(cleanEmail) { updatedUser ->
            if (_currentUser.value.role != "Admin") {
                _currentUser.value = updatedUser
            }
        }
    }

    init {
        // 1. Real-time Firestore Users synchronization: Live update on any add/update/delete
        firebaseRepo.listenToUsers { liveUsers ->
            _adminUsersList.value = liveUsers
        }

        // 2. Real-time Crop Listings synchronization
        firebaseRepo.listenToCropListings { liveListings ->
            if (liveListings.isNotEmpty()) {
                _cropListings.value = liveListings
            }
        }

        // 3. Real-time B2C Orders synchronization
        firebaseRepo.listenToB2COrders { remoteOrders ->
            val parsed = remoteOrders.mapNotNull { data ->
                try {
                    B2CPlatformOrder(
                        id = data["id"] as? String ?: return@mapNotNull null,
                        userEmail = data["userEmail"] as? String ?: "",
                        name = data["name"] as? String ?: "",
                        category = data["category"] as? String ?: "Farmer Live Offer",
                        avatar = data["avatar"] as? String ?: "🌾",
                        requiredVariety = data["requiredVariety"] as? String ?: "",
                        minQty = data["minQty"] as? String ?: "5.0 Tons",
                        offeredPriceTon = (data["offeredPriceTon"] as? Number)?.toDouble() ?: 38000.0,
                        location = data["location"] as? String ?: "",
                        paymentTerm = data["paymentTerm"] as? String ?: "",
                        verifiedTag = data["verifiedTag"] as? String ?: "FARMER LISTED LIVE",
                        grade = data["grade"] as? String ?: "Grade A",
                        isSellOffer = data["isSellOffer"] as? Boolean ?: true,
                        contactName = data["contactName"] as? String ?: "",
                        phone = data["phone"] as? String ?: "+91 9842109876",
                        upiId = data["upiId"] as? String ?: "",
                        isUserCreated = data["isUserCreated"] as? Boolean ?: false,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } catch (_: Exception) { null }
            }
            if (parsed.isNotEmpty()) {
                val combined = parsed + _b2cOrders.value.filter { def -> parsed.none { it.id == def.id } }
                _b2cOrders.value = combined
            }
        }

        // 4. Real-time Equipment Rentals synchronization (aligned with Web equipment_rentals)
        firebaseRepo.listenToRentalListings { remoteRentals ->
            val parsed = remoteRentals.mapNotNull { data ->
                try {
                    val id = data["id"] as? String ?: return@mapNotNull null
                    Equipment(
                        id = id,
                        name = data["name"] as? String ?: "",
                        category = data["category"] as? String ?: "Machinery",
                        ratePerHour = (data["ratePerHour"] as? Number)?.toDouble()
                            ?: (data["rate"] as? Number)?.toDouble()
                            ?: (data["price"] as? Number)?.toDouble() ?: 800.0,
                        location = data["location"] as? String ?: (data["distance"] as? String ?: ""),
                        available = data["available"] as? Boolean ?: true,
                        ownerPhone = data["ownerPhone"] as? String ?: (data["phone"] as? String ?: "")
                    )
                } catch (_: Exception) { null }
            }
            if (parsed.isNotEmpty()) {
                val combined = parsed + _equipmentList.value.filter { def -> parsed.none { it.id == def.id } }
                _equipmentList.value = combined
            }
        }
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("English")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    // ==========================================
    // AGRONOMIC & FARM SELECTION STATE
    // ==========================================
    private val _selectedVariant = MutableStateFlow("Grand Naine (G9)")
    val selectedVariant: StateFlow<String> = _selectedVariant.asStateFlow()

    private val _selectedState = MutableStateFlow("Tamil Nadu")
    val selectedState: StateFlow<String> = _selectedState.asStateFlow()

    private val _selectedDistrict = MutableStateFlow("Trichy (Tiruchirappalli)")
    val selectedDistrict: StateFlow<String> = _selectedDistrict.asStateFlow()

    private val _selectedPlantingMonth = MutableStateFlow("June")
    val selectedPlantingMonth: StateFlow<String> = _selectedPlantingMonth.asStateFlow()

    // Planting time (defaults to current time = starting stage)
    private val _plantingTimestamp = MutableStateFlow(System.currentTimeMillis())
    val plantingTimestamp: StateFlow<Long> = _plantingTimestamp.asStateFlow()

    fun updateSelectedVariant(variant: String) {
        _selectedVariant.value = variant
        _plantingTimestamp.value = System.currentTimeMillis()
    }

    fun updateSelectedRegion(state: String, district: String, month: String) {
        _selectedState.value = state
        _selectedDistrict.value = district
        _selectedPlantingMonth.value = month
    }

    private val _cropListings = MutableStateFlow(
        listOf(
            CropListing(
                id = "1",
                title = "Grand Naine Organic Bananas",
                farmerName = "Ramu",
                location = "Trichy, Tamil Nadu",
                price = "₹35",
                unit = "per kg",
                category = "Bananas",
                phone = "9842109876"
            ),
            CropListing(
                id = "2",
                title = "Fresh Yelakki Banana Bunch",
                farmerName = "Suresh Patel",
                location = "Salem, Tamil Nadu",
                price = "₹55",
                unit = "per kg",
                category = "Bananas",
                phone = "9876543210"
            ),
            CropListing(
                id = "3",
                title = "Premium Red Banana (Sevvazhai)",
                farmerName = "Karthik Raja",
                location = "Madurai, Tamil Nadu",
                price = "₹70",
                unit = "per kg",
                category = "Bananas",
                phone = "9443322110"
            )
        )
    )
    val cropListings: StateFlow<List<CropListing>> = _cropListings.asStateFlow()

    private val _mandiPrices = MutableStateFlow(
        listOf(
            MandiPrice("Grand Naine Banana", "Trichy Central Market", "Trichy", 28.0, 38.0, 34.0, "UP"),
            MandiPrice("Yelakki Banana", "Koyambedu Market", "Chennai", 45.0, 60.0, 52.0, "UP"),
            MandiPrice("Red Banana", "Madurai Mattuthavani", "Madurai", 55.0, 75.0, 68.0, "STABLE"),
            MandiPrice("Nendran Banana", "Coimbatore APMC", "Coimbatore", 40.0, 52.0, 46.0, "DOWN"),
            MandiPrice("Poovan Banana", "Salem Market", "Salem", 25.0, 34.0, 30.0, "UP")
        )
    )
    val mandiPrices: StateFlow<List<MandiPrice>> = _mandiPrices.asStateFlow()

    private val _pestDiseases = MutableStateFlow(
        listOf(
            PestInfo(
                id = "1",
                name = "Panama Wilt (Fusarium)",
                scientificName = "Fusarium oxysporum f. sp. cubense",
                symptoms = listOf("Yellowing of leaf margins", "Buckling of leaves at petiole", "Vascular discoloration in pseudostem"),
                chemicalTreatment = "Drench soil around plant base with Carbendazim 0.1% or Propiconazole 0.1%.",
                organicTreatment = "Apply Trichoderma viride (50g per plant) enriched with neem cake in root zone.",
                severity = "Critical"
            ),
            PestInfo(
                id = "2",
                name = "Black Sigatoka Leaf Spot",
                scientificName = "Pseudocercospora fijiensis",
                symptoms = listOf("Reddish-brown specks on leaf underside", "Dark streaks expanding into necrotic spots", "Premature leaf drying"),
                chemicalTreatment = "Foliar spray of Mancozeb 0.2% or Chlorothalonil mixed with mineral oil spray.",
                organicTreatment = "Spray 1% Neem Oil emulsion or Pseudomonas fluorescens (20g/L) fortnightly.",
                severity = "Moderate"
            ),
            PestInfo(
                id = "3",
                name = "Banana Bunchy Top Virus",
                scientificName = "BBTV (Aphid vector)",
                symptoms = listOf("Narrow, bunched rosette leaves at crown", "Dark green 'dot-dash' streaks along leaf veins", "Stunted growth"),
                chemicalTreatment = "Control aphid vector with Imidacloprid (0.5 ml/L). Eradicate infected plants immediately.",
                organicTreatment = "Apply Neem oil 3% to suppress aphid vector colonies; remove infected suckers.",
                severity = "Critical"
            )
        )
    )
    val pestDiseases: StateFlow<List<PestInfo>> = _pestDiseases.asStateFlow()

    private val _equipmentList = MutableStateFlow(
        listOf(
            Equipment("1", "John Deere 5050D Tractor (50 HP)", "Machinery", 850.0, "Trichy", true, "9842109876"),
            Equipment("2", "Heavy-Duty Rotavator Tiller", "Tillage", 450.0, "Salem", true, "9876543210"),
            Equipment("3", "Agritech Drone Sprayer (10L Tank)", "Drones", 1200.0, "Madurai", true, "9443322110"),
            Equipment("4", "Automatic Chaff Cutter Machine", "Harvesting", 350.0, "Coimbatore", false, "9842112233")
        )
    )
    val equipmentList: StateFlow<List<Equipment>> = _equipmentList.asStateFlow()

    init {
        loadFirestoreListings()
    }

    // ==========================================
    // FIREBASE AUTHENTICATION METHODS
    // ==========================================

    fun signIn(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Please enter both email and password."
            return
        }

        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()

        _isLoading.value = true
        _authError.value = null

        viewModelScope.launch {
            try {
                val result = withTimeoutOrNull(6500L) {
                    firebaseRepo.signIn(cleanEmail, cleanPass)
                } ?: Result.failure(Exception("Connection timed out. Please check your network and try again."))

                result.onSuccess { user ->
                    _currentUser.value = user.copy(role = "Farmer")
                    attachUserProfileListener(cleanEmail)
                    _authError.value = null
                    onSuccess()
                }.onFailure { err ->
                    _authError.value = err.message ?: "Authentication failed."
                }
            } catch (e: Exception) {
                _authError.value = e.message ?: "Authentication error. Please try again."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signInAsAdmin(email: String, pass: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()

        if (cleanEmail.isBlank() || cleanPass.isBlank()) {
            _authError.value = "Please enter both Admin Email and Security Key."
            return
        }

        val isAuthorizedMasterEmail = (cleanEmail == "vikaschowdary.gamer@gmail.com")
        val isMasterKey = cleanPass.equals("MASTER", ignoreCase = true)

        if (!isAuthorizedMasterEmail || !isMasterKey) {
            _authError.value = "Access Denied: Invalid Master Admin Email or Security Key."
            return
        }

        _isLoading.value = true
        _authError.value = null

        viewModelScope.launch {
            try {
                val adminUser = User(
                    name = "Master Admin (Vikas Chowdary)",
                    email = "vikaschowdary.gamer@gmail.com",
                    phone = "8309644006",
                    farmSize = "100.0",
                    soilType = "Alluvial Soil",
                    state = "National Master Control Hub",
                    upi = "vikaschowdary@upi",
                    role = "Admin",
                    isLoggedIn = true
                )
                _currentUser.value = adminUser
                _authError.value = null
                loadAllUsersForAdmin()
                try {
                    firebaseRepo.saveUserProfile(adminUser)
                } catch (_: Exception) {}
                onSuccess()
            } catch (e: Exception) {
                _authError.value = e.message ?: "Admin login error."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAllUsersForAdmin() {
        viewModelScope.launch {
            val remoteUsers = firebaseRepo.fetchAllUsers()
            _adminUsersList.value = remoteUsers
            val advisory = firebaseRepo.fetchPlatformAdvisory()
            if (!advisory.isNullOrBlank()) {
                _platformAdvisory.value = advisory
            }
            val remoteContracts = firebaseRepo.fetchTradeContracts()
            if (!remoteContracts.isNullOrEmpty()) {
                val mapped = remoteContracts.mapNotNull { data ->
                    val cId = data["contractId"] as? String ?: return@mapNotNull null
                    TradeContractRecord(
                        contractId = cId,
                        userId = data["userId"] as? String ?: "",
                        counterparty = data["counterparty"] as? String ?: "",
                        varietyName = data["varietyName"] as? String ?: "Grand Naine (G9)",
                        volume = data["volume"] as? String ?: "5.0 Tons",
                        agreedPrice = data["agreedPrice"] as? String ?: "₹40,000 / Ton",
                        totalEscrow = data["totalEscrow"] as? String ?: "₹2,00,000",
                        status = data["status"] as? String ?: "LOCKED IN ESCROW",
                        deliveryLocation = data["deliveryLocation"] as? String ?: "Trichy APMC Hub",
                        timestamp = (data["timestamp"] as? Long) ?: System.currentTimeMillis()
                    )
                }
                _tradeContracts.value = mapped
            }
        }
    }

    private val _platformAdvisory = MutableStateFlow("🌾 Welcome to MICROSUN Central: Kharif Banana Harvesting Advisory in effect across Southern & Western agricultural corridors.")
    val platformAdvisory: StateFlow<String> = _platformAdvisory.asStateFlow()

    fun updatePlatformAdvisory(newMsg: String) {
        _platformAdvisory.value = newMsg
        viewModelScope.launch {
            firebaseRepo.savePlatformAdvisory(newMsg)
        }
    }

    fun adminUpdateUser(updatedUser: User) {
        _adminUsersList.value = _adminUsersList.value.map {
            if (it.email.equals(updatedUser.email, ignoreCase = true)) updatedUser else it
        }
        viewModelScope.launch {
            firebaseRepo.saveUserProfile(updatedUser)
        }
    }

    fun adminDeleteUser(email: String) {
        _adminUsersList.value = _adminUsersList.value.filterNot { it.email.equals(email, ignoreCase = true) }
        viewModelScope.launch {
            firebaseRepo.deleteUserRecord(email)
        }
    }

    fun adminRegisterNewFarmer(user: User) {
        _adminUsersList.value = listOf(user) + _adminUsersList.value
        viewModelScope.launch {
            firebaseRepo.saveUserProfile(user)
        }
    }

    fun adminToggleEquipmentStatus(eqId: String) {
        _equipmentList.value = _equipmentList.value.map {
            if (it.id == eqId) it.copy(available = !it.available) else it
        }
        val target = _equipmentList.value.find { it.id == eqId }
        if (target != null) {
            val map = mapOf(
                "id" to target.id,
                "name" to target.name,
                "category" to target.category,
                "ratePerHour" to target.ratePerHour,
                "location" to target.location,
                "available" to target.available,
                "ownerPhone" to target.ownerPhone
            )
            viewModelScope.launch {
                firebaseRepo.saveRentalListing(map, target.id)
            }
        }
    }

    fun adminDeleteEquipment(eqId: String) {
        _equipmentList.value = _equipmentList.value.filterNot { it.id == eqId }
        viewModelScope.launch {
            firebaseRepo.deleteRentalListing(eqId)
        }
    }

    fun adminAddEquipment(item: Equipment) {
        _equipmentList.value = listOf(item) + _equipmentList.value
        val map = mapOf(
            "id" to item.id,
            "name" to item.name,
            "category" to item.category,
            "ratePerHour" to item.ratePerHour,
            "location" to item.location,
            "available" to item.available,
            "ownerPhone" to item.ownerPhone
        )
        viewModelScope.launch {
            firebaseRepo.saveRentalListing(map, item.id)
        }
    }

    private val _workersList = MutableStateFlow<List<ManpowerCrew>>(
        listOf(
            ManpowerCrew(
                id = "w1",
                name = "Banana Desuckering & Earthing Crew",
                categoryName = "Field Work",
                size = "4 Skilled Workers",
                rate = 1200,
                unit = "day",
                leader = "Kaliappan & Team",
                phone = "9845011223",
                specialty = "Desuckering, earthing up & bamboo propping support",
                available = true
            ),
            ManpowerCrew(
                id = "w2",
                name = "Land Preparation & Trench Planting Crew",
                categoryName = "Sowing & Planting",
                size = "3 Workers",
                rate = 900,
                unit = "day",
                leader = "Govindappa Labor Group",
                phone = "9512347890",
                specialty = "Pit digging, organic basal manure mixing & TC sucker planting",
                available = true
            ),
            ManpowerCrew(
                id = "w3",
                name = "Banana Bunch Harvesting & Packing Gang",
                categoryName = "Harvesting",
                size = "5 Expert Cutters",
                rate = 1500,
                unit = "day",
                leader = "Murugesan Gang Leader",
                phone = "9876501234",
                specialty = "Bunch cutting, peduncle trimming, foam padding & crate loading",
                available = true
            ),
            ManpowerCrew(
                id = "w4",
                name = "Skilled Drone & Power Spraying Team",
                categoryName = "Crop Care",
                size = "2 Certified Techs",
                rate = 800,
                unit = "acre",
                leader = "Vetri Agri Solutions",
                phone = "9442211334",
                specialty = "Foliar fertilizer spraying, pseudostem injection & bio-pesticides",
                available = true
            )
        )
    )
    val workersList: StateFlow<List<ManpowerCrew>> = _workersList.asStateFlow()

    fun adminToggleWorkerStatus(workerId: String) {
        _workersList.value = _workersList.value.map {
            if (it.id == workerId) it.copy(available = !it.available) else it
        }
    }

    fun adminDeleteWorker(workerId: String) {
        _workersList.value = _workersList.value.filterNot { it.id == workerId }
    }

    fun adminAddWorker(crew: ManpowerCrew) {
        _workersList.value = listOf(crew) + _workersList.value
    }

    fun adminVerifyB2COrder(orderId: String) {
        _b2cOrders.value = _b2cOrders.value.map {
            if (it.id == orderId) it.copy(verifiedTag = "✅ VERIFIED BY ADMIN") else it
        }
        val target = _b2cOrders.value.find { it.id == orderId }
        if (target != null) {
            val orderMap = mapOf(
                "id" to target.id,
                "userEmail" to target.userEmail,
                "name" to target.name,
                "category" to target.category,
                "requiredVariety" to target.requiredVariety,
                "minQty" to target.minQty,
                "offeredPriceTon" to target.offeredPriceTon,
                "location" to target.location,
                "contactName" to target.contactName,
                "phone" to target.phone,
                "grade" to target.grade,
                "avatar" to target.avatar,
                "verifiedTag" to target.verifiedTag,
                "isSellOffer" to target.isSellOffer,
                "isUserCreated" to target.isUserCreated,
                "createdAt" to target.createdAt
            )
            viewModelScope.launch {
                firebaseRepo.saveB2COrder(orderMap, target.id)
            }
        }
    }

    fun signUp(
        email: String,
        pass: String,
        fullName: String,
        phone: String = "",
        farmSize: String,
        soilType: String,
        onSuccess: () -> Unit
    ) {
        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Please fill in all required fields."
            return
        }

        _isLoading.value = true
        _authError.value = null

        viewModelScope.launch {
            try {
                val result = withTimeoutOrNull(8500L) {
                    firebaseRepo.signUp(email, pass, fullName, phone, farmSize, soilType)
                } ?: Result.failure(Exception("Registration timed out. Please check your connection and try again."))

                result.onSuccess { user ->
                    _currentUser.value = user
                    attachUserProfileListener(email)
                    _authError.value = null
                    // Also merge into admin directory list so Master Admin sees this new user immediately in realtime!
                    _adminUsersList.value = listOf(user) + _adminUsersList.value.filterNot { it.email.equals(user.email, true) }
                    onSuccess()
                }.onFailure { err ->
                    _authError.value = err.message ?: "Registration failed."
                }
            } catch (e: Exception) {
                _authError.value = e.message ?: "Registration error. Please try again."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendPasswordReset(email: String, onComplete: (Boolean, String) -> Unit) {
        if (email.isBlank()) {
            onComplete(false, "Please enter your email address first.")
            return
        }
        viewModelScope.launch {
            val result = firebaseRepo.sendPasswordReset(email)
            result.onSuccess {
                onComplete(true, "Password reset link sent to $email!")
            }.onFailure { err ->
                onComplete(false, err.message ?: "Failed to send password reset email.")
            }
        }
    }

    fun signOut() {
        firebaseRepo.signOut()
        _currentUser.value = User(isLoggedIn = false)
    }

    fun clearAuthError() {
        _authError.value = null
    }

    // ==========================================
    // FIRESTORE SYNC METHODS
    // ==========================================

    private fun loadFirestoreListings() {
        viewModelScope.launch {
            val remoteListings = firebaseRepo.fetchCropListings()
            if (!remoteListings.isNullOrEmpty()) {
                _cropListings.value = remoteListings
            }
            val remoteOrders = firebaseRepo.fetchB2COrders()
            if (!remoteOrders.isNullOrEmpty()) {
                val parsed = remoteOrders.mapNotNull { data ->
                    try {
                        B2CPlatformOrder(
                            id = data["id"] as? String ?: return@mapNotNull null,
                            userEmail = data["userEmail"] as? String ?: "",
                            name = data["name"] as? String ?: "",
                            category = data["category"] as? String ?: "Farmer Live Offer",
                            avatar = data["avatar"] as? String ?: "🌾",
                            requiredVariety = data["requiredVariety"] as? String ?: "",
                            minQty = data["minQty"] as? String ?: "5.0 Tons",
                            offeredPriceTon = (data["offeredPriceTon"] as? Number)?.toDouble() ?: 38000.0,
                            location = data["location"] as? String ?: "",
                            paymentTerm = data["paymentTerm"] as? String ?: "",
                            verifiedTag = data["verifiedTag"] as? String ?: "FARMER LISTED LIVE",
                            grade = data["grade"] as? String ?: "Grade A",
                            isSellOffer = data["isSellOffer"] as? Boolean ?: true,
                            contactName = data["contactName"] as? String ?: "",
                            phone = data["phone"] as? String ?: "",
                            upiId = data["upiId"] as? String ?: "",
                            isUserCreated = data["isUserCreated"] as? Boolean ?: true,
                            createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                if (parsed.isNotEmpty()) {
                    val combined = parsed + _b2cOrders.value.filter { def -> parsed.none { it.id == def.id } }
                    _b2cOrders.value = combined
                }
            }
        }
    }

    fun updateLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    fun updateUserProfile(name: String, phone: String, farmSize: String, soilType: String, upi: String) {
        val updated = _currentUser.value.copy(
            name = name,
            phone = phone,
            farmSize = farmSize,
            soilType = soilType,
            upi = upi
        )
        _currentUser.value = updated

        // Sync to Firestore in background
        viewModelScope.launch {
            firebaseRepo.saveUserProfile(updated)
        }
    }

    fun updateFullUserProfile(updatedUser: User) {
        _currentUser.value = updatedUser
        viewModelScope.launch {
            firebaseRepo.saveUserProfile(updatedUser)
        }
    }

    fun resetProfileToDefaults() {
        val defaultUser = User(
            name = "Ramu",
            email = _currentUser.value.email.ifBlank { "ramu.farmer@microsun.ai" },
            phone = "9842109876",
            farmSize = "12.5",
            soilType = "Red Loamy Soil",
            state = "Tamil Nadu (Trichy)",
            upi = "ramu.farmer@upi",
            role = "Farmer",
            district = "Trichy / Lalgudi Block",
            primaryVariety = "Grand Naine (G9)",
            irrigationType = "Automated Precision Drip",
            plantingDate = "2025-10-15",
            harvestDate = "2026-08-01",
            bankAcc = "918237465012",
            ifscCode = "SBIN0004812",
            bankName = "State Bank of India - Trichy Main",
            giTag = "Sirumalai Hill GI Tag Certified",
            organicCert = "APEDA Certified Organic Producer",
            fssai = "10020042000123",
            packagingStandard = "Export Corrugated Cartons (13.5 Kg)",
            smsAlerts = true,
            buyerAlerts = true,
            escrowAlerts = true,
            farmerId = "IND-TN-98421098",
            isLoggedIn = true
        )
        _currentUser.value = defaultUser
        viewModelScope.launch {
            firebaseRepo.saveUserProfile(defaultUser)
        }
    }

    fun addCropListing(title: String, price: String, unit: String, category: String, location: String) {
        val newListing = CropListing(
            id = System.currentTimeMillis().toString(),
            title = title,
            farmerName = _currentUser.value.name,
            location = location,
            price = "₹$price",
            unit = unit,
            category = category,
            phone = _currentUser.value.phone
        )
        _cropListings.value = listOf(newListing) + _cropListings.value

        // Sync to Firestore database
        viewModelScope.launch {
            firebaseRepo.addCropListing(newListing)
        }
    }

    // ==========================================
    // B2C PRODUCE SELLING & ORDERS DATABASE
    // ==========================================

    private val _b2cOrders = MutableStateFlow<List<B2CPlatformOrder>>(
        listOf(
            B2CPlatformOrder(
                id = "b1",
                userEmail = "procurement@reliancefresh.in",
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
                phone = "+91 9842001122",
                upiId = "reliancefresh@upi",
                isSellOffer = false
            ),
            B2CPlatformOrder(
                id = "b2",
                userEmail = "procure@bigbasket.com",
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
                upiId = "bigbasket@upi",
                isSellOffer = false
            ),
            B2CPlatformOrder(
                id = "b3",
                userEmail = "fnb.chef@itchotels.in",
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
                upiId = "itchotels@upi",
                isSellOffer = false
            ),
            B2CPlatformOrder(
                id = "b4",
                userEmail = "operations@keralachips.com",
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
                upiId = "keralachips@upi",
                isSellOffer = false
            ),
            B2CPlatformOrder(
                id = "b5",
                userEmail = "procurement@saravanabhavan.com",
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
                upiId = "saravanabhavan@upi",
                isSellOffer = false
            ),
            B2CPlatformOrder(
                id = "b6",
                userEmail = "trade@gulfagroexports.com",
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
                upiId = "gulfagro@upi",
                isSellOffer = false
            )
        )
    )
    val b2cOrders: StateFlow<List<B2CPlatformOrder>> = _b2cOrders.asStateFlow()

    private val _tradeContracts = MutableStateFlow<List<TradeContractRecord>>(
        listOf(
            TradeContractRecord(
                contractId = "ESC-TN-2026-089",
                userId = "ramu.farmer@microsun.ai",
                counterparty = "Gulf & Middle East Agro Exporters Ltd",
                varietyName = "Grand Naine (G9)",
                volume = "10.0 Tons",
                agreedPrice = "₹42,000 / Ton",
                totalEscrow = "₹4,20,000",
                status = "LOCKED IN ESCROW",
                deliveryLocation = "Tuticorin Port Packhouse"
            ),
            TradeContractRecord(
                contractId = "ESC-KL-2026-092",
                userId = "farooq.kerala@agroexports.com",
                counterparty = "Calicut Banana Chips Processing Cluster",
                varietyName = "Nendran (Kerala Chips Grade)",
                volume = "5.0 Tons",
                agreedPrice = "₹68,000 / Ton",
                totalEscrow = "₹3,40,000",
                status = "IN TRANSIT",
                deliveryLocation = "Palakkad Factory Hub"
            ),
            TradeContractRecord(
                contractId = "ESC-KA-2026-095",
                userId = "suresh.patel@agro.in",
                counterparty = "BigBasket Fresh Farm Sourcing Hub",
                varietyName = "Yelakki / Ney Poovan",
                volume = "2.5 Tons",
                agreedPrice = "₹85,000 / Ton",
                totalEscrow = "₹2,12,500",
                status = "DISBURSED TO FARMER",
                deliveryLocation = "Bengaluru Central APMC"
            )
        )
    )
    val tradeContracts: StateFlow<List<TradeContractRecord>> = _tradeContracts.asStateFlow()

    fun adminUpdateContractStatus(contractId: String, newStatus: String) {
        _tradeContracts.value = _tradeContracts.value.map {
            if (it.contractId == contractId) it.copy(status = newStatus) else it
        }
        val target = _tradeContracts.value.find { it.contractId == contractId }
        if (target != null) {
            viewModelScope.launch {
                val contractMap = hashMapOf(
                    "contractId" to target.contractId,
                    "userId" to target.userId,
                    "counterparty" to target.counterparty,
                    "varietyName" to target.varietyName,
                    "volume" to target.volume,
                    "agreedPrice" to target.agreedPrice,
                    "totalEscrow" to target.totalEscrow,
                    "status" to target.status,
                    "deliveryLocation" to target.deliveryLocation,
                    "timestamp" to target.timestamp
                )
                firebaseRepo.saveTradeContract(contractMap, target.contractId)
            }
        }
    }

    fun adminDeleteContract(contractId: String) {
        _tradeContracts.value = _tradeContracts.value.filterNot { it.contractId == contractId }
        viewModelScope.launch {
            firebaseRepo.deleteTradeContract(contractId)
        }
    }

    fun adminAddTradeContract(contract: TradeContractRecord) {
        _tradeContracts.value = listOf(contract) + _tradeContracts.value
        viewModelScope.launch {
            val contractMap = hashMapOf(
                "contractId" to contract.contractId,
                "userId" to contract.userId,
                "counterparty" to contract.counterparty,
                "varietyName" to contract.varietyName,
                "volume" to contract.volume,
                "agreedPrice" to contract.agreedPrice,
                "totalEscrow" to contract.totalEscrow,
                "status" to contract.status,
                "deliveryLocation" to contract.deliveryLocation,
                "timestamp" to contract.timestamp
            )
            firebaseRepo.saveTradeContract(contractMap, contract.contractId)
        }
    }

    fun postB2COrder(order: B2CPlatformOrder) {
        _b2cOrders.value = listOf(order) + _b2cOrders.value
        viewModelScope.launch {
            val orderMap = hashMapOf(
                "id" to order.id,
                "userEmail" to order.userEmail,
                "name" to order.name,
                "category" to order.category,
                "avatar" to order.avatar,
                "requiredVariety" to order.requiredVariety,
                "minQty" to order.minQty,
                "offeredPriceTon" to order.offeredPriceTon,
                "location" to order.location,
                "paymentTerm" to order.paymentTerm,
                "verifiedTag" to order.verifiedTag,
                "grade" to order.grade,
                "isSellOffer" to order.isSellOffer,
                "contactName" to order.contactName,
                "phone" to order.phone,
                "upiId" to order.upiId,
                "isUserCreated" to true,
                "createdAt" to order.createdAt
            )
            firebaseRepo.saveB2COrder(orderMap, order.id)
        }
    }

    fun deleteB2COrder(orderId: String) {
        _b2cOrders.value = _b2cOrders.value.filter { it.id != orderId }
        viewModelScope.launch {
            firebaseRepo.deleteB2COrder(orderId)
        }
    }

    fun userConfirmDeal(contractId: String, completed: Boolean) {
        if (completed) {
            adminUpdateContractStatus(contractId, "COMPLETED & SETTLED")
        } else {
            adminDeleteContract(contractId)
        }
    }

    fun addTradeContract(contract: TradeContractRecord) {
        _tradeContracts.value = listOf(contract) + _tradeContracts.value
        viewModelScope.launch {
            val contractMap = hashMapOf(
                "contractId" to contract.contractId,
                "userId" to contract.userId,
                "counterparty" to contract.counterparty,
                "varietyName" to contract.varietyName,
                "volume" to contract.volume,
                "agreedPrice" to contract.agreedPrice,
                "totalEscrow" to contract.totalEscrow,
                "status" to contract.status,
                "deliveryLocation" to contract.deliveryLocation,
                "timestamp" to contract.timestamp
            )
            firebaseRepo.saveTradeContract(contractMap, contract.contractId)
        }
    }
}
