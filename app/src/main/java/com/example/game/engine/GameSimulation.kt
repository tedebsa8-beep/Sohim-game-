package com.example.game.engine

import com.example.game.audio.SoundEngine
import com.example.game.model.ButtonVisibilityMode
import com.example.game.model.CameraDistanceMode
import com.example.game.model.DriveControlMode
import com.example.game.model.GameCatalog
import com.example.game.model.MissionSpec
import com.example.game.model.PoiType
import com.example.game.model.UiScreenMode
import com.example.game.model.VehicleSpec
import com.example.game.model.WeaponSkin
import com.example.game.model.WeaponType
import com.example.game.model.WeatherMode
import com.example.game.physics.PhysicsWorld3D
import com.example.game.world.WorldLayout
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class WorldVehicle(
    val id: Int,
    val spec: VehicleSpec,
    var x: Float,
    var y: Float,
    var z: Float,
    var yawRad: Float,
    var speed: Float = 0f,
    var wheelSpin: Float = 0f,
    var rotorSpin: Float = 0f,
    var isGoldOverride: Boolean = false,
    var isAiTraffic: Boolean = false,
    var aiTargetNode: Int = 0,
    var isConvoy: Boolean = false,
    var convoyOffsetSide: Float = 0f
)

class CompanionNpc(
    val isChhotu: Boolean,
    var x: Float,
    var z: Float,
    var yawRad: Float,
    var walkPhase: Float = 0f,
    val offsetX: Float,
    val offsetZ: Float
)

class PedestrianNpc(
    var x: Float,
    var z: Float,
    var yawRad: Float,
    var walkPhase: Float,
    val suitColor: Int,
    val headColor: Int,
    var homeX: Float,
    var homeZ: Float,
    var panicTimer: Float = 0f,
    var hp: Float = 100f
)

class Projectile(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    val isExplosive: Boolean,
    var lifeSec: Float,
    val color: Int
)

class ExplosionFx(
    val x: Float,
    val y: Float,
    val z: Float,
    var ageSec: Float = 0f,
    val maxAgeSec: Float = 0.75f
)

class CashBill(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var rotY: Float,
    var rotX: Float,
    var lifeSec: Float
)

data class HudSnapshot(
    val playerX: Float = WorldLayout.MANSION_X,
    val playerZ: Float = WorldLayout.MANSION_Z + 6f,
    val playerYawRad: Float = 0f,
    val health: Float = 100f,
    val stamina: Float = 100f,
    val speedKmh: Int = 0,
    val inVehicle: Boolean = false,
    val canFlyVehicle: Boolean = false,
    val isFlying: Boolean = false,
    val nearEnterableVehicle: Boolean = false,
    val nearGunShopRing: Boolean = false,
    val nearestPoiName: String = "House",
    val nearestPoiMeters: Int = 0,
    val markerX: Float? = null,
    val markerZ: Float? = null,
    val markerDistanceKm: String? = null,
    val activeMission: MissionSpec? = null,
    val missionTimeLeftSec: Int = 0,
    val netWorthCrores: Long = 99999999L,
    val cashDollars: Long = 250000L,
    val auraStars: Int = 4,
    val toastMessage: String? = null
)

class GameSimulation(private val soundEngine: SoundEngine) {
    // Screen & settings
    @Volatile var screenMode: UiScreenMode = UiScreenMode.MAIN_MENU
    @Volatile var weatherMode: WeatherMode = WeatherMode.DAY
    @Volatile var driveControlMode: DriveControlMode = DriveControlMode.TOUCH
    @Volatile var cameraDistanceMode: CameraDistanceMode = CameraDistanceMode.NORMAL
    @Volatile var buttonVisibilityMode: ButtonVisibilityMode = ButtonVisibilityMode.FULL
    @Volatile var goldCarsMode: Boolean = false
    @Volatile var cameraAngleIndex: Int = 0
    @Volatile var isPhoneOpen: Boolean = false
    @Volatile var isSelfiePreviewActive: Boolean = false
    @Volatile var selfieFacingFront: Boolean = true

    // Player state (starts inside Sheru Bhai's Mansion living room!)
    @Volatile var playerX: Float = WorldLayout.MANSION_X
    @Volatile var playerY: Float = 0f
    @Volatile var playerZ: Float = WorldLayout.MANSION_Z + 5f
    @Volatile var playerYawRad: Float = 0f
    @Volatile var playerPitchRad: Float = 0.22f
    @Volatile var cameraYawRad: Float = 0f
    var playerVy: Float = 0f
    var walkPhase: Float = 0f
    var punchAnim: Float = 0f
    var health: Float = 100f
    var stamina: Float = 100f
    var superJumpActive: Boolean = false
    var goldAuraActive: Boolean = false

    // Weapons
    @Volatile var equippedWeapon: WeaponType = WeaponType.FISTS
    val activeWeaponSkins = mutableMapOf<WeaponType, WeaponSkin>()
    private var lastFireTimeMs: Long = 0L

    // Economy & stats
    @Volatile var netWorthCrores: Long = 99999999L
    @Volatile var cashDollars: Long = 250000L
    @Volatile var auraStars: Int = 4

