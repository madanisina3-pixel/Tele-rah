package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TgWebView
import com.example.ui.subviews.ProxyHubView
import com.example.ui.subviews.UtilitiesView
import com.example.ui.subviews.PrivateVaultView
import com.example.ui.subviews.SettingsView
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PlusGramViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PlusGramViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    PlusGramApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class PlusTab {
    CHATS, PROXIES, UTILITIES, VAULT, SETTINGS
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun PlusGramApp(
    viewModel: PlusGramViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(PlusTab.CHATS) }
    val selectedFont by viewModel.selectedFont.collectAsState()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsState()
    val userAgentType by viewModel.selectedUserAgent.collectAsState()
    val isDark = isSystemInDarkTheme()

    // Liquid moving background gradient
    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F172A),
                Color(0xFF1E1B4B),
                Color(0xFF2E1045)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEEF2F6),
                Color(0xFFE0E7FF),
                Color(0xFFFAE8FF)
            )
        )
    }

    // Frosted glass styling colors
    val glassColor = if (isDark) {
        Color(0xAA1E293B) // Translucent deep slate
    } else {
        Color(0xAAFFFFFF) // Translucent crystal white
    }

    val glassBorderColor = if (isDark) {
        Color(0x3394A3B8)
    } else {
        Color(0x66FFFFFF)
    }

    // Determine custom local typography style
    val customFontFamily = when (selectedFont) {
        "Vazirmatn" -> FontFamily.SansSerif
        "Shabnam" -> FontFamily.Serif
        else -> FontFamily.Default
    }

    val customLocalTypography = Typography(
        bodyLarge = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = customFontFamily,
            fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value * fontSizeMultiplier).sp
        ),
        titleLarge = MaterialTheme.typography.titleLarge.copy(
            fontFamily = customFontFamily,
            fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeMultiplier).sp
        ),
        titleMedium = MaterialTheme.typography.titleMedium.copy(
            fontFamily = customFontFamily,
            fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeMultiplier).sp
        )
    )

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = customLocalTypography
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(brush = backgroundBrush)
        ) {
            // Floating Glass Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .shadow(elevation = 12.dp, shape = RoundedCornerShape(24.dp), clip = false)
                    .background(glassColor, shape = RoundedCornerShape(24.dp))
                    .border(width = 1.dp, color = glassBorderColor, shape = RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Logo & App Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon),
                            contentDescription = "TELE RAH Icon",
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.Transparent),
                            contentScale = ContentScale.Fit
                        )
                        Column {
                            Text(
                                text = "تله راه (TELE RAH)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "تلگرام غیررسمی ایمن و ضد فیلتر",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                            )
                        }
                    }

                    // Top Action Indicators
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xFF10B981).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "اتصال پایدار",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF10B981),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Central Content Area with gorgeous spring transitions
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        // Fluid liquid-like animation with spring bounce and slow scale
                        (fadeIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )).togetherWith(
                            fadeOut(
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = FastOutLinearInEasing
                                )
                            ) + scaleOut(
                                targetScale = 0.96f,
                                animationSpec = tween(durationMillis = 200)
                            )
                        )
                    },
                    label = "LiquidTabTransition",
                    modifier = Modifier.fillMaxSize()
                ) { targetTab ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (targetTab) {
                            PlusTab.CHATS -> {
                                TgWebView(
                                    url = "https://web.telegram.org/k/",
                                    userAgentType = userAgentType
                                )
                            }
                            PlusTab.PROXIES -> {
                                ProxyHubView(viewModel = viewModel)
                            }
                            PlusTab.UTILITIES -> {
                                UtilitiesView()
                            }
                            PlusTab.VAULT -> {
                                PrivateVaultView(viewModel = viewModel)
                            }
                            PlusTab.SETTINGS -> {
                                SettingsView(viewModel = viewModel)
                            }
                        }
                    }
                }
            }

            // Floating Custom glass bottom bar capsule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 6.dp)
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(28.dp), clip = false)
                    .background(glassColor, shape = RoundedCornerShape(28.dp))
                    .border(width = 1.dp, color = glassBorderColor, shape = RoundedCornerShape(28.dp))
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NavigationBarItem(
                        selected = currentTab == PlusTab.CHATS,
                        onClick = { currentTab = PlusTab.CHATS },
                        label = { Text("تلگرام اصلی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "Chats"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentTab == PlusTab.PROXIES,
                        onClick = { currentTab = PlusTab.PROXIES },
                        label = { Text("پروکسی‌ها", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.VpnLock,
                                contentDescription = "Proxies"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentTab == PlusTab.UTILITIES,
                        onClick = { currentTab = PlusTab.UTILITIES },
                        label = { Text("امکانات ویژه", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Utilities"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentTab == PlusTab.VAULT,
                        onClick = { currentTab = PlusTab.VAULT },
                        label = { Text("صندوقچه", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.FolderSpecial,
                                contentDescription = "Vault"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentTab == PlusTab.SETTINGS,
                        onClick = { currentTab = PlusTab.SETTINGS },
                        label = { Text("تنظیمات", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}
