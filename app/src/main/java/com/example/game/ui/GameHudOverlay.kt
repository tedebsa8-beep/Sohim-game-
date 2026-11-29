package com.example.game.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsHandball
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.HudSnapshot
import com.example.game.model.ButtonVisibilityMode
import com.example.game.model.DriveControlMode
import com.example.game.model.WeaponType
import com.example.game.world.WorldLayout
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HealthGreen
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.RouteYellow
import com.example.ui.theme.StaminaAmber
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameHudOverlay(
    hud: HudSnapshot,
    gpsPath: List<Pair<Float, Float>>,
    equippedWeapon: WeaponType,
    weaponWheelOpen: Boolean,
    driveControlMode: DriveControlMode,
    buttonVisibilityMode: ButtonVisibilityMode,
    musicPlaying: Boolean,
    isPhoneOpen: Boolean,
    onBackToMenu: () -> Unit,
    onOpenWorldMap: () -> Unit,
    onToggleMusic: () -> Unit,
    onTogglePhone: () -> Unit,
    onToggleWeaponWheel: () -> Unit,
    onSelectWeapon: (WeaponType) -> Unit,
    onCycleCamera: () -> Unit,
    onThrowCash: () -> Unit,
    onEnterOrExitVehicle: () -> Unit,
    onOpenGunShop: () -> Unit,
    onJump: () -> Unit,
    onAttackTap: () -> Unit,
    onAttackHoldChange: (Boolean) -> Unit,
    onJoystickChange: (Float, Float) -> Unit,
    onSprintChange: (Boolean) -> Unit,
    onDriveGasChange: (Boolean) -> Unit,
    onDriveBrakeChange: (Boolean) -> Unit,
    onDriveLeftChange: (Boolean) -> Unit,
    onDriveRightChange: (Boolean) -> Unit,
    onSteerAxisChange: (Float) -> Unit,
    onNitroChange: (Boolean) -> Unit,
    onHandbrakeChange: (Boolean) -> Unit,
    onToggleFlyMode: () -> Unit,
    onOrbitCamera: (Float, Float) -> Unit,
    phoneSlot: @Composable () -> Unit
) {
    val hudAlpha = buttonVisibilityMode.alpha

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-screen Camera Orbit Drag Layer (behind HUD controls)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onOrbitCamera(dragAmount.x, dragAmount.y)
                    }
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // TOP-LEFT: Back button + Minimap + Distance Label + Music Toggle + Toast
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HudCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        description = "Back to Menu",
                        sizeDp = 38,
                        alpha = hudAlpha,
                        tag = "hud_back_button",
                        onClick = onBackToMenu
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MinimapCircle(
                            hud = hud,
                            gpsPath = gpsPath,
                            onClick = onOpenWorldMap
                        )
                        val distBanner = hud.markerDistanceKm?.let { "Marker $it" }
                            ?: if (hud.nearestPoiMeters <= 45) "${hud.nearestPoiName} ${hud.nearestPoiMeters} m" else null
                        if (distBanner != null) {
                            Spacer(Modifier.height(3.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xCC181A20)
                            ) {
                                Text(
                                    text = distBanner,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                HudCircleIconButton(
                    icon = if (musicPlaying) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    description = "Toggle Music",
                    sizeDp = 42,
                    alpha = hudAlpha,
                    tint = if (musicPlaying) GoldBright else Color.White,
                    tag = "hud_music_button",
                    onClick = onToggleMusic
                )

                if (hud.toastMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xD916181F),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                            Text(hud.toastMessage, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                    }
                }
            }

            // TOP-CENTER: Active Mission Status Banner
            hud.activeMission?.let { m ->
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xD9151820),
                    border = BorderStroke(1.2.dp, GoldPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(m.title, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Text("-> ${m.targetPoi.label}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(
                            "${hud.missionTimeLeftSec}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hud.missionTimeLeftSec < 15) Color(0xFFFF5252) else GoldBright
                        )
                    }
                }
            }

            // TOP-RIGHT: Weapon Selector (on foot) OR Camera View Switch (in vehicle)
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                if (hud.inVehicle) {
                    HudCircleIconButton(
                        icon = Icons.Default.Videocam,
                        description = "Switch Camera",
                        sizeDp = 56,
                        alpha = hudAlpha,
                        tag = "hud_camera_button",
                        onClick = onCycleCamera
                    )
                } else {
                    HudCircleIconButton(
                        icon = weaponIcon(equippedWeapon),
                        description = "Weapon Wheel",
                        sizeDp = 58,
                        alpha = hudAlpha,
                        tint = Color.White,
                        tag = "hud_weapon_button",
                        onClick = onToggleWeaponWheel
                    )
                }
            }

            // BOTTOM-LEFT: Joystick / Steering + Speedometer + Health & Stamina Bars
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.alpha(hudAlpha)) {
                    if (hud.inVehicle) {
                        if (driveControlMode == DriveControlMode.TOUCH) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                HoldCircleButton(
                                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    description = "Steer Left",
                                    sizeDp = 70,
                                    tag = "drive_left_button",
                                    onHoldChange = onDriveLeftChange
                                )
                                HoldCircleButton(
                                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    description = "Steer Right",
                                    sizeDp = 70,
                                    tag = "drive_right_button",
                                    onHoldChange = onDriveRightChange
                                )
                            }
                        } else {
                            SteeringWheelControl(onSteerAxisChange = onSteerAxisChange)
                        }
                    } else {
                        VirtualJoystick(onJoystickChange = onJoystickChange)
                    }
                }

                // Speedometer + Health / Stamina Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (hud.inVehicle) {
                        Text(
                            text = "${hud.speedKmh} Km/h",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Row(
                        modifier = Modifier
                            .width(126.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0x88000000))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight((hud.health / 100f).coerceIn(0.01f, 1f))
                                .height(6.dp)
                                .background(HealthGreen)
                        )
                        Box(
                            modifier = Modifier
                                .weight((hud.stamina / 100f * 0.45f).coerceIn(0.01f, 0.45f))
                                .height(6.dp)
                                .background(StaminaAmber)
                        )
                    }
                }
            }

            // BOTTOM-CENTER-LEFT: Phone Toggle Button
            HudCircleIconButton(
                icon = Icons.Default.PhoneAndroid,
                description = "Open Phone",
                sizeDp = 50,
                alpha = hudAlpha,
                tint = if (isPhoneOpen) GoldBright else Color.White,
                tag = "hud_phone_button",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-100).dp),
                onClick = onTogglePhone
            )

            // RIGHT-SIDE ACTION CONTROLS (hidden/shifted cleanly if Smartphone is open? No, kept accessible!)
            if (!isPhoneOpen) {
                if (hud.inVehicle) {
                    // Vehicle Driving Controls (matching Image 15 & 21!)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .alpha(hudAlpha),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            HudCircleIconButton(
                                icon = Icons.Default.Flight,
                                description = "Toggle Fly Mode",
                                sizeDp = 54,
                                alpha = 1f,
                                tint = if (hud.isFlying) NitroCyan else Color.White,
                                tag = "drive_fly_button",
                                onClick = onToggleFlyMode
                            )
                            HudCircleIconButton(
                                icon = Icons.Default.DirectionsCar,
                                description = "Exit Vehicle",
                                sizeDp = 54,
                                alpha = 1f,
                                tag = "drive_exit_button",
                                onClick = onEnterOrExitVehicle
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            HoldCircleButton(
                                icon = Icons.Default.RadioButtonChecked,
                                description = "Handbrake Drift",
                                sizeDp = 62,
                                tag = "drive_handbrake_button",
                                onHoldChange = onHandbrakeChange
                            )
                            HoldCircleButton(
                                icon = Icons.Default.Bolt,
                                description = "Nitro Boost",
                                sizeDp = 62,
                                tint = NitroCyan,
                                tag = "drive_nitro_button",
                                onHoldChange = onNitroChange
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            HoldCircleButton(
                                icon = Icons.Default.Speed,
                                description = "Brake / Reverse",
                                sizeDp = 66,
                                tag = "drive_brake_button",
                                onHoldChange = onDriveBrakeChange
                            )
                            HoldCircleButton(
                                icon = Icons.Default.ArrowUpward,
                                description = "Accelerate Gas",
                                sizeDp = 68,
                                tag = "drive_gas_button",
                                onHoldChange = onDriveGasChange
                            )
                        }
                    }
                } else {
                    // On-Foot Action Controls (matching Image 5, 6, 7, 13!)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .alpha(hudAlpha)
                    ) {
                        // Make It Rain Cash Throw Button
                        HudCircleIconButton(
                            icon = Icons.Default.Payments,
                            description = "Throw Cash",
                            sizeDp = 50,
                            alpha = 1f,
                            tag = "hud_throw_cash_button",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-108).dp, y = (-190).dp),
                            onClick = onThrowCash
                        )

                        // Enter Gun Shop quick pill if nearby
                        if (hud.nearGunShopRing) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-90).dp, y = (-130).dp)
                                    .height(42.dp)
                                    .clickable(onClick = onOpenGunShop),
                                shape = RoundedCornerShape(20.dp),
                                color = GoldPrimary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Storefront, contentDescription = null, tint = ObsidianDark, modifier = Modifier.size(18.dp))
                                    Text("Gun Shop", color = ObsidianDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        // Enter Vehicle Door Button (appears when near a car/bike/jet)
                        if (hud.nearEnterableVehicle) {
                            HudCircleIconButton(
                                icon = Icons.Default.DirectionsCar,
                                description = "Enter Vehicle",
                                sizeDp = 54,
                                alpha = 1f,
                                tint = GoldBright,
                                tag = "hud_enter_vehicle_button",
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-138).dp, y = (-118).dp),
                                onClick = onEnterOrExitVehicle
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Punch / Fire Weapon Button
                            HoldCircleButton(
                                icon = if (equippedWeapon == WeaponType.FISTS) Icons.Default.SportsHandball else Icons.Default.GpsFixed,
                                description = "Attack or Fire",
                                sizeDp = 72,
                                tag = "hud_attack_button",
                                onTap = onAttackTap,
                                onHoldChange = onAttackHoldChange
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Spacer(Modifier.width(4.dp))
                                HudCircleIconButton(
                                    icon = Icons.Default.KeyboardDoubleArrowUp,
                                    description = "Jump",
                                    sizeDp = 58,
                                    alpha = 1f,
                                    tag = "hud_jump_button",
                                    onClick = onJump
                                )
                            }
                            HoldCircleButton(
                                icon = Icons.Default.DirectionsRun,
                                description = "Sprint",
                                sizeDp = 62,
                                tag = "hud_sprint_button",
                                onHoldChange = onSprintChange
                            )
                        }
                    }
                }
            }

            // 8-Slot Radial Weapon Wheel (matching Image 3!)
            if (weaponWheelOpen) {
                RadialWeaponWheel(
                    equippedWeapon = equippedWeapon,
                    onSelectWeapon = onSelectWeapon,
                    onDismiss = onToggleWeaponWheel,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Smartphone Docked on Right Side (matching Image 10, 17, 18!)
            if (isPhoneOpen) {
                Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp)) {
                    phoneSlot()
                }
            }
        }
    }
}

