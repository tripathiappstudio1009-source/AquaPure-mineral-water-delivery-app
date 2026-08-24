package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanWalletScreen(
    repository: WaterRepository,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walletState by repository.canWallet.collectAsState()
    var cansToReturnInput by remember { mutableStateOf(1) }
    var showSuccessToast by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Can Wallet & Deposits",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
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
            // 1. Hero Deposit Overview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepNavy)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "REFUNDABLE SECURITY DEPOSIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AquaAccent,
                                letterSpacing = 0.5.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF133660)
                            ) {
                                Text(
                                    text = "100% Guaranteed",
                                    fontSize = 11.sp,
                                    color = MineralGreenBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "₹${walletState.totalDepositHeld.toInt()}",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite
                        )

                        Text(
                            text = "Backed by ${walletState.cansInPossession} verified 20L containers held with you (₹150/can)",
                            fontSize = 12.sp,
                            color = PureWhite.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF071930))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Cans in Possession", fontSize = 11.sp, color = PureWhite.copy(alpha = 0.6f))
                                Text("${walletState.cansInPossession}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                            Divider(
                                modifier = Modifier
                                    .height(28.dp)
                                    .width(1.dp),
                                color = Color(0xFF1A3860)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Lifetime Swaps", fontSize = 11.sp, color = PureWhite.copy(alpha = 0.6f))
                                Text("${walletState.totalCansSwappedLifetime}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AquaPrimary)
                            }
                        }
                    }
                }
            }

            // 2. Request Empty Can Pickup & Refund Card
            item {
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
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(WaterBlueLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CurrencyExchange,
                                    contentDescription = null,
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Return Cans & Instant Refund",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "Have extra empty cans? Return without buying water.",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (walletState.cansInPossession > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Select Cans to Return:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepNavy
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { if (cansToReturnInput > 1) cansToReturnInput-- },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(IceWhite)
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "$cansToReturnInput Can(s)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                    IconButton(
                                        onClick = { if (cansToReturnInput < walletState.cansInPossession) cansToReturnInput++ },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(IceWhite)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Plus", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = WaterBlueLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Instant UPI Refund Amount:", fontSize = 12.sp, color = TextSecondary)
                                    Text(
                                        "₹${(cansToReturnInput * 150)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AquaPrimaryDark
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val success = repository.requestCanPickupAndRefund(cansToReturnInput)
                                    if (success) {
                                        showSuccessToast = true
                                        cansToReturnInput = 1
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_pickup_request_btn")
                            ) {
                                Text("Schedule Doorstep Can Pickup & Refund", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "You currently have 0 registered empty containers to return.",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // 3. Environmental Eco Impact
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MineralGreenLight)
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
                                .background(MineralGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Plastic Waste Avoided: 760 Litres",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            Text(
                                text = "By swapping 38 reusable 20L cans instead of single-use bottles, you saved 7.6kg of virgin PET plastic!",
                                fontSize = 11.sp,
                                color = DeepNavy
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSuccessToast) {
        AlertDialog(
            onDismissRequest = { showSuccessToast = false },
            title = { Text("Pickup Scheduled!") },
            text = { Text("Our delivery van has been scheduled to inspect and pick up the empty cans. The refundable security deposit will be instantly credited to your linked UPI account upon handover.") },
            confirmButton = {
                Button(onClick = { showSuccessToast = false }, colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)) {
                    Text("Done")
                }
            }
        )
    }
}
