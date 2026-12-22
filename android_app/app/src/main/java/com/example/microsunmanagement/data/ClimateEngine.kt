package com.example.microsunmanagement.data

import androidx.compose.ui.graphics.Color
import com.example.microsunmanagement.ml.PlanterSuitabilityMLModel

data class StateClimate(
    val avgRainfall: String,
    val maxTemp: String,
    val maxTempNum: Double,
    val minTemp: String,
    val minTempNum: Double,
    val dryMonths: List<String>,
    val climateType: String
)

data class VarietyClimateProfile(
    val id: String,
    val name: String,
    val duration: String,
    val durationMonths: Int,
    val bestSeason: String,
    val yield: String,
    val states: List<String>,
    val districts: Map<String, List<String>>,
    val advisory: String
)

data class GrowthStageTimeline(
    val stageNumber: Int,
    val stageName: String,
    val timePeriod: String,
    val description: String
)

data class AgronomicSuitabilityReport(
    val score: Int,
    val decision: String,
    val badgeColor: Color,
    val reasonClimate: String,
    val reasonWater: String,
    val reasonHistory: String,
    val reasonMonth: String,
    val alternative: String,
    val verdict: String,
    val climateType: String,
    val durationText: String,
    val yieldText: String,
    val advisory: String,
    val growthStages: List<GrowthStageTimeline>
)

object ClimateEngine {

    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val stateCodeMap = mapOf(
        "Andhra Pradesh" to "AP",
        "Maharashtra" to "MH",
        "Tamil Nadu" to "TN",
        "Karnataka" to "KA",
        "Kerala" to "KL",
        "Gujarat" to "GJ",
        "Telangana" to "TS",
        "Assam" to "AS",
        "Bihar" to "BR",
        "Uttar Pradesh" to "UP",
        "Odisha" to "OD",
        "West Bengal" to "WB",
        "Madhya Pradesh" to "MP"
    )

    val historicalClimate = mapOf(
        "Andhra Pradesh" to StateClimate("550 - 850 mm/yr", "41.5°C (May Peak)", 41.5, "14.2°C (Jan)", 14.2, listOf("Mar", "Apr", "May"), "Semi-Arid Tropical with High Solar Radiation"),
        "Maharashtra" to StateClimate("700 - 1100 mm/yr", "43.0°C (May Peak)", 43.0, "11.8°C (Dec/Jan)", 11.8, listOf("Feb", "Mar", "Apr", "May"), "Tropical Black Cotton Soil Belt"),
        "Tamil Nadu" to StateClimate("950 - 1250 mm/yr", "38.5°C (May Peak)", 38.5, "19.5°C (Jan)", 19.5, listOf("Feb", "Mar", "Apr"), "Humid Tropical Alluvial Belt"),
        "Karnataka" to StateClimate("800 - 1400 mm/yr", "37.0°C (Apr Peak)", 37.0, "15.0°C (Dec)", 15.0, listOf("Jan", "Feb", "Mar"), "Subtropical Red Loam Plateau"),
        "Kerala" to StateClimate("2800 - 3400 mm/yr", "34.0°C (Apr Peak)", 34.0, "21.0°C (Jan)", 21.0, listOf("Jan", "Feb"), "High Monsoon Tropical Wet Belt"),
        "Gujarat" to StateClimate("650 - 950 mm/yr", "42.0°C (May Peak)", 42.0, "12.5°C (Jan)", 12.5, listOf("Mar", "Apr", "May"), "Arid & Semi-Arid Coastal Belt"),
        "Telangana" to StateClimate("750 - 1000 mm/yr", "42.5°C (May Peak)", 42.5, "13.5°C (Dec)", 13.5, listOf("Mar", "Apr", "May"), "Semi-Arid Central Plateau"),
        "Assam" to StateClimate("2200 - 2800 mm/yr", "32.0°C (Jul Peak)", 32.0, "9.5°C (Jan)", 9.5, listOf("Dec", "Jan"), "Humid Subtropical Flood Plain"),
        "Bihar" to StateClimate("1000 - 1300 mm/yr", "41.0°C (May Peak)", 41.0, "8.0°C (Jan Cold Waves)", 8.0, listOf("Nov", "Dec", "Jan", "Feb"), "Gangetic Subtropical Belt"),
        "Uttar Pradesh" to StateClimate("800 - 1100 mm/yr", "43.5°C (May/Jun Peak)", 43.5, "6.5°C (Jan Frost)", 6.5, listOf("Dec", "Jan", "Feb", "Mar"), "Subtropical Gangetic Belt with Winter Frost Risk"),
        "West Bengal" to StateClimate("1400 - 1800 mm/yr", "37.5°C (May Peak)", 37.5, "12.0°C (Jan)", 12.0, listOf("Dec", "Jan", "Feb"), "Humid Subtropical to Tropical Wet Alluvial Belt"),
        "Odisha" to StateClimate("1300 - 1600 mm/yr", "40.0°C (May Peak)", 40.0, "14.5°C (Jan)", 14.5, listOf("Dec", "Jan", "Feb", "Mar"), "Tropical Monsoon Coastal Plain"),
        "Madhya Pradesh" to StateClimate("800 - 1100 mm/yr", "42.0°C (May Peak)", 42.0, "10.0°C (Jan)", 10.0, listOf("Feb", "Mar", "Apr", "May"), "Central Plateau Semi-Arid Belt")
    )