    // Input flags from Compose HUD
    @Volatile var joyX: Float = 0f
    @Volatile var joyY: Float = 0f
    @Volatile var isSprinting: Boolean = false
    @Volatile var driveGas: Boolean = false
    @Volatile var driveBrake: Boolean = false
    @Volatile var driveLeft: Boolean = false
    @Volatile var driveRight: Boolean = false
    @Volatile var driveSteerAxis: Float = 0f // -1..1 for steering wheel mode
    @Volatile var driveNitro: Boolean = false
    @Volatile var driveHandbrake: Boolean = false
    @Volatile var isFiringHeld: Boolean = false
    @Volatile var isVehicleFlying: Boolean = false

    // World entities & 3D JBullet Physics Engine (synchronized via simLock during render/step)
    val simLock = Any()
    val physicsWorld = PhysicsWorld3D()
    private var pendingJumpVy: Float? = null
    val vehicles = ArrayList<WorldVehicle>()
    val companions = ArrayList<CompanionNpc>()
    val pedestrians = ArrayList<PedestrianNpc>()
    val projectiles = ArrayList<Projectile>()
    val explosions = ArrayList<ExplosionFx>()
    val cashBills = ArrayList<CashBill>()

    var activeVehicle: WorldVehicle? = null
    var mansionGateOpen: Float = 0f // 0..1
    var heliRainTimer: Float = 0f
    var heliX: Float = 0f
    var heliY: Float = 26f
    var heliZ: Float = 0f

    // GPS Marker & Missions
    @Volatile var markerX: Float? = null
    @Volatile var markerZ: Float? = null
    @Volatile var gpsPath: List<Pair<Float, Float>> = emptyList()
    @Volatile var activeMission: MissionSpec? = null
    private var missionTimerSec: Float = 0f

    // Toast banner
    private var toastText: String? = null
    private var toastTimer: Float = 0f
    private var gunShopPromptCooldown: Float = 0f
    private var nextVehicleId = 1
    var worldTimeSec: Float = 0f

    var onGunShopTriggered: (() -> Unit)? = null
    var onMissionCompleted: ((MissionSpec) -> Unit)? = null

    init {
        resetWorldEntities()
    }

    private fun resetWorldEntities() {
        synchronized(simLock) {
            vehicles.clear()
            companions.clear()
            pedestrians.clear()
            projectiles.clear()
            explosions.clear()
            cashBills.clear()

            // Default parked Bugatti Chiron outside Mansion (visible in Main Menu!)
            val chiron = GameCatalog.vehicles.first { it.id == "chiron_royal" }
            vehicles.add(WorldVehicle(nextVehicleId++, chiron, WorldLayout.MANSION_X + 6f, 0f, -66f, -0.55f))

            // Additional parked vehicles at Mansion, Showroom & Airport
            val sian = GameCatalog.vehicles.first { it.id == "sian_red" }
            vehicles.add(WorldVehicle(nextVehicleId++, sian, WorldLayout.MANSION_X - 10f, 0f, -67f, 0.3f))

            val f1 = GameCatalog.vehicles.first { it.id == "f1_red" }
            vehicles.add(WorldVehicle(nextVehicleId++, f1, 174f, 0f, 44f, 0.4f))

            val jet = GameCatalog.vehicles.first { it.id == "jet_royal" }
            vehicles.add(WorldVehicle(nextVehicleId++, jet, -170f, 0f, 75f, PI.toFloat() * 0.5f))

            val heli = GameCatalog.vehicles.first { it.id == "heli_gold" }
            vehicles.add(WorldVehicle(nextVehicleId++, heli, -120f, 0f, 62f, 0f))

            val bike = GameCatalog.vehicles.first { it.id == "ducati_gold" }
            vehicles.add(WorldVehicle(nextVehicleId++, bike, WorldLayout.MANSION_X + 12f, 0f, -72f, -0.8f))

            // AI Traffic Cars cruising roads
            val trafficSpecs = listOf(
                GameCatalog.vehicles.first { it.id == "mclaren_720" },
                GameCatalog.vehicles.first { it.id == "sf90_scarlet" },
                GameCatalog.vehicles.first { it.id == "chiron_azure" },
                GameCatalog.vehicles.first { it.id == "rolls_dawn" },
                GameCatalog.vehicles.first { it.id == "aventador_flame" }
            )
            val startNodes = listOf(1, 6, 9, 14, 21)
            trafficSpecs.forEachIndexed { idx, spec ->
                val node = WorldLayout.navNodes[startNodes[idx]]
                val nextNodeId = node.neighbors.first()
                vehicles.add(
                    WorldVehicle(
                        id = nextVehicleId++,
                        spec = spec,
                        x = node.x,
                        y = 0f,
                        z = node.z,
                        yawRad = 0f,
                        speed = 11f,
                        isAiTraffic = true,
                        aiTargetNode = nextNodeId
                    )
                )
            }

            // Default 2 Mansion Guards standing near pool/gate
            companions.add(CompanionNpc(false, WorldLayout.MANSION_X - 15f, -73f, 0.2f, 0f, -2.5f, -2.2f))
            companions.add(CompanionNpc(false, WorldLayout.MANSION_X - 18f, -73f, 0.2f, 0f, 2.5f, -2.2f))

            // City Pedestrians
            val pedCoords = listOf(
                74f to -44f, 118f to -44f, 145f to 16f, 152f to 36f,
                55f to 12f, 102f to 52f, 170f to 55f, 40f to -90f
            )
            val suitColors = intArrayOf(0xFF8D6E63.toInt(), 0xFF3949AB.toInt(), 0xFF00897B.toInt(), 0xFFD84315.toInt())
            pedCoords.forEachIndexed { idx, (px, pz) ->
                pedestrians.add(
                    PedestrianNpc(
                        x = px,
                        z = pz,
                        yawRad = idx * 0.8f,
                        walkPhase = idx * 1.1f,
                        suitColor = suitColors[idx % suitColors.size],
                        headColor = 0xFFE0B495.toInt(),
                        homeX = px,
                        homeZ = pz
                    )
                )
            }

            // Default weapon skins
            GameCatalog.weaponSkins.filter { it.unlockedByDefault }.forEach {
                activeWeaponSkins[it.weaponType] = it
            }

            // Register all initial vehicles in JBullet 3D physics world
            for (v in vehicles) {
                physicsWorld.registerVehicle(v.id, v.spec.style, v.x, v.y, v.z, v.yawRad)
            }
        }
    }

