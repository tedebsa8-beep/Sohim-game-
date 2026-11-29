package com.example.game.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

enum class UiScreenMode {
    MAIN_MENU,
    PLAYING,
    WORLD_MAP,
    GUN_SHOP
}

enum class PhoneApp {
    HOME,
    VEHICLES,
    WEAPON,
    BANK,
    SETTINGS,
    CAMERA,
    INSTA,
    ORDER
}

enum class WeatherMode(val label: String) {
    DAY("Day"),
    CLOUD("Cloud"),
    NIGHT("Night")
}

enum class DriveControlMode(val label: String) {
    TOUCH("Touch"),
    STEERING("Steering")
}

enum class CameraDistanceMode(val label: String, val distance: Float, val height: Float) {
    NORMAL("Normal", 6.2f, 2.5f),
    FAR("Far", 9.0f, 3.6f),
    MORE_FAR("More far", 12.8f, 5.2f)
}

enum class ButtonVisibilityMode(val label: String, val alpha: Float) {
    FULL("Full", 1.0f),
    DIM("Dim", 0.42f),
    HIDDEN("Hidden", 0.08f)
}

enum class WeaponType(
    val displayName: String,
    val damage: Float,
    val fireRateMs: Long,
    val range: Float,
    val isExplosive: Boolean = false
) {
    FISTS("Fists", 20f, 380L, 2.8f),
    PISTOL("Pistol", 35f, 260L, 48f),
    RIFLE("Rifle", 28f, 110L, 70f),
    SNIPER("Sniper", 100f, 750L, 140f),
    MINIGUN("Minigun", 22f, 55L, 75f),
    RPG("RPG", 150f, 1100L, 120f, true),
    GRENADE("Grenade", 120f, 800L, 32f, true),
    STICKY_BOMB("Sticky Bomb", 140f, 600L, 28f, true)
}

data class WeaponSkin(
    val id: String,
    val weaponType: WeaponType,
    val name: String,
    val subtitle: String,
    val price: Int,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val barrelColorHex: Long,
    val dialogue: String,
    val unlockedByDefault: Boolean = false
)

enum class VehicleCategory(val label: String) {
    CARS("CARS"),
    BIKES("BIKES"),
    AIRCRAFT("AIRCRAFT")
}

enum class VehicleBodyStyle {
    F1_RACER,
    HYPERCAR,
    SUPERCAR,
    LUXURY_CONVERTIBLE,
    SUV_CONVOY,
    SPORT_BIKE,
    CRUISER_BIKE,
    HELICOPTER,
    PRIVATE_JET
}

data class VehicleSpec(
    val id: String,
    val name: String,
    val category: VehicleCategory,
    val style: VehicleBodyStyle,
    val primaryColor: Int,
    val secondaryColor: Int,
    val wheelColor: Int,
    val maxSpeedKmh: Float,
    val acceleration: Float,
    val handling: Float,
    val canFly: Boolean = false
)

enum class PoiType(val label: String, val badgeColor: Color) {
    HOUSE("House", Color(0xFF1E88E5)),
    TRAIN_STATION("Train Station", Color(0xFFD81B60)),
    AIRPORT("Airport", Color(0xFF8E24AA)),
    JUNGLE("Jungle", Color(0xFF2E7D32)),
    MILITARY_BASE("Military Base", Color(0xFFD32F2F)),
    POLICE_STATION("Police Station", Color(0xFFF9A825)),
    SHOWROOM("Showroom", Color(0xFF00ACC1)),
    SCHOOL("School", Color(0xFFEF6C00)),
    STADIUM("Stadium", Color(0xFF558B2F)),
    GUN_SHOP("Gun Shop", Color(0xFF222222))
}

data class PoiLocation(
    val type: PoiType,
    val worldX: Float,
    val worldZ: Float,
    val description: String
)

data class MissionSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetPoi: PoiType,
    val rewardCash: Long,
    val timeLimitSec: Int
)

