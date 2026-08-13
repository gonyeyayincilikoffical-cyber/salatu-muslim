package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.City
import com.example.data.PrayerTime
import com.example.data.PrayerType
import com.example.ui.components.QadaTrackerCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PrayerTimesScreen(
    currentCity: City,
    prayerTimes: List<PrayerTime>,
    enabledPrayers: Map<PrayerType, Boolean>,
    onTogglePrayerNotification: (PrayerType) -> Unit,
    qadaCounts: Map<PrayerType, Int>,
    onQadaCountChange: (PrayerType, Int) -> Unit,
    onOpenCitySelector: () -> Unit
) {
    var currentTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMs = System.currentTimeMillis()
            delay(1000)
        }
    }

    val nextPrayer = prayerTimes.find { it.isNext } ?: prayerTimes.firstOrNull()

    // Remaining time countdown calculation
    val remainingSec = remember(currentTimeMs, nextPrayer) {
        if (nextPrayer != null) {
            val diff = (nextPrayer.timestampMs - currentTimeMs) / 1000
            if (diff > 0) diff else 0
        } else 0
    }

    val hours = remainingSec / 3600
    val mins = (remainingSec % 3600) / 60
    val secs = remainingSec % 60
    val countdownText = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs)

    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy, EEEE", Locale("tr", "TR")) }
    val todayDateStr = remember(currentTimeMs) { dateFormat.format(Date(currentTimeMs)) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Card with Countdown
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_countdown_card"),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Generated Islamic background image
                    Image(
                        painter = painterResource(id = R.drawable.img_islamic_header_1786540060564),
                        contentDescription = "İslami Arka Plan",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentScale = ContentScale.Crop
                    )

                    // Semi-transparent overlay gradient
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        EmeraldPrimaryDark.copy(alpha = 0.75f),
                                        EmeraldPrimary.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = todayDateStr,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLight
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (nextPrayer != null) "${nextPrayer.type.turkishName} Vaktine Kalan Süre" else "Namaz Vakti",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Large Glowing Countdown Display
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.35f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = countdownText,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                ),
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${currentCity.name} Vakitleri",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Daily Prayer Times Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bugünün Vakitleri",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldPrimary
                )
                TextButton(onClick = onOpenCitySelector) {
                    Text("Şehir Değiştir", color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Prayer Times List Items
        items(prayerTimes, key = { it.type.name }) { prayer ->
            val isNext = prayer.isNext
            val isPast = prayer.isPast
            val isEnabled = enabledPrayers[prayer.type] ?: true

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_item_${prayer.type.name}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isNext -> EmeraldContainer
                        isPast -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                ),
                border = if (isNext) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = if (isNext) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isNext) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val icon = when (prayer.type) {
                                PrayerType.IMSAK -> Icons.Default.NightsStay
                                PrayerType.GUNES -> Icons.Default.WbSunny
                                PrayerType.OGLE -> Icons.Default.WbSunny
                                PrayerType.IKINDI -> Icons.Default.WbTwilight
                                PrayerType.AKSAM -> Icons.Default.NightsStay
                                PrayerType.YATSI -> Icons.Default.Bedtime
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = prayer.type.turkishName,
                                tint = if (isNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = prayer.type.turkishName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (isNext) OnEmeraldContainer else MaterialTheme.colorScheme.onSurface
                                )
                                if (isNext) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EmeraldPrimary
                                    ) {
                                        Text(
                                            text = "Sıradaki",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = prayer.type.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prayer.timeFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = if (isNext) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = { onTogglePrayerNotification(prayer.type) },
                            modifier = Modifier.testTag("notification_toggle_${prayer.type.name}")
                        ) {
                            Icon(
                                imageVector = if (isEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                contentDescription = "Bildirim Aç/Kapat",
                                tint = if (isEnabled) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Qada Tracker Card
        item {
            QadaTrackerCard(
                qadaCounts = qadaCounts,
                onCountChange = onQadaCountChange
            )
        }

        // Daily Verse & Hadith Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = GoldContainer.copy(alpha = 0.6f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatQuote,
                            contentDescription = null,
                            tint = OnGoldContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Günün Ayet-i Kerimesi",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnGoldContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "«Şüphesiz namaz, mü'minler üzerine vakitleri belirlenmiş bir farzdır.»",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = OnGoldContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "(Nisâ Sûresi, 103. Âyet)",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGoldContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