    fun getWeaponSkin(type: WeaponType): WeaponSkin? = activeWeaponSkins[type]

    fun showToast(msg: String, durationSec: Float = 2.6f) {
        toastText = msg
        toastTimer = durationSec
    }

    fun startNewSessionFromMenu() {
        synchronized(simLock) {
            screenMode = UiScreenMode.PLAYING
            playerX = WorldLayout.MANSION_X
            playerZ = WorldLayout.MANSION_Z + 5f
            playerY = 0f
            playerYawRad = 0f
            cameraYawRad = 0f
            pendingJumpVy = null
            activeVehicle = null
            isVehicleFlying = false
            physicsWorld.setPlayerActiveInWorld(true, playerX, 0f, playerZ)
            physicsWorld.setPlayerPose(playerX, 0f, playerZ)
        }
    }

    fun orbitCamera(deltaX: Float, deltaY: Float) {
        cameraYawRad = (cameraYawRad - deltaX * 0.0055f)
        playerPitchRad = (playerPitchRad + deltaY * 0.0038f).coerceIn(-0.15f, 0.85f)
    }

    fun triggerJump() {
        synchronized(simLock) {
            if (activeVehicle != null) return
            if (playerY <= 0.08f && stamina >= 8f) {
                pendingJumpVy = if (superJumpActive) 18.5f else 9.2f
                stamina = (stamina - 8f).coerceAtLeast(0f)
            }
        }
    }

    fun triggerAttackOrFire() {
        if (activeVehicle != null) return
        val now = System.currentTimeMillis()
        if (now - lastFireTimeMs < equippedWeapon.fireRateMs) return
        lastFireTimeMs = now

        soundEngine.playWeaponFire(equippedWeapon)

        if (equippedWeapon == WeaponType.FISTS) {
            punchAnim = 1.0f
            synchronized(simLock) {
                for (ped in pedestrians) {
                    if (hypot(ped.x - playerX, ped.z - playerZ) < 3.0f) {
                        ped.panicTimer = 5f
                        ped.hp -= 25f
                        cashDollars += 500
                    }
                }
            }
            return
        }

        val dirX = sin(playerYawRad)
        val dirZ = cos(playerYawRad)
        val speed = when (equippedWeapon) {
            WeaponType.RPG -> 46f
            WeaponType.GRENADE, WeaponType.STICKY_BOMB -> 18f
            WeaponType.SNIPER -> 125f
            else -> 88f
        }
        val vy = if (equippedWeapon == WeaponType.GRENADE || equippedWeapon == WeaponType.STICKY_BOMB) 7.5f else 0f
        val skinColor = (activeWeaponSkins[equippedWeapon]?.primaryColorHex ?: 0xFFD4AF37).toInt()

        synchronized(simLock) {
            projectiles.add(
                Projectile(
                    x = playerX + dirX * 0.9f,
                    y = playerY + 1.35f,
                    z = playerZ + dirZ * 0.9f,
                    vx = dirX * speed,
                    vy = vy,
                    vz = dirZ * speed,
                    isExplosive = equippedWeapon.isExplosive,
                    lifeSec = if (equippedWeapon.isExplosive) 2.2f else 1.1f,
                    color = if (equippedWeapon == WeaponType.MINIGUN) 0xFFFFAB00.toInt() else skinColor
                )
            )
        }
    }

    fun throwCash() {
        soundEngine.playCashRain()
        synchronized(simLock) {
            for (i in 0 until 18) {
                val angle = Random.nextFloat() * 2f * PI.toFloat()
                val spd = 1.8f + Random.nextFloat() * 3.5f
                cashBills.add(
                    CashBill(
                        x = playerX + sin(playerYawRad) * 0.7f,
                        y = playerY + 1.6f,
                        z = playerZ + cos(playerYawRad) * 0.7f,
                        vx = cos(angle) * spd,
                        vy = 3.2f + Random.nextFloat() * 2.5f,
                        vz = sin(angle) * spd,
                        rotY = Random.nextFloat() * 6f,
                        rotX = Random.nextFloat() * 3f,
                        lifeSec = 3.4f
                    )
                )
            }
        }
    }

