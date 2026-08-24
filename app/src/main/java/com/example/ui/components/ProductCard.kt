package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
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
import com.example.data.model.CanSwapOption
import com.example.data.model.WaterProduct
import com.example.ui.theme.*

@Composable
fun ProductCard(
    product: WaterProduct,
    currentQuantityInCart: Int,
    onAddToCart: (CanSwapOption) -> Unit,
    onUpdateQuantity: (Int, CanSwapOption) -> Unit,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSwapOption by remember { mutableStateOf(CanSwapOption.SWAP_CAN) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SlateBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            // Header Row: Tag / Category + Rating + Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (product.tag != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (product.isBestSeller) DeepNavy else WaterBlueLight
                    ) {
                        Text(
                            text = product.tag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (product.isBestSeller) AquaPrimary else DeepNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Text(
                        text = product.volume,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = DepositAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${product.rating}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    Text(
                        text = "(${product.reviewCount})",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    IconButton(
                        onClick = onViewDetails,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "View Details",
                            tint = AquaPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Product Title & Volume
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    Text(
                        text = product.brand,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Volume Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IceWhite,
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Text(
                        text = product.volume,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepNavy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Purity Badges (TDS, pH, Stages)
            if (product.tdsPpm > 0 || product.phLevel > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WaterBlueLight
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = AquaPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "TDS: ${product.tdsPpm} PPM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                        }
                    }

                    if (product.phLevel > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MineralGreenLight
                        ) {
                            Text(
                                text = "pH ${product.phLevel} Balanced",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MineralGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = IceWhite
                    ) {
                        Text(
                            text = "${product.purificationStages}-Stage RO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // If 20L Can: Render Can Swap vs First-Time Purchase Selector
            if (product.is20LCan) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IceWhite)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SELECT CONTAINER OPTION:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 0.5.sp
                    )

                    // Option 1: Swap Empty Can
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selectedSwapOption == CanSwapOption.SWAP_CAN) PureWhite else Color.Transparent
                            )
                            .border(
                                width = if (selectedSwapOption == CanSwapOption.SWAP_CAN) 1.5.dp else 0.dp,
                                color = if (selectedSwapOption == CanSwapOption.SWAP_CAN) AquaPrimary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedSwapOption = CanSwapOption.SWAP_CAN }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = selectedSwapOption == CanSwapOption.SWAP_CAN,
                                onClick = { selectedSwapOption = CanSwapOption.SWAP_CAN },
                                colors = RadioButtonDefaults.colors(selectedColor = AquaPrimary),
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "Swap Empty Can",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "Give empty 20L can to rider",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                        Text(
                            text = "₹${product.price.toInt()}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepNavy
                        )
                    }

                    // Option 2: First Time Purchase
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selectedSwapOption == CanSwapOption.FIRST_TIME_PURCHASE) PureWhite else Color.Transparent
                            )
                            .border(
                                width = if (selectedSwapOption == CanSwapOption.FIRST_TIME_PURCHASE) 1.5.dp else 0.dp,
                                color = if (selectedSwapOption == CanSwapOption.FIRST_TIME_PURCHASE) DepositAmber else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedSwapOption = CanSwapOption.FIRST_TIME_PURCHASE }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = selectedSwapOption == CanSwapOption.FIRST_TIME_PURCHASE,
                                onClick = { selectedSwapOption = CanSwapOption.FIRST_TIME_PURCHASE },
                                colors = RadioButtonDefaults.colors(selectedColor = DepositAmber),
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "New Can + Deposit",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                                Text(
                                    text = "₹${product.depositAmount.toInt()} refundable deposit",
                                    fontSize = 10.sp,
                                    color = DepositAmber
                                )
                            }
                        }
                        Text(
                            text = "₹${(product.price + product.depositAmount).toInt()}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepNavy
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Bottom Pricing & Add to Cart Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val displayedPrice = if (product.is20LCan && selectedSwapOption == CanSwapOption.FIRST_TIME_PURCHASE) {
                        product.price + product.depositAmount
                    } else {
                        product.price
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "₹${displayedPrice.toInt()}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepNavy
                        )
                        if (product.is20LCan && selectedSwapOption == CanSwapOption.SWAP_CAN) {
                            Text(
                                text = "water only",
                                fontSize = 11.sp,
                                color = MineralGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }

                    if (product.is20LCan && selectedSwapOption == CanSwapOption.FIRST_TIME_PURCHASE) {
                        Text(
                            text = "(Water ₹${product.price.toInt()} + Deposit ₹${product.depositAmount.toInt()})",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }

                // Add or Quantity Stepper
                if (currentQuantityInCart > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepNavy)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { onUpdateQuantity(currentQuantityInCart - 1, selectedSwapOption) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "$currentQuantityInCart",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        IconButton(
                            onClick = { onUpdateQuantity(currentQuantityInCart + 1, selectedSwapOption) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { onAddToCart(selectedSwapOption) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AquaPrimary,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("add_to_cart_btn_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
