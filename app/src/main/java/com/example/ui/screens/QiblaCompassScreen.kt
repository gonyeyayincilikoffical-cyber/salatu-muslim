package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.QiblaCalculator
import com.example.data.City
import com.example.sensor.CompassSensorManager
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassScreen(
    currentCity: City
) {
    val context = LocalContext.current
    val compassSensorManager = remember { CompassSensorManager(context) }
    val compassDataState by remember(currentCity) {
        compassSensorManager.getAzimuthFlow(currentCity.latitude, currentCity.longitude)
    }.collectAsState(initial = com.example.sensor.CompassData())

    val azimuth = compassDataState.azimuth

    // Calculate exact Qibla direction relative to True North for current city
    val qiblaDirection = remember(currentCity) {
        QiblaCalculator.calculateQiblaDirection(currentCity.latitude, currentCity.longitude)
    }

    val distanceToMecca = remember(currentCity) {
        QiblaCalculator.calculateDistanceToMecca(currentCity.latitude, currentCity.longitude)
    }

    // Needle rotation angle relative to device top: (Qibla Angle - Device Heading)
    val needleAngle = (qiblaDirection - azimuth + 360) % 360

    // Is device pointed at Qibla (within +- 3 degrees)?
    val isAligned = remember(needleAngle) {
        val diff = abs(if (needleAngle > 180) 360 - needleAngle else needleAngle)
        diff <= 3.5
    }

    // Trigger subtle vibration on alignment
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator? }
    LaunchedEffect(isAligned) {
        if (isAligned && vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(50)
            }
        }
    }

    val animatedRotation by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "compass_rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Location & Qibla Angle Card Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qibla_info_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = EmeraldContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${currentCity.name}, ${currentCity.country}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnEmeraldContainer
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPrimary
                    ) {
                        Text(
                            text = "Kıble Açısı: ${qiblaDirection.roundToInt()}°",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Mekke-i Mükerreme Uzaklığı:",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnEmeraldContainer
                    )
                    Text(
                        text = "${String.format("%,d", distanceToMecca.roundToInt())} km",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Aligned Status Banner
        AnimatedVisibility(visible = isAligned) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = QiblaGreen,
                modifier = Modifier.testTag("qibla_aligned_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Tam Yönelindi",
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kâbe-i Muazzama Yönündesiniz!",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        // Compass Dial Visualizer
        Box(
            modifier = Modifier
                .size(280.dp)
                .testTag("compass_dial"),
            contentAlignment = Alignment.Center
        ) {
            // Background glowing ring if aligned
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        if (isAligned) QiblaGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
            )

            // Compass Dial Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedRotation)
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = size.width / 2 - 12.dp.toPx()

                // Outer Dial Ring
                drawCircle(
                    color = if (isAligned) QiblaGreen else EmeraldPrimary,
                    radius = radius,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Degree ticks and Cardinal Labels (K, D, G, B)
                val paintN = android.graphics.Paint().apply {
                    color = android.graphics.Color.RED
                    textSize = 15.dp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                }
                val paintOther = android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 13.dp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                }

                for (i in 0 until 360 step 15) {
                    val angleRad = Math.toRadians(i.toDouble())
                    val isMajor = i % 90 == 0
                    val tickLen = if (isMajor) 16.dp.toPx() else 8.dp.toPx()

                    val startX = center.x + (radius - tickLen) * sin(angleRad).toFloat()
                    val startY = center.y - (radius - tickLen) * cos(angleRad).toFloat()
                    val endX = center.x + radius * sin(angleRad).toFloat()
                    val endY = center.y - radius * cos(angleRad).toFloat()

                    drawLine(
                        color = if (i == 0) Color.Red else if (isMajor) EmeraldPrimary else TextSecondaryLight,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.dp.toPx()
                    )

                    // Draw Cardinal Labels
                    if (isMajor) {
                        val text = when (i) {
                            0 -> "K"
                            90 -> "D"
                            180 -> "G"
                            270 -> "B"
                            else -> ""
                        }
                        val labelRadius = radius - 28.dp.toPx()
                        val lx = center.x + labelRadius * sin(angleRad).toFloat()
                        val ly = center.y - labelRadius * cos(angleRad).toFloat() + 5.dp.toPx()
                        drawContext.canvas.nativeCanvas.drawText(
                            text,
                            lx,
                            ly,
                            if (i == 0) paintN else paintOther
                        )
                    }
                }

                // Draw Kaaba Icon Badge at exact Qibla direction on dial ring
                val qiblaRad = Math.toRadians(qiblaDirection)
                val kaabaX = center.x + (radius - 4.dp.toPx()) * sin(qiblaRad).toFloat()
                val kaabaY = center.y - (radius - 4.dp.toPx()) * cos(qiblaRad).toFloat()

                drawCircle(
                    color = GoldAccent,
                    radius = 12.dp.toPx(),
                    center = Offset(kaabaX, kaabaY)
                )
                drawCircle(
                    color = Color.Black,
                    radius = 9.dp.toPx(),
                    center = Offset(kaabaX, kaabaY)
                )
            }

            // Qibla Needle Indicator pointing to Kaaba
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(needleAngle.toFloat())
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val needleLen = size.width / 2 - 28.dp.toPx()

                // Golden Qibla Arrow
                val path = Path().apply {
                    moveTo(center.x, center.y - needleLen)
                    lineTo(center.x - 14.dp.toPx(), center.y)
                    lineTo(center.x + 14.dp.toPx(), center.y)
                    close()
                }

                drawPath(
                    path = path,
                    color = if (isAligned) QiblaGreen else GoldAccent
                )

                // Back balance tail
                val tailPath = Path().apply {
                    moveTo(center.x, center.y + (needleLen * 0.4f))
                    lineTo(center.x - 10.dp.toPx(), center.y)
                    lineTo(center.x + 10.dp.toPx(), center.y)
                    close()
                }
                drawPath(
                    path = tailPath,
                    color = EmeraldLight
                )

                // Center Pin
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = EmeraldPrimary,
                    radius = 5.dp.toPx(),
                    center = center
                )
            }

            // Top Fixed Target Marker
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isAligned) QiblaGreen else GoldAccent,
                    modifier = Modifier.size(12.dp)
                ) {}
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Device Angle & Calibration Advice
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Yön: ${azimuth.roundToInt()}° (Gerçek Kuzey)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Düz zeminde telefonunuzu '8' şeklinde sallayarak kalibre edebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