    fun spawnVehicleNearPlayer(spec: VehicleSpec) {
        synchronized(simLock) {
            val spawnX = playerX + sin(playerYawRad + 1.2f) * 5.0f
            val spawnZ = playerZ + cos(playerYawRad + 1.2f) * 5.0f
            val (rx, rz) = WorldLayout.resolveCollision(spawnX, spawnZ, 2.2f)
            // Keep max ~16 vehicles in world for smooth performance
            if (vehicles.size > 16) {
                val oldestNonAi = vehicles.firstOrNull { !it.isAiTraffic && it != activeVehicle }
                if (oldestNonAi != null) {
                    vehicles.remove(oldestNonAi)
                    physicsWorld.removeVehicle(oldestNonAi.id)
                }
            }
            val v = WorldVehicle(
                id = nextVehicleId++,
                spec = spec,
                x = rx,
                y = 0f,
                z = rz,
                yawRad = playerYawRad,
                isGoldOverride = goldCarsMode
            )
            vehicles.add(v)
            physicsWorld.registerVehicle(v.id, v.spec.style, v.x, v.y, v.z, v.yawRad)
        }
        soundEngine.playClick()
        showToast("${spec.name} delivered right next to Sheru Bhai!")
    }

    fun toggleEnterOrExitVehicle() {
        synchronized(simLock) {
            val current = activeVehicle
            if (current != null) {
                // Exit vehicle
                val exitX = current.x - cos(current.yawRad) * 2.4f
                val exitZ = current.z + sin(current.yawRad) * 2.4f
                val (rx, rz) = WorldLayout.resolveCollision(exitX, exitZ, 0.7f)
                playerX = rx
                playerZ = rz
                playerY = current.y
                playerYawRad = current.yawRad
                current.speed *= 0.25f
                activeVehicle = null
                isVehicleFlying = false
                physicsWorld.setPlayerActiveInWorld(true, rx, current.y, rz)
                soundEngine.playClick()
                return
            }

            // Find nearest vehicle within 5.5m
            var best: WorldVehicle? = null
            var bestD = 5.5f
            for (v in vehicles) {
                val d = hypot(v.x - playerX, v.z - playerZ)
                if (d < bestD) {
                    bestD = d
                    best = v
                }
            }
            if (best != null) {
                best.isAiTraffic = false
                activeVehicle = best
                isVehicleFlying = best.spec.canFly && best.y > 0.5f
                physicsWorld.setPlayerActiveInWorld(false)
                soundEngine.playClick()
            }
        }
    }

    fun callBodyguards() {
        synchronized(simLock) {
            companions.removeAll { !it.isChhotu }
            val offsets = listOf(
                -2.0f to -2.0f,
                2.0f to -2.0f,
                -3.4f to -3.8f,
                3.4f to -3.8f
            )
            offsets.forEach { (ox, oz) ->
                companions.add(
                    CompanionNpc(
                        isChhotu = false,
                        x = playerX + ox,
                        z = playerZ + oz,
                        yawRad = playerYawRad,
                        offsetX = ox,
                        offsetZ = oz
                    )
                )
            }
        }
        soundEngine.playClick()
        showToast("4 Royal Bodyguards reporting for duty!")
    }

    fun callChhotuSheru() {
        synchronized(simLock) {
            companions.removeAll { it.isChhotu }
            companions.add(
                CompanionNpc(
                    isChhotu = true,
                    x = playerX + 1.6f,
                    z = playerZ - 1.5f,
                    yawRad = playerYawRad,
                    offsetX = 1.6f,
                    offsetZ = -1.6f
                )
            )
        }
        soundEngine.playClick()
        showToast("Chhotu Sheru joined you! 🦁")
    }

    fun callConvoy() {
        synchronized(simLock) {
            vehicles.filter { it.isConvoy }.forEach { physicsWorld.removeVehicle(it.id) }
            vehicles.removeAll { it.isConvoy }
            val suvSpec = GameCatalog.vehicles.first { it.id == "g_wagon_vip" }
            listOf(-4.5f, 4.5f).forEach { side ->
                val suv = WorldVehicle(
                    id = nextVehicleId++,
                    spec = suvSpec,
                    x = playerX + side,
                    y = 0f,
                    z = playerZ - 7f,
                    yawRad = playerYawRad,
                    isGoldOverride = true,
                    isConvoy = true,
                    convoyOffsetSide = side
                )
                vehicles.add(suv)
                physicsWorld.registerVehicle(suv.id, suv.spec.style, suv.x, suv.y, suv.z, suv.yawRad)
            }
        }
        soundEngine.playMissionFanfare()
        showToast("Gold Security Convoy deployed!")
    }

    fun triggerHelicopterDollarRain() {
        heliRainTimer = 12f
        heliX = playerX - 30f
        heliY = 24f
        heliZ = playerZ - 30f
        soundEngine.playCashRain()
        showToast("Helicopter Dollar Rain inbound! 💸")
    }

