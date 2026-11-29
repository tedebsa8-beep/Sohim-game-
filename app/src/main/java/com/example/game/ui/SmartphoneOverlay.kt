package com.example.game.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.engine.HudSnapshot
import com.example.game.model.ButtonVisibilityMode
import com.example.game.model.CameraDistanceMode
import com.example.game.model.DriveControlMode
import com.example.game.model.GameCatalog
import com.example.game.model.InstaPost
import com.example.game.model.MissionSpec
import com.example.game.model.PhoneApp
import com.example.game.model.PoiType
import com.example.game.model.WeaponType
import com.example.game.model.WeatherMode
import com.example.game.world.WorldLayout
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SmartphoneOverlay(
    currentApp: PhoneApp,
    hud: HudSnapshot,
    equippedWeapon: WeaponType,
    weatherMode: WeatherMode,
    driveControlMode: DriveControlMode,
    cameraDistanceMode: CameraDistanceMode,
    buttonVisibilityMode: ButtonVisibilityMode,
    selfieBitmap: Bitmap?,
    cameraFilter: String,
    instaPosts: List<InstaPost>,
    onOpenApp: (PhoneApp) -> Unit,
    onSelectWeapon: (WeaponType) -> Unit,
    onNavigateToGunShop: () -> Unit,
    onActivateCheat: (String) -> String,
    onSetWeather: (WeatherMode) -> Unit,
    onSetDriveControl: (DriveControlMode) -> Unit,
    onSetCameraDistance: (CameraDistanceMode) -> Unit,
    onSetButtonVisibility: (ButtonVisibilityMode) -> Unit,
    onFlipCamera: () -> Unit,
    onCycleFilter: () -> Unit,
    onSnapSelfie: () -> Unit,
    onToggleInstaLike: (String) -> Unit,
    onCallConvoy: () -> Unit,
    onCallBodyguards: () -> Unit,
    onCallChhotu: () -> Unit,
    onToggleSpecialAura: () -> Unit,
    onStartMission: (MissionSpec) -> Unit,
    onOrderDollarRain: () -> Unit,
    onClosePhone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(230.dp)
            .fillMaxHeight(0.92f)
            .testTag("smartphone_shell"),
        shape = RoundedCornerShape(24.dp),
        color = if (currentApp == PhoneApp.CAMERA) Color(0xFF0E1014) else CreamSurface,
        border = BorderStroke(2.5.dp, GoldPrimary),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Phone Status Bar
            val darkChrome = currentApp == PhoneApp.CAMERA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "17:40",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = if (darkChrome) Color.White else TextDark
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (darkChrome) Color(0xFF333333) else ObsidianDark)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SignalCellularAlt, contentDescription = null, tint = if (darkChrome) Color.White else TextDark, modifier = Modifier.size(11.dp))
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = if (darkChrome) Color.White else TextDark, modifier = Modifier.size(11.dp))
                    Icon(Icons.Default.BatteryFull, contentDescription = null, tint = if (darkChrome) Color.White else TextDark, modifier = Modifier.size(12.dp))
                }
            }

            // App Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (currentApp) {
                    PhoneApp.HOME -> PhoneHomeScreen(hud, instaPosts.size, onOpenApp)
                    PhoneApp.VEHICLES -> PhoneHomeScreen(hud, instaPosts.size, onOpenApp)
                    PhoneApp.WEAPON -> PhoneWeaponScreen(equippedWeapon, onOpenApp, onSelectWeapon, onNavigateToGunShop)
                    PhoneApp.BANK -> PhoneBankScreen(hud, onOpenApp, onActivateCheat)
                    PhoneApp.SETTINGS -> PhoneSettingsScreen(
                        weatherMode, driveControlMode, cameraDistanceMode, buttonVisibilityMode,
                        onOpenApp, onSetWeather, onSetDriveControl, onSetCameraDistance, onSetButtonVisibility
                    )
                    PhoneApp.CAMERA -> PhoneCameraScreen(
                        hud, selfieBitmap, cameraFilter,
                        onCloseCamera = { onOpenApp(PhoneApp.HOME) },
                        onCycleFilter = onCycleFilter,
                        onSnapSelfie = onSnapSelfie,
                        onFlipCamera = onFlipCamera
                    )
                    PhoneApp.INSTA -> PhoneInstaScreen(instaPosts, onOpenApp, onToggleInstaLike)
                    PhoneApp.ORDER -> PhoneOrderScreen(
                        onBack = { onOpenApp(PhoneApp.HOME) },
                        onCallConvoy = onCallConvoy,
                        onCallBodyguards = onCallBodyguards,
                        onCallChhotu = onCallChhotu,
                        onToggleSpecialAura = onToggleSpecialAura,
                        onStartMission = onStartMission,
                        onOrderDollarRain = onOrderDollarRain
                    )
                }
            }

            // Bottom Android Navigation Bar inside Phone
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (currentApp == PhoneApp.CAMERA) Color(0xFF0E1014) else CreamCard)
                    .padding(vertical = 6.dp, horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "|||",
                    color = if (currentApp == PhoneApp.CAMERA) Color.White else TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { onOpenApp(PhoneApp.HOME) }.padding(4.dp)
                )
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.Transparent)
                        .clickable { onOpenApp(PhoneApp.HOME) }
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(2.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.3.dp, if (currentApp == PhoneApp.CAMERA) Color.White else TextMuted)
                    ) {}
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = if (currentApp == PhoneApp.CAMERA) Color.White else TextDark,
                    modifier = Modifier
                        .size(18.dp)
                        .testTag("phone_nav_back")
                        .clickable {
                            if (currentApp == PhoneApp.HOME) onClosePhone() else onOpenApp(PhoneApp.HOME)
                        }
                )
            }
        }
    }
}

