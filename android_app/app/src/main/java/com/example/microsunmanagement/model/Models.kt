package com.example.microsunmanagement.model

data class User(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val farmSize: String = "",
    val soilType: String = "",
    val state: String = "",
    val upi: String = "",
    val role: String = "Farmer",
    val district: String = "",
    val primaryVariety: String = "",
    val irrigationType: String = "",
    val plantingDate: String = "",
    val harvestDate: String = "",
    val bankAcc: String = "",
    val ifscCode: String = "",
    val bankName: String = "",
    val giTag: String = "",
    val organicCert: String = "",
    val fssai: String = "",
    val packagingStandard: String = "",
    val smsAlerts: Boolean = true,
    val buyerAlerts: Boolean = true,
    val escrowAlerts: Boolean = true,
    val farmerId: String = "",
    val isLoggedIn: Boolean = false
)

data class CropListing(
    val id: String,
    val title: String,
    val farmerName: String,
    val location: String,
    val price: String,
    val unit: String,
    val category: String,
    val imageResId: Int? = null,
    val phone: String
)

data class MandiPrice(
    val commodity: String,
    val market: String,
    val district: String,
    val minPrice: Double,
    val maxPrice: Double,
    val modalPrice: Double,
    val trend: String // "UP", "DOWN", "STABLE"
)

data class ClimateRisk(
    val title: String,
    val riskLevel: String, // "High", "Medium", "Low"
    val temperature: String,
    val humidity: String,
    val rainfallProb: String,
    val recommendation: String
)

data class PestInfo(
    val id: String,
    val name: String,
    val scientificName: String,
    val symptoms: List<String>,
    val chemicalTreatment: String,
    val organicTreatment: String,
    val severity: String // "Critical", "Moderate", "Low"
)

data class Equipment(
    val id: String,
    val name: String,
    val category: String,
    val ratePerHour: Double,
    val location: String,
    val available: Boolean,
    val ownerPhone: String
)

data class TradeContractRecord(
    val contractId: String,
    val userId: String,
    val counterparty: String,
    val varietyName: String,
    val volume: String,
    val agreedPrice: String,
    val totalEscrow: String,
    val status: String = "LOCKED IN ESCROW", // "LOCKED IN ESCROW", "IN TRANSIT", "DISBURSED TO FARMER"
    val deliveryLocation: String = "Trichy APMC Hub",
    val timestamp: Long = System.currentTimeMillis()
)

data class B2CPlatformOrder(
    val id: String,
    val userEmail: String,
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
    val isSellOffer: Boolean = false,
    val contactName: String = "",
    val phone: String = "+91 9842109876",
    val upiId: String = "",
    val isUserCreated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ManpowerCrew(
    val id: String,
    val name: String,
    val categoryName: String,
    val size: String,
    val rate: Int,
    val unit: String,
    val leader: String,
    val phone: String,
    val specialty: String,
    val available: Boolean = true
)

data class CultivarFloorRate(
    val name: String,
    val scientificGroup: String,
    val category: String,
    val baseFloorPrice: String,
    val mandiRange: String,
    val majorStates: String
)
