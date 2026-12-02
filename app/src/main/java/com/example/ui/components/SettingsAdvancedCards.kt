package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.CitySearchResult
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.PrayerCalculationMethod
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.HijriGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.LauncherUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalClockSettingsCard(
    uiState: LauncherUiState,
    onSelectStyle: (ClockStyle) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleSeconds: (Boolean) -> Unit,
    onToggleBlinkColon: (Boolean) -> Unit,
    onToggleTimezoneBadge: (Boolean) -> Unit,
    onSelectTimeZoneMode: (ClockTimeZoneMode) -> Unit
) {
    SettingsSectionBox(
        title = "Setelan Jam Digital Canggih",
        icon = Icons.Rounded.AccessTime
    ) {
        // Live clock preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x330F172A), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AdvancedDigitalClock(
                clockParts = uiState.clockParts,
                config = uiState.clockConfig,
                isColonVisible = uiState.isColonVisible,
                isHeroSize = false
            )
            Text(
                text = "${uiState.gregorianDate} • ${uiState.hijriDate}",
                style = MaterialTheme.typography.bodyMedium,
                color = HijriGold
            )
            Text(
                text = "${uiState.clockConfig.style.label} • ${uiState.clockConfig.style.description}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }

        Text(
            text = "Gaya Tampilan Jam",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClockStyle.entries.forEach { style ->
                val selected = uiState.clockConfig.style == style
                TvFocusableCard(
                    onClick = { onSelectStyle(style) },
                    containerColor = if (selected) SkyAccent else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_clock_style_${style.name.lowercase()}")
                ) {
                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Text(
            text = "Format Waktu",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TvFocusableCard(
                onClick = { onToggle24Hour(true) },
                containerColor = if (uiState.clockConfig.use24Hour) SkyAccent else CardSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_clock_24h")
            ) {
                Text(
                    text = "24 Jam (14:30)",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (uiState.clockConfig.use24Hour) SkyAccentDark else TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
            TvFocusableCard(
                onClick = { onToggle24Hour(false) },
                containerColor = if (!uiState.clockConfig.use24Hour) SkyAccent else CardSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_clock_12h")
            ) {
                Text(
                    text = "12 Jam (02:30 PM)",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (!uiState.clockConfig.use24Hour) SkyAccentDark else TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        ClockToggleRow(
            checked = uiState.clockConfig.showSeconds,
            label = "Tampilkan detik secara real-time",
            testTag = "chk_clock_seconds",
            onCheckedChange = onToggleSeconds
        )
        ClockToggleRow(
            checked = uiState.clockConfig.blinkColon,
            label = "Kedipkan tanda pemisah (:) setiap detik",
            testTag = "chk_clock_blink_colon",
            onCheckedChange = onToggleBlinkColon
        )
        ClockToggleRow(
            checked = uiState.clockConfig.showTimezoneBadge,
            label = "Tampilkan badge zona waktu (WIB / WITA / WIT / AST)",
            testTag = "chk_clock_tz_badge",
            onCheckedChange = onToggleTimezoneBadge
        )

        Text(
            text = "Zona Waktu Jam Digital",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClockTimeZoneMode.entries.forEach { mode ->
                val selected = uiState.clockConfig.timeZoneMode == mode
                TvFocusableCard(
                    onClick = { onSelectTimeZoneMode(mode) },
                    containerColor = if (selected) HijriGold else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_clock_tz_${mode.name.lowercase()}")
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClockToggleRow(
    checked: Boolean,
    label: String,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = SkyAccent,
                uncheckedColor = TextMuted
            ),
            modifier = Modifier.testTag(testTag)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocationAndPrayerSettingsCard(
    uiState: LauncherUiState,
    onToggleAutoPrayer: (Boolean) -> Unit,
    onSelectCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onChangeIhtiyatMinutes: (Int) -> Unit,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSavePrayerTimes: (subuh: String, dzuhur: String, ashar: String, maghrib: String, isya: String) -> Boolean
) {
    val context = LocalContext.current
    var cityQuery by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onDetectGpsLocation()
        } else {
            permissionDeniedNote = true
        }
    }

    var subuh by remember(uiState.prayerTimes) { mutableStateOf(uiState.prayerTimes.subuh) }
    var dzuhur by remember(uiState.prayerTimes) { mutableStateOf(uiState.prayerTimes.dzuhur) }
    var ashar by remember(uiState.prayerTimes) { mutableStateOf(uiState.prayerTimes.ashar) }
    var maghrib by remember(uiState.prayerTimes) { mutableStateOf(uiState.prayerTimes.maghrib) }
    var isya by remember(uiState.prayerTimes) { mutableStateOf(uiState.prayerTimes.isya) }

    SettingsSectionBox(
        title = "Lokasi Cuaca & Jadwal Adzan Otomatis",
        icon = Icons.Rounded.LocationOn
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x16FFFFFF), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${uiState.locationConfig.cityName}, ${uiState.locationConfig.country}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Koordinat: %.3f, %.3f • Zona: %s (%s)".format(
                        uiState.locationConfig.latitude,
                        uiState.locationConfig.longitude,
                        uiState.locationConfig.timeZoneId,
                        uiState.locationTimeZoneLabel
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
            TvFocusableCard(
                onClick = {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        onDetectGpsLocation()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                containerColor = HaramainEmerald,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_detect_gps")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Deteksi Lokasi GPS",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Deteksi GPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }

        if (permissionDeniedNote) {
            Text(
                text = "Izin lokasi ditolak. Anda tetap bisa memilih kota di bawah ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = HijriGold
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = uiState.locationConfig.autoPrayerEnabled,
                onCheckedChange = onToggleAutoPrayer,
                colors = CheckboxDefaults.colors(
                    checkedColor = PrayerActiveGreen,
                    uncheckedColor = TextMuted
                )
            )
            Text(
                text = "Otomatis sesuaikan jadwal shalat & zona waktu lokasi",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
        }

        Text(
            text = "Metode Perhitungan Hisab",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrayerCalculationMethod.entries.forEach { method ->
                val selected = uiState.locationConfig.calculationMethod == method
                TvFocusableCard(
                    onClick = { onSelectCalculationMethod(method) },
                    containerColor = if (selected) PrayerActiveGreen else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_prayer_method_${method.name.lowercase()}")
                ) {
                    Text(
                        text = method.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Koreksi Ihtiyat (Pengaman Adzan)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Geser seluruh waktu shalat otomatis (-5 s/d +5 menit)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TvFocusableCard(
                    onClick = { onChangeIhtiyatMinutes(uiState.locationConfig.ihtiyatMinutes - 1) },
                    containerColor = CardSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_ihtiyat_minus")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Kurangi 1 menit",
                        tint = TextPrimary,
                        modifier = Modifier.padding(8.dp).size(18.dp)
                    )
                }
                val ihtiyat = uiState.locationConfig.ihtiyatMinutes
                val ihtiyatText = if (ihtiyat > 0) "+$ihtiyat mnt" else "$ihtiyat mnt"
                Text(
                    text = ihtiyatText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = HijriGold,
                    modifier = Modifier.testTag("ihtiyat_value_text")
                )
                TvFocusableCard(
                    onClick = { onChangeIhtiyatMinutes(uiState.locationConfig.ihtiyatMinutes + 1) },
                    containerColor = CardSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_ihtiyat_plus")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah 1 menit",
                        tint = TextPrimary,
                        modifier = Modifier.padding(8.dp).size(18.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(
                    value = cityQuery,
                    onValueChange = { cityQuery = it },
                    label = "Cari Kota / Kabupaten (mis. Bandung)",
                    testTag = "input_search_city"
                )
            }
            TvFocusableCard(
                onClick = { onSearchCities(cityQuery) },
                containerColor = SkyAccent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_search_city")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari Kota",
                    tint = SkyAccentDark,
                    modifier = Modifier.padding(14.dp).size(20.dp)
                )
            }
        }

        Text(
            text = if (uiState.isSearchingCities) "Mencari kota..." else "Pilih Lokasi Kota (Otomatis Zona & Adzan):",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.citySearchResults.take(12).forEach { city ->
                val isSelected = city.name.equals(uiState.locationConfig.cityName, ignoreCase = true)
                TvFocusableCard(
                    onClick = { onSelectCity(city) },
                    containerColor = if (isSelected) SkyAccent else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("city_chip_${city.name.lowercase()}")
                ) {
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Mosque,
                contentDescription = null,
                tint = PrayerActiveGreen,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Koreksi Manual Jadwal Shalat (Format HH:MM)",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(value = subuh, onValueChange = { subuh = it }, label = "Subuh", testTag = "input_subuh")
            }
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(value = dzuhur, onValueChange = { dzuhur = it }, label = "Dzuhur", testTag = "input_dzuhur")
            }
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(value = ashar, onValueChange = { ashar = it }, label = "Ashar", testTag = "input_ashar")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(value = maghrib, onValueChange = { maghrib = it }, label = "Maghrib", testTag = "input_maghrib")
            }
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(value = isya, onValueChange = { isya = it }, label = "Isya", testTag = "input_isya")
            }
        }
        TvFocusableCard(
            onClick = { onSavePrayerTimes(subuh, dzuhur, ashar, maghrib, isya) },
            containerColor = CardSurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("btn_save_prayers")
        ) {
            Text(
                text = "Simpan Jadwal Manual",
                style = MaterialTheme.typography.labelLarge,
                color = SkyAccent,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
fun SettingsSectionBox(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface.copy(alpha = 0.90f), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SkyAccent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SkyAccent
            )
        }
        content()
    }
}

@Composable
fun TvTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SkyAccent,
            unfocusedBorderColor = Color(0x33FFFFFF),
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = SkyAccent,
            unfocusedLabelColor = TextMuted,
            cursorColor = SkyAccent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
