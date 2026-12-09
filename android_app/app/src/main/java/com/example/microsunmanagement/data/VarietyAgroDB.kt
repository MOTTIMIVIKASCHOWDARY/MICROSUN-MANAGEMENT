package com.example.microsunmanagement.data

import com.example.microsunmanagement.R

data class StageAction(
    val seedling: String,
    val vegetative: String,
    val shooting: String,
    val harvest: String
)

data class VarietyAgroInfo(
    val name: String,
    val durationMonths: Double,
    val water: StageAction,
    val fert: StageAction,
    val task: StageAction,
    val pest: StageAction
)

data class CalculatedAgronomicIntel(
    val cropName: String,
    val stageDisplay: String,
    val plantImageRes: Int,
    val stageKey: String,
    val totalDurationDays: Int,
    val harvestDaysRemaining: Int,
    val waterText: String,
    val fertText: String,
    val taskText: String,
    val pestText: String
)

object VarietyAgroDB {

    val database = mapOf(
        "grand naine" to VarietyAgroInfo(
            name = "Grand Naine (G9)",
            durationMonths = 12.0,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "15-20 L/Plant", "12-15 L/Plant"),
            fert = StageAction("NPK 10:10:10 (50g)", "Urea (150g) + MOP (200g)", "SOP/Potash 150g spray", "Organic compost only"),
            task = StageAction("Pit filling / TC planting", "Desuckering & Weeding", "Bamboo propping poles", "Bunch sleeve protection"),
            pest = StageAction("Aphid vector monitoring", "Leaf Spot (Sigatoka) spray", "Thrips check & sleeve cover", "Fruit borer monitoring")
        ),
        "red banana" to VarietyAgroInfo(
            name = "Red Banana",
            durationMonths = 17.0,
            water = StageAction("4-6 L/Plant", "12-16 L/Plant", "20-25 L/Plant", "15 L/Plant"),
            fert = StageAction("Basal FYM 10kg + Neem", "Urea 200g + Potash 250g", "Micronutrient foliar spray", "No chemical spray"),
            task = StageAction("Deep pit soil mix", "Earthing up & Desuckering", "Heavy double-propping", "Bunch harvesting"),
            pest = StageAction("Rhizome weevil trap", "Panama wilt drenching", "Bunch thrips protection", "Sunburn protection")
        ),
        "nendran" to VarietyAgroInfo(
            name = "Nendran",
            durationMonths = 11.0,
            water = StageAction("3-4 L/Plant", "8-10 L/Plant", "14-18 L/Plant", "10 L/Plant"),
            fert = StageAction("Organic manure 5kg", "NPK 150:50:200g split", "High Potash 200g", "Stop fertigation"),
            task = StageAction("Sucker selection", "Weeding & Mulching", "Male bud denavelling", "Stalk cutting"),
            pest = StageAction("Nematode solarization", "Pseudostem borer check", "Sleeve application", "Storage pest check")
        ),
        "robusta" to VarietyAgroInfo(
            name = "Robusta",
            durationMonths = 13.0,
            water = StageAction("4-5 L/Plant", "10-14 L/Plant", "16-22 L/Plant", "12 L/Plant"),
            fert = StageAction("Complex 17:17:17 (60g)", "Urea 180g + MOP 220g", "Potash 150g + Boron", "Compost top-dressing"),
            task = StageAction("Drip line setup", "Desuckering & Hoeing", "Propping support", "Bunch de-handing"),
            pest = StageAction("Root mealybug check", "Sigatoka spray (Mancozeb)", "Thrips control", "Post-harvest care")
        ),
        "dwarf cavendish" to VarietyAgroInfo(
            name = "Dwarf Cavendish",
            durationMonths = 11.5,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "15-18 L/Plant", "10-12 L/Plant"),
            fert = StageAction("NPK 10:26:26", "Urea 160g + MOP 200g", "Potassium Nitrate 1%", "Mulch addition"),
            task = StageAction("Field levelling", "Inter-cultivation", "Bunch covering", "Harvest grading"),
            pest = StageAction("Aphid spray", "Black Sigatoka spray", "Scab moth control", "Borer inspection")
        ),
        "yelakki" to VarietyAgroInfo(
            name = "Yelakki (Ney Poovan)",
            durationMonths = 13.0,
            water = StageAction("3-4 L/Plant", "7-10 L/Plant", "12-16 L/Plant", "10 L/Plant"),
            fert = StageAction("VAM biofertilizer 50g", "Urea 140g + MOP 180g", "SOP 100g spray", "Organic tea"),
            task = StageAction("Pothole planting", "Desuckering", "Support staking", "Bunch picking"),
            pest = StageAction("BBTV virus check", "Fusarium wilt preventive", "Thrips monitoring", "Crown rot control")
        ),
        "kaveri haritha" to VarietyAgroInfo(
            name = "Kaveri Haritha",
            durationMonths = 12.5,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "15-18 L/Plant", "11-13 L/Plant"),
            fert = StageAction("Bio-mix + NPK (40g)", "Urea 150g + Potash 200g", "Boron + Zinc spray", "Compost application"),
            task = StageAction("Soil testing", "Mulching & Weeding", "Propping poles", "Packaging prep"),
            pest = StageAction("Aphid control", "Leaf spot control", "Sleeve covering", "Quality grading")
        ),
        "kaveri saba" to VarietyAgroInfo(
            name = "Kaveri Saba",
            durationMonths = 12.5,
            water = StageAction("2-4 L/Plant", "6-9 L/Plant", "12-15 L/Plant", "8-10 L/Plant"),
            fert = StageAction("Compost 5kg + Neem", "Urea 120g + Potash 160g", "SOP 120g", "Green manure"),
            task = StageAction("Drought trenching", "Desuckering", "Staking", "Bunch harvesting"),
            pest = StageAction("Rhizome rot check", "Stem borer trap", "Bunch protection", "Storage check")
        ),
        "kaveri sugantham" to VarietyAgroInfo(
            name = "Kaveri Sugantham",
            durationMonths = 13.0,
            water = StageAction("3-5 L/Plant", "8-11 L/Plant", "14-18 L/Plant", "10-12 L/Plant"),
            fert = StageAction("Organic manure 5kg", "Urea 150g + MOP 200g", "Potash 150g spray", "Bio-fertilizer"),
            task = StageAction("Pit preparation", "Weeding & Mulching", "Propping poles", "Bunch cutting"),
            pest = StageAction("Panama wilt check", "Leaf spot spray", "Sleeve cover", "Post-harvest care")
        ),
        "kaveri poovan" to VarietyAgroInfo(
            name = "Kaveri Poovan",
            durationMonths = 13.0,
            water = StageAction("3-4 L/Plant", "7-10 L/Plant", "13-17 L/Plant", "10 L/Plant"),
            fert = StageAction("NPK 10:10:10", "Urea 140g + MOP 180g", "Potash 140g", "Compost"),
            task = StageAction("Sucker planting", "Desuckering", "Support staking", "Bunch picking"),
            pest = StageAction("Aphid check", "Sigatoka spray", "Thrips check", "Borer inspection")
        ),
        "kaveri kanchan" to VarietyAgroInfo(
            name = "Kaveri Kanchan",
            durationMonths = 13.0,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "14-18 L/Plant", "11 L/Plant"),
            fert = StageAction("Complex 17:17:17", "Urea 160g + MOP 200g", "High K spray", "Organic mulch"),
            task = StageAction("Field preparation", "Earthing up", "Propping poles", "Grading"),
            pest = StageAction("Nematodes", "Leaf spot", "Sleeve application", "Quality check")
        ),
        "udhayam" to VarietyAgroInfo(
            name = "Udhayam",
            durationMonths = 14.5,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "15-18 L/Plant", "11 L/Plant"),
            fert = StageAction("NPK starter", "Urea 150g + MOP 200g", "Potash spray", "Compost"),
            task = StageAction("Pit filling", "Desuckering", "Propping", "Bunch harvesting"),
            pest = StageAction("Aphid vector", "Sigatoka spray", "Thrips protection", "Borer check")
        ),
        "matti" to VarietyAgroInfo(
            name = "Matti",
            durationMonths = 12.0,
            water = StageAction("3-4 L/Plant", "7-10 L/Plant", "12-15 L/Plant", "9 L/Plant"),
            fert = StageAction("Organic manure", "NPK 140:40:180g", "Potash 120g", "Bio-compost"),
            task = StageAction("Pothole planting", "Weeding", "Staking", "Hand harvesting"),
            pest = StageAction("Wilt check", "Leaf spot", "Fruit protection", "Crown rot check")
        ),
        "semmatti" to VarietyAgroInfo(
            name = "Semmatti",
            durationMonths = 16.0,
            water = StageAction("4-5 L/Plant", "9-13 L/Plant", "15-20 L/Plant", "12 L/Plant"),
            fert = StageAction("FYM + NPK", "Urea 160g + MOP 220g", "Micronutrient spray", "Mulching"),
            task = StageAction("Pit setup", "Earthing up", "Propping poles", "Bunch harvest"),
            pest = StageAction("Weevil trap", "Wilt drenching", "Thrips control", "Sunburn check")
        ),
        "bhatmanohar" to VarietyAgroInfo(
            name = "Bhatmanohar",
            durationMonths = 12.5,
            water = StageAction("3-5 L/Plant", "8-11 L/Plant", "14-18 L/Plant", "10 L/Plant"),
            fert = StageAction("NPK 10:10:10", "Urea 150g + MOP 190g", "Potash 150g", "Compost"),
            task = StageAction("Field prep", "Desuckering", "Staking", "Bunch cutting"),
            pest = StageAction("Aphid check", "Sigatoka spray", "Sleeve cover", "Storage check")
        ),
        "borkal baista" to VarietyAgroInfo(
            name = "Borkal Baista",
            durationMonths = 12.0,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "14-18 L/Plant", "11 L/Plant"),
            fert = StageAction("Organic starter", "Urea 150g + MOP 200g", "SOP 150g", "Mulch"),
            task = StageAction("Pit filling", "Weeding", "Propping", "Grading"),
            pest = StageAction("Rhizome check", "Leaf spot", "Thrips control", "Borer check")
        ),
        "nrcb selection 19" to VarietyAgroInfo(
            name = "NRCB Selection 19",
            durationMonths = 12.0,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "15-19 L/Plant", "11 L/Plant"),
            fert = StageAction("Bio-mix NPK", "Urea 160g + MOP 210g", "Potash foliar", "Organic tea"),
            task = StageAction("TC planting", "Desuckering", "Propping poles", "Bunch harvest"),
            pest = StageAction("Aphid spray", "Sigatoka control", "Sleeve protection", "Post-harvest prep")
        ),
        "karpooravalli" to VarietyAgroInfo(
            name = "Karpooravalli",
            durationMonths = 13.5,
            water = StageAction("3-5 L/Plant", "8-11 L/Plant", "14-18 L/Plant", "10-12 L/Plant"),
            fert = StageAction("Organic starter 50g", "Urea 150g + MOP 200g", "High K foliar spray", "Bio-fertilizer"),
            task = StageAction("Pit preparation", "Earthing up", "Propping support", "Harvest cutting"),
            pest = StageAction("Nematode control", "Wilt inspection", "Thrips control", "Fruit handling")
        ),
        "safed velchi" to VarietyAgroInfo(
            name = "Safed Velchi",
            durationMonths = 12.5,
            water = StageAction("3-4 L/Plant", "7-10 L/Plant", "12-16 L/Plant", "10 L/Plant"),
            fert = StageAction("NPK 10:10:10", "Urea 140g + MOP 180g", "Potash 140g", "Compost"),
            task = StageAction("Pothole planting", "Desuckering", "Staking", "Bunch picking"),
            pest = StageAction("Aphid check", "Sigatoka spray", "Thrips check", "Borer inspection")
        ),
        "njalipoovan" to VarietyAgroInfo(
            name = "Njalipoovan",
            durationMonths = 12.5,
            water = StageAction("3-4 L/Plant", "7-10 L/Plant", "12-16 L/Plant", "10 L/Plant"),
            fert = StageAction("FYM + NPK", "Urea 140g + MOP 180g", "Potash 140g", "Mulch"),
            task = StageAction("Field setup", "Weeding", "Propping", "Bunch picking"),
            pest = StageAction("BBTV virus check", "Sigatoka spray", "Sleeve cover", "Borer inspection")
        ),
        "kaveri kanya" to VarietyAgroInfo(
            name = "Kaveri Kanya",
            durationMonths = 12.0,
            water = StageAction("3-5 L/Plant", "8-12 L/Plant", "15-20 L/Plant", "12-15 L/Plant"),
            fert = StageAction("NPK 10:10:10 (50g)", "Urea (150g) + MOP (200g)", "Potash 150g spray", "Organic compost"),
            task = StageAction("Pit filling", "Desuckering & Weeding", "Bamboo propping", "Bunch protection"),
            pest = StageAction("Aphid monitoring", "Leaf Spot spray", "Thrips check", "Fruit borer check")
        )
    )

    fun resolveVariety(rawName: String): VarietyAgroInfo {
        val lower = rawName.lowercase().trim()
        for ((key, value) in database) {
            if (lower.contains(key) || key.contains(lower)) {
                return value
            }
        }
        return database["grand naine"]!!
    }

    /**
     * Exact 1-to-1 implementation of web app renderAgronomicIntel() from climate_risk.js
     */
    fun calculateIntel(rawVariantName: String, ageMonths: Double = 0.0): CalculatedAgronomicIntel {
        val info = resolveVariety(rawVariantName)
        val totalDuration = info.durationMonths
        val totalDays = Math.round(totalDuration * 30.0).toInt()

        val seedlingLimit = Math.round(totalDuration * 0.20).toInt()
        val vegLimit = Math.round(totalDuration * 0.60).toInt()
        val shootingLimit = Math.round(totalDuration * 0.80).toInt()

        val stageDisplay: String
        val plantImageRes: Int
        val stageKey: String

        when {
            ageMonths <= seedlingLimit -> {
                stageDisplay = "Seedling (0-$seedlingLimit Months)"
                plantImageRes = R.drawable.banana_seedling
                stageKey = "seedling"
            }
            ageMonths <= vegLimit -> {
                stageDisplay = "Vegetative Growth (${seedlingLimit + 1}-$vegLimit Months)"
                plantImageRes = R.drawable.banana_vegetative
                stageKey = "vegetative"
            }
            ageMonths <= shootingLimit -> {
                stageDisplay = "Shooting / Flowering (${vegLimit + 1}-$shootingLimit Months)"
                plantImageRes = R.drawable.banana_flowering
                stageKey = "shooting"
            }
            else -> {
                stageDisplay = "Bunch Maturation & Harvest (${shootingLimit + 1}+ Months)"
                plantImageRes = R.drawable.banana_fruiting
                stageKey = "harvest"
            }
        }

        val remainingMonths = (totalDuration - ageMonths).coerceAtLeast(0.0)
        val remainingDays = Math.round(remainingMonths * 30.0).toInt()

        val (water, fert, task, pest) = when (stageKey) {
            "seedling" -> Tuple4(info.water.seedling, info.fert.seedling, info.task.seedling, info.pest.seedling)
            "vegetative" -> Tuple4(info.water.vegetative, info.fert.vegetative, info.task.vegetative, info.pest.vegetative)
            "shooting" -> Tuple4(info.water.shooting, info.fert.shooting, info.task.shooting, info.pest.shooting)
            else -> Tuple4(info.water.harvest, info.fert.harvest, info.task.harvest, info.pest.harvest)
        }

        return CalculatedAgronomicIntel(
            cropName = info.name,
            stageDisplay = stageDisplay,
            plantImageRes = plantImageRes,
            stageKey = stageKey,
            totalDurationDays = totalDays,
            harvestDaysRemaining = remainingDays,
            waterText = water,
            fertText = fert,
            taskText = task,
            pestText = pest
        )
    }
}

data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
