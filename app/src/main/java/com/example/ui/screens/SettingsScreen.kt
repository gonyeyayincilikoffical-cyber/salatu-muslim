package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.EzanAudioPlayer
import com.example.data.AppSettings
import com.example.data.City
import com.example.data.EzanType
import com.example.data.PrayerType
import com.example.notification.PrayerNotificationHelper
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    currentCity: City,
    appSettings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onOpenCitySelector: () -> Unit
) {
    val context = LocalContext.current
    var playingEzanType by remember { mutableStateOf<EzanType?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            EzanAudioPlayer.stop()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Ezan Sesi Tercihi (USER REQUIRED: "Ayrıca, kullanıcılar kendi tercih ettikleri ezan sesini seçebilmeliler.")
        item {
            Text(
                text = "Ezan Sesi & Müezzin Tercihi",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Vakit girdiğinde okunacak ezan sesini seçin ve dinleyin",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(EzanType.values()) { ezan ->
            val isSelected = appSettings.selectedEzanType == ezan
            val isPlaying = playingEzanType == ezan && EzanAudioPlayer.isPlaying()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSettingsChanged(appSettings.copy(selectedEzanType = ezan))
                    }
                    .testTag("ezan_option_${ezan.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) EmeraldContainer else MaterialTheme.colorScheme.surface
                ),
                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary) else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                onSettingsChanged(appSettings.copy(selectedEzanType = ezan))
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = ezan.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${ezan.subtitle} • ${ezan.reciterName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Dinle / Test Et Button
                    FilledTonalButton(
                        onClick = {
                            if (isPlaying) {
                                EzanAudioPlayer.stop()
                                playingEzanType = null
                            } else {
                                playingEzanType = ezan
                                EzanAudioPlayer.playEzanSound(ezan) {
                                    playingEzanType = null
                                }
                            }
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isPlaying) GoldAccent else EmeraldPrimary.copy(alpha = 0.15f),
                            contentColor = if (isPlaying) Color.Black else EmeraldPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("play_ezan_${ezan.id}")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = "Dinle",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPlaying) "Durdur" else "Dinle")
                    }
                }
            }
        }

        // Section 2: Bildirim & Ses Ayarları (USER REQUIRED: "uygulama içi ayarlardan bildirim seslerini özelleştirebilsinler")
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bildirim & Ses Özelleştirme",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = EmeraldPrimary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Global Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Ezan Hatırlatıcı Bildirimleri",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Vakit girdiğinde sesli ezan oku",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = appSettings.isNotificationEnabled,
                            onCheckedChange = {
                                onSettingsChanged(appSettings.copy(isNotificationEnabled = it))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // Vibration Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Titreşimli Bildirim",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Switch(
                            checked = appSettings.isVibrationEnabled,
                            onCheckedChange = {
                                onSettingsChanged(appSettings.copy(isVibrationEnabled = it))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // Pre-Notification Reminder
                    Text(
                        text = "Önceden Hatırlatma Süresi",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0, 5, 15, 30).forEach { mins ->
                            val isSel = appSettings.preNotificationMinutes == mins
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    onSettingsChanged(appSettings.copy(preNotificationMinutes = mins))
                                },
                                label = {
                                    Text(if (mins == 0) "Tam Vaktinde" else "$mins Dk Önce")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Test Notification Button
                    Button(
                        onClick = {
                            PrayerNotificationHelper.showPrayerNotification(
                                context,
                                "Test Vakti",
                                appSettings.selectedEzanType
                            )
                            Toast.makeText(context, "Test bildirimi ve ezan sesi gönderildi", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_notification_button")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Bildirimi Gönder & Ezanı Dinle")
                    }
                }
            }
        }

        // Section 3: Konum Değiştirme
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Seçili Konum",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = EmeraldPrimary
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCitySelector() }
                    .testTag("settings_city_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = GoldAccent
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${currentCity.name}, ${currentCity.country}",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Enlem: ${currentCity.latitude}, Boylam: ${currentCity.longitude}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Değiştir",
                        tint = EmeraldPrimary
                    )
                }
            }
        }

        // Section 4: Dedemin Ruhuna İthafen Memorial Card
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimaryDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "« Her şey dedemin ruhuna yapılmıştır »",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ruhuna Fatiha Okuyan Tüm Din Kardeşlerimizden Allah Razı Olsun.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
