package com.example

import android.opengl.GLSurfaceView
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.SheruGameViewModel
import com.example.game.engine.SheruGLRenderer
import com.example.game.model.PoiType
import com.example.game.model.UiScreenMode
import com.example.game.ui.GameHudOverlay
import com.example.game.ui.GunShopOverlay
import com.example.game.ui.MainMenuOverlay
import com.example.game.ui.SmartphoneOverlay
import com.example.game.ui.VehiclesGarageModal
import com.example.game.ui.WorldMapScreen
import com.example.game.world.WorldLayout
import com.example.ui.theme.SheruBhaiTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SheruGameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            SheruBhaiTheme {
                SheruGameRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SheruGameRoot(viewModel: SheruGameViewModel) {
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val screenMode by viewModel.screenMode.collectAsStateWithLifecycle()
    val menuDialog by viewModel.menuDialog.collectAsStateWithLifecycle()
    val isPhoneOpen by viewModel.isPhoneOpen.collectAsStateWithLifecycle()
    val phoneApp by viewModel.phoneApp.collectAsStateWithLifecycle()
    val showVehiclesModal by viewModel.showVehiclesModal.collectAsStateWithLifecycle()
    val vehicleCategory by viewModel.vehicleCategory.collectAsStateWithLifecycle()
    val goldCarsMode by viewModel.goldCarsMode.collectAsStateWithLifecycle()
    val weatherMode by viewModel.weatherMode.collectAsStateWithLifecycle()
    val driveControlMode by viewModel.driveControlMode.collectAsStateWithLifecycle()
    val cameraDistanceMode by viewModel.cameraDistanceMode.collectAsStateWithLifecycle()
    val buttonVisibilityMode by viewModel.buttonVisibilityMode.collectAsStateWithLifecycle()
    val equippedWeapon by viewModel.equippedWeapon.collectAsStateWithLifecycle()
    val weaponWheelOpen by viewModel.weaponWheelOpen.collectAsStateWithLifecycle()
    val musicPlaying by viewModel.musicPlaying.collectAsStateWithLifecycle()
    val ownedSkinIds by viewModel.ownedSkinIds.collectAsStateWithLifecycle()
    val activeSkins by viewModel.activeSkins.collectAsStateWithLifecycle()
    val gunShopIndex by viewModel.gunShopIndex.collectAsStateWithLifecycle()
    val foxDialogue by viewModel.foxDialogue.collectAsStateWithLifecycle()
    val selfieBitmap by viewModel.selfieBitmap.collectAsStateWithLifecycle()
    val cameraFilter by viewModel.cameraFilter.collectAsStateWithLifecycle()
    val instaPosts by viewModel.instaPosts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val glView = remember {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(3)
            preserveEGLContextOnPause = true
            setRenderer(
                SheruGLRenderer(
                    sim = viewModel.simulation,
                    selectedGunShopSkin = { viewModel.currentGunShopSkin() },
                    onSelfieFrame = { bmp -> viewModel.updateSelfieBitmap(bmp) },
                    onSnapshotUpdate = { snap -> viewModel.updateHudSnapshot(snap) }
                )
            )
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // System back handling across game sub-screens & modals
    BackHandler(enabled = showVehiclesModal || isPhoneOpen || weaponWheelOpen || screenMode != UiScreenMode.MAIN_MENU) {
        when {
            showVehiclesModal -> viewModel.closeVehiclesModal()
            isPhoneOpen -> viewModel.closePhone()
            weaponWheelOpen -> viewModel.toggleWeaponWheel()
            screenMode == UiScreenMode.WORLD_MAP -> viewModel.closeWorldMap()
            screenMode == UiScreenMode.GUN_SHOP -> viewModel.closeGunShop()
            screenMode == UiScreenMode.PLAYING -> viewModel.onBackToMenu()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Real-time 3D OpenGL ES 3.0 World Viewport
        AndroidView(
            factory = { glView },
            modifier = Modifier.fillMaxSize()
        )

        when (screenMode) {
            UiScreenMode.MAIN_MENU -> {
                MainMenuOverlay(
                    activeDialog = menuDialog,
                    weatherMode = weatherMode,
                    driveControlMode = driveControlMode,
                    cameraDistanceMode = cameraDistanceMode,
                    buttonVisibilityMode = buttonVisibilityMode,
                    onPlayClick = viewModel::onPlayClicked,
                    onOpenDialog = viewModel::openMenuDialog,
                    onSelectWeather = viewModel::setWeather,
                    onSelectDriveControl = viewModel::setDriveControl,
                    onSelectCameraDistance = viewModel::setCameraDistance,
                    onSelectButtonVisibility = viewModel::setButtonVisibility
                )
            }
            UiScreenMode.PLAYING -> {
                GameHudOverlay(
                    hud = hud,
                    gpsPath = viewModel.simulation.gpsPath,
                    equippedWeapon = equippedWeapon,
                    weaponWheelOpen = weaponWheelOpen,
                    driveControlMode = driveControlMode,
                    buttonVisibilityMode = buttonVisibilityMode,
                    musicPlaying = musicPlaying,
                    isPhoneOpen = isPhoneOpen,
                    onBackToMenu = viewModel::onBackToMenu,
                    onOpenWorldMap = viewModel::openWorldMap,
                    onToggleMusic = viewModel::toggleMusic,
                    onTogglePhone = viewModel::togglePhone,
                    onToggleWeaponWheel = viewModel::toggleWeaponWheel,
                    onSelectWeapon = viewModel::selectWeapon,
                    onCycleCamera = viewModel::cycleCameraAngle,
                    onThrowCash = { viewModel.simulation.throwCash() },
                    onEnterOrExitVehicle = { viewModel.simulation.toggleEnterOrExitVehicle() },
                    onOpenGunShop = viewModel::openGunShop,
                    onJump = { viewModel.simulation.triggerJump() },
                    onAttackTap = { viewModel.simulation.triggerAttackOrFire() },
                    onAttackHoldChange = { held -> viewModel.simulation.isFiringHeld = held },
                    onJoystickChange = { jx, jy ->
                        viewModel.simulation.joyX = jx
                        viewModel.simulation.joyY = jy
                    },
                    onSprintChange = { s -> viewModel.simulation.isSprinting = s },
                    onDriveGasChange = { g -> viewModel.simulation.driveGas = g },
                    onDriveBrakeChange = { b -> viewModel.simulation.driveBrake = b },
                    onDriveLeftChange = { l -> viewModel.simulation.driveLeft = l },
                    onDriveRightChange = { r -> viewModel.simulation.driveRight = r },
                    onSteerAxisChange = { axis -> viewModel.simulation.driveSteerAxis = axis },
                    onNitroChange = { n -> viewModel.simulation.driveNitro = n },
                    onHandbrakeChange = { hb -> viewModel.simulation.driveHandbrake = hb },
                    onToggleFlyMode = viewModel::toggleFlyingMode,
                    onOrbitCamera = { dx, dy -> viewModel.simulation.orbitCamera(dx, dy) },
                    phoneSlot = {
                        SmartphoneOverlay(
                            currentApp = phoneApp,
                            hud = hud,
                            equippedWeapon = equippedWeapon,
                            weatherMode = weatherMode,
                            driveControlMode = driveControlMode,
                            cameraDistanceMode = cameraDistanceMode,
                            buttonVisibilityMode = buttonVisibilityMode,
                            selfieBitmap = selfieBitmap,
                            cameraFilter = cameraFilter,
                            instaPosts = instaPosts,
                            onOpenApp = viewModel::openPhoneApp,
                            onSelectWeapon = viewModel::selectWeapon,
                            onNavigateToGunShop = {
                                val gs = WorldLayout.pois.first { it.type == PoiType.GUN_SHOP }
                                viewModel.setWaypoint(gs.worldX, gs.worldZ, gs.type.label)
                                viewModel.closePhone()
                            },
                            onActivateCheat = { code -> viewModel.simulation.activateCheatCode(code) },
                            onSetWeather = viewModel::setWeather,
                            onSetDriveControl = viewModel::setDriveControl,
                            onSetCameraDistance = viewModel::setCameraDistance,
                            onSetButtonVisibility = viewModel::setButtonVisibility,
                            onFlipCamera = viewModel::flipSelfieCamera,
                            onCycleFilter = viewModel::cycleCameraFilter,
                            onSnapSelfie = viewModel::snapAndPostSelfie,
                            onToggleInstaLike = viewModel::toggleInstaLike,
                            onCallConvoy = { viewModel.simulation.callConvoy(); viewModel.closePhone() },
                            onCallBodyguards = { viewModel.simulation.callBodyguards(); viewModel.closePhone() },
                            onCallChhotu = { viewModel.simulation.callChhotuSheru(); viewModel.closePhone() },
                            onToggleSpecialAura = {
                                viewModel.simulation.activateCheatCode("9999")
                                viewModel.closePhone()
                            },
                            onStartMission = viewModel::startMission,
                            onOrderDollarRain = { viewModel.simulation.triggerHelicopterDollarRain(); viewModel.closePhone() },
                            onClosePhone = viewModel::closePhone
                        )
                    }
                )

                if (showVehiclesModal) {
                    VehiclesGarageModal(
                        selectedCategory = vehicleCategory,
                        goldCarsMode = goldCarsMode,
                        onSelectCategory = viewModel::selectVehicleCategory,
                        onToggleGoldCars = viewModel::toggleGoldCarsMode,
                        onSelectVehicle = viewModel::spawnVehicle,
                        onClose = viewModel::closeVehiclesModal
                    )
                }
            }
            UiScreenMode.WORLD_MAP -> {
                WorldMapScreen(
                    hud = hud,
                    gpsPath = viewModel.simulation.gpsPath,
                    onSelectPoi = { poi -> viewModel.setWaypoint(poi.worldX, poi.worldZ, poi.type.label) },
                    onTapMapCoordinate = { wx, wz -> viewModel.setWaypoint(wx, wz, "Custom Pin") },
                    onRemoveMarker = { viewModel.simulation.setMarker(null, null) },
                    onFastTravel = viewModel::fastTravelPoi,
                    onClose = viewModel::closeWorldMap
                )
            }
            UiScreenMode.GUN_SHOP -> {
                val skin = viewModel.currentGunShopSkin()
                GunShopOverlay(
                    skin = skin,
                    skinIndex = gunShopIndex,
                    equippedSkinForType = activeSkins[skin.weaponType],
                    isOwned = ownedSkinIds.contains(skin.id),
                    cashDollars = hud.cashDollars,
                    foxDialogue = foxDialogue,
                    onPrev = { viewModel.stepGunShop(-1) },
                    onNext = { viewModel.stepGunShop(1) },
                    onAskPrice = viewModel::askGunShopPrice,
                    onBuyOrEquip = viewModel::buyOrEquipGunShopSkin,
                    onBackToGold = viewModel::backToGoldSkin,
                    onClose = viewModel::closeGunShop
                )
            }
        }
    }
}
