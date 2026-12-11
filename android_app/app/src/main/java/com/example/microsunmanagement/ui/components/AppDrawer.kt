package com.example.microsunmanagement.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.microsunmanagement.R
import com.example.microsunmanagement.navigation.Routes
import com.example.microsunmanagement.ui.theme.AppFontFamily
import kotlinx.coroutines.launch

data class DrawerMenuItem(
    val title: String,
    val route: String,
    val emoji: String,
    val hasDropdown: Boolean = false,
    val isHomeButton: Boolean = false
)

data class DrawerSubMenuItem(
    val title: String,
    val route: String,
    val emoji: String
)

val BANANA_ARMOR_SUBMENU_ITEMS = listOf(
    DrawerSubMenuItem("Pest Watch", Routes.PEST_WATCH, "🐛"),
    DrawerSubMenuItem("Disease Scan", Routes.DISEASE_SCAN, "🦠"),
    DrawerSubMenuItem("Nutrient Care", Routes.NUTRIENT_CARE, "🌱")
)

val APP_DRAWER_MENU_ITEMS = listOf(
    DrawerMenuItem("PLANTER AI", Routes.REGION, "🌱"),
    DrawerMenuItem("SKY INTEL AI", Routes.CLIMATE_RISK, "⛅"),
    DrawerMenuItem("RENTROX AI", Routes.RENTING, "🚜"),
    DrawerMenuItem("BANANA\nARMOR AI", Routes.PEST_WATCH, "🍌", hasDropdown = true),
    DrawerMenuItem("YEXA AI", Routes.ANALYTICS, "📈"),
    DrawerMenuItem("MARKETX AI", Routes.MARKET, "💰"),
    DrawerMenuItem("B2C PRODUCE SELLING", Routes.B2C_SELLING, "📦"),
    DrawerMenuItem("USER PROFILE", Routes.PROFILE, "👤"),
    DrawerMenuItem("BACK TO MAIN HUB", Routes.MAIN_HUB, "🏠", isHomeButton = true)
)

@Composable
fun AppDrawerSheet(
    currentRoute: String? = null,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit
) {
    var selectedRoute by remember { mutableStateOf(currentRoute ?: Routes.MAIN_HUB) }
    val scope = rememberCoroutineScope()

    ModalDrawerSheet(
        drawerContainerColor = Color(0xFF0A130B),
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight()
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background image overlay inside drawer
            Image(
                painter = painterResource(id = R.drawable.bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.25f
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp, horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // MICROSUN MANAGEMENT Title Header
                Text(
                    text = "MICROSUN",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = AppFontFamily,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "MANAGEMENT",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = AppFontFamily,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(28.dp))

                var isBananaArmorExpanded by remember { mutableStateOf(selectedRoute in listOf(Routes.PEST_WATCH, Routes.DISEASE_SCAN, Routes.NUTRIENT_CARE)) }

                // Vertical Menu Items list - fully responsive on tap with Golden Glow Effect
                APP_DRAWER_MENU_ITEMS.forEach { item ->
                    val isSelected = (selectedRoute == item.route) || (item.hasDropdown && selectedRoute in listOf(Routes.PEST_WATCH, Routes.DISEASE_SCAN, Routes.NUTRIENT_CARE))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .clickable {
                                selectedRoute = item.route
                                if (item.hasDropdown) {
                                    isBananaArmorExpanded = !isBananaArmorExpanded
                                } else {
                                    onClose()
                                    onNavigate(item.route)
                                }
                            }
                    ) {
                        if (isSelected) {
                            // Glowing Golden Circular Button for Active Option
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFD97706).copy(alpha = 0.45f),
                                border = BorderStroke(2.5.dp, Color(0xFFFFD700)),
                                modifier = Modifier
                                    .size(76.dp)
                                    .drawBehind {
                                        drawCircle(
                                            color = Color(0xFFFFD700).copy(alpha = 0.45f),
                                            radius = size.width * 0.65f
                                        )
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(item.emoji, fontSize = 34.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = AppFontFamily,
                                color = Color(0xFFFFD700),
                                letterSpacing = 0.5.sp,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            // Regular Circular Glass Pill Button
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1E2D20).copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier.size(70.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(item.emoji, fontSize = 32.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            if (item.hasDropdown) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = item.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AppFontFamily,
                                        color = if (isBananaArmorExpanded) Color(0xFFFFD700) else Color.White,
                                        textAlign = TextAlign.Center,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        tint = if (isBananaArmorExpanded) Color(0xFFFFD700) else Color.White,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .rotate(if (isBananaArmorExpanded) 180f else 0f)
                                    )
                                }
                            } else {
                                Text(
                                    text = item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFontFamily,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        if (item.hasDropdown) {
                            // Interactive Accordion Dropdown for Banana Armor AI Sub-options
                            AnimatedVisibility(
                                visible = isBananaArmorExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.92f)
                                        .padding(top = 10.dp, bottom = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BANANA_ARMOR_SUBMENU_ITEMS.forEach { subItem ->
                                        val isSubSelected = (selectedRoute == subItem.route)
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSubSelected) Color(0xFFD97706).copy(alpha = 0.35f) else Color(0xFF10B981).copy(alpha = 0.18f),
                                            border = BorderStroke(1.5.dp, if (isSubSelected) Color(0xFFFFD700) else Color(0xFF10B981).copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedRoute = subItem.route
                                                    onClose()
                                                    onNavigate(subItem.route)
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = subItem.emoji, fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = subItem.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = AppFontFamily,
                                                    color = if (isSubSelected) Color(0xFFFFD700) else Color.White,
                                                    letterSpacing = 0.5.sp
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
        }
    }
}

@Composable
fun AppNavigationDrawer(
    drawerState: DrawerState,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerSheet(
                currentRoute = currentRoute,
                onNavigate = onNavigate,
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        content()
    }
}

/**
 * Shared frosted white-glass Back button matching the Web App's #hubBackBtn,
 * redirecting directly back to Farmer Central Hub (Routes.MAIN_HUB).
 */
@Composable
fun HubBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val glassBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.18f)
        )
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(glassBrush, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to Farmer Central Hub",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