@Composable
private fun PhoneHomeScreen(
    hud: HudSnapshot,
    instaCount: Int,
    onOpenApp: (PhoneApp) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Profile Header
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(R.drawable.ic_sheru_emblem_1795955878736),
                    contentDescription = "Sheru Bhai",
                    modifier = Modifier.size(34.dp).clip(CircleShape)
                )
                Column {
                    Text("Sheru Bhai", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextDark)
                    Text(
                        text = stringResource(R.string.sheru_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                        color = TextMuted
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "NET WORTH  ₹ 9,99,99,999 Cr",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                    color = GoldDark,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 6 Gold App Tiles
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                PhoneAppTile(Icons.Default.DirectionsCar, "Vehicle", tag = "phone_app_vehicle") { onOpenApp(PhoneApp.VEHICLES) }
                PhoneAppTile(Icons.Default.GpsFixed, "Weapon", tag = "phone_app_weapon") { onOpenApp(PhoneApp.WEAPON) }
                PhoneAppTile(Icons.Default.AccountBalance, "Bank", tag = "phone_app_bank") { onOpenApp(PhoneApp.BANK) }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                PhoneAppTile(Icons.Default.Settings, "Settings", tag = "phone_app_settings") { onOpenApp(PhoneApp.SETTINGS) }
                PhoneAppTile(Icons.Default.CameraAlt, "Camera", tag = "phone_app_camera") { onOpenApp(PhoneApp.CAMERA) }
                PhoneAppTile(Icons.Default.PhotoCamera, "Insta", badge = instaCount, tag = "phone_app_insta") { onOpenApp(PhoneApp.INSTA) }
            }
        }

        // Bottom Order Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
                .testTag("phone_app_order")
                .clickable { onOpenApp(PhoneApp.ORDER) },
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.verticalGradient(listOf(GoldBright, GoldDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = "Order", tint = ObsidianDark, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text("Order", style = MaterialTheme.typography.labelMedium, color = TextDark)
                        Text(
                            "Bodyguards, Chhotu Sheru,\nConvoy, Missions",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 11.sp),
                            color = TextMuted
                        )
                    }
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun PhoneAppTile(
    icon: ImageVector,
    label: String,
    badge: Int? = null,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.testTag(tag).clickable(onClick = onClick)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(GoldBright, GoldDark))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = ObsidianDark, modifier = Modifier.size(22.dp))
            }
            if (badge != null && badge > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badge.toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = TextDark)
    }
}