    val varieties = mapOf(
        "grand_naine" to VarietyClimateProfile(
            "grand_naine", "Grand Naine (G9)", "11-12", 12, "All Year", "80-100 t/ha",
            listOf("MH", "TN", "AP", "GJ", "KA", "TS"),
            mapOf("MH" to listOf("Jalgaon", "Nanded", "Pune"), "TN" to listOf("Theni", "Trichy", "Coimbatore"), "AP" to listOf("Kadapa", "Kurnool"), "GJ" to listOf("Bharuch", "Vadodara")),
            "Highly commercial variety. Apply 200g Nitrogen + 300g Potash per plant in 4 splits."
        ),
        "dwarf_cavendish" to VarietyClimateProfile(
            "dwarf_cavendish", "Dwarf Cavendish", "11-12", 11, "June-July / Feb-March", "50-60 t/ha",
            listOf("MH", "GJ", "BR", "WB"),
            mapOf("MH" to listOf("Jalgaon", "Solapur"), "GJ" to listOf("Anand", "Surat"), "BR" to listOf("Vaishali", "Bhagalpur"), "WB" to listOf("Nadia", "Hooghly")),
            "Prone to leaf spot diseases. Keep soil moist and avoid waterlogging."
        ),
        "robusta" to VarietyClimateProfile(
            "robusta", "Robusta", "12-13", 12, "June-July / Aug-Sept", "50-60 t/ha",
            listOf("TN", "KA", "AP"),
            mapOf("TN" to listOf("Theni", "Trichy"), "KA" to listOf("Bangalore", "Mandya"), "AP" to listOf("East Godavari", "West Godavari")),
            "Requires propping due to heavy bunches. Best in organic loam soils."
        ),
        "nendran" to VarietyClimateProfile(
            "nendran", "Nendran", "10-11", 11, "Feb-April / Aug-Oct", "30-35 t/ha",
            listOf("KL", "TN"),
            mapOf("KL" to listOf("Thrissur", "Palakkad", "Wayanad"), "TN" to listOf("Trichy", "Coimbatore", "Kanyakumari")),
            "Plantain variety. Highly responsive to potash. Avoid water logging at shooting."
        ),
        "red_banana" to VarietyClimateProfile(
            "red_banana", "Red Banana (Sevvazhai)", "16-18", 16, "Aug-Oct", "20-30 t/ha",
            listOf("TN", "KL", "KA", "AP"),
            mapOf("TN" to listOf("Kanyakumari", "Tirunelveli"), "KL" to listOf("Thiruvananthapuram"), "KA" to listOf("Mysore", "Chamarajanagar")),
            "Requires high humidity. Sensitive to drought. Long crop duration requires steady water supply."
        ),
        "kaveri_saba" to VarietyClimateProfile(
            "kaveri_saba", "Kaveri Saba", "12-13", 12, "June-July / Sept-Oct", "26-29 kg/bunch",
            listOf("TN", "AP", "KL"),
            mapOf("TN" to listOf("Trichy", "Thanjavur"), "AP" to listOf("Coastal Andhra")),
            "Salinity and drought tolerant. Suited for marginal lands and dry pockets."
        ),
        "kaveri_sugantham" to VarietyClimateProfile(
            "kaveri_sugantham", "Kaveri Sugantham", "13-14", 13, "June-July / Aug-Sept", "50-60 t/ha",
            listOf("TN", "KL", "KA"),
            mapOf("TN" to listOf("Trichy", "Perambalur"), "KL" to listOf("Palakkad")),
            "Rasthali alternative. Mildly resistant to Panama wilt. Good drainage is key."
        ),
        "kaveri_haritha" to VarietyClimateProfile(
            "kaveri_haritha", "Kaveri Haritha", "12-13", 13, "June-July / Sept-Oct", "28-30 kg/bunch",
            listOf("TN", "KL", "AP", "WB"),
            mapOf("TN" to listOf("Pudukkottai", "Trichy"), "AP" to listOf("Vizianagaram")),
            "Excellent shelf life. Responds well to biological inputs and organic mulching."
        ),
        "kaveri_kanya" to VarietyClimateProfile(
            "kaveri_kanya", "Kaveri Kanya", "12", 12, "June-July / Feb-March", "26-28 kg/bunch",
            listOf("TN", "KL", "AP", "KA"),
            mapOf("TN" to listOf("Trichy", "Karur"), "KA" to listOf("Mandya")),
            "Prefers clay loam soils. Apply balanced NPK fertigation during early vegetative phase."
        ),
        "kaveri_kanchan" to VarietyClimateProfile(
            "kaveri_kanchan", "Kaveri Kanchan", "12-14", 13, "June-July / Feb-March", "35-40 t/ha",
            listOf("TN", "KL", "KA"),
            mapOf("TN" to listOf("Trichy", "Erode"), "KL" to listOf("Malappuram")),
            "Performs best in tropical high-humidity alluvial belts with drip runs."
        ),
        "udhayam" to VarietyClimateProfile(
            "udhayam", "Udhayam", "14-15", 14, "Aug-Oct", "35-37 kg/bunch",
            listOf("TN", "AP"),
            mapOf("TN" to listOf("Trichy", "Thanjavur"), "AP" to listOf("Guntur", "Krishna")),
            "High yielding choice. Requires heavy organic manure dosage at planting."
        ),
        "kaveri_poovan" to VarietyClimateProfile(
            "kaveri_poovan", "Kaveri Poovan", "12-13", 12, "June-July / Sept-Oct", "40-45 t/ha",
            listOf("TN", "KL", "AP"),
            mapOf("TN" to listOf("Trichy", "Thanjavur", "Karur"), "AP" to listOf("East Godavari")),
            "Highly wind-resistant. Tolerant to low water periods. Good for mixed crop systems."
        ),
        "matti" to VarietyClimateProfile(
            "matti", "Matti", "12-14", 13, "June-July / Sept-Oct", "15-20 t/ha",
            listOf("TN"),
            mapOf("TN" to listOf("Kanyakumari", "Agastheeswaram", "Thovalai")),
            "Endemic to Kanyakumari acidic sand loam. Fails in alkaline black soil."
        ),
        "semmatti" to VarietyClimateProfile(
            "semmatti", "Semmatti", "16-18", 16, "Aug-Oct", "15-18 t/ha",
            listOf("TN"),
            mapOf("TN" to listOf("Kanyakumari")),
            "Hill variety. Requires cooler subtropical foothills and organic compost."
        ),
        "karpooravalli" to VarietyClimateProfile(
            "karpooravalli", "Karpooravalli", "14-16", 14, "Aug-Oct", "25-30 t/ha",
            listOf("TN", "AP", "BR"),
            mapOf("TN" to listOf("Trichy", "Namakkal", "Salem"), "AP" to listOf("East Godavari"), "BR" to listOf("Hajipur")),
            "Extremely drought and salt tolerant. Safe choice for semi-arid zones."
        ),
        "yelakki" to VarietyClimateProfile(
            "yelakki", "Yelakki (Ney Poovan)", "12-14", 13, "June-July / Sept-Oct", "10-15 kg/bunch",
            listOf("KA", "TN"),
            mapOf("KA" to listOf("Mysore", "Tumkur", "Chitradurga"), "TN" to listOf("Erode", "Dharmapuri")),
            "Premium prices in market. Prone to wilt; use Pseudomonas bio-treatments."
        ),
        "safed_velchi" to VarietyClimateProfile(
            "safed_velchi", "Safed Velchi", "12-13", 12, "June-July", "12-15 kg/bunch",
            listOf("MH", "KA"),
            mapOf("MH" to listOf("Thane", "Nashik"), "KA" to listOf("Uttara Kannada")),
            "Thrives in warm seaside coastal plateaus and high relative humidity."
        ),
        "njalipoovan" to VarietyClimateProfile(
            "njalipoovan", "Njalipoovan", "12-13", 13, "Aug-Oct", "12-15 kg/bunch",
            listOf("KL", "TN"),
            mapOf("KL" to listOf("Thrissur", "Kottayam"), "TN" to listOf("Kanyakumari")),
            "Traditional variety. Thin skin, sweet taste, thrives in humid homesteads."
        ),
        "bhatmanohar" to VarietyClimateProfile(
            "bhatmanohar", "Bhatmanohar", "12-13", 12, "June-July", "20-25 t/ha",
            listOf("WB", "AS"),
            mapOf("WB" to listOf("Nadia", "North 24 Parganas"), "AS" to listOf("Kamrup")),
            "High sugar content. Moderate resistance to pseudostem borer."
        ),
        "borkal_baista" to VarietyClimateProfile(
            "borkal_baista", "Borkal Baista", "14-16", 14, "June-July", "15-20 t/ha",
            listOf("OD", "AS"),
            mapOf("OD" to listOf("Coastal Odisha"), "AS" to listOf("Goalpara")),
            "Tolerant to high maritime humidity. Requires windbreaks against cyclones."
        ),
        "nrcb_selection_19" to VarietyClimateProfile(
            "nrcb_selection_19", "NRCB Selection 19", "12-13", 12, "June-July", "45-50 t/ha",
            listOf("TN", "AP"),
            mapOf("TN" to listOf("Trichy", "Thanjavur"), "AP" to listOf("Guntur")),
            "Released by NRCB for high yield. Requires strict micro-nutrients schedule."
        )
    )