@Composable
private fun MinimapCircle(
    hud: HudSnapshot,
    gpsPath: List<Pair<Float, Float>>,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(104.dp)
            .testTag("hud_minimap")
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color(0xFF889284),
        border = BorderStroke(2.dp, Color(0xFF1A1C22))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.width / 2f
                val center = Offset(r, r)
                val mapScale = 0.48f

                fun toMini(wx: Float, wz: Float): Offset {
                    val dx = (wx - hud.playerX) * mapScale
                    val dz = (wz - hud.playerZ) * mapScale
                    return Offset(center.x + dx, center.y + dz)
                }

                // Buildings
                for (b in WorldLayout.skyscrapers) {
                    val p = toMini(b.cx, b.cz)
                    if (hypot(p.x - center.x, p.y - center.y) < r * 1.3f) {
                        drawRect(
                            color = Color(0xFF42464D),
                            topLeft = Offset(p.x - b.halfW * mapScale, p.y - b.halfD * mapScale),
                            size = Size(b.halfW * 2f * mapScale, b.halfD * 2f * mapScale)
                        )
                    }
                }

                // Roads
                for (road in WorldLayout.roads) {
                    drawLine(
                        color = Color(0xFFDAD7CE),
                        start = toMini(road.x1, road.z1),
                        end = toMini(road.x2, road.z2),
                        strokeWidth = road.width * mapScale * 0.7f
                    )
                }

                // GPS Route
                if (gpsPath.size >= 2) {
                    val path = Path().apply {
                        val p0 = toMini(gpsPath[0].first, gpsPath[0].second)
                        moveTo(p0.x, p0.y)
                        for (i in 1 until gpsPath.size) {
                            val pt = toMini(gpsPath[i].first, gpsPath[i].second)
                            lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(path, RouteYellow, style = Stroke(width = 4f, cap = StrokeCap.Round))
                }

                // POI Dots clamped around minimap rim
                for (poi in WorldLayout.pois) {
                    val raw = toMini(poi.worldX, poi.worldZ)
                    val dx = raw.x - center.x
                    val dy = raw.y - center.y
                    val dist = hypot(dx, dy)
                    val maxR = r - 7f
                    val pos = if (dist > maxR && dist > 0.01f) {
                        Offset(center.x + dx / dist * maxR, center.y + dy / dist * maxR)
                    } else raw
                    drawCircle(color = poi.type.badgeColor, radius = 4.2f, center = pos)
                }

                // Player Arrow in Center
                val yaw = hud.playerYawRad
                val tip = Offset(center.x + sin(yaw) * 8f, center.y + cos(yaw) * 8f)
                val left = Offset(center.x - cos(yaw) * 5f - sin(yaw) * 5f, center.y + sin(yaw) * 5f - cos(yaw) * 5f)
                val right = Offset(center.x + cos(yaw) * 5f - sin(yaw) * 5f, center.y - sin(yaw) * 5f - cos(yaw) * 5f)
                val arrow = Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(left.x, left.y)
                    lineTo(right.x, right.y)
                    close()
                }
                drawPath(arrow, Color.White)
            }

            // North Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(ObsidianDark),
                contentAlignment = Alignment.Center
            ) {
                Text("N", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun VirtualJoystick(onJoystickChange: (Float, Float) -> Unit) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(Color(0x5522252D))
            .testTag("hud_joystick")
            .pointerInput(Unit) {
                val maxR = size.width * 0.36f
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pt = event.changes.firstOrNull()
                        if (pt != null && pt.pressed) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            var dx = pt.position.x - cx
                            var dy = pt.position.y - cy
                            val d = hypot(dx, dy)
                            if (d > maxR && d > 0.001f) {
                                dx = dx / d * maxR
                                dy = dy / d * maxR
                            }
                            knobX = dx
                            knobY = dy
                            onJoystickChange(dx / maxR, -dy / maxR)
                            pt.consume()
                        } else {
                            break
                        }
                    } while (event.changes.any { it.pressed })
                    knobX = 0f
                    knobY = 0f
                    onJoystickChange(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0x8814161C))
        )
    }
}

