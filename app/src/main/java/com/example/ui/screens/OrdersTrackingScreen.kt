package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WaterRepository
import com.example.data.model.*
import com.example.ui.components.LiveTrackingMapCanvas
import com.example.ui.theme.*

enum class TrackingTabMode(val label: String, val icon: String) {
    ALL("Dual Stream", "⚡"),
    WATER_DELIVERY("Water Supply", "💧"),
    CAN_COLLECTION("Can Collection", "🔄")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersTrackingScreen(
    repository: WaterRepository,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrder by repository.activeOrder.collectAsState()
    val pastOrders by repository.pastOrders.collectAsState()

    var selectedTrackingTab by remember { mutableStateOf(TrackingTabMode.ALL) }
    var showCallDialog by remember { mutableStateOf(false) }
    var showQuickChatDialog by remember { mutableStateOf(false) }
    var chatMessageSent by remember { mutableStateOf<String?>(null) }
    var showHandoverOtpDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceWhite,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Live Order & Can Tracking",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = if (activeOrder != null) "Real-time dispatch & empty can swap" else "Order history & returns",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                actions = {
                    if (activeOrder != null) {
                        // Quick Simulation button for demo & testing
                        IconButton(
                            onClick = { repository.advanceActiveOrderStatus() },
                            modifier = Modifier.testTag("simulate_advance_status_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastForward,
                                contentDescription = "Advance Live Stage",
                                tint = AquaPrimaryDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Active Order Live Tracking Section
            if (activeOrder != null) {
                val order = activeOrder!!

                item {
                    // Header Bar with simulation chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MineralGreen)
                            )
                            Text(
                                text = "ACTIVE DISPATCH • ${order.orderNumber}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavy,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // Simulation Step Button
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = WaterBlueLight,
                            modifier = Modifier
                                .clickable { repository.advanceActiveOrderStatus() }
                                .testTag("btn_step_simulator")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (order.status == OrderStatus.DELIVERED) "Reset Demo" else "Simulate Next Stage",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AquaPrimaryDark
                                )
                            }
                        }
                    }
                }

                // Interactive Live Map Canvas
                item {
                    LiveTrackingMapCanvas(
                        progressFraction = order.progressFraction,
                        riderEta = order.estimatedArrival,
                        hubName = "AquaPure Micro-Hub (Sector 42)",
                        destinationAddress = order.address.fullAddress.substringBefore(","),
                        canSwapCount = order.cansToSwapCount,
                        canCollectionStatus = order.canCollection.status,
                        speedKmph = order.telemetry.speedKmph,
                        distanceKm = order.telemetry.distanceRemainingKm
                    )
                }

                // Live Telemetry & Handover Security Strip
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // UV O3 Sanitization Batch
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = MineralGreen,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "UV+O3 Sanitized",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MineralGreen
                                    )
                                }
                                Text(
                                    text = "Batch: ${order.telemetry.waterSanitizationBatch} • pH ${order.telemetry.phCertified}",
                                    fontSize = 9.sp,
                                    color = TextSecondary
                                )
                            }

                            // OTP Security Code
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = IceWhite,
                                modifier = Modifier.clickable { showHandoverOtpDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "HANDOVER OTP",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted
                                        )
                                        Text(
                                            text = order.telemetry.handoverOtp,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepNavy,
                                            letterSpacing = 2.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = "Show QR",
                                        tint = AquaPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Dual Status Tracking View Mode Switcher
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE8F1F5),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TrackingTabMode.values().forEach { tab ->
                                val isSelected = selectedTrackingTab == tab
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) PureWhite else Color.Transparent,
                                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedTrackingTab = tab }
                                        .testTag("tab_${tab.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(text = tab.icon, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) DeepNavy else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // DUAL REAL-TIME UPDATES CONTAINER
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            // Section Title & Active Mode Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "REAL-TIME STATUS UPDATES",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepNavy,
                                    letterSpacing = 0.5.sp
                                )

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (order.deliveryMode == DeliveryMode.INSTANT) WaterBlueLight else DepositAmberLight
                                ) {
                                    Text(
                                        text = order.scheduleSlot?.displaySummary ?: if (order.deliveryMode == DeliveryMode.INSTANT) "⚡ Instant 15–30m" else "🌅 Morning Slot",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (order.deliveryMode == DeliveryMode.INSTANT) DeepNavy else Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = SlateBorder)

                            // 1. STREAM A: WATER DELIVERY PROGRESS
                            if (selectedTrackingTab == TrackingTabMode.ALL || selectedTrackingTab == TrackingTabMode.WATER_DELIVERY) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = "💧", fontSize = 14.sp)
                                        Text(
                                            text = "Fresh Water Supply (${order.items.sumOf { it.quantity }} Cans)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AquaPrimaryDark
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OrderStatus.values().forEach { st ->
                                        val isCompleted = st.step <= order.status.step
                                        val isCurrent = st == order.status

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isCompleted) MineralGreen else SlateBorder
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isCompleted) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = PureWhite,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = st.label,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isCompleted) DeepNavy else TextMuted
                                                    )
                                                    if (isCurrent) {
                                                        Surface(
                                                            shape = RoundedCornerShape(4.dp),
                                                            color = MineralGreenLight
                                                        ) {
                                                            Text(
                                                                text = "IN PROGRESS",
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MineralGreen,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = st.description,
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Divider between streams if showing both
                            if (selectedTrackingTab == TrackingTabMode.ALL) {
                                Divider(modifier = Modifier.padding(vertical = 14.dp), color = SlateBorder)
                            }

                            // 2. STREAM B: EMPTY CAN COLLECTION & SWAP PROGRESS
                            if (selectedTrackingTab == TrackingTabMode.ALL || selectedTrackingTab == TrackingTabMode.CAN_COLLECTION) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(text = "🔄", fontSize = 14.sp)
                                            Text(
                                                text = "Empty Can Collection & Deposit (${order.cansToSwapCount} Cans)",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF92400E)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = DepositAmberLight
                                        ) {
                                            Text(
                                                text = "₹${order.canCollection.depositWaivedAmount.toInt()} Deposit Waived",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF92400E),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Can Collection Milestones
                                    val canSteps = listOf(
                                        CanCollectionStep.SCHEDULED,
                                        CanCollectionStep.INSPECTION_PENDING,
                                        CanCollectionStep.VERIFIED_COLLECTED
                                    )

                                    canSteps.forEach { cStep ->
                                        val isCompleted = cStep.stepIndex <= order.canCollection.status.stepIndex
                                        val isCurrent = cStep == order.canCollection.status

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isCompleted) DepositAmber else SlateBorder
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isCompleted) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = PureWhite,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = cStep.label,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isCompleted) DeepNavy else TextMuted
                                                    )
                                                    if (isCurrent) {
                                                        Surface(
                                                            shape = RoundedCornerShape(4.dp),
                                                            color = DepositAmberLight
                                                        ) {
                                                            Text(
                                                                text = "ACTIVE STAGE",
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color(0xFF92400E),
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = cStep.subtext,
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }

                                    // Doorstep Empty Can Inspection Card
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = IceWhite,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Can Hygiene Grade: ${order.canCollection.hygieneGrade}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MineralGreen
                                                )
                                                Text(
                                                    text = order.canCollection.notes,
                                                    fontSize = 10.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Default.QrCodeScanner,
                                                contentDescription = null,
                                                tint = AquaPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Delivery Partner Card with Direct Contact & Quick Preset Messages
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(DeepNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = order.riderName.take(2).uppercase(),
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = order.riderName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepNavy
                                        )
                                        Text(
                                            text = order.riderVehicle,
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = DepositAmber,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "${order.riderRating} • Sanitized Delivery Certified",
                                                fontSize = 10.sp,
                                                color = MineralGreen,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = { showCallDialog = true },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(WaterBlueLight)
                                            .testTag("call_rider_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Call Rider",
                                            tint = AquaPrimaryDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { showQuickChatDialog = true },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(WaterBlueLight)
                                            .testTag("chat_rider_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = "Message Rider",
                                            tint = AquaPrimaryDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (chatMessageSent != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = WaterBlueLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = AquaPrimaryDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Note sent to driver: \"$chatMessageSent\"",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = DeepNavy
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Order Items & Doorstep Can Return Summary Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "ORDER ITEMS & CAN RETURN MANIFEST",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextMuted,
                                letterSpacing = 0.5.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Items in order
                            order.items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${item.quantity}x",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = AquaPrimaryDark
                                        )
                                        Column {
                                            Text(
                                                text = item.product.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = DeepNavy
                                            )
                                            Text(
                                                text = "${item.product.volume} • ${item.product.category.displayName}",
                                                fontSize = 10.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "₹${item.waterTotal.toInt()}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp), color = SlateBorder)

                            // Can Swap Manifest summary
                            if (order.cansToSwapCount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = "🔄", fontSize = 12.sp)
                                        Text(
                                            text = "Empty Cans to Handover",
                                            fontSize = 12.sp,
                                            color = DeepNavy
                                        )
                                    }
                                    Text(
                                        text = "${order.cansToSwapCount} Cans (₹300 Saved)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MineralGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Paid Amount",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "₹${order.totalAmount.toInt()}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AquaPrimaryDark
                                )
                            }
                        }
                    }
                }
            }

            // 2. Past Orders History
            item {
                Text(
                    text = "PAST WATER & CAN RETURN ORDERS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            items(pastOrders) { pastOrder ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = pastOrder.orderNumber,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = pastOrder.orderTime,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MineralGreenLight
                            ) {
                                Text(
                                    text = "Delivered & Swapped",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MineralGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        pastOrder.items.forEach { item ->
                            Text(
                                text = "${item.quantity}x ${item.product.name} (${item.product.volume})",
                                fontSize = 12.sp,
                                color = DeepNavy
                            )
                        }

                        if (pastOrder.cansToSwapCount > 0) {
                            Text(
                                text = "🔄 ${pastOrder.cansToSwapCount} empty cans collected & security deposit credited",
                                fontSize = 11.sp,
                                color = MineralGreen,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = SlateBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Paid: ₹${pastOrder.totalAmount.toInt()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )

                            Button(
                                onClick = onNavigateHome,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Reorder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Direct Call Dialog
    if (showCallDialog && activeOrder != null) {
        val rider = activeOrder!!
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = { Text("Call Delivery Partner", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Connecting to ${rider.riderName} (${rider.riderPhone}).")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WaterBlueLight
                    ) {
                        Text(
                            text = "Driver has ${rider.items.sumOf { it.quantity }} fresh cans loaded and is ready for ${rider.cansToSwapCount} empty can pickup at flat 402.",
                            fontSize = 11.sp,
                            color = DeepNavy,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCallDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                ) {
                    Text("Call Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Quick Chat Presets Dialog
    if (showQuickChatDialog && activeOrder != null) {
        val quickNotes = listOf(
            "Empty cans placed outside flat door",
            "Doorbell is broken — please call on arrival",
            "Handing over empty cans to building security guard",
            "Please call when entering the elevator"
        )

        AlertDialog(
            onDismissRequest = { showQuickChatDialog = false },
            title = { Text("Quick Message to Driver", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select a delivery & can handover instruction:", fontSize = 12.sp, color = TextSecondary)
                    quickNotes.forEach { note ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = IceWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    chatMessageSent = note
                                    showQuickChatDialog = false
                                }
                        ) {
                            Text(
                                text = "💬 $note",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = DeepNavy,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuickChatDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Handover QR & OTP Dialog
    if (showHandoverOtpDialog && activeOrder != null) {
        AlertDialog(
            onDismissRequest = { showHandoverOtpDialog = false },
            title = { Text("Delivery Handover Verification", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Share this 4-digit OTP or let the driver scan for secure empty can swap verification:",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = TextSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DeepNavy,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = activeOrder!!.telemetry.handoverOtp,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite,
                            letterSpacing = 6.sp,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MineralGreenLight
                    ) {
                        Text(
                            text = "✓ Automatically verifies ${activeOrder!!.cansToSwapCount} empty cans & credits deposit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MineralGreen,
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHandoverOtpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                ) {
                    Text("Done")
                }
            }
        )
    }
}

