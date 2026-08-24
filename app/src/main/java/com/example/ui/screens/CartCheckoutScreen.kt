package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WaterRepository
import com.example.data.model.*
import com.example.ui.components.DeliveryScheduleSlotSelector
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    repository: WaterRepository,
    onOrderPlaced: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cart by repository.cart.collectAsState()
    val deliveryMode by repository.deliveryMode.collectAsState()
    val scheduleSlot by repository.scheduleSlot.collectAsState()
    val address by repository.address.collectAsState()

    var selectedPaymentMethod by remember { mutableStateOf("UPI / QR Code Instant") }
    var hasElevatorState by remember { mutableStateOf(address.hasElevator) }
    var instructionsText by remember { mutableStateOf(address.deliveryInstructions) }
    var showAddressEditor by remember { mutableStateOf(false) }

    val waterSubtotal = cart.sumOf { it.waterTotal }
    val depositSubtotal = cart.sumOf { it.depositTotal }
    val emptyCansToSwap = cart.filter { it.product.is20LCan && it.swapOption == CanSwapOption.SWAP_CAN }.sumOf { it.quantity }
    val firstTimeCanCount = cart.filter { it.product.is20LCan && it.swapOption == CanSwapOption.FIRST_TIME_PURCHASE }.sumOf { it.quantity }

    val deliveryFee = if (waterSubtotal + depositSubtotal >= 150) 0.0 else 25.0
    val discount = if (waterSubtotal >= 300) 30.0 else 0.0
    val finalTotal = waterSubtotal + depositSubtotal + deliveryFee - discount

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cart & Doorstep Checkout",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onContinueShopping,
                        modifier = Modifier.testTag("cart_back_btn")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DeepNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        }
    ) { innerPadding ->
        if (cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(WaterBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = "Your Water Cart is Empty",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    Text(
                        text = "Order 20L cans, dispensers, or alkaline water with doorstep empty can swap.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Button(
                        onClick = onContinueShopping,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        modifier = Modifier.testTag("browse_catalog_btn")
                    ) {
                        Text("Browse Water Catalog", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Delivery Mode & Address Card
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = AquaPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Delivery Location",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DeepNavy
                                    )
                                }
                                TextButton(
                                    onClick = { showAddressEditor = true },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Change", color = AquaPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Text(
                                text = address.fullAddress,
                                fontSize = 13.sp,
                                color = DeepNavy,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Floor & Elevator Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IceWhite)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Elevator,
                                        contentDescription = null,
                                        tint = DeepNavy,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${address.floorNumber} • Lift / Elevator",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepNavy
                                        )
                                        Text(
                                            text = if (hasElevatorState) "Elevator available in building" else "No elevator (Stairs delivery)",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Switch(
                                    checked = hasElevatorState,
                                    onCheckedChange = {
                                        hasElevatorState = it
                                        repository.updateAddress(address.copy(hasElevator = it))
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = AquaPrimary),
                                    modifier = Modifier.testTag("elevator_toggle")
                                )
                            }
                        }
                    }
                }

                // 2. Delivery Schedule & Slot Selection
                item {
                    DeliveryScheduleSlotSelector(
                        selectedSlot = scheduleSlot,
                        onSlotChanged = { repository.setScheduleSlot(it) }
                    )
                }

                // 3. Cart Items
                item {
                    Text(
                        text = "ORDER ITEMS (${cart.sumOf { it.quantity }})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 0.5.sp
                    )
                }

                items(cart) { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.product.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                    Text(
                                        text = "${item.product.volume} • ${item.product.brand}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }

                                Text(
                                    text = "₹${item.totalCost.toInt()}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepNavy
                                )
                            }

                            if (item.product.is20LCan) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (item.swapOption == CanSwapOption.SWAP_CAN) WaterBlueLight else DepositAmberLight
                                ) {
                                    Text(
                                        text = if (item.swapOption == CanSwapOption.SWAP_CAN)
                                            "🔄 Doorstep Swap: Water ₹${item.product.price.toInt()} (Zero Deposit)"
                                        else
                                            "✨ New Can: Water ₹${item.product.price.toInt()} + Refundable Deposit ₹${item.product.depositAmount.toInt()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (item.swapOption == CanSwapOption.SWAP_CAN) DeepNavy else Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Quantity: ${item.quantity}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(IceWhite)
                                        .border(1.dp, SlateBorder, RoundedCornerShape(10.dp)),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { repository.updateCartQuantity(item, item.quantity - 1) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus", modifier = Modifier.size(14.dp))
                                    }
                                    Text(
                                        text = "${item.quantity}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    IconButton(
                                        onClick = { repository.updateCartQuantity(item, item.quantity + 1) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Plus", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Empty Can Handover Notice
                if (emptyCansToSwap > 0) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MineralGreenLight,
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Autorenew,
                                    contentDescription = null,
                                    tint = MineralGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Doorstep Can Handover: $emptyCansToSwap Can${if (emptyCansToSwap > 1) "s" else ""}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                    Text(
                                        text = "Please keep $emptyCansToSwap empty 20L can(s) ready near the door to swap with the rider.",
                                        fontSize = 11.sp,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Payment Method Selection
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SELECT PAYMENT MODE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )

                        listOf(
                            "UPI / QR Code Instant",
                            "Cash / UPI on Delivery (Doorstep Handover)",
                            "Credit / Debit Card / NetBanking"
                        ).forEach { method ->
                            val isSelected = selectedPaymentMethod == method
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PureWhite)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) AquaPrimary else SlateBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedPaymentMethod = method }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedPaymentMethod = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = AquaPrimary)
                                    )
                                    Text(
                                        text = method,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Itemized Bill Summary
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
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "BILL DETAILS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.5.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Water Charges Subtotal", fontSize = 13.sp, color = TextSecondary)
                                Text("₹${waterSubtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DeepNavy)
                            }

                            if (depositSubtotal > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Refundable Container Deposit ($firstTimeCanCount Cans)", fontSize = 13.sp, color = DepositAmber)
                                    Text("+ ₹${depositSubtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DepositAmber)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Delivery & Sanitized Handling", fontSize = 13.sp, color = TextSecondary)
                                Text(
                                    if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (deliveryFee == 0.0) MineralGreen else DeepNavy
                                )
                            }

                            if (discount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Bulk Hydration Discount", fontSize = 13.sp, color = MineralGreen)
                                    Text("- ₹${discount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MineralGreen)
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 4.dp), color = SlateBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("To Pay", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                                    Text(
                                        text = scheduleSlot.displaySummary,
                                        fontSize = 11.sp,
                                        color = AquaPrimaryDark
                                    )
                                }
                                Text(
                                    text = "₹${finalTotal.toInt()}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepNavy
                                )
                            }
                        }
                    }
                }

                // 6. Place Order CTA Button
                item {
                    Button(
                        onClick = {
                            repository.placeOrder(selectedPaymentMethod)
                            onOrderPlaced()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Place Water Order • ₹${finalTotal.toInt()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}