@Composable
private fun SteeringWheelControl(onSteerAxisChange: (Float) -> Unit) {
    var steer by remember { mutableFloatStateOf(0f) }
    Box(
        modifier = Modifier
            .size(118.dp)
            .clip(CircleShape)
            .background(Color(0x661A1D24))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pt = event.changes.firstOrNull()
                        if (pt != null && pt.pressed) {
                            val cx = size.width / 2f
                            steer = ((pt.position.x - cx) / cx).coerceIn(-1f, 1f)
                            onSteerAxisChange(steer)
                            pt.consume()
                        } else break
                    } while (event.changes.any { it.pressed })
                    steer = 0f
                    onSteerAxisChange(0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(86.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rad = size.width / 2f - 6f
            drawCircle(Color.White, radius = rad, center = c, style = Stroke(width = 10f))
            val ang = steer * 0.9f
            drawLine(
                Color.White,
                Offset(c.x - cos(ang) * rad, c.y - sin(ang) * rad),
                Offset(c.x + cos(ang) * rad, c.y + sin(ang) * rad),
                strokeWidth = 8f
            )
            drawLine(
                Color.White,
                c,
                Offset(c.x - sin(ang) * rad, c.y + cos(ang) * rad),
                strokeWidth = 8f
            )
        }
    }
}