    fun activateCheatCode(code: String): String {
        val clean = code.trim()
        return when (clean) {
            "9999" -> {
                superJumpActive = !superJumpActive
                goldAuraActive = true
                showToast("Cheatcode Activated: Super Jump & Aura!")
                "Cheatcode Activated: Super Jump!"
            }
            "1111" -> {
                val f1 = GameCatalog.vehicles.first { it.id == "f1_red" }
                spawnVehicleNearPlayer(f1)
                showToast("Cheatcode Activated: Sheru F1-R!")
                "Cheatcode Activated: F1 Racer Spawned!"
            }
            "7777" -> {
                triggerHelicopterDollarRain()
                showToast("Cheatcode Activated: Dollar Rain!")
                "Cheatcode Activated: Dollar Rain!"
            }
            "4444" -> {
                callConvoy()
                showToast("Cheatcode Activated: Gold Convoy!")
                "Cheatcode Activated: Royal Convoy!"
            }
            "5555" -> {
                health = 100f
                stamina = 100f
                cashDollars += 100000L
                showToast("Cheatcode Activated: Full Power + $100k!")
                "Cheatcode Activated: +$100,000 & Full Health!"
            }
            else -> {
                showToast("Unknown code. Try 9999, 1111, 7777, 4444, 5555")
                "Invalid code. Try 9999, 1111, 7777, 4444 or 5555"
            }
        }
    }

    fun setMarker(x: Float?, z: Float?) {
        markerX = x
        markerZ = z
        gpsPath = if (x != null && z != null) {
            WorldLayout.computeGpsRoute(playerX, playerZ, x, z)
        } else {
            emptyList()
        }
    }

    fun fastTravelTo(x: Float, z: Float, label: String) {
        synchronized(simLock) {
            val av = activeVehicle
            if (av != null) {
                av.x = x
                av.y = 0f
                av.z = z
                av.speed = 0f
                physicsWorld.teleportVehicle(av.id, av.spec.style, x, 0f, z, av.yawRad)
            } else {
                playerX = x
                playerZ = z
                playerY = 0f
                physicsWorld.setPlayerPose(x, 0f, z)
            }
        }
        setMarker(null, null)
        showToast("Arrived at $label")
    }

    fun startMission(mission: MissionSpec) {
        val poi = WorldLayout.pois.first { it.type == mission.targetPoi }
        activeMission = mission
        missionTimerSec = mission.timeLimitSec.toFloat()
        setMarker(poi.worldX, poi.worldZ)
        soundEngine.playClick()
        showToast("Mission Started: ${mission.title} -> ${poi.type.label}")
    }

    fun step(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        worldTimeSec += dt

        if (toastTimer > 0f) {
            toastTimer -= dt
            if (toastTimer <= 0f) toastText = null
        }
        if (gunShopPromptCooldown > 0f) {
            gunShopPromptCooldown -= dt
        }

        // Main Menu diorama gentle idle
        if (screenMode == UiScreenMode.MAIN_MENU) {
            mansionGateOpen = 0f
            return
        }

        synchronized(simLock) {
            // Animate Mansion Gate and sync kinematic JBullet gate collider
            val distGate = hypot(playerX - WorldLayout.MANSION_GATE_X, playerZ - WorldLayout.MANSION_GATE_Z)
            val targetGate = if (distGate < 13f) 1f else 0f
            mansionGateOpen += (targetGate - mansionGateOpen) * min(1f, dt * 4f)
            physicsWorld.updateMansionGate(mansionGateOpen)

            val av = activeVehicle
            if (av != null) {
                stepActiveVehicle(av, dt)
            } else {
                stepPlayerOnFoot(dt)
            }

            // Continuous fire when holding fire button on automatic weapons
            if (isFiringHeld && av == null && (equippedWeapon == WeaponType.RIFLE || equippedWeapon == WeaponType.MINIGUN)) {
                triggerAttackOrFire()
            }

            stepVehiclesAiAndConvoy(dt)

            // Step JBullet 3D rigid body dynamics & collision detection
            physicsWorld.step(dt)

            // Read back physics-resolved positions for player, vehicles, AI traffic & convoy
            if (av != null) {
                physicsWorld.getVehicleTransform(av.id, av.spec.style)?.let { (vx, vy, vz) ->
                    av.x = vx
                    av.y = vy
                    av.z = vz
                }
                if (!isVehicleFlying) {
                    physicsWorld.getVehicleLinearVelocity(av.id)?.let { (lvx, lvz) ->
                        val projected = lvx * sin(av.yawRad) + lvz * cos(av.yawRad)
                        if (absSpeed(projected) < absSpeed(av.speed) * 0.65f) {
                            av.speed = projected
                        }
                    }
                }
                playerX = av.x
                playerY = av.y
                playerZ = av.z
            } else {
                val (px, py, pz) = physicsWorld.getPlayerPosition()
                playerX = px
                playerY = py
                playerZ = pz
            }

            for (v in vehicles) {
                if (v == av) continue
                physicsWorld.getVehicleTransform(v.id, v.spec.style)?.let { (vx, vy, vz) ->
                    v.x = vx
                    v.y = vy
                    v.z = vz
                }
            }

            stepCompanions(dt)
            stepPedestrians(dt)
            stepProjectiles(dt)
            stepCashAndHeli(dt)
            stepMissionAndTriggers(dt)
        }
    }

