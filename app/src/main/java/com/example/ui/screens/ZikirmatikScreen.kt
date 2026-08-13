package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent

data class DhikrItem(
    val arabic: String,
    val turkish: String,
    val meaning: String
)

val dhikrList = listOf(
    DhikrItem("سُبْحَانَ ٱللَّٰهِ", "Subhanallah", "Allah her türlü noksanlıktan münezzehtir"),
    DhikrItem("ٱلْحَمْدُ لِلَّٰهِ", "Elhamdülillah", "Hamd ve övgü yalnız Allah'a mahsustur"),
    DhikrItem("ٱللَّٰهُ أَكْبَرُ", "Allahu Akbar", "Allah en büyüktür"),
    DhikrItem("أَسْتَغْفِرُ ٱللَّٰهَ", "Astaghfirullah", "Allah'tan bağışlanma dilerim"),
    DhikrItem("لَا إِلَٰهَ إِلَّا ٱللَّٰهُ", "Lâ ilâhe illallâh", "Allah'tan başka ilah yoktur"),
    DhikrItem("ٱللَّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "Allahümme Salli 'alâ Muhammed", "Peygamber Efendimize salat ve selam olsun")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZikirmatikScreen() {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator? }

    var count by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var selectedDhikrIndex by remember { mutableIntStateOf(0) }
    var selectedTarget by remember { mutableIntStateOf(33) } // 33, 99, 500, 0 (sınırsız)
    var showDhikrPicker by remember { mutableStateOf(false) }

    val currentDhikr = dhikrList[selectedDhikrIndex]

    val lapCount = if (selectedTarget > 0) count / selectedTarget else 0
    val currentLapProgress = if (selectedTarget > 0) count % selectedTarget else count

    fun triggerVibration(durationMs: Long = 30) {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    fun onCounterTap() {
        count++
        totalCount++
        if (selectedTarget > 0 && currentLapProgress == selectedTarget - 1) {
            // Target completed vibration pulse!
            triggerVibration(120)
        } else {
            triggerVibration(30)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Dhikr selector header card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDhikrPicker = true }
                .testTag("dhikr_picker_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentDhikr.arabic,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldPrimary
                    )
                    Text(
                        text = currentDhikr.turkish,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentDhikr.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Zikir Seç",
                    tint = EmeraldPrimary
                )
            }
        }

        // Target Preset Selector Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            listOf(33, 99, 500, 0).forEach { target ->
                val isSelected = selectedTarget == target
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedTarget = target
                        triggerVibration(20)
                    },
                    label = {
                        Text(if (target == 0) "Sınırsız" else "$target'lük")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("target_chip_$target")
                )
            }
        }

        // Large Interactive Counter Button
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(EmeraldPrimary, EmeraldPrimaryDark)
                    )
                )
                .clickable { onCounterTap() }
                .testTag("dhikr_counter_button"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentLapProgress.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 56.sp
                    ),
                    color = GoldAccent
                )

                if (selectedTarget > 0) {
                    Text(
                        text = "/ $selectedTarget  (${lapCount + 1}. Tur)",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Dokun",
                    tint = GoldAccent.copy(alpha = 0.7f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Footer Summary & Reset Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Toplam Çekilen: $totalCount",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldPrimary
                )
                Text(
                    text = "Zikirmatik Sayacı",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = {
                    count = 0
                    totalCount = 0
                    triggerVibration(50)
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("dhikr_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Sıfırla",
                    tint = EmeraldPrimary
                )
            }
        }
    }

    if (showDhikrPicker) {
        AlertDialog(
            onDismissRequest = { showDhikrPicker = false },
            title = {
                Text("Zikir Seçin", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            },
            text = {
                Column {
                    dhikrList.forEachIndexed { index, item ->
                        Surface(
                            onClick = {
                                selectedDhikrIndex = index
                                showDhikrPicker = false
                                triggerVibration(30)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedDhikrIndex == index) EmeraldContainer else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = item.arabic,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = item.turkish,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDhikrPicker = false }) {
                    Text("Kapat")
                }
            }
        )
    }
}
