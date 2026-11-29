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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.WeaponSkin
import com.example.game.model.WeaponType
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.TextLight
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GunShopOverlay(
    skin: WeaponSkin,
    skinIndex: Int,
    equippedSkinForType: WeaponSkin?,
    isOwned: Boolean,
    cashDollars: Long,
    foxDialogue: String?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onAskPrice: () -> Unit,
    onBuyOrEquip: () -> Unit,
    onBackToGold: () -> Unit,
    onClose: () -> Unit
) {
    val isEquipped = equippedSkinForType?.id == skin.id
    val priceFormatted = NumberFormat.getNumberInstance(Locale.US).format(skin.price)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Top-Left Close Button
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(48.dp)
                .testTag("gunshop_close_button")
                .clickable(onClick = onClose),
            shape = CircleShape,
            color = Color(0xCC121419),
            border = BorderStroke(1.5.dp, GoldPrimary)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Close, contentDescription = "Close Gun Shop", tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }

        // Top-Right Title & Cash Pill
        Column(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xCC121419),
                border = BorderStroke(1.2.dp, GoldPrimary)
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                    Text(
                        text = stringResource(R.string.gun_shop),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = GoldBright
                    )
                    Text(
                        text = stringResource(R.string.gun_shop_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xCC121419),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "Cash: $${NumberFormat.getNumberInstance(Locale.US).format(cashDollars)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        // Fox Shopkeeper Speech Bubble when Ask Price is tapped
        if (foxDialogue != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xE6151820),
                border = BorderStroke(1.dp, GoldBright)
            ) {
                Text(
                    text = foxDialogue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextLight,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }

        // Left Arrow: Pichhla
        Column(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .testTag("gunshop_prev_button")
                    .clickable(onClick = onPrev),
                shape = CircleShape,
                color = Color(0xCC121419),
                border = BorderStroke(1.5.dp, GoldPrimary)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Weapon", tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }
            Text(stringResource(R.string.pichhla), style = MaterialTheme.typography.labelSmall, color = Color.White)
        }

        // Right Arrow: Agla
        Column(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .testTag("gunshop_next_button")
                    .clickable(onClick = onNext),
                shape = CircleShape,
                color = Color(0xCC121419),
                border = BorderStroke(1.5.dp, GoldPrimary)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Weapon", tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }
            Text(stringResource(R.string.agla), style = MaterialTheme.typography.labelSmall, color = Color.White)
        }

        // Bottom Gold-Framed Info Panel
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xDE101217),
            border = BorderStroke(1.3.dp, GoldPrimary)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Name, Subtitle, Pagination dots
                Column(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = skin.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = skin.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        val sameTypeSkins = GameCatalog.weaponSkins.filter { it.weaponType == skin.weaponType }
                        sameTypeSkins.forEach { s ->
                            Box(
                                modifier = Modifier
                                    .size(if (s.id == skin.id) 7.dp else 5.dp)
                                    .background(
                                        if (s.id == skin.id) GoldBright else Color.Gray.copy(alpha = 0.5f),
                                        CircleShape
                                    )
                            )
                        }
                    }
                }

                // Middle: Current Weapon & Price + Ask Price
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "YOUR ${skin.weaponType.displayName.uppercase()} NOW",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPrimary
                    )
                    Text(
                        text = equippedSkinForType?.name ?: "Standard Gold",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column {
                            Text("PRICE", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                            Text(
                                text = if (isOwned) "$ ••,•••" else "$ $priceFormatted",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("gunshop_ask_price_button")
                                .clickable(onClick = onAskPrice),
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF1D2029),
                            border = BorderStroke(1.dp, GoldPrimary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Ask Price", tint = GoldBright, modifier = Modifier.size(15.dp))
                                Text(stringResource(R.string.ask_price), style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }

                // Right: YOURS / BUY & Back to Gold
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .height(44.dp)
                            .width(114.dp)
                            .testTag("gunshop_buy_button")
                            .clickable(onClick = onBuyOrEquip),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isEquipped) Color(0xFF28261E) else GoldPrimary,
                        border = BorderStroke(1.2.dp, GoldBright)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isOwned) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Owned",
                                    tint = if (isEquipped) GoldBright else ObsidianDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isEquipped) stringResource(R.string.yours) else "EQUIP",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isEquipped) GoldBright else ObsidianDark
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.buy),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ObsidianDark
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.back_to_gold),
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                        color = GoldBright,
                        modifier = Modifier
                            .clickable(onClick = onBackToGold)
                            .padding(2.dp)
                    )
                }
            }
        }
    }
}
