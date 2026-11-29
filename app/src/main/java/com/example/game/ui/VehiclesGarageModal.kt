package com.example.game.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.VehicleBodyStyle
import com.example.game.model.VehicleCategory
import com.example.game.model.VehicleSpec
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted

@Composable
fun VehiclesGarageModal(
    selectedCategory: VehicleCategory,
    goldCarsMode: Boolean,
    onSelectCategory: (VehicleCategory) -> Unit,
    onToggleGoldCars: () -> Unit,
    onSelectVehicle: (VehicleSpec) -> Unit,
    onClose: () -> Unit
) {
    val filtered = GameCatalog.vehicles.filter { it.category == selectedCategory }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .fillMaxHeight(0.86f)
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(18.dp),
            color = CreamSurface,
            border = BorderStroke(2.dp, GoldPrimary),
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(R.drawable.ic_sheru_emblem_1795955878736),
                            contentDescription = "Sheru Crest",
                            modifier = Modifier.size(38.dp).clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.vehicles_title),
                                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold),
                                color = TextDark
                            )
                            Text(
                                text = stringResource(R.string.vehicles_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        // GOLD CARS toggle
                        Surface(
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("gold_cars_toggle")
                                .clickable(onClick = onToggleGoldCars),
                            shape = RoundedCornerShape(10.dp),
                            color = if (goldCarsMode) GoldPrimary else Color.White,
                            border = BorderStroke(1.2.dp, GoldPrimary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (goldCarsMode) Color.White else GoldBright.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (goldCarsMode) {
                                        Box(Modifier.size(9.dp).clip(CircleShape).background(GoldDark))
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.gold_cars),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextDark
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("vehicles_close_button")
                                .clickable(onClick = onClose),
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Close Garage", tint = TextDark)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Body: Left Category Tabs + Right Vehicle Grid
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Category Tabs
                    Column(
                        modifier = Modifier.width(122.dp).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VehicleCategory.entries.forEach { cat ->
                            val selected = cat == selectedCategory
                            val icon = when (cat) {
                                VehicleCategory.CARS -> Icons.Default.DirectionsCar
                                VehicleCategory.BIKES -> Icons.Default.TwoWheeler
                                VehicleCategory.AIRCRAFT -> Icons.Default.Flight
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("garage_tab_${cat.name.lowercase()}")
                                    .clickable { onSelectCategory(cat) },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (selected) Brush.verticalGradient(listOf(GoldBright, GoldDark))
                                            else Brush.verticalGradient(listOf(Color.White, CreamCard))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = cat.label,
                                            tint = if (selected) TextDark else GoldDark,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) TextDark else GoldDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right Grid
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${filtered.size} ${selectedCategory.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldDark
                            )
                            Text(
                                text = "Tap a vehicle: it comes right next to Sheru Bhai",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filtered, key = { it.id }) { spec ->
                                VehicleThumbnailCard(
                                    spec = spec,
                                    goldOverride = goldCarsMode,
                                    onClick = { onSelectVehicle(spec) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleThumbnailCard(
    spec: VehicleSpec,
    goldOverride: Boolean,
    onClick: () -> Unit
) {
    val bodyColor = Color(if (goldOverride) 0xFFD4AF37.toInt() else spec.primaryColor)
    val accentColor = Color(if (goldOverride) 0xFF1B1914.toInt() else spec.secondaryColor)
    val rimColor = Color(if (goldOverride) 0xFFFFE082.toInt() else spec.wheelColor)

    Surface(
        modifier = Modifier
            .height(92.dp)
            .testTag("vehicle_card_${spec.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF4F555E), Color(0xFF7B8189), Color(0xFF3E424A)))
                )
        ) {
            // Custom 3/4 Studio Vehicle Silhouette
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val w = size.width
                val h = size.height
                // Floor reflection shadow
                drawOval(
                    color = Color(0x55000000),
                    topLeft = Offset(w * 0.10f, h * 0.68f),
                    size = Size(w * 0.80f, h * 0.16f)
                )
                when (spec.style) {
                    VehicleBodyStyle.SPORT_BIKE, VehicleBodyStyle.CRUISER_BIKE -> {
                        drawCircle(Color(0xFF181818), radius = h * 0.18f, center = Offset(w * 0.28f, h * 0.64f))
                        drawCircle(rimColor, radius = h * 0.10f, center = Offset(w * 0.28f, h * 0.64f))
                        drawCircle(Color(0xFF181818), radius = h * 0.18f, center = Offset(w * 0.72f, h * 0.64f))
                        drawCircle(rimColor, radius = h * 0.10f, center = Offset(w * 0.72f, h * 0.64f))
                        val p = Path().apply {
                            moveTo(w * 0.22f, h * 0.48f)
                            lineTo(w * 0.56f, h * 0.36f)
                            lineTo(w * 0.74f, h * 0.52f)
                            lineTo(w * 0.45f, h * 0.60f)
                            close()
                        }
                        drawPath(p, bodyColor)
                    }
                    VehicleBodyStyle.HELICOPTER -> {
                        drawLine(Color.Black, Offset(w * 0.25f, h * 0.74f), Offset(w * 0.75f, h * 0.74f), strokeWidth = 4f)
                        drawLine(Color.LightGray, Offset(w * 0.12f, h * 0.22f), Offset(w * 0.88f, h * 0.22f), strokeWidth = 4f)
                        drawOval(bodyColor, topLeft = Offset(w * 0.30f, h * 0.32f), size = Size(w * 0.46f, h * 0.34f))
                        drawRect(accentColor, topLeft = Offset(w * 0.12f, h * 0.42f), size = Size(w * 0.22f, h * 0.08f))
                    }
                    VehicleBodyStyle.PRIVATE_JET -> {
                        val wing = Path().apply {
                            moveTo(w * 0.35f, h * 0.48f)
                            lineTo(w * 0.14f, h * 0.66f)
                            lineTo(w * 0.65f, h * 0.54f)
                            close()
                        }
                        drawPath(wing, accentColor)
                        drawRoundRect(bodyColor, topLeft = Offset(w * 0.18f, h * 0.38f), size = Size(w * 0.66f, h * 0.18f), cornerRadius = CornerRadius(24f, 24f))
                    }
                    else -> {
                        // Supercar / F1 / Hypercar side-3/4 profile
                        val body = Path().apply {
                            moveTo(w * 0.10f, h * 0.62f)
                            lineTo(w * 0.15f, h * 0.42f)
                            lineTo(w * 0.36f, h * 0.28f)
                            lineTo(w * 0.64f, h * 0.28f)
                            lineTo(w * 0.88f, h * 0.46f)
                            lineTo(w * 0.90f, h * 0.62f)
                            close()
                        }
                        drawPath(body, bodyColor)
                        // Cabin glass
                        val glass = Path().apply {
                            moveTo(w * 0.34f, h * 0.42f)
                            lineTo(w * 0.41f, h * 0.31f)
                            lineTo(w * 0.62f, h * 0.31f)
                            lineTo(w * 0.72f, h * 0.43f)
                            close()
                        }
                        drawPath(glass, accentColor)
                        // Wheels
                        drawCircle(Color(0xFF141414), radius = h * 0.14f, center = Offset(w * 0.27f, h * 0.64f))
                        drawCircle(rimColor, radius = h * 0.08f, center = Offset(w * 0.27f, h * 0.64f))
                        drawCircle(Color(0xFF141414), radius = h * 0.14f, center = Offset(w * 0.75f, h * 0.64f))
                        drawCircle(rimColor, radius = h * 0.08f, center = Offset(w * 0.75f, h * 0.64f))
                    }
                }
            }
            Text(
                text = spec.name,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }
    }
}
