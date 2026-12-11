package com.example.microsunmanagement.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.data.ClimateEngine
import com.example.microsunmanagement.data.VarietyAgroDB
import com.example.microsunmanagement.viewmodel.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

data class ForecastDayData(
    val dayName: String,
    val maxTemp: Int,
    val minTemp: Int,
    val condition: String,
    val iconEmoji: String
)

data class NearbyRegionData(
    val name: String,
    val temp: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimateRiskScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {}
) {
    val selectedVariantName by viewModel.selectedVariant.collectAsState()
    val selectedStateName by viewModel.selectedState.collectAsState()
    val selectedDistrictName by viewModel.selectedDistrict.collectAsState()
    val selectedMonthName by viewModel.selectedPlantingMonth.collectAsState()
    val plantingTimestamp by viewModel.plantingTimestamp.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var isFahrenheit by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // Calculate crop age in months exactly matching web app renderAgronomicIntel()
    val now = System.currentTimeMillis()
    val elapsedDays = ((now - plantingTimestamp) / (24 * 60 * 60 * 1000)).coerceAtLeast(0L).toDouble()
    val ageMonths = (elapsedDays / 30.0).coerceAtLeast(0.0)

    // Calculate agronomic intel with 100% exact web app dataset
    val intel = remember(selectedVariantName, ageMonths) {
        VarietyAgroDB.calculateIntel(selectedVariantName, ageMonths)
    }

    // Real Climate Suitability Score from ClimateEngine
    val dynamicSuitabilityReport = remember(selectedVariantName, selectedStateName, selectedDistrictName, selectedMonthName) {
        ClimateEngine.calculateSuitability(
            variantName = selectedVariantName,
            state = selectedStateName,
            district = selectedDistrictName,
            month = selectedMonthName
        )
    }

    var cityName by remember { mutableStateOf("Chennai") }
    var stateName by remember { mutableStateOf("Tamil Nadu") }
    var tempC by remember { mutableIntStateOf(34) }
    var maxTempC by remember { mutableIntStateOf(34) }
    var minTempC by remember { mutableIntStateOf(26) }
    var conditionText by remember { mutableStateOf("Humid & Overcast") }
    var weatherIcon by remember { mutableStateOf("⛅") }
    var feelsLikeC by remember { mutableIntStateOf(36) }
    var windSpeedKph by remember { mutableIntStateOf(22) }
    var windDir by remember { mutableStateOf("ENE") }
    var humidity by remember { mutableIntStateOf(78) }
    var uvIndex by remember { mutableIntStateOf(7) }
    var visibilityKm by remember { mutableIntStateOf(9) }
    var sunrise by remember { mutableStateOf("06:02 AM") }
    var sunset by remember { mutableStateOf("06:34 PM") }

    val forecastList = remember {
        mutableStateListOf(
            ForecastDayData("Today", 34, 26, "Humid & Overcast", "⛅"),
            ForecastDayData("Tomorrow", 35, 27, "Scattered Showers", "🌧️"),
            ForecastDayData("Day 3", 33, 26, "Thunderstorm", "⛈️"),
            ForecastDayData("Day 4", 32, 25, "Heavy Rain", "🌧️"),
            ForecastDayData("Day 5", 34, 26, "Partly Cloudy", "⛅"),
            ForecastDayData("Day 6", 36, 27, "Hot & Sunny", "☀️"),
            ForecastDayData("Day 7", 35, 26, "Breezy Clear", "☀️")
        )
    }

    val nearbyRegions = remember {
        mutableStateListOf(
            NearbyRegionData("Kanchipuram", 33),
            NearbyRegionData("Tiruvallur", 35),
            NearbyRegionData("Chengalpattu", 33),
            NearbyRegionData("Mahabalipuram", 32)
        )
    }

    val dayName = remember {
        val sdf = SimpleDateFormat("EEEE", Locale.ENGLISH)
        sdf.format(Date())
    }

    val dateShort = remember {
        val sdf = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
        sdf.format(Date())
    }

    fun toDisplayTemp(t: Int): String {
        return if (isFahrenheit) "${Math.round(t * 1.8 + 32)}°F" else "${t}°C"
    }

    fun toDisplayTempNoUnit(t: Int): String {
        return if (isFahrenheit) "${Math.round(t * 1.8 + 32)}" else "$t"
    }

    // Weather API Lookup with graceful fallback
    fun fetchLiveWeather(q: String) {
        coroutineScope.launch {
            isLoading = true
            try {
                withContext(Dispatchers.IO) {
                    val encoded = java.net.URLEncoder.encode(q, "UTF-8")
                    val apiKey = "e63198df5d064cfb84e122709252302"
                    val urlStr = "https://api.weatherapi.com/v1/forecast.json?key=$apiKey&q=$encoded&days=7&aqi=no&alerts=no"
                    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 3000
                        readTimeout = 3000
                        requestMethod = "GET"
                    }

                    if (conn.responseCode == 200) {
                        val reader = BufferedReader(InputStreamReader(conn.inputStream))
                        val response = reader.readText()
                        reader.close()

                        val json = JSONObject(response)
                        val loc = json.getJSONObject("location")
                        val cur = json.getJSONObject("current")
                        val forecastDays = json.getJSONObject("forecast").getJSONArray("forecastday")

                        val name = loc.getString("name")
                        val region = loc.getString("region")
                        val tc = cur.getDouble("temp_c").toInt()
                        val fl = cur.getDouble("feelslike_c").toInt()
                        val wspd = cur.getDouble("wind_kph").toInt()
                        val wdir = cur.getString("wind_dir")
                        val hum = cur.getInt("humidity")
                        val cond = cur.getJSONObject("condition").getString("text")

                        val icon = when {
                            cond.contains("rain", true) || cond.contains("shower", true) -> "🌧️"
                            cond.contains("thunder", true) -> "⛈️"
                            cond.contains("cloud", true) || cond.contains("overcast", true) -> "⛅"
                            else -> "☀️"
                        }

                        val newForecast = mutableListOf<ForecastDayData>()
                        val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                        val outDayFormat = SimpleDateFormat("EEE", Locale.ENGLISH)

                        var sr = "06:02 AM"
                        var ss = "06:34 PM"

                        for (i in 0 until forecastDays.length()) {
                            val fDay = forecastDays.getJSONObject(i)
                            val dStr = fDay.getString("date")
                            val dayObj = fDay.getJSONObject("day")
                            val astro = fDay.optJSONObject("astro")

                            if (i == 0 && astro != null) {
                                sr = astro.optString("sunrise", "06:02 AM")
                                ss = astro.optString("sunset", "06:34 PM")
                            }

                            val parsedDate = dayFormat.parse(dStr)
                            val dayLabel = if (i == 0) "Today" else if (i == 1) "Tomorrow" else outDayFormat.format(parsedDate ?: Date())
                            val maxT = dayObj.getDouble("maxtemp_c").toInt()
                            val minT = dayObj.getDouble("mintemp_c").toInt()
                            val cText = dayObj.getJSONObject("condition").getString("text")
                            val cIcon = when {
                                cText.contains("rain", true) || cText.contains("shower", true) -> "🌧️"
                                cText.contains("thunder", true) -> "⛈️"
                                cText.contains("cloud", true) || cText.contains("overcast", true) -> "⛅"
                                else -> "☀️"
                            }
                            newForecast.add(ForecastDayData(dayLabel, maxT, minT, cText, cIcon))
                        }

                        withContext(Dispatchers.Main) {
                            cityName = name
                            stateName = region
                            tempC = tc
                            maxTempC = tc + 1
                            minTempC = tc - 7
                            conditionText = cond
                            weatherIcon = icon
                            feelsLikeC = fl
                            windSpeedKph = wspd
                            windDir = wdir
                            humidity = hum
                            forecastList.clear()
                            forecastList.addAll(newForecast)
                            isLoading = false
                        }
                    }
                }
            } catch (e: Exception) {
                isLoading = false
            }
        }
    }

    fun fetchCityWeather(city: String) {
        fetchLiveWeather(city)
    }

    com.example.microsunmanagement.ui.components.AppNavigationDrawer(
        drawerState = drawerState,
        onNavigate = onNavigate
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // High Definition Farm Wallpaper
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
                // TOP BAR: Glass Hamburger Menu & Centered Search Input
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top-Left Glass Menu Button + White Glass Back to Hub Button
                    Row(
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

                    // Top-Right Glass Search Bar
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                            .height(42.dp)
                    ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search city...",
                                    color = Color(0xFF1E293B).copy(alpha = 0.7f),
                                    fontSize = 13.5.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color(0xFF000000),
                                    fontSize = 13.5.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold
                                ),
                                cursorBrush = SolidColor(Color(0xFF16532B)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { fetchCityWeather(searchQuery) }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        IconButton(
                            onClick = { fetchCityWeather(searchQuery) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFF000000),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { fetchCityWeather("Chennai") },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Current Location",
                                tint = Color(0xFF16532B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // MAIN SCROLLABLE CONTENT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. TODAY'S WEATHER OVERVIEW
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Location Pill & Unit Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column {
                                        Text(
                                            "CURRENT LOCATION",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF475569)
                                        )
                                        Text(
                                            "$cityName, $stateName",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000)
                                        )
                                    }
                                }
                            }

                            // °C / °F Unit Toggle Pill
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.clickable { isFahrenheit = !isFahrenheit }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isFahrenheit) "°F" else "°C",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = Color(0xFF000000),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Body: Day/Date, Single Weather Graphic & Big Temp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = dayName,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF000000)
                                )
                                Text(
                                    text = dateShort,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF1E293B)
                                )
                            }

                            // Single Weather Icon
                            Text(
                                text = weatherIcon,
                                fontSize = 42.sp
                            )

                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Text(
                                        text = toDisplayTempNoUnit(tempC),
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000),
                                        lineHeight = 40.sp
                                    )
                                    Text(
                                        text = if (isFahrenheit) "°F" else "°C",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                }
                                Text(
                                    text = "/ ${toDisplayTempNoUnit(maxTempC)}° / ${toDisplayTempNoUnit(minTempC)}°${if (isFahrenheit) "F" else "C"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF334155)
                                )
                                Text(
                                    text = conditionText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF16532B)
                                )
                                Text(
                                    text = "Feels like ${toDisplayTempNoUnit(feelsLikeC)}°",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color(0xFF1E293B)
                                )
                            }
                        }
                    }
                }

                // 2. TODAY'S HIGHLIGHT WIDGET
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Today's Highlight",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // 2-Column Highlight Grid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Wind Status
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Wind Status", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("$windSpeedKph", fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("km/h", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                    }
                                    Text("Wind dir: $windDir", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1E293B), modifier = Modifier.padding(top = 2.dp))
                                }
                            }

                            // Humidity
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Humidity", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("$humidity", fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("%", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                    }
                                    Text("High humidity / Wet", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1E293B), modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // UV Index
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("UV Index", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("$uvIndex", fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("uv", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                    }
                                    Text("High risk factor", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1E293B), modifier = Modifier.padding(top = 2.dp))
                                }
                            }

                            // Visibility
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Visibility", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.SansSerif, color = Color(0xFF334155))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("$visibilityKm", fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("km", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                    }
                                    Text("Excellent visibility", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF1E293B), modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Sunrise & Sunset Card
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🌅", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Sunrise", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                        Text(sunrise, fontSize = 13.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🌇", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Sunset", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF475569))
                                        Text(sunset, fontSize = 13.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. OTHER REGIONS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Other Regions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        nearbyRegions.forEach { reg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { fetchCityWeather(reg.name) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = reg.name,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000)
                                    )
                                    Text(
                                        text = toDisplayTemp(reg.temp),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF16532B)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. 7 DAY FORECAST
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "7 Day Forecast",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            forecastList.forEach { f ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, Color.White),
                                    modifier = Modifier.width(94.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = f.dayName,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(f.iconEmoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${toDisplayTempNoUnit(f.maxTemp)}° / ${toDisplayTempNoUnit(f.minTemp)}°",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF000000)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = f.condition,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = Color(0xFF1E293B),
                                            textAlign = TextAlign.Center,
                                            lineHeight = 11.sp,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. GROWTH STAGE INTELLIGENCE (100% Exact Web App Engine)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Title on its own row (Never squishes or word-breaks!)
                        Text(
                            text = "Growth Stage Intelligence",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Badges Row below the Title
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF1A1A1A)
                            ) {
                                Text(
                                    text = "CURRENT STAGE",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            // Static Variety Pill reflecting selection from PLANTER AI
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFBBF24)
                            ) {
                                Text(
                                    text = "CROP: ${intel.cropName.uppercase()}",
                                    color = Color(0xFF1A1A1A),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Single Line Info Banner (.intel-single-line-info)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Block 1: Detected Phase (100% exact web app stage string)
                                Column(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "DETECTED PHASE",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF475569)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        intel.stageDisplay,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF000000),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 13.sp
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier
                                        .height(30.dp)
                                        .width(1.dp),
                                    color = Color(0xFFCBD5E1)
                                )

                                // Block 2: Climate Suitability (Dynamic calculation from ClimateEngine)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "CLIMATE SUITABILITY",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF475569)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "${dynamicSuitabilityReport.score}%",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.SansSerif,
                                            color = dynamicSuitabilityReport.badgeColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        LinearProgressIndicator(
                                            progress = { dynamicSuitabilityReport.score / 100f },
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = dynamicSuitabilityReport.badgeColor,
                                            trackColor = Color(0xFFCBD5E1)
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier
                                        .height(30.dp)
                                        .width(1.dp),
                                    color = Color(0xFFCBD5E1)
                                )

                                // Block 3: Expected Harvest (100% exact web app remaining days)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "EXPECTED HARVEST",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.SansSerif,
                                        color = Color(0xFF475569)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        if (intel.harvestDaysRemaining <= 0) "Harvest Ready" else "In ${intel.harvestDaysRemaining} Days",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        color = if (intel.harvestDaysRemaining <= 0) Color(0xFFC62828) else Color(0xFF16532B)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Visual Center Banana Plant Graphic & 4 Dynamic Action Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Visual Plant Center Image
                            Box(
                                modifier = Modifier
                                    .size(105.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = intel.plantImageRes),
                                    contentDescription = "Banana Growth Phase",
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            // 2x2 Grid of 4 Modern Action Cards (.intel-actions-grid)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Action 1: Irrigation (Water)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, Color.White),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("💧", fontSize = 16.sp)
                                            Text("IRRIGATION", fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                            Text(intel.waterText, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000), textAlign = TextAlign.Center)
                                        }
                                    }

                                    // Action 2: Nutrition (Fertilizer)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, Color.White),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("🧪", fontSize = 16.sp)
                                            Text("NUTRITION", fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                            Text(intel.fertText, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000), textAlign = TextAlign.Center, lineHeight = 9.sp)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Action 3: Farm Task (Operations)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, Color.White),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("🚜", fontSize = 16.sp)
                                            Text("FARM TASK", fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                            Text(intel.taskText, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000), textAlign = TextAlign.Center)
                                        }
                                    }

                                    // Action 4: Pest Risk (Pest / Disease)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, Color.White),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("🐛", fontSize = 16.sp)
                                            Text("PEST RISK", fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000))
                                            Text(intel.pestText, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = Color(0xFF000000), textAlign = TextAlign.Center)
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
    }
}
}

data class Tuple7<A, B, C, D, E, F, G>(
    val a: A, val b: B, val c: C, val d: D, val e: E, val f: F, val g: G
)
