package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WaterRepository
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: WaterRepository,
    onNavigateToCart: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToTracking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by repository.products.collectAsState()
    val selectedCategory by repository.selectedCategory.collectAsState()
    val deliveryMode by repository.deliveryMode.collectAsState()
    val scheduleSlot by repository.scheduleSlot.collectAsState()
    val cart by repository.cart.collectAsState()
    val address by repository.address.collectAsState()
    val walletState by repository.canWallet.collectAsState()
    val activeOrder by repository.activeOrder.collectAsState()

    var selectedProductForDetail by remember { mutableStateOf<WaterProduct?>(null) }
    var showTdsCalculator by remember { mutableStateOf(false) }
    var showScheduleSlotSheet by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, selectedCategory) {
        if (selectedCategory == ProductCategory.ALL) {
            products
        } else {
            products.filter { it.category == selectedCategory }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceWhite
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // 1. Top Header: Location, Hub Status & Can Wallet Chip
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(DeepNavy)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Address",
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = address.title,
                                    color = PureWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = PureWhite.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${address.fullAddress} (${address.floorNumber}${if (address.hasElevator) ", Lift Available" else ""})",
                                color = PureWhite.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }

                        // Can Wallet Quick Chip
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF133660),
                            modifier = Modifier
                                .clickable { onNavigateToWallet() }
                                .testTag("quick_can_wallet_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Autorenew,
                                    contentDescription = null,
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${walletState.cansInPossession} Cans",
                                        color = PureWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "₹${walletState.totalDepositHeld.toInt()} Dep",
                                        color = AquaAccent,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Delivery Schedule Slot Selector Bar (Instant vs Scheduled Morning Slots)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DELIVERY SCHEDULE & SLOT:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite.copy(alpha = 0.6f),
                            letterSpacing = 0.5.sp
                        )

                        TextButton(
                            onClick = { showScheduleSlotSheet = true },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Customize Slot", color = AquaAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Icon(imageVector = Icons.Default.EditCalendar, contentDescription = null, tint = AquaAccent, modifier = Modifier.size(13.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF071930))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Instant Delivery Button
                        val isInstant = scheduleSlot.type == ScheduleDeliveryType.INSTANT
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isInstant) AquaPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    repository.setScheduleSlot(scheduleSlot.copy(type = ScheduleDeliveryType.INSTANT))
                                }
                                .testTag("home_slot_instant")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = "⚡", fontSize = 12.sp)
                                    Text(
                                        text = "Instant Delivery",
                                        fontSize = 11.sp,
                                        fontWeight = if (isInstant) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isInstant) PureWhite else PureWhite.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    text = "15–30 Mins",
                                    fontSize = 9.sp,
                                    color = if (isInstant) PureWhite.copy(alpha = 0.9f) else PureWhite.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // Morning Slot Button
                        val isMorning = scheduleSlot.type == ScheduleDeliveryType.MORNING_SLOT
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isMorning) AquaPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1.3f)
                                .clickable {
                                    repository.setScheduleSlot(scheduleSlot.copy(type = ScheduleDeliveryType.MORNING_SLOT))
                                    showScheduleSlotSheet = true
                                }
                                .testTag("home_slot_morning")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = "🌅", fontSize = 12.sp)
                                    Text(
                                        text = "Morning Slot (${scheduleSlot.selectedWindow.timeRange.substringBefore("–").trim()})",
                                        fontSize = 11.sp,
                                        fontWeight = if (isMorning) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isMorning) PureWhite else PureWhite.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    text = "${scheduleSlot.selectedDate.take(8)} • ${scheduleSlot.selectedWindow.timeRange}",
                                    fontSize = 9.sp,
                                    color = if (isMorning) PureWhite.copy(alpha = 0.9f) else PureWhite.copy(alpha = 0.5f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 2. Active Order Tracker Bar (if active order exists)
            if (activeOrder != null && activeOrder?.status != OrderStatus.DELIVERED) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .clickable { onNavigateToTracking() }
                            .testTag("active_order_banner"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, AquaPrimary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(WaterBlueLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = AquaPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Water is Out for Delivery! ⚡",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                    Text(
                                        text = "ETA ${activeOrder?.estimatedArrival} • ${activeOrder?.riderName}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ArrowForwardIos,
                                contentDescription = "Track",
                                tint = AquaPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 3. Empty Can Balance & Guarantee Card
            item {
                EmptyCanBalanceCard(
                    walletState = walletState,
                    onRequestPickup = onNavigateToWallet,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            // 4. TDS & Water Purity Lab Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clickable { showTdsCalculator = true }
                        .testTag("tds_calculator_banner"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WaterBlueLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Lab Certified Purity • TDS 85 PPM",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "Check tap water purity & daily family hydration need",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = AquaPrimary
                        )
                    }
                }
            }

            // 5. Category Chips Row
            item {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = "EXPLORE CATALOG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ProductCategory.values()) { cat ->
                            val isSelected = cat == selectedCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { repository.setCategory(cat) },
                                label = {
                                    Text(
                                        text = "${cat.icon} ${cat.displayName}",
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepNavy,
                                    selectedLabelColor = PureWhite,
                                    containerColor = PureWhite,
                                    labelColor = DeepNavy
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = if (isSelected) DeepNavy else SlateBorder,
                                    borderWidth = 1.dp,
                                    enabled = true,
                                    selected = isSelected
                                ),
                                modifier = Modifier.testTag("category_chip_${cat.name}")
                            )
                        }
                    }
                }
            }

            // 6. Products List
            items(filteredProducts, key = { it.id }) { product ->
                val quantityInCart = cart
                    .filter { it.product.id == product.id }
                    .sumOf { it.quantity }

                ProductCard(
                    product = product,
                    currentQuantityInCart = quantityInCart,
                    onAddToCart = { swapOption ->
                        repository.addToCart(product, swapOption)
                    },
                    onUpdateQuantity = { newQty, swapOption ->
                        val item = cart.find { it.product.id == product.id }
                            ?: CartItem(product = product, quantity = 0, swapOption = swapOption)
                        repository.updateCartQuantity(item, newQty)
                    },
                    onViewDetails = {
                        selectedProductForDetail = product
                    },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }
    }

    // Product Detail Dialog
    selectedProductForDetail?.let { product ->
        ProductDetailDialog(
            product = product,
            onDismiss = { selectedProductForDetail = null }
        )
    }

    // TDS Calculator Dialog
    if (showTdsCalculator) {
        TdsCalculatorDialog(
            repository = repository,
            onDismiss = { showTdsCalculator = false }
        )
    }

    // Delivery Schedule & Slot Selection BottomSheet
    if (showScheduleSlotSheet) {
        DeliveryScheduleSlotBottomSheet(
            currentSlot = scheduleSlot,
            onDismiss = { showScheduleSlotSheet = false },
            onConfirmSlot = { newSlot ->
                repository.setScheduleSlot(newSlot)
                showScheduleSlotSheet = false
            }
        )
    }
}
