package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.window.Dialog
import com.example.data.WaterRepository
import com.example.data.model.WaterProduct
import com.example.ui.theme.*

@Composable
fun ProductDetailDialog(
    product: WaterProduct,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .testTag("product_detail_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top close & Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = product.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = product.brand,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = DeepNavy
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Lab Certification Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WaterBlueLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AquaPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "NABL Accredited Lab Certified",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            Text(
                                text = "Tested every 4 hours for microbial & heavy-metal purity.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "WATER PURITY SPECS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = IceWhite)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TDS Level", fontSize = 11.sp, color = TextSecondary)
                            Text("${product.tdsPpm} PPM", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                            Text("Optimal Mineral Count", fontSize = 10.sp, color = MineralGreen)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = IceWhite)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("pH Balance", fontSize = 11.sp, color = TextSecondary)
                            Text("${product.phLevel}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                            Text("Alkaline Health Range", fontSize = 10.sp, color = AquaPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "8-STAGE PURIFICATION CYCLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                listOf(
                    "1. Sand & Micron Sediment Filtration",
                    "2. Activated Silver Carbon Adsorption",
                    "3. Dual Reverse Osmosis (RO) Membrane",
                    "4. Essential Electrolyte Mineral Dosing",
                    "5. Ultraviolet (UV) Disinfection Chamber",
                    "6. Pure Ozone Micro-Bubbling",
                    "7. Contactless Can Sanitization & Seal",
                    "8. Batch QR-Code Quality Assurance"
                ).forEach { stage ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MineralGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stage,
                            fontSize = 12.sp,
                            color = DeepNavy,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TdsCalculatorDialog(
    repository: WaterRepository,
    onDismiss: () -> Unit
) {
    var rawTds by remember { mutableStateOf(180f) }
    var familyCount by remember { mutableStateOf(4) }
    val analysis = repository.calculateWaterHealth(rawTds.toInt(), familyCount)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .testTag("tds_calculator_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Water Purity & TDS Calculator",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = DeepNavy)
                    }
                }

                Text(
                    text = "Check tap water safety and calculate recommended daily consumption.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Your Tap Water TDS: ${rawTds.toInt()} PPM",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )

                Slider(
                    value = rawTds,
                    onValueChange = { rawTds = it },
                    valueRange = 20f..500f,
                    colors = SliderDefaults.colors(
                        thumbColor = AquaPrimary,
                        activeTrackColor = AquaPrimary,
                        inactiveTrackColor = SlateBorder
                    ),
                    modifier = Modifier.testTag("tds_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Family Members: $familyCount Persons",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    listOf(1, 2, 4, 6, 10).forEach { num ->
                        FilterChip(
                            selected = familyCount == num,
                            onClick = { familyCount = num },
                            label = { Text("$num") },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepNavy,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Analysis Result Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WaterBlueLight,
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Water Quality Rating:", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                analysis.safetyLevel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (rawTds in 50f..150f) MineralGreen else DepositAmber
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = analysis.recommendation,
                            fontSize = 12.sp,
                            color = DeepNavy,
                            fontWeight = FontWeight.Medium
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = SlateBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Daily Family Need:", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                "${analysis.recommendedDailyLitres.toInt()} Litres / Day",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AquaPrimaryDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                ) {
                    Text("Apply to My Order", fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }
        }
    }
}
