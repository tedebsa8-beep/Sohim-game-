package com.example.game

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.SoundEngine
import com.example.game.engine.GameSimulation
import com.example.game.engine.HudSnapshot
import com.example.game.model.ButtonVisibilityMode
import com.example.game.model.CameraDistanceMode
import com.example.game.model.DriveControlMode
import com.example.game.model.GameCatalog
import com.example.game.model.InstaPost
import com.example.game.model.MissionSpec
import com.example.game.model.PhoneApp
import com.example.game.model.PoiLocation
import com.example.game.model.UiScreenMode
import com.example.game.model.VehicleCategory
import com.example.game.model.VehicleSpec
import com.example.game.model.WeaponSkin
import com.example.game.model.WeaponType
import com.example.game.model.WeatherMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class MainMenuDialog {
    NONE,
    SETTINGS,
    WHATS_NEW,
    GUIDE,
    RATE_US
}

class SheruGameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("sheru_bhai_prefs", Context.MODE_PRIVATE)
    val soundEngine = SoundEngine()
    val simulation = GameSimulation(soundEngine)

    private val _hud = MutableStateFlow(simulation.buildSnapshot())
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    private val _screenMode = MutableStateFlow(UiScreenMode.MAIN_MENU)
    val screenMode: StateFlow<UiScreenMode> = _screenMode.asStateFlow()

    private val _menuDialog = MutableStateFlow(MainMenuDialog.NONE)
    val menuDialog: StateFlow<MainMenuDialog> = _menuDialog.asStateFlow()

    private val _isPhoneOpen = MutableStateFlow(false)
    val isPhoneOpen: StateFlow<Boolean> = _isPhoneOpen.asStateFlow()

    private val _phoneApp = MutableStateFlow(PhoneApp.HOME)
    val phoneApp: StateFlow<PhoneApp> = _phoneApp.asStateFlow()

    private val _showVehiclesModal = MutableStateFlow(false)
    val showVehiclesModal: StateFlow<Boolean> = _showVehiclesModal.asStateFlow()

    private val _vehicleCategory = MutableStateFlow(VehicleCategory.CARS)
    val vehicleCategory: StateFlow<VehicleCategory> = _vehicleCategory.asStateFlow()

    private val _goldCarsMode = MutableStateFlow(false)
    val goldCarsMode: StateFlow<Boolean> = _goldCarsMode.asStateFlow()

    private val _weatherMode = MutableStateFlow(WeatherMode.DAY)
    val weatherMode: StateFlow<WeatherMode> = _weatherMode.asStateFlow()

    private val _driveControlMode = MutableStateFlow(DriveControlMode.TOUCH)
    val driveControlMode: StateFlow<DriveControlMode> = _driveControlMode.asStateFlow()

    private val _cameraDistanceMode = MutableStateFlow(CameraDistanceMode.NORMAL)
    val cameraDistanceMode: StateFlow<CameraDistanceMode> = _cameraDistanceMode.asStateFlow()

    private val _buttonVisibilityMode = MutableStateFlow(ButtonVisibilityMode.FULL)
    val buttonVisibilityMode: StateFlow<ButtonVisibilityMode> = _buttonVisibilityMode.asStateFlow()

    private val _equippedWeapon = MutableStateFlow(WeaponType.FISTS)
    val equippedWeapon: StateFlow<WeaponType> = _equippedWeapon.asStateFlow()

    private val _weaponWheelOpen = MutableStateFlow(false)
    val weaponWheelOpen: StateFlow<Boolean> = _weaponWheelOpen.asStateFlow()

    private val _musicPlaying = MutableStateFlow(false)
    val musicPlaying: StateFlow<Boolean> = _musicPlaying.asStateFlow()

    private val _ownedSkinIds = MutableStateFlow(
        GameCatalog.weaponSkins.filter { it.unlockedByDefault }.map { it.id }.toSet() +
            (prefs.getStringSet("owned_skins", emptySet()) ?: emptySet())
    )
    val ownedSkinIds: StateFlow<Set<String>> = _ownedSkinIds.asStateFlow()

    private val _activeSkins = MutableStateFlow(
        GameCatalog.weaponSkins.filter { it.unlockedByDefault }.associateBy { it.weaponType }
    )
    val activeSkins: StateFlow<Map<WeaponType, WeaponSkin>> = _activeSkins.asStateFlow()

    private val _gunShopIndex = MutableStateFlow(3) // Start highlighting Jungle Rifle just like screenshot!
    val gunShopIndex: StateFlow<Int> = _gunShopIndex.asStateFlow()

    private val _foxDialogue = MutableStateFlow<String?>(null)
    val foxDialogue: StateFlow<String?> = _foxDialogue.asStateFlow()

    private val _selfieBitmap = MutableStateFlow<Bitmap?>(null)
    val selfieBitmap: StateFlow<Bitmap?> = _selfieBitmap.asStateFlow()

    private val _cameraFilter = MutableStateFlow("No filter")
    val cameraFilter: StateFlow<String> = _cameraFilter.asStateFlow()

    private val _instaPosts = MutableStateFlow(GameCatalog.defaultInstaPosts)
    val instaPosts: StateFlow<List<InstaPost>> = _instaPosts.asStateFlow()

    init {
        val savedCash = prefs.getLong("cash_dollars", 250000L)
        simulation.cashDollars = savedCash
        simulation.onGunShopTriggered = {
            openGunShop()
        }
        simulation.onMissionCompleted = {
            prefs.edit().putLong("cash_dollars", simulation.cashDollars).apply()
        }
    }

    fun updateHudSnapshot(snap: HudSnapshot) {
        _hud.value = snap
    }

    fun updateSelfieBitmap(bmp: Bitmap) {
        _selfieBitmap.value = bmp
    }

    fun currentGunShopSkin(): WeaponSkin = GameCatalog.weaponSkins[_gunShopIndex.value]

    fun onPlayClicked() {
        soundEngine.playClick()
        simulation.startNewSessionFromMenu()
        _screenMode.value = UiScreenMode.PLAYING
        _menuDialog.value = MainMenuDialog.NONE
    }

    fun onBackToMenu() {
        soundEngine.playClick()
        closePhone()
        _showVehiclesModal.value = false
        _weaponWheelOpen.value = false
        simulation.screenMode = UiScreenMode.MAIN_MENU
        _screenMode.value = UiScreenMode.MAIN_MENU
    }

    fun openMenuDialog(dialog: MainMenuDialog) {
        soundEngine.playClick()
        _menuDialog.value = dialog
    }

    fun openWorldMap() {
        soundEngine.playClick()
        closePhone()
        _weaponWheelOpen.value = false
        simulation.screenMode = UiScreenMode.WORLD_MAP
        _screenMode.value = UiScreenMode.WORLD_MAP
    }

    fun closeWorldMap() {
        soundEngine.playClick()
        simulation.screenMode = UiScreenMode.PLAYING
        _screenMode.value = UiScreenMode.PLAYING
    }

    fun openGunShop() {
        soundEngine.playClick()
        closePhone()
        _weaponWheelOpen.value = false
        _foxDialogue.value = null
        simulation.screenMode = UiScreenMode.GUN_SHOP
        _screenMode.value = UiScreenMode.GUN_SHOP
    }

    fun closeGunShop() {
        soundEngine.playClick()
        simulation.screenMode = UiScreenMode.PLAYING
        _screenMode.value = UiScreenMode.PLAYING
    }

    fun togglePhone() {
        soundEngine.playClick()
        val next = !_isPhoneOpen.value
        _isPhoneOpen.value = next
        simulation.isPhoneOpen = next
        if (!next) {
            simulation.isSelfiePreviewActive = false
            _phoneApp.value = PhoneApp.HOME
        }
    }

    fun closePhone() {
        _isPhoneOpen.value = false
        simulation.isPhoneOpen = false
        simulation.isSelfiePreviewActive = false
        _phoneApp.value = PhoneApp.HOME
    }

    fun openPhoneApp(app: PhoneApp) {
        soundEngine.playClick()
        if (app == PhoneApp.VEHICLES) {
            _showVehiclesModal.value = true
            closePhone()
            return
        }
        _phoneApp.value = app
        simulation.isSelfiePreviewActive = (app == PhoneApp.CAMERA)
    }

    fun closeVehiclesModal() {
        soundEngine.playClick()
        _showVehiclesModal.value = false
    }

    fun selectVehicleCategory(category: VehicleCategory) {
        soundEngine.playClick()
        _vehicleCategory.value = category
    }

    fun toggleGoldCarsMode() {
        soundEngine.playClick()
        val next = !_goldCarsMode.value
        _goldCarsMode.value = next
        simulation.goldCarsMode = next
    }

    fun spawnVehicle(spec: VehicleSpec) {
        simulation.spawnVehicleNearPlayer(spec)
        _showVehiclesModal.value = false
    }

    fun setWeather(mode: WeatherMode) {
        soundEngine.playClick()
        _weatherMode.value = mode
        simulation.weatherMode = mode
    }

    fun setDriveControl(mode: DriveControlMode) {
        soundEngine.playClick()
        _driveControlMode.value = mode
        simulation.driveControlMode = mode
    }

    fun setCameraDistance(mode: CameraDistanceMode) {
        soundEngine.playClick()
        _cameraDistanceMode.value = mode
        simulation.cameraDistanceMode = mode
    }

    fun setButtonVisibility(mode: ButtonVisibilityMode) {
        soundEngine.playClick()
        _buttonVisibilityMode.value = mode
        simulation.buttonVisibilityMode = mode
    }

    fun toggleWeaponWheel() {
        soundEngine.playClick()
        _weaponWheelOpen.value = !_weaponWheelOpen.value
    }

    fun selectWeapon(type: WeaponType) {
        soundEngine.playClick()
        _equippedWeapon.value = type
        simulation.equippedWeapon = type
        _weaponWheelOpen.value = false
    }

    fun toggleMusic() {
        _musicPlaying.value = soundEngine.toggleMusic()
    }

    fun toggleFlyingMode() {
        soundEngine.playClick()
        if (_hud.value.canFlyVehicle) {
            simulation.isVehicleFlying = !simulation.isVehicleFlying
        } else {
            simulation.showToast("Spawn an Aircraft or Aero X-999 to fly!")
        }
    }

    fun cycleCameraAngle() {
        soundEngine.playClick()
        simulation.cameraAngleIndex++
    }

    fun stepGunShop(delta: Int) {
        soundEngine.playClick()
        val total = GameCatalog.weaponSkins.size
        _gunShopIndex.value = (_gunShopIndex.value + delta + total) % total
        _foxDialogue.value = null
    }

    fun askGunShopPrice() {
        soundEngine.playClick()
        val skin = currentGunShopSkin()
        _foxDialogue.value = "\"${skin.dialogue}\""
    }

    fun buyOrEquipGunShopSkin() {
        val skin = currentGunShopSkin()
        val owned = _ownedSkinIds.value.contains(skin.id)
        if (!owned) {
            if (simulation.cashDollars >= skin.price) {
                simulation.cashDollars -= skin.price
                val updated = _ownedSkinIds.value + skin.id
                _ownedSkinIds.value = updated
                prefs.edit()
                    .putStringSet("owned_skins", updated)
                    .putLong("cash_dollars", simulation.cashDollars)
                    .apply()
                soundEngine.playMissionFanfare()
                _foxDialogue.value = "\"Pleasure doing business, Sheru Bhai!\""
            } else {
                soundEngine.playClick()
                _foxDialogue.value = "\"Short on cash? Try Helicopter Rain or Missions!\""
                return
            }
        }
        equipSkin(skin)
    }

    fun backToGoldSkin() {
        val cur = currentGunShopSkin()
        val gold = GameCatalog.weaponSkins.firstOrNull { it.weaponType == cur.weaponType && it.unlockedByDefault }
        if (gold != null) {
            equipSkin(gold)
            _foxDialogue.value = "\"Back to your classic Gold ${cur.weaponType.displayName}!\""
        }
    }

    private fun equipSkin(skin: WeaponSkin) {
        soundEngine.playClick()
        simulation.activeWeaponSkins[skin.weaponType] = skin
        simulation.equippedWeapon = skin.weaponType
        _equippedWeapon.value = skin.weaponType
        _activeSkins.value = _activeSkins.value.toMutableMap().apply { put(skin.weaponType, skin) }
    }

    fun flipSelfieCamera() {
        soundEngine.playClick()
        simulation.selfieFacingFront = !simulation.selfieFacingFront
    }

    fun cycleCameraFilter() {
        soundEngine.playClick()
        val filters = listOf("No filter", "Golden", "Noir", "Cyber")
        val next = (filters.indexOf(_cameraFilter.value) + 1) % filters.size
        _cameraFilter.value = filters[next]
    }

    fun snapAndPostSelfie() {
        val bmp = _selfieBitmap.value ?: return
        soundEngine.playCashRain()
        val newPost = InstaPost(
            id = "selfie_${System.currentTimeMillis()}",
            handle = "sherubhai",
            location = _hud.value.nearestPoiName,
            caption = "Live from ${_hud.value.nearestPoiName} (${_cameraFilter.value}) #CityLife 🦁",
            likes = 1,
            isLiked = true,
            photoBitmap = bmp.copy(Bitmap.Config.ARGB_8888, false)
        )
        _instaPosts.value = listOf(newPost) + _instaPosts.value
        simulation.auraStars = (simulation.auraStars + 1).coerceAtMost(5)
        simulation.showToast("Selfie posted to Sheru Bhai Insta! 📸")
    }

    fun toggleInstaLike(postId: String) {
        soundEngine.playClick()
        _instaPosts.value = _instaPosts.value.map { post ->
            if (post.id == postId) {
                val liked = !post.isLiked
                post.copy(isLiked = liked, likes = if (liked) post.likes + 1 else post.likes - 1)
            } else post
        }
    }

    fun setWaypoint(x: Float, z: Float, label: String) {
        soundEngine.playClick()
        simulation.setMarker(x, z)
        simulation.showToast("GPS route set to $label")
    }

    fun fastTravelPoi(poi: PoiLocation) {
        soundEngine.playClick()
        simulation.fastTravelTo(poi.worldX, poi.worldZ, poi.type.label)
        closeWorldMap()
    }

    fun startMission(mission: MissionSpec) {
        simulation.startMission(mission)
        closePhone()
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stopMusic()
    }
}
