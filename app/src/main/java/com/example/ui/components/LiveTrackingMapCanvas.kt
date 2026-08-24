package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CanCollectionStep
import com.example.ui.theme.*

enum class MapViewMode {
    OVERVIEW,
    RIDER_FOCUS,
    DOORSTEP_FOCUS
}

@Composable
fun LiveTrackingMapCanvas(
    progressFraction: Float = 0.68f,
    modifier: Modifier = Modifier,
    riderEta: String = "12 mins",
    hubName: String = "Micro-Hub Sector 42",
    destinationAddress: String = "Flat 402, Lotus Heights",
    canSwapCount: Int = 2,
    canCollectionStatus: CanCollectionStep = CanCollectionStep.INSPECTION_PENDING,
    speedKmph: Int = 24,
    distanceKm: Double = 1.4
) {
    var viewMode by remember { mutableStateOf(MapViewMode.OVERVIEW) }

    // Smooth animated progress fraction
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0.05f, 1.0f),
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "animatedProgress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    // Second pulsing radar for can collection station
    val canRadarPulse by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "canRadarPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFE5EEF3))
            .border(1.5.dp, SlateBorder, RoundedCornerShape(24.dp))
            .testTag("live_tracking_map_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Grid & City Infrastructure Layout
            val secondaryRoadColor = Color(0xFFD3E0EA)
            val mainRoadColor = Color(0xFFBED2E2)
            val blockBuildingColor = Color(0xFFDAE6EE)

            // Urban blocks / parks
            drawRect(
                color = blockBuildingColor,
                topLeft = Offset(w * 0.05f, h * 0.1f),
                size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.35f)
            )
            drawRect(
                color = blockBuildingColor,
                topLeft = Offset(w * 0.42f, h * 0.12f),
                size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.28f)
            )
            drawRect(
                color = blockBuildingColor,
                topLeft = Offset(w * 0.55f, h * 0.65f),
                size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.26f)
            )

            // Secondary street grid
            for (x in 30 until w.toInt() step 55) {
                drawLine(
                    color = secondaryRoadColor,
                    start = Offset(x.toFloat(), 0f),
                    end = Offset(x.toFloat(), h),
                    strokeWidth = 3.5f
                )
            }
            for (y in 25 until h.toInt() step 45) {
                drawLine(
                    color = secondaryRoadColor,
                    start = Offset(0f, y.toFloat()),
                    end = Offset(w, y.toFloat()),
                    strokeWidth = 3.5f
                )
            }

            // Primary Main Avenues / Boulevards
            drawLine(
                color = mainRoadColor,
                start = Offset(0f, h * 0.72f),
                end = Offset(w, h * 0.28f),
                strokeWidth = 16f
            )
            drawLine(
                color = mainRoadColor,
                start = Offset(w * 0.3f, 0f),
                end = Offset(w * 0.7f, h),
                strokeWidth = 14f
            )

            // 2. Hub and Doorstep Positions
            val hubPos = Offset(w * 0.14f, h * 0.76f)
            val destPos = Offset(w * 0.85f, h * 0.22f)

            // Waypoints
            val p1 = Offset(w * 0.32f, h * 0.66f)
            val p2 = Offset(w * 0.50f, h * 0.50f)
            val p3 = Offset(w * 0.68f, h * 0.36f)

            val fullRoutePath = Path().apply {
                moveTo(hubPos.x, hubPos.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(destPos.x, destPos.y)
            }

            // Draw full planned route (Dashed Navy)
            drawPath(
                path = fullRoutePath,
                color = DeepNavy.copy(alpha = 0.35f),
                style = Stroke(
                    width = 8f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                )
            )

            // Calculate current rider position along waypoints
            val riderX = hubPos.x + (destPos.x - hubPos.x) * animatedProgress
            val riderY = hubPos.y + (destPos.y - hubPos.y) * animatedProgress
            val riderPos = Offset(riderX, riderY)

            // Active completed path (Vibrant Glowing Aqua)
            val activeTrailPath = Path().apply {
                moveTo(hubPos.x, hubPos.y)
                lineTo(riderPos.x, riderPos.y)
            }
            drawPath(
                path = activeTrailPath,
                color = AquaPrimary,
                style = Stroke(width = 9f)
            )

            // 3. Landmarks
            // Hub Marker (Origin)
            drawCircle(
                color = DeepNavy.copy(alpha = 0.2f),
                radius = 22f,
                center = hubPos
            )
            drawCircle(
                color = DeepNavy,
                radius = 16f,
                center = hubPos
            )
            drawCircle(
                color = PureWhite,
                radius = 6f,
                center = hubPos
            )

            // Destination Marker (Home & Can Swap Station)
            drawCircle(
                color = DepositAmber.copy(alpha = 0.2f),
                radius = canRadarPulse,
                center = destPos
            )
            drawCircle(
                color = MineralGreen,
                radius = 17f,
                center = destPos
            )
            drawCircle(
                color = PureWhite,
                radius = 6f,
                center = destPos
            )

            // 4. Live Rider EV Trike Marker (Pulsing Aqua)
            drawCircle(
                color = AquaPrimary.copy(alpha = pulseAlpha),
                radius = pulseScale,
                center = riderPos
            )
            drawCircle(
                color = DeepNavy,
                radius = 15f,
                center = riderPos
            )
            drawCircle(
                color = AquaAccent,
                radius = 8f,
                center = riderPos
            )
            drawCircle(
                color = PureWhite,
                radius = 3f,
                center = riderPos
            )
        }

        // Top Header: View Mode Switcher + Live Badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live GPS Status indicator
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite.copy(alpha = 0.95f),
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                        text = "LIVE GPS • ${if (animatedProgress >= 1.0f) "ARRIVED" else "$distanceKm km (${speedKmph} km/h)"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                }
            }

            // ETA Countdown Badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepNavy,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = AquaAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "ETA: $riderEta",
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Bottom Overlay Badges: Micro-Hub Origin & Doorstep Can Swap Station
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Hub Source Tag
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DeepNavy.copy(alpha = 0.92f),
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = AquaPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                    Column {
                        Text(
                            text = "ORIGIN HUB",
                            color = PureWhite.copy(alpha = 0.6f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = hubName,
                            color = PureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Doorstep Can Swap & Delivery Destination Tag
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier.weight(1.1f).padding(start = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (canSwapCount > 0) Icons.Default.Autorenew else Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (canSwapCount > 0) DepositAmber else MineralGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Column {
                        Text(
                            text = if (canSwapCount > 0) "DOORSTEP • $canSwapCount CANS SWAP" else "DOORSTEP DROP",
                            color = if (canSwapCount > 0) Color(0xFF92400E) else MineralGreen,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = destinationAddress,
                            color = DeepNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