    fun calculateSuitability(variantName: String, state: String, district: String, month: String): AgronomicSuitabilityReport {
        val monthIdx = months.indexOf(month).coerceAtLeast(0)
        val monthNum = monthIdx + 1

        val hClimate = historicalClimate[state] ?: StateClimate(
            "850 - 1200 mm/yr", "38.0°C (May)", 38.0, "14.0°C (Jan)", 14.0, listOf("Feb", "Mar", "Apr"), "Subtropical / Tropical Climate"
        )

        // Resolve variety key
        var vKey = "grand_naine"
        val lowerName = variantName.lowercase()
        for (k in varieties.keys) {
            val cleanKey = k.replace("_", " ")
            if (lowerName.contains(cleanKey) || lowerName.contains(k)) {
                vKey = k
                break
            }
        }
        val vInfo = varieties[vKey] ?: varieties["grand_naine"]!!

        var score = 92
        val reasons = mutableListOf<String>()
        var isGrownInRegion = true

        val stateCode = stateCodeMap[state] ?: "Unknown"
        val isAridState = listOf("AP", "MH", "GJ", "TS").contains(stateCode)

        val adaptableKeys = listOf("grand_naine", "dwarf_cavendish", "kaveri_saba", "kaveri_haritha", "kaveri_poovan", "karpooravalli")
        val endemicKeys = listOf("matti", "semmatti", "njalipoovan", "bhatmanohar", "borkal_baista")

        // 1. State & Key District Check
        if (!vInfo.states.contains(stateCode)) {
            score -= 35
            isGrownInRegion = false
            reasons.add("❌ State Mismatch: ${vInfo.name} is not commercially grown in $state. Proven states: ${vInfo.states.joinToString(", ")}.")
        } else {
            val provenDistricts = vInfo.districts[stateCode] ?: emptyList()
            if (provenDistricts.isNotEmpty()) {
                val matchesDistrict = provenDistricts.any { d ->
                    district.contains(d, ignoreCase = true) || d.contains(district, ignoreCase = true)
                }
                if (matchesDistrict) {
                    score += 5
                    reasons.add("✅ Proven Cultivation: Successful historical crop records of ${vInfo.name} in $district, $state.")
                } else {
                    if (endemicKeys.contains(vKey)) {
                        score -= 45
                        isGrownInRegion = false
                        reasons.add("❌ Endemic Zone Clash: ${vInfo.name} is strictly native to specific micro-environments and fails under $district soil conditions.")
                    } else if (adaptableKeys.contains(vKey)) {
                        score -= 8
                        reasons.add("⚠️ Low Adoption: ${vInfo.name} grows in $state, but is not highly populated in $district district.")
                    } else {
                        score -= 28
                        isGrownInRegion = false
                        reasons.add("❌ District Clash: ${vInfo.name} requires specific soil/water tables found in key zones. Unsuitable for commercial cultivation in $district.")
                    }
                }
            } else {
                if (endemicKeys.contains(vKey)) {
                    score -= 45
                    isGrownInRegion = false
                    reasons.add("❌ Endemic Zone Clash: ${vInfo.name} cannot be cultivated in $district, $state.")
                } else if (isAridState && (vKey == "red_banana" || vKey == "nendran" || vKey == "robusta")) {
                    score -= 28
                    isGrownInRegion = false
                    reasons.add("❌ Aridity/Soil Clash: ${vInfo.name} requires coastal humidity or wet alluvial basins. Fail risk is high in dry zones like $district.")
                } else {
                    reasons.add("⚠️ Limited Adoption: ${vInfo.name} is grown in $state, but has no primary records in $district.")
                }
            }
        }

        // 2. Temperature Compatibility
        if (hClimate.maxTempNum > 40) {
            if (vKey == "red_banana" || vKey == "matti" || vKey == "kaveri_sugantham") {
                score -= 12
                reasons.add("⚠️ Thermal Stress: Peak temperatures (${hClimate.maxTemp}) exceed variety tolerances.")
            } else {
                score -= Math.round((hClimate.maxTempNum - 40) * 2.5).toInt()
            }
        }
        if (hClimate.minTempNum < 14) {
            score -= Math.round((14 - hClimate.minTempNum) * 3.5).toInt()
        }

        // 3. Season Compatibility Check
        val season = vInfo.bestSeason
        var seasonMatch = true
        if (season != "All Year") {
            seasonMatch = when (season) {
                "June-July" -> listOf(6, 7).contains(monthNum)
                "June-July / Feb-March" -> listOf(6, 7, 2, 3).contains(monthNum)
                "June-July / Aug-Sept" -> listOf(6, 7, 8, 9).contains(monthNum)
                "Feb-April / Aug-Oct" -> listOf(2, 3, 4, 8, 9, 10).contains(monthNum)
                "Aug-Oct" -> listOf(8, 9, 10).contains(monthNum)
                "June-July / Sept-Oct" -> listOf(6, 7, 9, 10).contains(monthNum)
                else -> listOf(6, 7).contains(monthNum)
            }
            if (!seasonMatch) {
                score -= 15
                reasons.add("⚠️ Season Mismatch: Planting in $month is suboptimal. Recommended seasons: $season.")
            }
        }

        // 4. Hybrid Neuro-Symbolic Engine: Both Rule-Based Score AND Multi-Task MLP Neural Network
        var districtHash = 0
        for (ch in district) {
            districtHash += ch.code
        }
        val districtVariance = (districtHash % 7) - 3
        val ruleScore = (score + districtVariance).coerceIn(30, 98)
        val ruleClass = when {
            ruleScore < 55 -> "HIGH_RISK"
            ruleScore < 78 -> "CONDITIONAL_MODERATE"
            else -> "HIGHLY_SUITABLE"
        }

        val rainMatches = Regex("\\d+").findAll(hClimate.avgRainfall).map { it.value.toDouble() }.toList()
        val avgRainNum = when {
            rainMatches.isEmpty() -> 1000.0
            rainMatches.size == 1 -> rainMatches[0]
            else -> (rainMatches[0] + rainMatches[1]) / 2.0
        }
        val stateMatchFlag = if (vInfo.states.contains(stateCode)) 1.0 else 0.0
        val provenDistsList = vInfo.districts[stateCode] ?: emptyList()
        val distMatchFlag = if (stateMatchFlag == 1.0 && provenDistsList.any { d ->
                district.contains(d, ignoreCase = true) || d.contains(district, ignoreCase = true)
            }) 1.0 else 0.0
        val adaptVal = when {
            adaptableKeys.contains(vKey) -> 2.0
            endemicKeys.contains(vKey) -> 0.0
            else -> 1.0
        }
        val heatSensFlag = if (vKey == "red_banana" || vKey == "matti" || vKey == "kaveri_sugantham") 1.0 else 0.0
        val humDepFlag = if (vKey == "red_banana" || vKey == "nendran" || vKey == "robusta") 1.0 else 0.0

        val mlFeatures = doubleArrayOf(
            avgRainNum,
            hClimate.maxTempNum,
            hClimate.minTempNum,
            hClimate.dryMonths.size.toDouble(),
            if (isAridState) 1.0 else 0.0,
            monthNum.toDouble(),
            if (seasonMatch) 1.0 else 0.0,
            stateMatchFlag,
            distMatchFlag,
            adaptVal,
            heatSensFlag,
            humDepFlag
        )

        var finalScore = ruleScore
        var finalClass = ruleClass
        var hybridTag = "[Hybrid: Rule Engine $ruleScore% Fallback]"

        try {
            val mlPred = PlanterSuitabilityMLModel.predict(mlFeatures)
            val mlAgreesClass = (mlPred.predictedClass == ruleClass)
            val mlScoreDiff = kotlin.math.abs(mlPred.predictedScore - ruleScore)

            if (mlPred.classConfidencePct >= 80.0 && mlAgreesClass && mlScoreDiff <= 8) {
                finalScore = Math.round(0.6 * mlPred.predictedScore + 0.4 * ruleScore).toInt().coerceIn(30, 98)
                finalClass = mlPred.predictedClass
                hybridTag = String.format(
                    java.util.Locale.ENGLISH,
                    "[Hybrid Consensus: ML %d%% (%.1f%% conf) + Rules %d%% • %.1fms]",
                    mlPred.predictedScore,
                    mlPred.classConfidencePct,
                    ruleScore,
                    mlPred.inferenceTimeMs
                )
            } else {
                finalScore = ruleScore
                finalClass = ruleClass
                hybridTag = String.format(
                    java.util.Locale.ENGLISH,
                    "[Hybrid Rule-Guard Verified: Rules %d%% overrode ML %d%% (%.1f%% conf)]",
                    ruleScore,
                    mlPred.predictedScore,
                    mlPred.classConfidencePct
                )
            }
        } catch (_: Exception) {
            finalScore = ruleScore
            finalClass = ruleClass
        }

        val decision = when {
            finalClass == "HIGH_RISK" || finalScore < 55 -> "HIGH RISK"
            finalClass == "CONDITIONAL_MODERATE" || finalScore < 78 -> "CONDITIONAL MATCH"
            else -> "HIGHLY SUITABLE"
        }

        val badgeColor = when (decision) {
            "HIGHLY SUITABLE" -> Color(0xFF2E7D32)
            "CONDITIONAL MATCH" -> Color(0xFFF57C00)
            else -> Color(0xFFD32F2F)
        }

        val verdictText = when (decision) {
            "HIGHLY SUITABLE" -> "Highly Recommended! ${vInfo.name} is ideally suited for $district, $state with $finalScore% compatibility. $hybridTag"
            "CONDITIONAL MATCH" -> "Conditional Cultivation ($finalScore% score). Suitable only with micro-irrigation and protection during extreme weather dips. $hybridTag"
            else -> "NOT RECOMMENDED! ${vInfo.name} faces severe clashing in $district, $state ($finalScore% score). $hybridTag"
        }

        // Downstream Milestones
        val durationMonths = vInfo.durationMonths
        val harvestMonthIdx = (monthIdx + durationMonths) % 12
        val harvestMonthName = months[harvestMonthIdx]

        val shootingMonthIdx = (monthIdx + 8) % 12
        val shootingMonthName = months[shootingMonthIdx]

        var reasonMonth = if (seasonMatch) {
            "Optimal Planting Season. Fits the variety's physiological calendar perfectly."
        } else {
            "⚠️ Season Mismatch: Best planting window is ${vInfo.bestSeason}. Planting in $month delays early vegetative sprouting."
        }

        if (listOf(2, 3, 4).contains(shootingMonthIdx) && listOf("AP", "MH", "GJ").contains(stateCode)) {
            reasonMonth += "\n⚠️ DOWNSTREAM RISK (Shooting in $shootingMonthName): Flowering coincides with dry summer peaks (${hClimate.maxTemp}). Sucker dehydration risk high. Use sprinkler misting."
        }
        if (listOf(5, 6, 7, 8).contains(harvestMonthIdx)) {
            reasonMonth += "\n⚠️ DOWNSTREAM RISK (Monsoon Harvest in $harvestMonthName): Maturation coincides with heavy monsoon windstorms. High crop lodging risk. Staking is mandatory."
        }
        if (listOf(10, 11, 0).contains(shootingMonthIdx) && hClimate.minTempNum < 14) {
            reasonMonth += "\n⚠️ DOWNSTREAM RISK (Winter Shooting in $shootingMonthName): Winter chills (<14°C) will cause bunch choking. Keep soil warm."
        }

        // Dynamic Alternative
        var alternative = "Selected variety is already the optimal commercial fit for your region."
        if (finalScore < 80) {
            alternative = when {
                listOf("AP", "MH", "GJ").contains(stateCode) ->
                    "We strongly recommend growing Karpooravalli or Grand Naine (G9). Karpooravalli is drought-resistant, and G9 has successful commercial yield history here."
                listOf("UP", "BR", "AS").contains(stateCode) ->
                    "We recommend planting Kaveri Saba or Grand Naine (G9) instead. Kaveri Saba has high resistance to winter frost."
                else ->
                    "We suggest growing Grand Naine (G9) or Robusta. Both are highly adaptable and widely cultivated in $state."
            }
        }

        val reasonClimate = if (reasons.isNotEmpty()) reasons[0] else "Thermal alignment: Min ${hClimate.minTemp} to Max ${hClimate.maxTemp} matches variety limits."
        val reasonWater = if (reasons.size > 1) reasons[1] else "Annual rainfall is ${hClimate.avgRainfall}. Drip irrigation needed in dry period (${hClimate.dryMonths.joinToString(", ")})."
        val reasonHistory = if (reasons.size > 2) reasons[2] else (
            if (isGrownInRegion) "${vInfo.name} has a proven yield record in $state with averages of ${vInfo.yield}."
            else "${vInfo.name} is NOT historically grown in this region due to climate constraints."
        )

        fun getStageMonth(offset: Int) = months[(monthIdx + offset) % 12]

        val stages = listOf(
            GrowthStageTimeline(1, "Planting", getStageMonth(0), "Set tissue culture plantlets. Apply manure + 25g Trichoderma per pit."),
            GrowthStageTimeline(2, "Early Growth", "${getStageMonth(1)} - ${getStageMonth(3)}", "Maintain regular soil moisture. Remove early side suckers (desuckering)."),
            GrowthStageTimeline(3, "Fertigation", "${getStageMonth(3)} - ${getStageMonth(6)}", "Peak growth. Heavy Nitrogen (Urea) and Potash (MOP) required."),
            GrowthStageTimeline(4, "Shooting/Flowering", "${getStageMonth(7)} - ${getStageMonth(8)}", "Bunch emerges. Support stem with bamboo propping poles immediately."),
            GrowthStageTimeline(5, "Bunch Care", "${getStageMonth(8)} - ${getStageMonth(10)}", "Cut male bud (denavelling) and cover bunches with blue skirt sleeves."),
            GrowthStageTimeline(6, "Harvest", getStageMonth(durationMonths), "Fruit ridges become rounded. Cut stalks leaving 6 inches.")
        )

        return AgronomicSuitabilityReport(
            score = finalScore,
            decision = decision,
            badgeColor = badgeColor,
            reasonClimate = reasonClimate,
            reasonWater = reasonWater,
            reasonHistory = reasonHistory,
            reasonMonth = reasonMonth,
            alternative = alternative,
            verdict = verdictText,
            climateType = hClimate.climateType,
            durationText = "${vInfo.duration} Months",
            yieldText = vInfo.yield,
            advisory = vInfo.advisory,
            growthStages = stages
        )
    }
}