data class InstaPost(
    val id: String,
    val handle: String,
    val location: String,
    val caption: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val photoBitmap: Bitmap? = null,
    val accentColor: Long = 0xFFD4AF37
)

object GameCatalog {

    val vehicles: List<VehicleSpec> = listOf(
        // 16 Cars (matching Image 19!)
        VehicleSpec("f1_red", "Sheru F1-R", VehicleCategory.CARS, VehicleBodyStyle.F1_RACER, 0xFFC62828.toInt(), 0xFF1A1A1A.toInt(), 0xFF212121.toInt(), 380f, 34f, 3.0f),
        VehicleSpec("sian_red", "Lambo Sian", VehicleCategory.CARS, VehicleBodyStyle.SUPERCAR, 0xFF9E1B1B.toInt(), 0xFF1C1C1C.toInt(), 0xFFD4AF37.toInt(), 360f, 30f, 2.7f),
        VehicleSpec("chiron_royal", "Chiron Royal", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFFF5F5F5.toInt(), 0xFF14243E.toInt(), 0xFFD4AF37.toInt(), 420f, 32f, 2.6f),
        VehicleSpec("jesko_obsidian", "Jesko Obsidian", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFF1D2026.toInt(), 0xFF3A3F4A.toInt(), 0xFF222222.toInt(), 410f, 31f, 2.7f),
        VehicleSpec("jesko_pearl", "Jesko Pearl", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFFF2F2F2.toInt(), 0xFF76FF03.toInt(), 0xFF1A1A1A.toInt(), 405f, 31f, 2.7f),
        VehicleSpec("laferrari", "LaFerrari Rosso", VehicleCategory.CARS, VehicleBodyStyle.SUPERCAR, 0xFFE53935.toInt(), 0xFF111111.toInt(), 0xFF212121.toInt(), 370f, 29f, 2.8f),
        VehicleSpec("agera_crimson", "Agera RS", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFF880E2F.toInt(), 0xFF111111.toInt(), 0xFFD4AF37.toInt(), 400f, 30f, 2.6f),
        VehicleSpec("terzo_white", "Terzo Bianco", VehicleCategory.CARS, VehicleBodyStyle.SUPERCAR, 0xFFECEFF1.toInt(), 0xFF263238.toInt(), 0xFFCFD8DC.toInt(), 375f, 29f, 2.8f),
        VehicleSpec("rolls_dawn", "Royal Dawn", VehicleCategory.CARS, VehicleBodyStyle.LUXURY_CONVERTIBLE, 0xFFFDFBF7.toInt(), 0xFFD4AF37.toInt(), 0xFFD4AF37.toInt(), 290f, 22f, 2.3f),
        VehicleSpec("sf90_scarlet", "SF90 Stradale", VehicleCategory.CARS, VehicleBodyStyle.SUPERCAR, 0xFFD32F2F.toInt(), 0xFF212121.toInt(), 0xFF212121.toInt(), 355f, 28f, 2.7f),
        VehicleSpec("aventador_flame", "Aventador SVJ", VehicleCategory.CARS, VehicleBodyStyle.SUPERCAR, 0xFFFF3D00.toInt(), 0xFF1A1A1A.toInt(), 0xFF1A1A1A.toInt(), 365f, 29f, 2.6f),
        VehicleSpec("mclaren_720", "720S Spider", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFFD81B60.toInt(), 0xFF1E1E1E.toInt(), 0xFF212121.toInt(), 360f, 28f, 2.8f),
        VehicleSpec("chiron_azure", "Chiron Azure", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFF1565C0.toInt(), 0xFF0D1B2A.toInt(), 0xFFD4AF37.toInt(), 415f, 32f, 2.6f),
        VehicleSpec("g_wagon_vip", "Sheru G-VIP", VehicleCategory.CARS, VehicleBodyStyle.SUV_CONVOY, 0xFF1C1F26.toInt(), 0xFFD4AF37.toInt(), 0xFFD4AF37.toInt(), 270f, 21f, 2.2f),
        VehicleSpec("gold_phantom", "Gold Phantom", VehicleCategory.CARS, VehicleBodyStyle.LUXURY_CONVERTIBLE, 0xFFD4AF37.toInt(), 0xFF1B1914.toInt(), 0xFFFFD54F.toInt(), 310f, 24f, 2.4f),
        VehicleSpec("aero_hyper", "Aero X-999", VehicleCategory.CARS, VehicleBodyStyle.HYPERCAR, 0xFF263238.toInt(), 0xFF00E5FF.toInt(), 0xFFD4AF37.toInt(), 450f, 36f, 2.9f, canFly = true),

        // Bikes
        VehicleSpec("ducati_gold", "Sheru Superbike", VehicleCategory.BIKES, VehicleBodyStyle.SPORT_BIKE, 0xFFE65100.toInt(), 0xFF1A1A1A.toInt(), 0xFF212121.toInt(), 320f, 32f, 3.2f),
        VehicleSpec("hayabusa_white", "White Falcon", VehicleCategory.BIKES, VehicleBodyStyle.SPORT_BIKE, 0xFFF5F5F5.toInt(), 0xFFD4AF37.toInt(), 0xFFD4AF37.toInt(), 340f, 33f, 3.1f),
        VehicleSpec("ninja_neon", "Ninja ZX-R", VehicleCategory.BIKES, VehicleBodyStyle.SPORT_BIKE, 0xFF2E7D32.toInt(), 0xFF111111.toInt(), 0xFF111111.toInt(), 330f, 32f, 3.2f),
        VehicleSpec("royal_cruiser", "Royal Cruiser", VehicleCategory.BIKES, VehicleBodyStyle.CRUISER_BIKE, 0xFF212121.toInt(), 0xFFD4AF37.toInt(), 0xFFD4AF37.toInt(), 240f, 22f, 2.6f),

        // Aircraft
        VehicleSpec("heli_gold", "Sheru Chopper", VehicleCategory.AIRCRAFT, VehicleBodyStyle.HELICOPTER, 0xFFD4AF37.toInt(), 0xFF151820.toInt(), 0xFF151820.toInt(), 320f, 26f, 2.5f, canFly = true),
        VehicleSpec("heli_stealth", "Black Hawk", VehicleCategory.AIRCRAFT, VehicleBodyStyle.HELICOPTER, 0xFF1E222A.toInt(), 0xFF455A64.toInt(), 0xFF111111.toInt(), 340f, 28f, 2.6f, canFly = true),
        VehicleSpec("jet_royal", "Royal Air-1", VehicleCategory.AIRCRAFT, VehicleBodyStyle.PRIVATE_JET, 0xFFFAFAFA.toInt(), 0xFFD4AF37.toInt(), 0xFF212121.toInt(), 520f, 38f, 2.4f, canFly = true),
        VehicleSpec("fighter_crimson", "Sky Viper Jet", VehicleCategory.AIRCRAFT, VehicleBodyStyle.PRIVATE_JET, 0xFF37474F.toInt(), 0xFFD32F2F.toInt(), 0xFF212121.toInt(), 620f, 44f, 2.9f, canFly = true)
    )

