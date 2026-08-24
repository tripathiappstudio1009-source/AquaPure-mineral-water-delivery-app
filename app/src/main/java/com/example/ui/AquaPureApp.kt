package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WaterRepository
import com.example.ui.screens.*
import com.example.ui.theme.*

enum class AppTab(val title: String, val icon: ImageVector, val tag: String) {
    HOME("Catalog", Icons.Default.WaterDrop, "tab_home"),
    WALLET("Can Wallet", Icons.Default.Autorenew, "tab_wallet"),
    SUBSCRIPTIONS("Plans", Icons.Default.Repeat, "tab_subs"),
    ORDERS("Live Tracking", Icons.Default.LocalShipping, "tab_orders")
}

@Composable
fun AquaPureApp(
    repository: WaterRepository = remember { WaterRepository() }
) {
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var isCheckingOut by remember { mutableStateOf(false) }

    val cart by repository.cart.collectAsState()
    val totalCartItems = cart.sumOf { it.quantity }
    val totalCartAmount = cart.sumOf { it.totalCost }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
    ) {
        // Main Screen Host
        if (isCheckingOut) {
            CartCheckoutScreen(
                repository = repository,
                onOrderPlaced = {
                    isCheckingOut = false
                    currentTab = AppTab.ORDERS
                },
                onContinueShopping = {
                    isCheckingOut = false
                }
            )
        } else {
            when (currentTab) {
                AppTab.HOME -> HomeScreen(
                    repository = repository,
                    onNavigateToCart = { isCheckingOut = true },
                    onNavigateToWallet = { currentTab = AppTab.WALLET },
                    onNavigateToTracking = { currentTab = AppTab.ORDERS }
                )
                AppTab.WALLET -> CanWalletScreen(
                    repository = repository,
                    onNavigateHome = { currentTab = AppTab.HOME }
                )
                AppTab.SUBSCRIPTIONS -> SubscriptionsScreen(
                    repository = repository
                )
                AppTab.ORDERS -> OrdersTrackingScreen(
                    repository = repository,
                    onNavigateHome = { currentTab = AppTab.HOME }
                )
            }
        }

        // Floating Cart Bar (Shown when cart has items and not on checkout screen)
        if (!isCheckingOut && totalCartItems > 0) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 84.dp)
                    .fillMaxWidth()
                    .clickable { isCheckingOut = true }
                    .testTag("floating_cart_bar"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(AquaPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$totalCartItems",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Column {
                            Text(
                                text = "₹${totalCartAmount.toInt()}",
                                color = PureWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Doorstep Can Swap Ready",
                                color = AquaAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "View Cart",
                            color = PureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Bottom Navigation Bar (Shown when not on checkout screen)
        if (!isCheckingOut) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = PureWhite,
                shadowElevation = 12.dp,
                border = CardDefaults.outlinedCardBorder()
            ) {
                NavigationBar(
                    containerColor = PureWhite,
                    tonalElevation = 0.dp,
                    modifier = Modifier.height(72.dp)
                ) {
                    AppTab.values().forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AquaPrimary,
                                selectedTextColor = DeepNavy,
                                indicatorColor = WaterBlueLight,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    }
}