@Composable
private fun PhoneWeaponScreen(
    equipped: WeaponType,
    onOpenApp: (PhoneApp) -> Unit,
    onSelectWeapon: (WeaponType) -> Unit,
    onNavigateToGunShop: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp)) {
        PhoneSubHeader("Pick Weapon", "Guns, bombs or bare fists", onBack = { onOpenApp(PhoneApp.HOME) })
        Spacer(Modifier.height(6.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(WeaponType.entries) { w ->
                val sel = w == equipped
                Surface(
                    modifier = Modifier
                        .height(50.dp)
                        .clickable { onSelectWeapon(w) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (sel) GoldPrimary else Color.White,
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (w == WeaponType.FISTS) Icons.Default.PanTool else Icons.Default.GpsFixed,
                            contentDescription = w.displayName,
                            tint = if (sel) Color.White else GoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            w.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = if (sel) Color.White else TextDark,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable(onClick = onNavigateToGunShop),
            shape = RoundedCornerShape(10.dp),
            color = CreamCard,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.GpsFixed, contentDescription = null, tint = GoldDark, modifier = Modifier.size(18.dp))
                Column {
                    Text("Visit GunShop", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TextDark)
                    Text("Set GPS route to skins!", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp), color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun PhoneBankScreen(
    hud: HudSnapshot,
    onOpenApp: (PhoneApp) -> Unit,
    onActivateCheat: (String) -> String
) {
    var cheatInput by remember { mutableStateOf("") }
    var cheatFeedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PhoneSubHeader("Bank", "Sheru Bhai Royal Bank", onBack = { onOpenApp(PhoneApp.HOME) })

        // Gold Royal Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(GoldBright, GoldPrimary, GoldDark)))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("SHERU BHAI ROYAL BANK", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                    }
                    Column {
                        Text("Balance", fontSize = 9.sp, color = TextDark.copy(alpha = 0.7f))
                        Text("₹ 9,99,99,999 Cr", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ObsidianDark)
                        Text(
                            "Pocket Cash: $${NumberFormat.getNumberInstance(Locale.US).format(hud.cashDollars)}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianDark
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("**** **** **** 7777", fontSize = 8.5.sp, color = TextDark)
                        Text("SHERU BHAI", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                }
            }
        }

        // Royal Cheat Code Dialer
        Text("ROYAL CHEAT CODES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = GoldDark)
        OutlinedTextField(
            value = cheatInput,
            onValueChange = { if (it.length <= 6) cheatInput = it },
            placeholder = { Text("Enter 9999, 1111, 7777...", fontSize = 10.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("cheat_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = GoldDark.copy(alpha = 0.5f),
                focusedTextColor = TextDark,
                unfocusedTextColor = TextDark
            )
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .testTag("activate_cheat_button")
                .clickable {
                    cheatFeedback = onActivateCheat(cheatInput)
                },
            shape = RoundedCornerShape(8.dp),
            color = ObsidianDark
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("ACTIVATE CODE", color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("1111" to "F1", "7777" to "Rain", "9999" to "Jump").forEach { (code, tag) ->
                Surface(
                    modifier = Modifier.weight(1f).clickable { cheatFeedback = onActivateCheat(code) },
                    shape = RoundedCornerShape(6.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                ) {
                    Text("$code $tag", fontSize = 8.5.sp, color = TextDark, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 5.dp))
                }
            }
        }
        if (cheatFeedback != null) {
            Text(cheatFeedback!!, fontSize = 9.5.sp, color = GoldDark, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PhoneSettingsScreen(
    weatherMode: WeatherMode,
    driveControlMode: DriveControlMode,
    cameraDistanceMode: CameraDistanceMode,
    buttonVisibilityMode: ButtonVisibilityMode,
    onOpenApp: (PhoneApp) -> Unit,
    onSetWeather: (WeatherMode) -> Unit,
    onSetDriveControl: (DriveControlMode) -> Unit,
    onSetCameraDistance: (CameraDistanceMode) -> Unit,
    onSetButtonVisibility: (ButtonVisibilityMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PhoneSubHeader("Settings", "Weather, controls and camera", onBack = { onOpenApp(PhoneApp.HOME) })

        PhoneSettingGroup("WEATHER", "Changes the sky right now") {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                WeatherMode.entries.forEach { w ->
                    val icon = when (w) {
                        WeatherMode.DAY -> Icons.Default.WbSunny
                        WeatherMode.CLOUD -> Icons.Default.Cloud
                        WeatherMode.NIGHT -> Icons.Default.NightsStay
                    }
                    PhoneSettingTile(icon, w.label, w == weatherMode, Modifier.weight(1f)) { onSetWeather(w) }
                }
            }
        }
        PhoneSettingGroup("CONTROLS", "") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DriveControlMode.entries.forEach { c ->
                    PhoneSettingTile(Icons.Default.TouchApp, c.label, c == driveControlMode, Modifier.weight(1f)) { onSetDriveControl(c) }
                }
            }
        }
        PhoneSettingGroup("CAMERA", "How far it follows you") {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CameraDistanceMode.entries.forEach { m ->
                    PhoneSettingTile(Icons.Default.CameraAlt, m.label, m == cameraDistanceMode, Modifier.weight(1f)) { onSetCameraDistance(m) }
                }
            }
        }
        PhoneSettingGroup("BUTTON VISIBILITY", "Hidden ones still work") {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ButtonVisibilityMode.entries.forEach { b ->
                    PhoneSettingTile(Icons.Default.Bolt, b.label, b == buttonVisibilityMode, Modifier.weight(1f)) { onSetButtonVisibility(b) }
                }
            }
        }
    }
}

@Composable
private fun PhoneSettingGroup(title: String, hint: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = GoldDark)
            if (hint.isNotEmpty()) Text(hint, fontSize = 8.sp, color = TextMuted)
        }
        content()
    }
}

@Composable
private fun PhoneSettingTile(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(44.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (selected) Brush.verticalGradient(listOf(GoldBright, GoldPrimary)) else Brush.verticalGradient(listOf(Color.White, CreamCard))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = label, tint = ObsidianDark, modifier = Modifier.size(14.dp))
                Text(label, fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold, color = TextDark, maxLines = 1)
            }
        }
    }
}

@Composable
private fun PhoneCameraScreen(
    hud: HudSnapshot,
    selfieBitmap: Bitmap?,
    cameraFilter: String,
    onCloseCamera: () -> Unit,
    onCycleFilter: () -> Unit,
    onSnapSelfie: () -> Unit,
    onFlipCamera: () -> Unit
) {
    val filterMatrix = remember(cameraFilter) {
        when (cameraFilter) {
            "Noir" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            "Golden" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
                1.18f, 0f, 0f, 0f, 15f,
                0f, 1.05f, 0f, 0f, 8f,
                0f, 0f, 0.80f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )))
            "Cyber" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
                0.95f, 0f, 0.25f, 0f, 0f,
                0f, 1.08f, 0f, 0f, 5f,
                0.15f, 0f, 1.25f, 0f, 20f,
                0f, 0f, 0f, 1f, 0f
            )))
            else -> null
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0E1014))) {
        // Top Camera Bar: Close + Aura Stars
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Close Camera",
                tint = Color.White,
                modifier = Modifier.size(18.dp).clickable(onClick = onCloseCamera)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xAA23262E)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("Aura", fontSize = 9.sp, color = Color.White)
                    for (s in 1..5) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (s <= hud.auraStars) GoldBright else Color.Gray,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
            Text(
                cameraFilter,
                fontSize = 8.5.sp,
                color = GoldBright,
                modifier = Modifier.clickable(onClick = onCycleFilter)
            )
        }

        // Live 3D Viewfinder
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (selfieBitmap != null) {
                Image(
                    bitmap = selfieBitmap.asImageBitmap(),
                    contentDescription = "Live 3D Camera Preview",
                    contentScale = ContentScale.Crop,
                    colorFilter = filterMatrix,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1A1E26)), contentAlignment = Alignment.Center) {
                    Text("Initializing 3D Lens...", color = Color.White, fontSize = 11.sp)
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA000000))))
                    .padding(8.dp)
            ) {
                Text("Sheru Bhai", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Trend: #CityLife", color = Color.White.copy(alpha = 0.8f), fontSize = 8.5.sp)
            }
        }

        // Shutter Row
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("PHOTO   VIDEO", fontSize = 8.5.sp, color = GoldBright, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF282C34))
                ) {
                    if (selfieBitmap != null) {
                        Image(
                            bitmap = selfieBitmap.asImageBitmap(),
                            contentDescription = "Last Snapshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("camera_shutter_button")
                        .clickable(onClick = onSnapSelfie),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(2.5.dp, GoldPrimary)
                ) {}
                Surface(
                    modifier = Modifier.size(30.dp).clickable(onClick = onFlipCamera),
                    shape = CircleShape,
                    color = Color(0xFF2A2E38)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Cameraswitch, contentDescription = "Flip Camera", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneInstaScreen(
    posts: List<InstaPost>,
    onOpenApp: (PhoneApp) -> Unit,
    onToggleLike: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Insta Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Insta", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextDark)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Snap Selfie", tint = TextDark, modifier = Modifier.size(16.dp).clickable { onOpenApp(PhoneApp.CAMERA) })
                Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
            }
        }

        // Stories Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InstaStoryBubble("Your story", true) { onOpenApp(PhoneApp.CAMERA) }
            InstaStoryBubble("chhotu_sheru", false) {}
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(posts, key = { it.id }) { post ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_sheru_emblem_1795955878736),
                            contentDescription = post.handle,
                            modifier = Modifier.size(22.dp).clip(CircleShape)
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(post.handle, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Icon(Icons.Default.Verified, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(10.dp))
                            }
                            Text(post.location, fontSize = 8.sp, color = TextMuted)
                        }
                    }

                    if (post.photoBitmap != null) {
                        Image(
                            bitmap = post.photoBitmap.asImageBitmap(),
                            contentDescription = post.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(130.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(115.dp)
                                .background(Brush.linearGradient(listOf(ObsidianDark, Color(post.accentColor)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_sheru_emblem_1795955878736),
                                contentDescription = post.caption,
                                modifier = Modifier.size(82.dp).clip(CircleShape)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLiked) Color(0xFFE53935) else TextDark,
                            modifier = Modifier.size(16.dp).clickable { onToggleLike(post.id) }
                        )
                        Text("${post.likes} likes", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Text(
                        text = post.caption,
                        fontSize = 9.sp,
                        color = TextDark,
                        lineHeight = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InstaStoryBubble(name: String, darkRing: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(1.5.dp, if (darkRing) ObsidianDark else GoldPrimary),
            modifier = Modifier.size(38.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_sheru_emblem_1795955878736),
                contentDescription = name,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
        Text(name, fontSize = 8.sp, color = TextDark, maxLines = 1)
    }
}

@Composable
private fun PhoneOrderScreen(
    onBack: () -> Unit,
    onCallConvoy: () -> Unit,
    onCallBodyguards: () -> Unit,
    onCallChhotu: () -> Unit,
    onToggleSpecialAura: () -> Unit,
    onStartMission: (MissionSpec) -> Unit,
    onOrderDollarRain: () -> Unit
) {
    var showMissions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        PhoneSubHeader("Order", if (showMissions) "Select City Mission" else "VIP Services & Escorts", onBack = {
            if (showMissions) showMissions = false else onBack()
        })

        if (showMissions) {
            GameCatalog.missions.forEach { m ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onStartMission(m) },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GoldPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.title, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Text(m.subtitle, fontSize = 8.5.sp, color = TextMuted, lineHeight = 11.sp)
                            Text("Reward: $${m.rewardCash} • ${m.timeLimitSec}s", fontSize = 8.5.sp, color = GoldDark, fontWeight = FontWeight.Bold)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = GoldPrimary) {
                            Text("GO", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ObsidianDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        } else {
            // CONVOY Banner
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("order_convoy_button").clickable(onClick = onCallConvoy),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianDark
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("CONVOY", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                    Text("Your car leads, the guards follow in gold", fontSize = 8.5.sp, color = Color.White.copy(alpha = 0.8f))
                    Surface(shape = RoundedCornerShape(10.dp), color = GoldPrimary) {
                        Text("CALL", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = ObsidianDark, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                }
            }

            // 2x2 Grid: Bodyguards, Chhotu Sheru, Special Commands, Missions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OrderGridTile("Bodyguards", "Call 4 royal guards", Icons.Default.Security, Modifier.weight(1f), onCallBodyguards)
                OrderGridTile("Chhotu Sheru", "Call cub companion", Icons.Default.Pets, Modifier.weight(1f), onCallChhotu)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OrderGridTile("Special Aura", "Gold suit & boost", Icons.Default.Bolt, Modifier.weight(1f), onToggleSpecialAura)
                OrderGridTile("Missions", "Take on the city", Icons.Default.Flag, Modifier.weight(1f)) { showMissions = true }
            }

            // DOLLARS PAYMENT Helicopter Rain
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("order_dollar_rain_button").clickable(onClick = onOrderDollarRain),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1F2B20),
                border = BorderStroke(1.dp, GoldPrimary)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DOLLARS PAYMENT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                        Text("Helicopter dollar rain", fontSize = 8.5.sp, color = Color.White)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = GoldPrimary) {
                        Text("PAY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ObsidianDark, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderGridTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(74.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(7.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = title, tint = GoldDark, modifier = Modifier.size(20.dp))
            Column {
                Text(title, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextDark, maxLines = 1)
                Text(subtitle, fontSize = 7.8.sp, color = TextMuted, maxLines = 1)
            }
        }
    }
}

@Composable
private fun PhoneSubHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = TextDark,
            modifier = Modifier.size(20.dp).clickable(onClick = onBack)
        )
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextDark)
            Text(subtitle, fontSize = 8.5.sp, color = TextMuted)
        }
    }
}