    val weaponSkins: List<WeaponSkin> = listOf(
        WeaponSkin("pistol_gold", WeaponType.PISTOL, "Royal Gold Pistol", "STANDARD GOLD LOOK", 0, 0xFFD4AF37, 0xFF1E1E1E, 0xFFB8860B, "Sheru Bhai, this solid gold piece is complimentary!", true),
        WeaponSkin("pistol_obsidian", WeaponType.PISTOL, "Shadow 9mm", "SPECIAL PISTOL LOOK", 15000, 0xFF232730, 0xFFD4AF37, 0xFF12141A, "Clean, silent, and sharp—only 15k for the boss.", false),
        WeaponSkin("rifle_gold", WeaponType.RIFLE, "Gold M416", "STANDARD GOLD LOOK", 0, 0xFFD4AF37, 0xFF212121, 0xFF9E7B1E, "Your standard royal M416 is always ready.", true),
        WeaponSkin("rifle_jungle", WeaponType.RIFLE, "Jungle Rifle", "SPECIAL RIFLE LOOK", 45000, 0xFF1F4E46, 0xFFEDEAE2, 0xFFD4AF37, "Jungle camo with a solid gold mag—built for Sheru City!", false),
        WeaponSkin("sniper_gold", WeaponType.SNIPER, "Gold AWM", "STANDARD GOLD LOOK", 0, 0xFFD4AF37, 0xFF1B1B1B, 0xFF444444, "Long-range precision, royal finish.", true),
        WeaponSkin("sniper_crimson", WeaponType.SNIPER, "Crimson Eagle", "SPECIAL SNIPER LOOK", 60000, 0xFF8B1A1A, 0xFFE8C55B, 0xFF1A1A1A, "One shot across the whole island, Bhai!", false),
        WeaponSkin("minigun_gold", WeaponType.MINIGUN, "Gold Minigun", "STANDARD GOLD LOOK", 0, 0xFFD4AF37, 0xFF222222, 0xFFB8860B, "Heavy firepower on demand.", true),
        WeaponSkin("minigun_fire", WeaponType.MINIGUN, "Fire Minigun", "SPECIAL MINIGUN LOOK", 85000, 0xFFD84315, 0xFFB0BEC5, 0xFFFFAB00, "Molten barrels! Nothing in the city survives this!", false),
        WeaponSkin("rpg_gold", WeaponType.RPG, "Royal RPG-7", "SPECIAL RPG LOOK", 50000, 0xFF2E5C38, 0xFFD4AF37, 0xFF3E2723, "Explosive luxury—cleared for boss use.", false),
        WeaponSkin("grenade_gold", WeaponType.GRENADE, "Gold Frag", "STANDARD GOLD LOOK", 0, 0xFFD4AF37, 0xFF1A1A1A, 0xFFD4AF37, "Toss it and watch the fireworks!", true),
        WeaponSkin("c4_diamond", WeaponType.STICKY_BOMB, "Diamond C4", "SPECIAL BOMB LOOK", 35000, 0xFF263238, 0xFF00E5FF, 0xFFD4AF37, "Sticks anywhere, shines everywhere.", false)
    )

