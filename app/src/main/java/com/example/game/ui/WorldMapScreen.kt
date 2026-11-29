package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.engine.HudSnapshot
import com.example.game.model.PoiLocation
import com.example.game.model.PoiType
import com.example.game.world.WorldLayout
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.RouteYellow
import kotlin.math.roundToInt

@Composable
fun WorldMapScreen(
    hud: HudSnapshot,
    gpsPath: List<Pair<Float, Float>>,
    onSelectPoi: (PoiLocation) -> Unit,
    onTapMapCoordinate: (Float, Float) -> Unit,
    onRemoveMarker: () -> Unit,
    onFastTravel: (PoiLocation) -> Unit,
    onClose: () -> Unit
) {
    var zoom by remember { mutableFloatStateOf(1.15f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var mapPixelSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF8CD1F2)) // Ocean blue matching screenshot
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Interactive Map Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { mapPixelSize = it }
                .pointerInput(zoom) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        panX = (panX + dragAmount.x).coerceIn(-380f * zoom, 380f * zoom)
                        panY = (panY + dragAmount.y).coerceIn(-380f * zoom, 380f * zoom)
                    }
                }
                .pointerInput(zoom, mapPixelSize) {
                    detectTapGestures { offset ->
                        if (mapPixelSize.width > 0 && mapPixelSize.height > 0) {
                            val cx = mapPixelSize.width / 2f + panX
                            val cy = mapPixelSize.height / 2f + panY
                            val scale = (minOf(mapPixelSize.width, mapPixelSize.height) / 680f) * zoom
                            val wx = (offset.x - cx) / scale
                            val wz = (offset.y - cy) / scale
                            onTapMapCoordinate(
                                wx.coerceIn(-260f, 260f),
                                wz.coerceIn(-290f, 290f)
                            )
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f + panX
                val cy = size.height / 2f + panY
                val scale = (minOf(size.width, size.height) / 680f) * zoom

                fun toPx(wx: Float, wz: Float) = Offset(cx + wx * scale, cy + wz * scale)

                // Sandy Island Coastline
                drawOval(
                    color = Color(0xFFEEE8BC),
                    topLeft = toPx(-298f, -326f),
                    size = Size(596f * scale, 652f * scale)
                )
                // Dark Charcoal Island Body
                drawOval(
                    color = Color(0xFF2E3033),
                    topLeft = toPx(-272f, -300f),
                    size = Size(544f * scale, 600f * scale)
                )
                // North Lake
                drawOval(
                    color = Color(0xFF8CD1F2),
                    topLeft = toPx(-19f, -216f),
                    size = Size(68f * scale, 68f * scale)
                )
                // City Paved Block Background
                drawRect(
                    color = Color(0xFF63686E),
                    topLeft = toPx(5f, -145f),
                    size = Size(215f * scale, 280f * scale)
                )
                // Roads
                for (r in WorldLayout.roads) {
                    drawLine(
                        color = if (r.isRunway) Color(0xFF888D94) else Color(0xFF9EA3AA),
                        start = toPx(r.x1, r.z1),
                        end = toPx(r.x2, r.z2),
                        strokeWidth = r.width * scale * 0.72f,
                        cap = StrokeCap.Round
                    )
                }

                // Yellow GPS Route Path
                if (gpsPath.size >= 2) {
                    val path = Path().apply {
                        val p0 = toPx(gpsPath[0].first, gpsPath[0].second)
                        moveTo(p0.x, p0.y)
                        for (i in 1 until gpsPath.size) {
                            val pt = toPx(gpsPath[i].first, gpsPath[i].second)
                            lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = RouteYellow,
                        style = Stroke(width = 7f * zoom, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                // Player Arrow
                val playerPx = toPx(hud.playerX, hud.playerZ)
                drawCircle(color = Color.White, radius = 9f, center = playerPx)
                drawCircle(color = Color(0xFF1E88E5), radius = 6f, center = playerPx)

                // Red Waypoint Pin
                val mx = hud.markerX
                val mz = hud.markerZ
                if (mx != null && mz != null) {
                    val mPx = toPx(mx, mz)
                    drawCircle(color = Color.White, radius = 11f, center = mPx)
                    drawCircle(color = Color(0xFFE53935), radius = 8f, center = mPx)
                }
            }

            // POI Icons overlaid on map
            if (mapPixelSize.width > 0) {
                val cx = mapPixelSize.width / 2f + panX
                val cy = mapPixelSize.height / 2f + panY
                val scale = (minOf(mapPixelSize.width, mapPixelSize.height) / 680f) * zoom
                WorldLayout.pois.forEach { poi ->
                    val px = cx + poi.worldX * scale
                    val py = cy + poi.worldZ * scale
                    Surface(
                        modifier = Modifier
                            .offset { IntOffset((px - 18f).roundToInt(), (py - 18f).roundToInt()) }
                            .size(28.dp)
                            .clickable { onSelectPoi(poi) },
                        shape = RoundedCornerShape(6.dp),
                        color = poi.type.badgeColor,
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = poiIcon(poi.type),
                                contentDescription = poi.type.label,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Left POI List (House, Train Station, Airport, Jungle, Military Base, Police Station, Showroom, School, Stadium, Gun Shop)
        LazyColumn(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp)
                .width(176.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items(WorldLayout.pois) { poi ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("poi_${poi.type.name.lowercase()}")
                        .clickable { onSelectPoi(poi) },
                    color = Color(0xE04E6673),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(poi.type.badgeColor, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = poiIcon(poi.type),
                                contentDescription = poi.type.label,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = poi.type.label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Top-Right Close Button
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .size(48.dp)
                .testTag("close_map_button")
                .clickable(onClick = onClose),
            shape = CircleShape,
            color = Color(0xFF3E454C)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Close, contentDescription = "Close Map", tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }

        // Right-side Zoom Slider
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Zoom", style = MaterialTheme.typography.labelSmall, color = ObsidianDark, fontWeight = FontWeight.Bold)
            Slider(
                value = zoom,
                onValueChange = { zoom = it },
                valueRange = 0.75f..2.6f,
                modifier = Modifier.width(120.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color(0xFF3A4D56)
                )
            )
        }

        // Bottom-Right: Fast Travel + Remove Marker
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val matchedPoi = remember(hud.markerX, hud.markerZ) {
                val mx = hud.markerX
                val mz = hud.markerZ
                if (mx != null && mz != null) {
                    WorldLayout.pois.minByOrNull { kotlin.math.hypot(it.worldX - mx, it.worldZ - mz) }
                } else null
            }
            if (matchedPoi != null) {
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fast_travel_button")
                        .clickable { onFastTravel(matchedPoi) },
                    shape = RoundedCornerShape(6.dp),
                    color = GoldPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = "Fast Travel", tint = ObsidianDark, modifier = Modifier.size(18.dp))
                        Text("Fast Travel (${matchedPoi.type.label})", color = ObsidianDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .testTag("remove_marker_button")
                    .clickable(onClick = onRemoveMarker),
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF56636A)
            ) {
                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.remove_marker), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

fun poiIcon(type: PoiType): ImageVector = when (type) {
    PoiType.HOUSE -> Icons.Default.Home
    PoiType.TRAIN_STATION -> Icons.Default.Train
    PoiType.AIRPORT -> Icons.Default.Flight
    PoiType.JUNGLE -> Icons.Default.Forest
    PoiType.MILITARY_BASE -> Icons.Default.MilitaryTech
    PoiType.POLICE_STATION -> Icons.Default.LocalPolice
    PoiType.SHOWROOM -> Icons.Default.DirectionsCar
    PoiType.SCHOOL -> Icons.Default.School
    PoiType.STADIUM -> Icons.Default.SportsSoccer
    PoiType.GUN_SHOP -> Icons.Default.Storefront
}
