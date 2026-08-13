package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import com.example.calculator.PrayerCalculator
import com.example.data.AppSettings
import com.example.data.CityDatabase
import com.example.data.PrayerType
import com.example.notification.PrayerNotificationHelper
import com.example.ui.components.CitySelectorSheet
import com.example.ui.components.TopBarWithDedication
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ZikirmatikScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SalatuMuslimTheme

enum class MainTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PRAYER_TIMES("Vakitler", Icons.Filled.AccessTime, Icons.Outlined.AccessTime, "tab_prayer_times"),
    QIBLA("Kıble", Icons.Filled.Explore, Icons.Outlined.Explore, "tab_qibla"),
    ZIKIRMATIK("Zikirmatik", Icons.Filled.TouchApp, Icons.Outlined.TouchApp, "tab_zikirmatik"),
    SETTINGS("Ayarlar & Ezan", Icons.Filled.Settings, Icons.Outlined.Settings, "tab_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create Notification Channel for Adhan reminders
        PrayerNotificationHelper.createNotificationChannel(this)

        setContent {
            SalatuMuslimTheme {
                MainAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val context = LocalContext.current

    // Request notification permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.PRAYER_TIMES) }
    var appSettings by remember { mutableStateOf(AppSettings()) }
    var showCitySelector by remember { mutableStateOf(false) }

    val currentCity = remember(appSettings.selectedCityId) {
        CityDatabase.getCityById(appSettings.selectedCityId)
    }

    // Calculated Prayer Times for selected city
    val prayerTimes = remember(currentCity) {
        PrayerCalculator.calculatePrayerTimes(currentCity)
    }

    // Automatically schedule alarm for next upcoming prayer if notification enabled
    LaunchedEffect(prayerTimes, appSettings.isNotificationEnabled, appSettings.selectedEzanType) {
        if (appSettings.isNotificationEnabled) {
            prayerTimes.forEach { prayer ->
                if (prayer.isNext && appSettings.enabledPrayers[prayer.type] == true) {
                    val offsetMs = appSettings.preNotificationMinutes * 60 * 1000L
                    val triggerMs = prayer.timestampMs - offsetMs
                    PrayerNotificationHelper.schedulePrayerAlarm(
                        context = context,
                        prayerType = prayer.type,
                        triggerTimeMs = triggerMs,
                        ezanType = appSettings.selectedEzanType
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopBarWithDedication(
                currentCity = currentCity,
                onCityClick = { showCitySelector = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = EmeraldPrimary,
                modifier = Modifier.navigationBarsPadding()
            ) {
                MainTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            indicatorColor = EmeraldPrimary.copy(alpha = 0.15f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainTab.PRAYER_TIMES -> PrayerTimesScreen(
                    currentCity = currentCity,
                    prayerTimes = prayerTimes,
                    enabledPrayers = appSettings.enabledPrayers,
                    onTogglePrayerNotification = { prayerType ->
                        val current = appSettings.enabledPrayers[prayerType] ?: true
                        val updatedMap = appSettings.enabledPrayers.toMutableMap()
                        updatedMap[prayerType] = !current
                        appSettings = appSettings.copy(enabledPrayers = updatedMap)
                    },
                    qadaCounts = appSettings.qadaCounts,
                    onQadaCountChange = { prayerType, newCount ->
                        val updatedQada = appSettings.qadaCounts.toMutableMap()
                        updatedQada[prayerType] = newCount
                        appSettings = appSettings.copy(qadaCounts = updatedQada)
                    },
                    onOpenCitySelector = { showCitySelector = true }
                )

                MainTab.QIBLA -> QiblaCompassScreen(
                    currentCity = currentCity
                )

                MainTab.ZIKIRMATIK -> ZikirmatikScreen()

                MainTab.SETTINGS -> SettingsScreen(
                    currentCity = currentCity,
                    appSettings = appSettings,
                    onSettingsChanged = { updated ->
                        appSettings = updated
                    },
                    onOpenCitySelector = { showCitySelector = true }
                )
            }
        }
    }

    if (showCitySelector) {
        CitySelectorSheet(
            selectedCity = currentCity,
            onCitySelected = { city ->
                appSettings = appSettings.copy(selectedCityId = city.id)
            },
            onDismiss = { showCitySelector = false }
        )
    }
}
