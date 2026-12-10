package com.example.microsunmanagement.data

import com.example.microsunmanagement.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val currentFirebaseUser get() = auth.currentUser

    // Helper: Clean document key for Firestore
    private fun cleanDocKey(key: String): String {
        return key.trim().lowercase().replace(Regex("[#$\\[\\]/]"), "_")
    }

    // ==========================================
    // FIREBASE AUTHENTICATION
    // ==========================================

    suspend fun signIn(email: String, pass: String): Result<User> {
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()

        if (cleanEmail.isEmpty() || cleanPass.isEmpty()) {
            return Result.failure(Exception("Please enter your email and password."))
        }

        // 1. Authenticate strictly with Firebase Authentication
        var authException: Exception? = null
        val authSuccess = try {
            val authResult = auth.signInWithEmailAndPassword(cleanEmail, cleanPass).await()
            authResult.user != null
        } catch (authEx: Exception) {
            authException = authEx
            false
        }

        if (!authSuccess) {
            val errMsg = authException?.message ?: ""
            if (errMsg.contains("network-request-failed", ignoreCase = true)) {
                return Result.failure(Exception("Network connection issue. Please check your internet connection."))
            }
            if (errMsg.contains("invalid-credential", ignoreCase = true) ||
                errMsg.contains("wrong-password", ignoreCase = true) ||
                errMsg.contains("user-not-found", ignoreCase = true)) {
                val existsInDb = try {
                    val d = firestore.collection("users").document(cleanDocKey(cleanEmail)).get().await()
                    if (d.exists()) true else !firestore.collection("users").whereEqualTo("email", cleanEmail).limit(1).get().await().isEmpty
                } catch (_: Exception) { false }
                return if (!existsInDb) {
                    Result.failure(Exception("No user found with this email. Please sign up."))
                } else {
                    Result.failure(Exception("Incorrect password. Please check and try again."))
                }
            }
            return Result.failure(Exception(mapFirebaseError(authException ?: Exception("Invalid email or password."))))
        }

        // 2. Verify user profile exists in Firestore database
        var firestoreUser: User? = null
        try {
            var doc = firestore.collection("users").document(cleanDocKey(cleanEmail)).get().await()
            if (!doc.exists()) {
                val qSnap = firestore.collection("users").whereEqualTo("email", cleanEmail).limit(1).get().await()
                if (!qSnap.isEmpty) {
                    doc = qSnap.documents.first()
                }
            }
            if (doc.exists()) {
                val data = doc.data
                firestoreUser = User(
                    name = data?.get("name") as? String ?: (data?.get("fullName") as? String ?: cleanEmail.substringBefore("@")),
                    email = cleanEmail,
                    phone = data?.get("phone") as? String ?: (data?.get("mobileNumber") as? String ?: ""),
                    farmSize = data?.get("farmSize") as? String ?: "",
                    soilType = data?.get("soilType") as? String ?: "",
                    state = data?.get("state") as? String ?: "",
                    upi = data?.get("upi") as? String ?: "",
                    role = data?.get("role") as? String ?: "Farmer",
                    district = data?.get("district") as? String ?: "",
                    primaryVariety = data?.get("primaryVariety") as? String ?: (data?.get("cropVariety") as? String ?: ""),
                    irrigationType = data?.get("irrigationType") as? String ?: "",
                    plantingDate = data?.get("plantingDate") as? String ?: "",
                    harvestDate = data?.get("harvestDate") as? String ?: "",
                    bankAcc = data?.get("bankAcc") as? String ?: "",
                    ifscCode = data?.get("ifscCode") as? String ?: "",
                    bankName = data?.get("bankName") as? String ?: "",
                    giTag = data?.get("giTag") as? String ?: "",
                    organicCert = data?.get("organicCert") as? String ?: "",
                    fssai = data?.get("fssai") as? String ?: "",
                    packagingStandard = data?.get("packagingStandard") as? String ?: "",
                    smsAlerts = (data?.get("smsAlerts") as? Boolean) ?: true,
                    buyerAlerts = (data?.get("buyerAlerts") as? Boolean) ?: true,
                    escrowAlerts = (data?.get("escrowAlerts") as? Boolean) ?: true,
                    farmerId = data?.get("farmerId") as? String ?: "",
                    isLoggedIn = true
                )
            }
        } catch (_: Exception) {}

        val finalUser = firestoreUser ?: User(
            name = auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
                ?: cleanEmail.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() },
            email = cleanEmail,
            farmSize = "",
            soilType = "",
            state = "",
            upi = "",
            role = "Farmer",
            isLoggedIn = true
        ).also { rebuilt ->
            saveUserProfile(rebuilt)
        }

        return Result.success(finalUser)
    }

    suspend fun signUp(
        email: String,
        pass: String,
        fullName: String,
        phone: String = "",
        farmSize: String,
        soilType: String
    ): Result<User> {
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()
        val cleanPhone = phone.trim()

        if (cleanEmail.isEmpty() || cleanPass.isEmpty()) {
            return Result.failure(Exception("Please fill in all required fields."))
        }

        if (cleanPass.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters long."))
        }

        // 1. Strict real-time check: Check if user already exists in Firestore!
        try {
            val doc = firestore.collection("users").document(cleanDocKey(cleanEmail)).get().await()
            if (doc.exists()) {
                return Result.failure(Exception("An account with this email already exists. Please sign in instead."))
            }
        } catch (_: Exception) {}

        // 2. Create in Firebase Auth
        try {
            auth.createUserWithEmailAndPassword(cleanEmail, cleanPass).await()
        } catch (e: Exception) {
            val errMsg = e.message ?: ""
            if (errMsg.contains("email-already-in-use", ignoreCase = true) || errMsg.contains("collision", ignoreCase = true)) {
                try {
                    auth.signInWithEmailAndPassword(cleanEmail, cleanPass).await()
                } catch (_: Exception) {
                    return Result.failure(Exception("This email is already registered in Firebase Authentication. Please Sign In with your existing password, or use Forgot Password."))
                }
            } else {
                return Result.failure(Exception(mapFirebaseError(e)))
            }
        }

        val newUser = User(
            name = fullName.trim().ifEmpty { cleanEmail.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() } },
            email = cleanEmail,
            phone = cleanPhone,
            farmSize = farmSize.trim(),
            soilType = soilType.trim(),
            state = "",
            upi = "",
            role = "Farmer",
            isLoggedIn = true
        )

        // 3. Save profile to Firestore in real-time (without plaintext password)
        saveUserProfile(newUser)

        return Result.success(newUser)
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email.trim().lowercase()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Could not send password reset email."))
        }
    }

    fun signOut() {
        try {
            auth.signOut()
        } catch (_: Exception) {}
    }

    // ==========================================
    // CLOUD FIRESTORE DATABASE
    // ==========================================

    suspend fun saveUserProfile(user: User, password: String? = null): Boolean {
        return try {
            val userMap = hashMapOf<String, Any>(
                "name" to user.name,
                "fullName" to user.name,
                "email" to user.email,
                "phone" to user.phone,
                "mobileNumber" to user.phone,
                "farmSize" to user.farmSize,
                "soilType" to user.soilType,
                "state" to user.state,
                "upi" to user.upi,
                "upiId" to user.upi,
                "role" to user.role,
                "district" to user.district,
                "primaryVariety" to user.primaryVariety,
                "cropVariety" to user.primaryVariety,
                "irrigationType" to user.irrigationType,
                "irrigation" to user.irrigationType,
                "plantingDate" to user.plantingDate,
                "harvestDate" to user.harvestDate,
                "bankAcc" to user.bankAcc,
                "ifscCode" to user.ifscCode,
                "ifsc" to user.ifscCode,
                "bankName" to user.bankName,
                "giTag" to user.giTag,
                "organicCert" to user.organicCert,
                "fssai" to user.fssai,
                "packagingStandard" to user.packagingStandard,
                "smsAlerts" to user.smsAlerts,
                "buyerAlerts" to user.buyerAlerts,
                "escrowAlerts" to user.escrowAlerts,
                "farmerId" to user.farmerId,
                "updatedAt" to System.currentTimeMillis()
            )

            if (user.email.isNotBlank()) {
                val emailDocId = cleanDocKey(user.email)
                firestore.collection("users").document(emailDocId).set(userMap, SetOptions.merge()).await()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchUserProfile(email: String): User? {
        return try {
            val docId = cleanDocKey(email)
            val snapshot = firestore.collection("users").document(docId).get().await()
            if (snapshot.exists()) {
                val data = snapshot.data
                User(
                    name = data?.get("name") as? String ?: "Ramu",
                    email = data?.get("email") as? String ?: email,
                    phone = data?.get("phone") as? String ?: "9842109876",
                    farmSize = data?.get("farmSize") as? String ?: "12.5",
                    soilType = data?.get("soilType") as? String ?: "Red Loamy Soil",
                    state = data?.get("state") as? String ?: "Tamil Nadu (Trichy)",
                    upi = data?.get("upi") as? String ?: "ramu.farmer@upi",
                    role = data?.get("role") as? String ?: "Farmer",
                    district = data?.get("district") as? String ?: "Trichy / Lalgudi Block",
                    primaryVariety = data?.get("primaryVariety") as? String ?: "Grand Naine (G9)",
                    irrigationType = data?.get("irrigationType") as? String ?: "Automated Precision Drip",
                    plantingDate = data?.get("plantingDate") as? String ?: "2025-10-15",
                    harvestDate = data?.get("harvestDate") as? String ?: "2026-08-01",
                    bankAcc = data?.get("bankAcc") as? String ?: "918237465012",
                    ifscCode = data?.get("ifscCode") as? String ?: "SBIN0004812",
                    bankName = data?.get("bankName") as? String ?: "State Bank of India - Trichy Main",
                    giTag = data?.get("giTag") as? String ?: "Sirumalai Hill GI Tag Certified",
                    organicCert = data?.get("organicCert") as? String ?: "APEDA Certified Organic Producer",
                    fssai = data?.get("fssai") as? String ?: "10020042000123",
                    packagingStandard = data?.get("packagingStandard") as? String ?: "Export Corrugated Cartons (13.5 Kg)",
                    smsAlerts = (data?.get("smsAlerts") as? Boolean) ?: true,
                    buyerAlerts = (data?.get("buyerAlerts") as? Boolean) ?: true,
                    escrowAlerts = (data?.get("escrowAlerts") as? Boolean) ?: true,
                    farmerId = data?.get("farmerId") as? String ?: "IND-TN-98421098",
                    isLoggedIn = true
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun listenToUsers(onUsersChanged: (List<User>) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        return try {
            firestore.collection("users").addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val seenEmails = mutableSetOf<String>()
                    val users = snapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        val email = (data["email"] as? String)?.trim()?.lowercase() ?: ""
                        if (email.isNotBlank()) {
                            if (seenEmails.contains(email)) return@mapNotNull null
                            seenEmails.add(email)
                        }
                        User(
                            name = data["name"] as? String ?: (data["fullName"] as? String ?: "Farmer Partner"),
                            email = email,
                            phone = data["phone"] as? String ?: (data["mobileNumber"] as? String ?: ""),
                            farmSize = data["farmSize"] as? String ?: "5.0",
                            soilType = data["soilType"] as? String ?: "Red Loamy Soil",
                            state = data["state"] as? String ?: "Tamil Nadu",
                            upi = data["upi"] as? String ?: (data["upiId"] as? String ?: ""),
                            role = data["role"] as? String ?: "Farmer",
                            district = data["district"] as? String ?: "Trichy / Lalgudi Block",
                            primaryVariety = data["primaryVariety"] as? String ?: (data["cropVariety"] as? String ?: "Grand Naine (G9)"),
                            irrigationType = data["irrigationType"] as? String ?: "Automated Precision Drip",
                            plantingDate = data["plantingDate"] as? String ?: "2025-10-15",
                            harvestDate = data["harvestDate"] as? String ?: "2026-08-01",
                            bankAcc = data["bankAcc"] as? String ?: "",
                            ifscCode = data["ifscCode"] as? String ?: (data["ifsc"] as? String ?: ""),
                            bankName = data["bankName"] as? String ?: "State Bank of India - Trichy Main",
                            giTag = data["giTag"] as? String ?: "",
                            organicCert = data["organicCert"] as? String ?: "",
                            fssai = data["fssai"] as? String ?: "",
                            packagingStandard = data["packagingStandard"] as? String ?: "Export Corrugated Cartons (13.5 Kg)",
                            smsAlerts = (data["smsAlerts"] as? Boolean) ?: true,
                            buyerAlerts = (data["buyerAlerts"] as? Boolean) ?: true,
                            escrowAlerts = (data["escrowAlerts"] as? Boolean) ?: true,
                            farmerId = data["farmerId"] as? String ?: "IND-TN-${(email.hashCode() and 0x7FFFFFFF) % 100000000}",
                            isLoggedIn = true
                        )
                    }
                    onUsersChanged(users)
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun fetchAllUsers(): List<User> {
        return try {
            val snapshot = firestore.collection("users").get().await()
            val seenEmails = mutableSetOf<String>()
            if (!snapshot.isEmpty) {
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val email = (data["email"] as? String)?.trim()?.lowercase() ?: ""
                    if (email.isNotBlank()) {
                        if (seenEmails.contains(email)) return@mapNotNull null
                        seenEmails.add(email)
                    }
                    User(
                        name = data["name"] as? String ?: (data["fullName"] as? String ?: "Farmer Partner"),
                        email = email,
                        phone = data["phone"] as? String ?: (data["mobileNumber"] as? String ?: ""),
                        farmSize = data["farmSize"] as? String ?: "5.0",
                        soilType = data["soilType"] as? String ?: "Red Loamy Soil",
                        state = data["state"] as? String ?: "Tamil Nadu",
                        upi = data["upi"] as? String ?: (data["upiId"] as? String ?: ""),
                        role = data["role"] as? String ?: "Farmer",
                        district = data["district"] as? String ?: "Trichy / Lalgudi Block",
                        primaryVariety = data["primaryVariety"] as? String ?: (data["cropVariety"] as? String ?: "Grand Naine (G9)"),
                        irrigationType = data["irrigationType"] as? String ?: "Automated Precision Drip",
                        plantingDate = data["plantingDate"] as? String ?: "2025-10-15",
                        harvestDate = data["harvestDate"] as? String ?: "2026-08-01",
                        bankAcc = data["bankAcc"] as? String ?: "",
                        ifscCode = data["ifscCode"] as? String ?: (data["ifsc"] as? String ?: ""),
                        bankName = data["bankName"] as? String ?: "State Bank of India - Trichy Main",
                        giTag = data["giTag"] as? String ?: "",
                        organicCert = data["organicCert"] as? String ?: "",
                        fssai = data["fssai"] as? String ?: "",
                        packagingStandard = data["packagingStandard"] as? String ?: "Export Corrugated Cartons (13.5 Kg)",
                        smsAlerts = (data["smsAlerts"] as? Boolean) ?: true,
                        buyerAlerts = (data["buyerAlerts"] as? Boolean) ?: true,
                        escrowAlerts = (data["escrowAlerts"] as? Boolean) ?: true,
                        farmerId = data["farmerId"] as? String ?: "IND-TN-${(email.hashCode() and 0x7FFFFFFF) % 100000000}",
                        isLoggedIn = true
                    )
                }
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchCropListings(): List<CropListing>? {
        return try {
            val snapshot = firestore.collection("crop_listings").get().await()
            if (!snapshot.isEmpty) {
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    CropListing(
                        id = doc.id,
                        title = data["title"] as? String ?: "Bananas",
                        farmerName = data["farmerName"] as? String ?: "Farmer",
                        location = data["location"] as? String ?: "Tamil Nadu",
                        price = data["price"] as? String ?: "₹35",
                        unit = data["unit"] as? String ?: "per kg",
                        category = data["category"] as? String ?: "Bananas",
                        phone = data["phone"] as? String ?: ""
                    )
                }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addCropListing(listing: CropListing): Boolean {
        return try {
            val docMap = hashMapOf(
                "title" to listing.title,
                "farmerName" to listing.farmerName,
                "location" to listing.location,
                "price" to listing.price,
                "unit" to listing.unit,
                "category" to listing.category,
                "phone" to listing.phone,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection("crop_listings").add(docMap).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // B2C PRODUCE ORDERS & LISTINGS DATABASE
    // ==========================================

    suspend fun saveB2COrder(orderMap: Map<String, Any>, orderId: String): Boolean {
        return try {
            firestore.collection("b2c_orders").document(orderId).set(orderMap, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteB2COrder(orderId: String): Boolean {
        return try {
            firestore.collection("b2c_orders").document(orderId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchB2COrders(): List<Map<String, Any>>? {
        return try {
            val snapshot = firestore.collection("b2c_orders").get().await()
            if (!snapshot.isEmpty) {
                snapshot.documents.mapNotNull { it.data }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // ==========================================
    // RENTROX EQUIPMENT & MANPOWER DATABASE
    // ==========================================

    suspend fun saveRentalListing(listingMap: Map<String, Any>, listingId: String): Boolean {
        return try {
            firestore.collection("equipment_rentals").document(listingId).set(listingMap, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteRentalListing(listingId: String): Boolean {
        return try {
            firestore.collection("equipment_rentals").document(listingId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchRentalListings(): List<Map<String, Any>>? {
        return try {
            val snapshot = firestore.collection("equipment_rentals").get().await()
            if (!snapshot.isEmpty) {
                snapshot.documents.mapNotNull { it.data }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // ==========================================
    // ESCROW TRADE CONTRACTS DATABASE
    // ==========================================

    suspend fun saveTradeContract(contractMap: Map<String, Any>, contractId: String): Boolean {
        return try {
            firestore.collection("trade_contracts").document(contractId).set(contractMap, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchTradeContracts(): List<Map<String, Any>>? {
        return try {
            val snapshot = firestore.collection("trade_contracts").get().await()
            if (!snapshot.isEmpty) {
                snapshot.documents.mapNotNull { it.data }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteTradeContract(contractId: String): Boolean {
        return try {
            firestore.collection("trade_contracts").document(contractId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // ADMIN PLATFORM ADVISORY & SYSTEM CONTROL
    // ==========================================

    suspend fun savePlatformAdvisory(advisory: String): Boolean {
        return try {
            val map = mapOf(
                "message" to advisory,
                "timestamp" to System.currentTimeMillis(),
                "updatedAt" to java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).format(java.util.Date())
            )
            // Write to both platform_advisory/main and system_config/platform_advisory for seamless Web & Mobile sync
            firestore.collection("platform_advisory").document("main").set(map, SetOptions.merge()).await()
            firestore.collection("system_config").document("platform_advisory").set(map, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchPlatformAdvisory(): String? {
        return try {
            val doc = firestore.collection("platform_advisory").document("main").get().await()
            if (doc.exists() && doc.getString("message") != null) {
                doc.getString("message")
            } else {
                val legacyDoc = firestore.collection("system_config").document("platform_advisory").get().await()
                legacyDoc.getString("message")
            }
        } catch (e: Exception) {
            null
        }
    }

    // ==========================================
    // REAL-TIME FIRESTORE SNAPSHOT LISTENERS
    // ==========================================

    fun listenToUserProfile(email: String, onUserChanged: (User) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank()) return null
        return try {
            firestore.collection("users").document(cleanDocKey(cleanEmail)).addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                val data = snapshot.data ?: return@addSnapshotListener
                val user = User(
                    name = data["name"] as? String ?: (data["fullName"] as? String ?: cleanEmail.substringBefore("@")),
                    email = cleanEmail,
                    phone = data["phone"] as? String ?: (data["mobileNumber"] as? String ?: ""),
                    farmSize = data["farmSize"] as? String ?: "5.0",
                    soilType = data["soilType"] as? String ?: "Red Loamy Soil",
                    state = data["state"] as? String ?: "Tamil Nadu",
                    upi = data["upi"] as? String ?: (data["upiId"] as? String ?: ""),
                    role = data["role"] as? String ?: "Farmer",
                    district = data["district"] as? String ?: "Trichy / Lalgudi Block",
                    primaryVariety = data["primaryVariety"] as? String ?: (data["cropVariety"] as? String ?: "Grand Naine (G9)"),
                    irrigationType = data["irrigationType"] as? String ?: "Automated Precision Drip",
                    plantingDate = data["plantingDate"] as? String ?: "2025-10-15",
                    harvestDate = data["harvestDate"] as? String ?: "2026-08-01",
                    bankAcc = data["bankAcc"] as? String ?: "",
                    ifscCode = data["ifscCode"] as? String ?: (data["ifsc"] as? String ?: ""),
                    bankName = data["bankName"] as? String ?: "State Bank of India - Trichy Main",
                    giTag = data["giTag"] as? String ?: "",
                    organicCert = data["organicCert"] as? String ?: "",
                    fssai = data["fssai"] as? String ?: "",
                    packagingStandard = data["packagingStandard"] as? String ?: "Export Corrugated Cartons (13.5 Kg)",
                    smsAlerts = (data["smsAlerts"] as? Boolean) ?: true,
                    buyerAlerts = (data["buyerAlerts"] as? Boolean) ?: true,
                    escrowAlerts = (data["escrowAlerts"] as? Boolean) ?: true,
                    farmerId = data["farmerId"] as? String ?: "IND-TN-${(cleanEmail.hashCode() and 0x7FFFFFFF) % 100000000}",
                    isLoggedIn = true
                )
                onUserChanged(user)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun listenToCropListings(onListingsChanged: (List<CropListing>) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        return try {
            firestore.collection("crop_listings").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val listings = snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    CropListing(
                        id = doc.id,
                        title = data["title"] as? String ?: "Bananas",
                        farmerName = data["farmerName"] as? String ?: "Farmer",
                        location = data["location"] as? String ?: "Tamil Nadu",
                        price = data["price"] as? String ?: "₹35",
                        unit = data["unit"] as? String ?: "per kg",
                        category = data["category"] as? String ?: "Bananas",
                        phone = data["phone"] as? String ?: ""
                    )
                }
                if (listings.isNotEmpty()) {
                    onListingsChanged(listings)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun listenToB2COrders(onOrdersChanged: (List<Map<String, Any>>) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        return try {
            firestore.collection("b2c_orders").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val orders = snapshot.documents.mapNotNull { it.data }
                if (orders.isNotEmpty()) {
                    onOrdersChanged(orders)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun listenToRentalListings(onListingsChanged: (List<Map<String, Any>>) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        return try {
            firestore.collection("equipment_rentals").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val listings = snapshot.documents.mapNotNull { it.data }
                if (listings.isNotEmpty()) {
                    onListingsChanged(listings)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun listenToPlatformAdvisory(onAdvisoryChanged: (String) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        return try {
            firestore.collection("platform_advisory").document("main").addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                val msg = snapshot.getString("message")
                if (!msg.isNullOrBlank()) {
                    onAdvisoryChanged(msg)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteUserRecord(email: String): Boolean {
        return try {
            val docId = cleanDocKey(email)
            firestore.collection("users").document(docId).delete().await()
            val rawEmail = email.trim().lowercase()
            if (rawEmail != docId && !rawEmail.contains("/")) {
                try {
                    firestore.collection("users").document(rawEmail).delete().await()
                } catch (_: Exception) {}
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    // Map Firebase error codes to friendly messages
    private fun mapFirebaseError(e: Exception): String {
        val msg = e.message ?: "Authentication failed."
        return when {
            msg.contains("The email address is badly formatted", ignoreCase = true) ||
            msg.contains("invalid-email", ignoreCase = true) -> "Please enter a valid email address."
            msg.contains("wrong-password", ignoreCase = true) ||
            msg.contains("invalid-credential", ignoreCase = true) -> "Incorrect password. Please check and try again."
            msg.contains("user-not-found", ignoreCase = true) -> "No account found with this email. Please sign up."
            msg.contains("email-already-in-use", ignoreCase = true) -> "An account already exists with this email. Please sign in."
            msg.contains("weak-password", ignoreCase = true) -> "Password is too weak. Please use at least 6 characters."
            msg.contains("network-request-failed", ignoreCase = true) -> "Network issue. Please check your internet connection."
            else -> msg
        }
    }
}
