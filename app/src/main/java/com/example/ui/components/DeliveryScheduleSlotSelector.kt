package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.data.model.*
import com.example.ui.theme.*

/**
 * DeliveryScheduleSlot UI component that allows users to seamlessly switch
 * between Instant Delivery (15-30 mins) and specific Morning Slot time windows
 * for scheduling future water orders.
 */
@Composable
fun DeliveryScheduleSlotSelector(
    selectedSlot: DeliveryScheduleSlot,
    onSlotChanged: (DeliveryScheduleSlot) -> Unit,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val availableDates = remember {
        listOf(
            "Tomorrow (Mon, 17 Aug)",
            "Tuesday (18 Aug)",
            "Wednesday (19 Aug)",
            "Thursday (20 Aug)",
            "Friday (21 Aug)"
        )
    }

    val handoverOptions = remember {
        listOf(
            "Ring bell & swap can at door",
            "Silent drop (Leave outside doorstep)",
            "Leave with Society Gate / Concierge"
        )
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SlateBorder, RoundedCornerShape(22.dp))
            .testTag("delivery_schedule_slot_selector")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = WaterBlueLight,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (selectedSlot.type == ScheduleDeliveryType.INSTANT) Icons.Default.Bolt else Icons.Default.Schedule,
                                contentDescription = null,
                                tint = AquaPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Delivery Schedule & Slot",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = if (selectedSlot.type == ScheduleDeliveryType.INSTANT) "Express 15–30 Mins doorstep delivery" else "Scheduled fresh morning delivery",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedSlot.type == ScheduleDeliveryType.INSTANT) DepositAmberLight else MineralGreenLight
                ) {
                    Text(
                        text = if (selectedSlot.type == ScheduleDeliveryType.INSTANT) "⚡ Express" else "📅 Scheduled",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSlot.type == ScheduleDeliveryType.INSTANT) Color(0xFFB45309) else MineralGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Segmented Primary Toggle: Instant Delivery vs Morning Slot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IceWhite)
                    .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Instant Delivery Option Tab
                val isInstant = selectedSlot.type == ScheduleDeliveryType.INSTANT
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isInstant) AquaPrimary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onSlotChanged(selectedSlot.copy(type = ScheduleDeliveryType.INSTANT))
                        }
                        .testTag("slot_tab_instant")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "⚡",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Column {
                            Text(
                                text = "Instant Delivery",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isInstant) PureWhite else DeepNavy
                            )
                            Text(
                                text = "15–30 Mins",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isInstant) PureWhite.copy(alpha = 0.85f) else TextSecondary
                            )
                        }
                    }
                }

                // Morning Slot Option Tab
                val isMorning = selectedSlot.type == ScheduleDeliveryType.MORNING_SLOT
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isMorning) AquaPrimary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onSlotChanged(selectedSlot.copy(type = ScheduleDeliveryType.MORNING_SLOT))
                        }
                        .testTag("slot_tab_morning")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🌅",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Column {
                            Text(
                                text = "Morning Slot",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMorning) PureWhite else DeepNavy
                            )
                            Text(
                                text = "6 AM – 12 PM",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isMorning) PureWhite.copy(alpha = 0.85f) else TextSecondary
                            )
                        }
                    }
                }
            }

            // Content Panel 1: Instant Delivery Mode Details
            AnimatedVisibility(
                visible = selectedSlot.type == ScheduleDeliveryType.INSTANT,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(IceWhite)
                        .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AquaPrimary.copy(alpha = 0.15f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ElectricRickshaw,
                                    contentDescription = null,
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Estimated Arrival: 15–30 mins",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.size(8.dp)
                                ) {}
                            }
                            Text(
                                text = "Dispatched immediately from Sector 42 Micro-Hub",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    HorizontalDivider(color = SlateBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MineralGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Live Rider GPS Tracking included",
                                fontSize = 11.sp,
                                color = DeepNavy,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "FREE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MineralGreen
                        )
                    }
                }
            }

            // Content Panel 2: Scheduled Morning Slots Time Windows
            AnimatedVisibility(
                visible = selectedSlot.type == ScheduleDeliveryType.MORNING_SLOT,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Date Horizontal Carousel
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "SELECT DELIVERY DATE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableDates.forEach { dateStr ->
                                val isSelected = selectedSlot.selectedDate == dateStr
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) AquaPrimary else IceWhite,
                                    border = CardDefaults.outlinedCardBorder(),
                                    modifier = Modifier
                                        .clickable {
                                            onSlotChanged(selectedSlot.copy(selectedDate = dateStr))
                                        }
                                        .testTag("date_chip_${dateStr.take(5)}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (dateStr.startsWith("Tomorrow")) "Tomorrow" else dateStr.substringBefore(" ("),
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) PureWhite else DeepNavy
                                        )
                                        Text(
                                            text = dateStr.substringAfter("(").removeSuffix(")"),
                                            fontSize = 10.sp,
                                            color = if (isSelected) PureWhite.copy(alpha = 0.85f) else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Specific Morning Time Windows
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELECT MORNING TIME WINDOW",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "4 slots open",
                                fontSize = 10.sp,
                                color = AquaPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        DEFAULT_MORNING_WINDOWS.forEach { window ->
                            val isSelected = selectedSlot.selectedWindow.id == window.id
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) WaterBlueLight.copy(alpha = 0.6f) else IceWhite,
                                border = if (isSelected) {
                                    androidx.compose.foundation.BorderStroke(1.5.dp, AquaPrimary)
                                } else {
                                    androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSlotChanged(selectedSlot.copy(selectedWindow = window))
                                    }
                                    .testTag("time_window_${window.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                onSlotChanged(selectedSlot.copy(selectedWindow = window))
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = AquaPrimary)
                                        )

                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = window.timeRange,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DeepNavy
                                                )
                                                if (window.badge != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (window.badge == "Most Popular") DepositAmberLight else AquaPrimary.copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = window.badge,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (window.badge == "Most Popular") Color(0xFF92400E) else AquaPrimary,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "${window.icon} ${window.title} • ${window.description}",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Doorstep Handover Preferences
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(IceWhite)
                            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MORNING DROP PREFERENCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )

                        handoverOptions.forEach { opt ->
                            val isChosen = selectedSlot.doorstepInstruction == opt
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onSlotChanged(selectedSlot.copy(doorstepInstruction = opt))
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isChosen) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isChosen) AquaPrimary else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = opt,
                                    fontSize = 12.sp,
                                    color = if (isChosen) DeepNavy else TextSecondary,
                                    fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * BottomSheet / Dialog version for changing delivery schedule slot from any screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryScheduleSlotBottomSheet(
    currentSlot: DeliveryScheduleSlot,
    onDismiss: () -> Unit,
    onConfirmSlot: (DeliveryScheduleSlot) -> Unit
) {
    var tempSlot by remember { mutableStateOf(currentSlot) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DeliveryScheduleSlotSelector(
                selectedSlot = tempSlot,
                onSlotChanged = { tempSlot = it }
            )

            Button(
                onClick = {
                    onConfirmSlot(tempSlot)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_delivery_slot_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Confirm Delivery Schedule (${if (tempSlot.type == ScheduleDeliveryType.INSTANT) "Instant" else tempSlot.selectedWindow.timeRange})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