    private fun stepPlayerOnFoot(dt: Float) {
        val mag = hypot(joyX, joyY).coerceAtMost(1f)
        var targetVx = 0f
        var targetVz = 0f
        if (mag > 0.08f) {
            val baseSpeed = if (isSprinting && stamina > 5f) 11.5f else 5.8f
            if (isSprinting) {
                stamina = (stamina - dt * 16f).coerceAtLeast(0f)
            } else {
                stamina = (stamina + dt * 12f).coerceAtMost(100f)
            }
            // Move relative to cameraYawRad
            val moveAngle = atan2(joyX, -joyY) + cameraYawRad
            targetVx = sin(moveAngle) * baseSpeed * mag
            targetVz = cos(moveAngle) * baseSpeed * mag
            playerYawRad = lerpAngle(playerYawRad, moveAngle, min(1f, dt * 12f))
            walkPhase += dt * baseSpeed * 1.9f
        } else {
            stamina = (stamina + dt * 18f).coerceAtMost(100f)
        }

        physicsWorld.applyPlayerMotion(targetVx, targetVz, pendingJumpVy)
        pendingJumpVy = null

        if (punchAnim > 0f) {
            punchAnim = (punchAnim - dt * 4.5f).coerceAtLeast(0f)
        }
    }

    private fun stepActiveVehicle(v: WorldVehicle, dt: Float) {
        val maxMs = (v.spec.maxSpeedKmh / 3.6f) * (if (driveNitro && stamina > 2f) 2.35f else 1f)
        val accel = v.spec.acceleration * (if (driveNitro && stamina > 2f) 2.2f else 1f)

        if (driveNitro && (driveGas || v.speed > 5f)) {
            stamina = (stamina - dt * 20f).coerceAtLeast(0f)
        } else {
            stamina = (stamina + dt * 10f).coerceAtMost(100f)
        }

        if (driveGas) {
            v.speed += accel * dt
        } else if (driveBrake) {
            v.speed -= accel * 1.4f * dt
        } else {
            // Natural rolling drag
            v.speed *= (1f - min(0.9f, dt * 1.1f))
        }

        if (driveHandbrake) {
            v.speed *= (1f - min(0.95f, dt * 3.0f))
        }

        v.speed = v.speed.coerceIn(-22f, maxMs)

        // Steering
        val steerInput = when {
            driveControlMode == DriveControlMode.STEERING -> driveSteerAxis
            driveLeft && !driveRight -> -1f
            driveRight && !driveLeft -> 1f
            else -> 0f
        }
        val steerFactor = (if (absSpeed(v.speed) > 1.2f) 1f else 0.25f) * (if (driveHandbrake) 1.45f else 1f)
        val dirSign = if (v.speed >= -0.1f) 1f else -1f
        v.yawRad -= steerInput * v.spec.handling * steerFactor * dirSign * dt

        val vx = sin(v.yawRad) * v.speed
        val vz = cos(v.yawRad) * v.speed
        val targetFlyVy = if (isVehicleFlying) {
            val targetY = if (driveGas) 18f else 12f
            (targetY - v.y) * 2.2f
        } else 0f

        physicsWorld.updateVehicleVelocity(
            id = v.id,
            style = v.spec.style,
            vx = vx,
            vz = vz,
            yawRad = v.yawRad,
            isFlying = isVehicleFlying,
            targetFlyVy = targetFlyVy
        )

        v.wheelSpin += v.speed * dt * 2.2f
        v.rotorSpin += dt * (if (isVehicleFlying) 28f else 6f)

        playerYawRad = v.yawRad
        cameraYawRad = lerpAngle(cameraYawRad, v.yawRad + PI.toFloat(), min(1f, dt * 3.5f))
    }

    private fun absSpeed(s: Float) = if (s < 0f) -s else s

