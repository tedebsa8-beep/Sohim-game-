package com.example.game.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.MainMenuDialog
import com.example.game.model.ButtonVisibilityMode
import com.example.game.model.CameraDistanceMode
import com.example.game.model.DriveControlMode
import com.example.game.model.WeatherMode
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.TextLight

@Composable
fun MainMenuOverlay(
    activeDialog: MainMenuDialog,
    weatherMode: WeatherMode,
    driveControlMode: DriveControlMode,
    cameraDistanceMode: CameraDistanceMode,
    buttonVisibilityMode: ButtonVisibilityMode,
    onPlayClick: () -> Unit,
    onOpenDialog: (MainMenuDialog) -> Unit,
    onSelectWeather: (WeatherMode) -> Unit,
    onSelectDriveControl: (DriveControlMode) -> Unit,
    onSelectCameraDistance: (CameraDistanceMode) -> Unit,
    onSelectButtonVisibility: (ButtonVisibilityMode) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Top-Left: Settings & What's New
        Row(
            modifier = Modifier.align(Alignment.TopStart),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MenuPillButton(
                icon = Icons.Default.Settings,
                label = stringResource(R.string.settings),
                tag = "menu_settings_button",
                onClick = { onOpenDialog(MainMenuDialog.SETTINGS) }
            )
            MenuPillButton(
                icon = Icons.Default.AutoAwesome,
                label = stringResource(R.string.whats_new),
                tag = "menu_whats_new_button",
                onClick = { onOpenDialog(MainMenuDialog.WHATS_NEW) }
            )
        }

        // Bottom-Left: Rate Us!, Guide, Version Watermark
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuSquareButton(
                    icon = Icons.Outlined.StarOutline,
                    label = stringResource(R.string.rate_us),
                    tint = GoldBright,
                    tag = "menu_rate_button",
                    onClick = { onOpenDialog(MainMenuDialog.RATE_US) }
                )
                MenuSquareButton(
                    icon = Icons.Default.MenuBook,
                    label = stringResource(R.string.guide),
                    tint = Color(0xFFFF5252),
                    tag = "menu_guide_button",
                    onClick = { onOpenDialog(MainMenuDialog.GUIDE) }
                )
            }
            Text(
                text = stringResource(R.string.game_version),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )
        }

        // Bottom-Right: Gold Play Button
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(64.dp)
                .width(196.dp)
                .testTag("play_button")
                .clickable(onClick = onPlayClick),
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 10.dp,
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(listOf(GoldBright, GoldPrimary))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.play),
                        tint = ObsidianDark,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = stringResource(R.string.play),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = ObsidianDark
                    )
                }
            }
        }
    }

    if (activeDialog != MainMenuDialog.NONE) {
        Dialog(onDismissRequest = { onOpenDialog(MainMenuDialog.NONE) }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, GoldPrimary),
                modifier = Modifier.fillMaxWidth(0.92f)
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (activeDialog) {
                                MainMenuDialog.SETTINGS -> "Game Settings"
                                MainMenuDialog.WHATS_NEW -> "What's New in v.2"
                                MainMenuDialog.GUIDE -> "Sheru Bhai City Guide"
                                MainMenuDialog.RATE_US -> "Rate Sheru Bhai Life"
                                MainMenuDialog.NONE -> ""
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldBright
                        )
                        IconButton(onClick = { onOpenDialog(MainMenuDialog.NONE) }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextLight)
                        }
                    }

                    when (activeDialog) {
                        MainMenuDialog.SETTINGS -> {
                            SettingsChipSection(
                                title = "Weather",
                                options = WeatherMode.entries,
                                selected = weatherMode,
                                labelOf = { it.label },
                                onSelect = onSelectWeather
                            )
                            SettingsChipSection(
                                title = "Vehicle Controls",
                                options = DriveControlMode.entries,
                                selected = driveControlMode,
                                labelOf = { it.label },
                                onSelect = onSelectDriveControl
                            )
                            SettingsChipSection(
                                title = "Camera Distance",
                                options = CameraDistanceMode.entries,
                                selected = cameraDistanceMode,
                                labelOf = { it.label },
                                onSelect = onSelectCameraDistance
                            )
                            SettingsChipSection(
                                title = "Button Visibility",
                                options = ButtonVisibilityMode.entries,
                                selected = buttonVisibilityMode,
                                labelOf = { it.label },
                                onSelect = onSelectButtonVisibility
                            )
                        }
                        MainMenuDialog.WHATS_NEW -> {
                            FeatureBullet("Walkable Royal Mansion", "Step inside Sheru Bhai's marble lobby, chandelier hall, and courtyard fountain.")
                            FeatureBullet("Gun Shop & Custom Skins", "Visit the Gun Shop to unlock Jungle Rifle, Fire Minigun, and Crimson Sniper.")
                            FeatureBullet("Royal Smartphone", "Spawn 24 cars, bikes & aircraft, snap live 3D selfies for Insta, and call Convoy or Bodyguards.")
                            FeatureBullet("Helicopter Dollar Rain", "Order a chopper overhead to rain cash across Sheru City.")
                        }
                        MainMenuDialog.GUIDE -> {
                            FeatureBullet("Explore & Drive", "Use the left joystick to walk, swipe anywhere to rotate camera, and tap the Door icon near any car to drive.")
                            FeatureBullet("Cheat Codes (Phone -> Bank)", "9999: Super Jump & Gold Aura | 1111: F1 Racer | 7777: Helicopter Rain | 4444: Gold Convoy | 5555: +$100k & Full Health.")
                            FeatureBullet("Missions & GPS", "Tap the Minimap to open the Island Map and set yellow GPS routes, or start timed missions in Phone -> Order.")
                        }
                        MainMenuDialog.RATE_US -> {
                            var stars by remember { mutableIntStateOf(5) }
                            Text(
                                text = "Enjoying Sheru Bhai's royal open world?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextLight
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (i in 1..5) {
                                    IconButton(onClick = { stars = i }) {
                                        Icon(
                                            imageVector = if (i <= stars) Icons.Default.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Star $i",
                                            tint = GoldBright,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = { onOpenDialog(MainMenuDialog.NONE) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianDark)
                            ) {
                                Text("Submit $stars-Star Rating", fontWeight = FontWeight.Bold)
                            }
                        }
                        MainMenuDialog.NONE -> {}
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuPillButton(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xB8181A20),
        border = BorderStroke(1.dp, GoldDark.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = GoldBright, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextLight)
        }
    }
}

@Composable
private fun MenuSquareButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 76.dp, height = 70.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xB81E1D18),
        border = BorderStroke(1.dp, GoldDark.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextLight, maxLines = 1)
        }
    }
}

@Composable
private fun <T> SettingsChipSection(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = GoldSoftColor)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { opt ->
                val isSel = opt == selected
                Surface(
                    modifier = Modifier
                        .height(40.dp)
                        .clickable { onSelect(opt) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSel) GoldPrimary else Color(0xFF232732),
                    border = BorderStroke(1.dp, if (isSel) GoldBright else GoldDark.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(opt),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSel) ObsidianDark else TextLight
                        )
                    }
                }
            }
        }
    }
}

private val GoldSoftColor = Color(0xFFEBD9A0)

@Composable
private fun FeatureBullet(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = GoldBright)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = TextLight.copy(alpha = 0.85f))
    }
}