    val missions: List<MissionSpec> = listOf(
        MissionSpec("m_gunshop", "Armory Run", "Race to the Gun Shop and inspect the collection", PoiType.GUN_SHOP, 50000, 90),
        MissionSpec("m_airport", "Skyline Sprint", "Reach the Airport runway before the jet departs", PoiType.AIRPORT, 120000, 110),
        MissionSpec("m_showroom", "VIP Delivery", "Arrive at the Luxury Showroom in style", PoiType.SHOWROOM, 75000, 75),
        MissionSpec("m_stadium", "Stadium Tour", "Make an entrance at Sheru Stadium", PoiType.STADIUM, 85000, 90),
        MissionSpec("m_military", "Base Recon", "Infiltrate the Military Base perimeter", PoiType.MILITARY_BASE, 150000, 120)
    )

    val defaultInstaPosts: List<InstaPost> = listOf(
        InstaPost(
            id = "p1",
            handle = "sherubhai",
            location = "Sheru City",
            caption = "Stopped by the Gun Shop for the new Fire Minigun. Who wants a ride? 🦁✨",
            likes = 94820,
            accentColor = 0xFFD4AF37
        ),
        InstaPost(
            id = "p2",
            handle = "chhotu_sheru",
            location = "Royal Mansion",
            caption = "Chilling by the pool with the F1 parked in the living room 😎🏎️",
            likes = 51204,
            accentColor = 0xFF29B6F6
        ),
        InstaPost(
            id = "p3",
            handle = "sherubhai",
            location = "Sheru Airport",
            caption = "999 Km/h down the runway. Duniya ka sabse ameer!",
            likes = 128400,
            accentColor = 0xFFAB47BC
        )
    )
}