    private fun stepVehiclesAiAndConvoy(dt: Float) {
        for (v in vehicles) {
            if (v == activeVehicle) continue
            if (v.isAiTraffic) {
                val target = WorldLayout.navNodes[v.aiTargetNode]
                val dx = target.x - v.x
                val dz = target.z - v.z
                val d = hypot(dx, dz)
                if (d < 4.5f) {
                    val neighbors = target.neighbors
                    v.aiTargetNode = neighbors[Random.nextInt(neighbors.size)]
                } else {
                    val targetYaw = atan2(dx, dz)
                    v.yawRad = lerpAngle(v.yawRad, targetYaw, min(1f, dt * 4f))
                    // Stop if player is directly in front
                    val distToPlayer = hypot(playerX - v.x, playerZ - v.z)
                    val targetSpd = if (distToPlayer < 6.5f) 0f else 12.5f
                    v.speed += (targetSpd - v.speed) * min(1f, dt * 3f)
                    v.wheelSpin += v.speed * dt * 2.0f
                }
                physicsWorld.updateVehicleVelocity(
                    id = v.id,
                    style = v.spec.style,
                    vx = sin(v.yawRad) * v.speed,
                    vz = cos(v.yawRad) * v.speed,
                    yawRad = v.yawRad,
                    isFlying = false,
                    targetFlyVy = 0f
                )
            } else if (v.isConvoy) {
                val leaderYaw = activeVehicle?.yawRad ?: playerYawRad
                val targetX = playerX - sin(leaderYaw) * 8.5f + cos(leaderYaw) * v.convoyOffsetSide
                val targetZ = playerZ - cos(leaderYaw) * 8.5f - sin(leaderYaw) * v.convoyOffsetSide
                val dx = targetX - v.x
                val dz = targetZ - v.z
                val dist = hypot(dx, dz)
                if (dist > 2.2f) {
                    val desiredYaw = atan2(dx, dz)
                    v.yawRad = lerpAngle(v.yawRad, desiredYaw, min(1f, dt * 5f))
                    v.speed = (dist * 3.5f).coerceIn(0f, 36f)
                    v.wheelSpin += v.speed * dt * 2.2f
                } else {
                    v.speed = 0f
                    v.yawRad = lerpAngle(v.yawRad, leaderYaw, min(1f, dt * 4f))
                }
                physicsWorld.updateVehicleVelocity(
                    id = v.id,
                    style = v.spec.style,
                    vx = sin(v.yawRad) * v.speed,
                    vz = cos(v.yawRad) * v.speed,
                    yawRad = v.yawRad,
                    isFlying = false,
                    targetFlyVy = 0f
                )
            }
        }
    }

    private fun stepCompanions(dt: Float) {
        if (activeVehicle != null) return
        for (c in companions) {
            val targetX = playerX + cos(playerYawRad) * c.offsetX - sin(playerYawRad) * c.offsetZ
            val targetZ = playerZ - sin(playerYawRad) * c.offsetX - cos(playerYawRad) * c.offsetZ
            val dx = targetX - c.x
            val dz = targetZ - c.z
            val d = hypot(dx, dz)
            if (d > 1.2f) {
                val spd = if (d > 10f) 11f else 5.6f
                val yaw = atan2(dx, dz)
                c.yawRad = lerpAngle(c.yawRad, yaw, min(1f, dt * 8f))
                c.x += sin(c.yawRad) * min(d, spd * dt)
                c.z += cos(c.yawRad) * min(d, spd * dt)
                c.walkPhase += dt * spd * 1.8f
            }
        }
    }

    private fun stepPedestrians(dt: Float) {
        for (p in pedestrians) {
            if (p.panicTimer > 0f) {
                p.panicTimer -= dt
                val awayYaw = atan2(p.x - playerX, p.z - playerZ)
                p.yawRad = lerpAngle(p.yawRad, awayYaw, min(1f, dt * 6f))
                val (rx, rz) = WorldLayout.resolveCollision(
                    p.x + sin(p.yawRad) * 6.5f * dt,
                    p.z + cos(p.yawRad) * 6.5f * dt,
                    0.5f
                )
                p.x = rx; p.z = rz
                p.walkPhase += dt * 12f
            } else {
                p.walkPhase += dt * 3.0f
                val t = worldTimeSec * 0.25f + p.homeX
                val targetX = p.homeX + sin(t) * 6f
                val targetZ = p.homeZ + cos(t) * 6f
                val dx = targetX - p.x
                val dz = targetZ - p.z
                if (hypot(dx, dz) > 0.4f) {
                    p.yawRad = atan2(dx, dz)
                    p.x += sin(p.yawRad) * 1.6f * dt
                    p.z += cos(p.yawRad) * 1.6f * dt
                }
            }
        }
    }

    private fun stepProjectiles(dt: Float) {
        val it = projectiles.iterator()
        while (it.hasNext()) {
            val pr = it.next()
            pr.lifeSec -= dt
            val nextX = pr.x + pr.vx * dt
            val nextY = pr.y + pr.vy * dt
            val nextZ = pr.z + pr.vz * dt
            val rayHit = physicsWorld.raycast(pr.x, pr.y, pr.z, nextX, nextY, nextZ)
            if (rayHit != null) {
                pr.x = rayHit.x
                pr.y = rayHit.y
                pr.z = rayHit.z
            } else {
                pr.x = nextX
                pr.y = nextY
                pr.z = nextZ
            }
            if (pr.isExplosive && pr.vy != 0f) {
                pr.vy -= 14f * dt
            }
            val hitGround = pr.y <= 0.1f
            var hitTarget = false
            for (ped in pedestrians) {
                if (hypot(ped.x - pr.x, ped.z - pr.z) < 1.3f) {
                    ped.panicTimer = 6f
                    hitTarget = true
                }
            }
            if (pr.lifeSec <= 0f || hitGround || hitTarget || rayHit != null) {
                if (pr.isExplosive) {
                    val exY = max(0.3f, pr.y)
                    explosions.add(ExplosionFx(pr.x, exY, pr.z))
                    soundEngine.playExplosion()
                    physicsWorld.applyExplosionImpulse(pr.x, exY, pr.z, 15f, 8500f)
                    auraStars = min(5, auraStars + 1)
                }
                it.remove()
            }
        }
        val exIt = explosions.iterator()
        while (exIt.hasNext()) {
            val ex = exIt.next()
            ex.ageSec += dt
            if (ex.ageSec >= ex.maxAgeSec) exIt.remove()
        }
    }