@Composable
private fun HudCircleIconButton(
    icon: ImageVector,
    description: String,
    sizeDp: Int,
    alpha: Float,
    tint: Color = Color.White,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .size(sizeDp.dp)
            .alpha(alpha)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color(0x6E181B22)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size((sizeDp * 0.52f).dp))
        }
    }
}

@Composable
private fun HoldCircleButton(
    icon: ImageVector,
    description: String,
    sizeDp: Int,
    tint: Color = Color.White,
    tag: String,
    onTap: (() -> Unit)? = null,
    onHoldChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .size(sizeDp.dp)
            .testTag(tag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onHoldChange(true)
                    onTap?.invoke()
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                    onHoldChange(false)
                }
            },
        shape = CircleShape,
        color = Color(0x73181B22)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size((sizeDp * 0.52f).dp))
        }
    }
}

@Composable
private fun RadialWeaponWheel(
    equippedWeapon: WeaponType,
    onSelectWeapon: (WeaponType) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wheelOrder = listOf(
        WeaponType.PISTOL,
        WeaponType.RIFLE,
        WeaponType.RPG,
        WeaponType.SNIPER,
        WeaponType.FISTS,
        WeaponType.STICKY_BOMB,
        WeaponType.MINIGUN,
        WeaponType.GRENADE
    )

    Box(
        modifier = modifier
            .size(270.dp)
            .clip(CircleShape)
            .background(Color(0x9E14161C))
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val dx = down.position.x - cx
                    val dy = down.position.y - cy
                    if (hypot(dx, dy) < size.width * 0.16f) {
                        onDismiss()
                    } else {
                        // Angle clockwise starting from top (-PI/2)
                        var angle = atan2(dy, dx) + PI.toFloat() / 2f
                        if (angle < 0f) angle += 2f * PI.toFloat()
                        val slot = ((angle / (2f * PI.toFloat()) * 8f + 0.5f).toInt()) % 8
                        onSelectWeapon(wheelOrder[slot])
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rOuter = size.width * 0.48f
            val rInner = size.width * 0.19f
            drawCircle(Color(0x55FFFFFF), radius = rOuter, center = c, style = Stroke(width = 2f))
            drawCircle(Color(0x55FFFFFF), radius = rInner, center = c, style = Stroke(width = 2f))
            for (i in 0 until 8) {
                val a = (-PI / 2.0 + (i - 0.5) * (2.0 * PI / 8.0)).toFloat()
                drawLine(
                    Color(0x44FFFFFF),
                    Offset(c.x + cos(a) * rInner, c.y + sin(a) * rInner),
                    Offset(c.x + cos(a) * rOuter, c.y + sin(a) * rOuter),
                    strokeWidth = 2f
                )
            }
        }

        wheelOrder.forEachIndexed { idx, weapon ->
            val a = (-PI / 2.0 + idx * (2.0 * PI / 8.0)).toFloat()
            val radiusDp = 88f
            val ox = (cos(a) * radiusDp).dp
            val oy = (sin(a) * radiusDp).dp
            val selected = weapon == equippedWeapon
            Column(
                modifier = Modifier
                    .offset(x = ox, y = oy)
                    .clickable { onSelectWeapon(weapon) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = weaponIcon(weapon),
                    contentDescription = weapon.displayName,
                    tint = if (selected) GoldBright else Color.White,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = weapon.displayName,
                    fontSize = 9.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) GoldBright else Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

private fun weaponIcon(type: WeaponType): ImageVector = when (type) {
    WeaponType.FISTS -> Icons.Default.PanTool
    WeaponType.PISTOL -> Icons.Default.GpsFixed
    WeaponType.RIFLE -> Icons.Default.GpsFixed
    WeaponType.SNIPER -> Icons.Default.GpsFixed
    WeaponType.MINIGUN -> Icons.Default.LocalFireDepartment
    WeaponType.RPG -> Icons.Default.RocketLaunch
    WeaponType.GRENADE -> Icons.Default.LocalFireDepartment
    WeaponType.STICKY_BOMB -> Icons.Default.Bolt
}
