package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.model.SubscriptionPlan
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionsScreen(
    repository: WaterRepository,
    modifier: Modifier = Modifier
) {
    val subscriptions by repository.subscriptions.collectAsState()
    val products by repository.products.collectAsState()

    var showCreateSubDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Water Subscriptions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showCreateSubDialog = true },
                        modifier = Modifier.testTag("add_subscription_btn")
                    ) {
                        Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Add Plan", tint = AquaPrimary)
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepNavy)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AquaPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Repeat,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Never Run Out of Fresh Water",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Text(
                                text = "Automated morning delivery with zero-effort doorstep can swap. Pause or skip anytime.",
                                fontSize = 11.sp,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "ACTIVE RECURRING PLANS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )
            }

            items(subscriptions, key = { it.id }) { sub ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                            Column {
                                Text(
                                    text = sub.product.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "${sub.quantityPerDelivery}x Can(s) • ${sub.frequencyLabel}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            Switch(
                                checked = sub.isActive,
                                onCheckedChange = { repository.toggleSubscription(sub.id) },
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = AquaPrimary),
                                modifier = Modifier.testTag("sub_switch_${sub.id}")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(IceWhite)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Next Scheduled Drop", fontSize = 11.sp, color = TextSecondary)
                                Text(sub.nextDeliveryDate, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sub.isActive) MineralGreenLight else Color(0xFFFEE2E2)
                            ) {
                                Text(
                                    text = if (sub.isActive) "Active • Morning Slot" else "Paused",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sub.isActive) MineralGreen else Color(0xFFDC2626),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSubDialog) {
        var selectedProduct by remember { mutableStateOf(products.first()) }
        var selectedQty by remember { mutableStateOf(2) }
        var selectedFreq by remember { mutableStateOf("Every 3 Days") }

        AlertDialog(
            onDismissRequest = { showCreateSubDialog = false },
            title = { Text("Create Water Subscription", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Mineral Water Product:", fontSize = 12.sp, color = TextSecondary)
                    products.take(3).forEach { prod ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = selectedProduct.id == prod.id,
                                onClick = { selectedProduct = prod },
                                colors = RadioButtonDefaults.colors(selectedColor = AquaPrimary)
                            )
                            Text("${prod.name} (₹${prod.price.toInt()})", fontSize = 13.sp, color = DeepNavy)
                        }
                    }

                    Text("Frequency:", fontSize = 12.sp, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Daily", "Every 2 Days", "Every 3 Days").forEach { freq ->
                            FilterChip(
                                selected = selectedFreq == freq,
                                onClick = { selectedFreq = freq },
                                label = { Text(freq, fontSize = 11.sp) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        repository.addSubscription(selectedProduct, selectedQty, selectedFreq, "6:00 AM – 8:00 AM")
                        showCreateSubDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                ) {
                    Text("Start Subscription")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSubDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