    private fun stepCashAndHeli(dt: Float) {
        if (heliRainTimer > 0f) {
            heliRainTimer -= dt
            heliX += (playerX - heliX) * min(1f, dt * 1.2f)
            heliZ += (playerZ - heliZ) * min(1f, dt * 1.2f)
            if (Random.nextFloat() < dt * 18f) {
                cashBills.add(
                    CashBill(
                        x = heliX + (Random.nextFloat() - 0.5f) * 8f,
                        y = heliY - 2f,
                        z = heliZ + (Random.nextFloat() - 0.5f) * 8f,
                        vx = (Random.nextFloat() - 0.5f) * 2.5f,
                        vy = -4.5f - Random.nextFloat() * 2f,
                        vz = (Random.nextFloat() - 0.5f) * 2.5f,
                        rotY = Random.nextFloat() * 6f,
                        rotX = Random.nextFloat() * 3f,
                        lifeSec = 5.5f
                    )
                )
            }
        }

        val it = cashBills.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b.lifeSec -= dt
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.z += b.vz * dt
            b.vy = (b.vy - 4.5f * dt).coerceAtLeast(-5f)
            b.rotY += dt * 3.5f
            b.rotX += sin(worldTimeSec * 4f + b.x) * dt * 2.5f
            if (b.y < 0.08f) {
                b.y = 0.08f
                b.vx = 0f
                b.vz = 0f
            }
            if (b.lifeSec <= 0f) it.remove()
        }
    }

    private fun stepMissionAndTriggers(dt: Float) {
        // Gun shop gold trigger ring
        if (activeVehicle == null && screenMode == UiScreenMode.PLAYING && gunShopPromptCooldown <= 0f) {
            if (WorldLayout.isNearGunShopRing(playerX, playerZ)) {
                gunShopPromptCooldown = 4.5f
                onGunShopTriggered?.invoke()
            }
        }

        // Active mission check
        val m = activeMission
        if (m != null) {
            missionTimerSec -= dt
            val poi = WorldLayout.pois.first { it.type == m.targetPoi }
            val d = hypot(playerX - poi.worldX, playerZ - poi.worldZ)
            if (d < 11f) {
                cashDollars += m.rewardCash
                netWorthCrores += 1
                activeMission = null
                setMarker(null, null)
                soundEngine.playMissionFanfare()
                showToast("Mission Complete! +$${m.rewardCash}")
                onMissionCompleted?.invoke(m)
            } else if (missionTimerSec <= 0f) {
                activeMission = null
                setMarker(null, null)
                showToast("Mission Timed Out! Try again from Phone -> Order")
            }
        }
    }

    fun buildSnapshot(): HudSnapshot {
        val (nearPoi, nearDist) = WorldLayout.nearestPoi(playerX, playerZ)
        val mx = markerX
        val mz = markerZ
        val markerDistStr = if (mx != null && mz != null) {
            val distM = hypot(mx - playerX, mz - playerZ)
            String.format("%.1f km", (distM / 100f).coerceAtLeast(0.1f))
        } else null

        var nearVeh = false
        val curVeh = activeVehicle
        if (curVeh == null) {
            synchronized(simLock) {
                for (v in vehicles) {
                    if (hypot(v.x - playerX, v.z - playerZ) < 5.5f) {
                        nearVeh = true
                        break
                    }
                }
            }
        }

        val rawSpeedKmh = if (curVeh != null) {
            val kmh = (absSpeed(curVeh.speed) * 3.6f * (if (driveNitro) 2.2f else 1.5f)).toInt()
            kmh.coerceIn(0, 999)
        } else 0

        return HudSnapshot(
            playerX = playerX,
            playerZ = playerZ,
            playerYawRad = playerYawRad,
            health = health,
            stamina = stamina,
            speedKmh = rawSpeedKmh,
            inVehicle = curVeh != null,
            canFlyVehicle = curVeh?.spec?.canFly == true,
            isFlying = isVehicleFlying,
            nearEnterableVehicle = nearVeh,
            nearGunShopRing = curVeh == null && WorldLayout.isNearGunShopRing(playerX, playerZ),
            nearestPoiName = nearPoi.type.label,
            nearestPoiMeters = nearDist.toInt(),
            markerX = mx,
            markerZ = mz,
            markerDistanceKm = markerDistStr,
            activeMission = activeMission,
            missionTimeLeftSec = missionTimerSec.toInt().coerceAtLeast(0),
            netWorthCrores = netWorthCrores,
            cashDollars = cashDollars,
            auraStars = auraStars,
            toastMessage = toastText
        )
    }

    private fun lerpAngle(a: Float, b: Float, t: Float): Float {
        var diff = (b - a) % (2f * PI.toFloat())
        if (diff > PI) diff -= 2f * PI.toFloat()
        if (diff < -PI) diff += 2f * PI.toFloat()
        return a + diff * t
    }
}
