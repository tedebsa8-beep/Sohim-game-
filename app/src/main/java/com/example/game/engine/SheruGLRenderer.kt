package com.example.game.engine

import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.game.model.GameCatalog
import com.example.game.model.UiScreenMode
import com.example.game.model.WeaponSkin
import com.example.game.model.WeatherMode
import com.example.game.world.WorldLayout
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class SheruGLRenderer(
    private val sim: GameSimulation,
    var selectedGunShopSkin: () -> WeaponSkin,
    var onSelfieFrame: (Bitmap) -> Unit,
    var onSnapshotUpdate: (HudSnapshot) -> Unit
) : GLSurfaceView.Renderer {

    private lateinit var shader: ShaderProgram
    private lateinit var meshes: MeshLibrary
    private lateinit var drawer: SheruModelDrawer

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)

    private var screenW = 1280
    private var screenH = 720
    private var lastTimeNs = System.nanoTime()
    private var frameCount = 0

    // Offscreen pixel buffer for live Phone Selfie camera preview (160x200)
    private val selfieW = 160
    private val selfieH = 200
    private val selfieBuf = ByteBuffer.allocateDirect(selfieW * selfieH * 4).order(ByteOrder.nativeOrder())
    private val selfiePixels = IntArray(selfieW * selfieH)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        shader = ShaderProgram()
        meshes = MeshLibrary()
        drawer = SheruModelDrawer(shader, meshes)
        lastTimeNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        screenW = width.coerceAtLeast(1)
        screenH = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, screenW, screenH)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastTimeNs) / 1_000_000_000.0).toFloat()
        lastTimeNs = now

        sim.step(dt)
        frameCount++
        if (frameCount % 2 == 0) {
            onSnapshotUpdate(sim.buildSnapshot())
        }

        // Optional live 3D Selfie Preview pass when Phone Camera app is open!
        if (sim.isSelfiePreviewActive && sim.screenMode == UiScreenMode.PLAYING && frameCount % 4 == 0) {
            renderSelfiePreviewPass()
        }

        GLES30.glViewport(0, 0, screenW, screenH)
        applySkyAndLighting()
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val aspect = screenW.toFloat() / screenH.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 56f, aspect, 0.25f, 750f)

        val camPos = setupMainCamera()
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        drawer.setViewProjection(vpMatrix)
        GLES30.glUniform3f(shader.uCameraPosLocation, camPos[0], camPos[1], camPos[2])

        renderWorldScene(isSelfiePass = false)
    }

    private fun renderSelfiePreviewPass() {
        GLES30.glViewport(0, 0, selfieW, selfieH)
        applySkyAndLighting()
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        Matrix.perspectiveM(projMatrix, 0, 46f, selfieW.toFloat() / selfieH.toFloat(), 0.2f, 400f)
        val px = sim.playerX
        val py = sim.playerY
        val pz = sim.playerZ
        val yaw = sim.playerYawRad

        if (sim.selfieFacingFront) {
            val eyeX = px + sin(yaw) * 1.45f
            val eyeY = py + 1.66f
            val eyeZ = pz + cos(yaw) * 1.45f
            Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, px, py + 1.54f, pz, 0f, 1f, 0f)
            GLES30.glUniform3f(shader.uCameraPosLocation, eyeX, eyeY, eyeZ)
        } else {
            val eyeX = px + sin(yaw) * 0.5f
            val eyeY = py + 1.66f
            val eyeZ = pz + cos(yaw) * 0.5f
            Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, px + sin(yaw) * 12f, py + 1.6f, pz + cos(yaw) * 12f, 0f, 1f, 0f)
            GLES30.glUniform3f(shader.uCameraPosLocation, eyeX, eyeY, eyeZ)
        }
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        drawer.setViewProjection(vpMatrix)
        renderWorldScene(isSelfiePass = true)

        selfieBuf.position(0)
        GLES30.glReadPixels(0, 0, selfieW, selfieH, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, selfieBuf)
        selfieBuf.position(0)
        // Convert RGBA bytes to flipped ARGB IntArray
        for (row in 0 until selfieH) {
            val dstRow = selfieH - 1 - row
            for (col in 0 until selfieW) {
                val r = selfieBuf.get().toInt() and 0xFF
                val g = selfieBuf.get().toInt() and 0xFF
                val b = selfieBuf.get().toInt() and 0xFF
                val a = selfieBuf.get().toInt() and 0xFF
                selfiePixels[dstRow * selfieW + col] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        val bmp = Bitmap.createBitmap(selfiePixels, selfieW, selfieH, Bitmap.Config.ARGB_8888)
        onSelfieFrame(bmp)
    }

    private fun applySkyAndLighting() {
        shader.use()
        when (sim.weatherMode) {
            WeatherMode.DAY -> {
                GLES30.glClearColor(0.45f, 0.72f, 0.94f, 1f)
                GLES30.glUniform3f(shader.uLightDirLocation, 0.45f, 0.85f, 0.35f)
                GLES30.glUniform3f(shader.uSunColorLocation, 1.0f, 0.96f, 0.88f)
                GLES30.glUniform3f(shader.uSkyAmbientLocation, 0.44f, 0.56f, 0.70f)
                GLES30.glUniform3f(shader.uGroundAmbientLocation, 0.36f, 0.34f, 0.30f)
                GLES30.glUniform3f(shader.uFogColorLocation, 0.62f, 0.80f, 0.95f)
                GLES30.glUniform1f(shader.uFogDensityLocation, 0.0022f)
            }
            WeatherMode.CLOUD -> {
                GLES30.glClearColor(0.62f, 0.69f, 0.76f, 1f)
                GLES30.glUniform3f(shader.uLightDirLocation, 0.25f, 0.90f, 0.20f)
                GLES30.glUniform3f(shader.uSunColorLocation, 0.72f, 0.76f, 0.80f)
                GLES30.glUniform3f(shader.uSkyAmbientLocation, 0.48f, 0.52f, 0.58f)
                GLES30.glUniform3f(shader.uGroundAmbientLocation, 0.32f, 0.33f, 0.34f)
                GLES30.glUniform3f(shader.uFogColorLocation, 0.62f, 0.69f, 0.76f)
                GLES30.glUniform1f(shader.uFogDensityLocation, 0.0038f)
            }
            WeatherMode.NIGHT -> {
                GLES30.glClearColor(0.05f, 0.07f, 0.14f, 1f)
                GLES30.glUniform3f(shader.uLightDirLocation, -0.35f, 0.78f, -0.4f)
                GLES30.glUniform3f(shader.uSunColorLocation, 0.36f, 0.44f, 0.68f)
                GLES30.glUniform3f(shader.uSkyAmbientLocation, 0.16f, 0.20f, 0.34f)
                GLES30.glUniform3f(shader.uGroundAmbientLocation, 0.10f, 0.10f, 0.14f)
                GLES30.glUniform3f(shader.uFogColorLocation, 0.06f, 0.08f, 0.16f)
                GLES30.glUniform1f(shader.uFogDensityLocation, 0.0036f)
            }
        }
    }

    private fun setupMainCamera(): FloatArray {
        val eye: FloatArray
        val target: FloatArray
        when (sim.screenMode) {
            UiScreenMode.MAIN_MENU -> {
                // Iconic Main Menu diorama framing Sheru Bhai, Mansion sign, fountain, and parked Chiron!
                val sway = sin(sim.worldTimeSec * 0.35f) * 1.1f
                eye = floatArrayOf(WorldLayout.MANSION_X + 1.5f + sway, 2.3f, -55.5f)
                target = floatArrayOf(WorldLayout.MANSION_X + 1.5f, 2.8f, WorldLayout.MANSION_Z)
            }
            UiScreenMode.GUN_SHOP -> {
                // Frame the Gun Shop counter, Fox shopkeeper, and rotating 3D weapon pedestal
                eye = floatArrayOf(WorldLayout.GUNSHOP_X, 2.25f, 16.5f)
                target = floatArrayOf(WorldLayout.GUNSHOP_X, 1.48f, 11.8f)
            }
            else -> {
                val av = sim.activeVehicle
                val distMode = sim.cameraDistanceMode
                val baseDist = if (av != null) distMode.distance + 2.1f else distMode.distance
                val baseHeight = if (av != null) distMode.height + 0.6f else distMode.height
                val yaw = if (av != null && sim.cameraAngleIndex % 2 == 1) {
                    av.yawRad + PI.toFloat() * 0.5f
                } else {
                    sim.cameraYawRad
                }
                val ex = sim.playerX - sin(yaw) * baseDist * cos(sim.playerPitchRad)
                val ey = sim.playerY + baseHeight + sin(sim.playerPitchRad) * baseDist * 0.6f
                val ez = sim.playerZ - cos(yaw) * baseDist * cos(sim.playerPitchRad)
                eye = floatArrayOf(ex, ey.coerceAtLeast(0.75f), ez)
                target = floatArrayOf(sim.playerX, sim.playerY + 1.45f, sim.playerZ)
            }
        }
        Matrix.setLookAtM(viewMatrix, 0, eye[0], eye[1], eye[2], target[0], target[1], target[2], 0f, 1f, 0f)
        return eye
    }

    private fun renderWorldScene(isSelfiePass: Boolean) {
        val isNight = sim.weatherMode == WeatherMode.NIGHT

        // 1. Ocean & Sandy Island Base & Green Terrain
        drawer.drawBox(0f, -1.2f, 0f, 1400f, 1.0f, 1400f, 0f, 0f, 0xFF1A6CA8.toInt(), 0.7f)
        drawer.drawDisc(0f, -0.35f, 0f, 305f, 0xFFE6D5A9.toInt(), 0.05f) // Sandy coastline
        drawer.drawDisc(0f, -0.15f, 0f, 274f, 0xFF4F7D42.toInt(), 0.05f) // Lush island grass

        // Central City Paved Plaza
        drawer.drawBox(105f, -0.08f, -15f, 220f, 0.14f, 265f, 0f, 0f, 0xFFB8B4AA.toInt(), 0.08f)

        // North Lake
        drawer.drawDisc(15f, -0.02f, -182f, 34f, 0xFF2D8AC7.toInt(), 0.85f)

        // Stadium Green Pitch
        drawer.drawBox(118f, -0.02f, 108f, 44f, 0.08f, 34f, 0f, 0f, 0xFF3E8E41.toInt(), 0.05f)

        // 2. Road Network
        for (r in WorldLayout.roads) {
            val dx = r.x2 - r.x1
            val dz = r.z2 - r.z1
            val len = kotlin.math.hypot(dx, dz)
            val cx = (r.x1 + r.x2) * 0.5f
            val cz = (r.z1 + r.z2) * 0.5f
            val yaw = kotlin.math.atan2(dx, dz)
            val asphalt = if (r.isRunway) 0xFF383C42.toInt() else 0xFF34373D.toInt()
            drawer.drawBox(cx, 0.01f, cz, r.width, 0.05f, len + r.width * 0.6f, yaw, 0f, asphalt, 0.12f)
            // Yellow road center line or white runway stripe
            val stripeCol = if (r.isRunway) 0xFFEEEEEE.toInt() else 0xFFF2B705.toInt()
            drawer.drawBox(cx, 0.045f, cz, 0.45f, 0.02f, len, yaw, 0f, stripeCol, 0.1f, unlit = isNight)
        }

        // 3. Sheru Bhai Mansion (Exterior + Courtyard + Interior)
        renderSheruMansion(isNight)

        // 4. Luxury Gun Shop (Storefront + Interior + Fox Shopkeeper + Rotating Gun)
        renderGunShop(isNight)

        // 5. Skyscrapers & City Landmarks
        for (b in WorldLayout.skyscrapers) {
            drawer.drawBox(b.cx, b.height * 0.5f, b.cz, b.halfW * 2f, b.height, b.halfD * 2f, 0f, 0f, b.wallColor, 0.25f)
            // Roof trim
            drawer.drawBox(b.cx, b.height + 0.4f, b.cz, b.halfW * 2.06f, 0.8f, b.halfD * 2.06f, 0f, 0f, b.trimColor, 0.5f)
            if (b.hasWindows) {
                val winCol = if (isNight) 0xFFFFE082.toInt() else 0xFF81B1D4.toInt()
                val floors = (b.height / 5.5f).toInt().coerceIn(1, 9)
                for (f in 1..floors) {
                    val wy = f * 4.8f - 1.5f
                    if (wy < b.height - 1.5f) {
                        drawer.drawBox(b.cx, wy, b.cz, b.halfW * 2.02f, 1.8f, b.halfD * 1.72f, 0f, 0f, winCol, 0.85f, unlit = isNight)
                        drawer.drawBox(b.cx, wy, b.cz, b.halfW * 1.72f, 1.8f, b.halfD * 2.02f, 0f, 0f, winCol, 0.85f, unlit = isNight)
                    }
                }
            }
            if (b.hasBillboard) {
                drawer.drawBox(b.cx, b.height * 0.35f, b.cz + b.halfD + 0.35f, b.halfW * 1.5f, 5.5f, 0.5f, 0f, 0f, b.billboardColor, 0.4f, unlit = true)
            }
        }

        // 6. Trees & Palms
        for (t in WorldLayout.trees) {
            val s = t.scale
            drawer.drawCylinder(t.x, 2.2f * s, t.z, 0.45f * s, 4.4f * s, 0.45f * s, color = 0xFF6D4C41.toInt(), metallic = 0.05f)
            if (t.isPalm) {
                for (i in 0 until 5) {
                    val a = i * (2f * PI.toFloat() / 5f)
                    drawer.drawBox(t.x + cos(a) * 1.4f * s, 4.4f * s, t.z + sin(a) * 1.4f * s, 2.8f * s, 0.22f * s, 0.8f * s, -a, 0.25f, 0xFF388E3C.toInt(), 0.05f)
                }
            } else {
                drawer.drawSphere(t.x, 4.8f * s, t.z, 3.6f * s, 3.2f * s, 3.6f * s, 0xFF2E7D32.toInt(), 0.05f)
            }
        }

        // 7. Active Mission Beacon Ring
        sim.activeMission?.let { m ->
            val poi = WorldLayout.pois.first { it.type == m.targetPoi }
            val pulse = 4.2f + sin(sim.worldTimeSec * 4f) * 0.5f
            drawer.drawRing(poi.worldX, 0.14f, poi.worldZ, pulse, 0xFFFFD54F.toInt(), unlit = true)
            drawer.drawCylinder(poi.worldX, 12f, poi.worldZ, 1.4f, 24f, 1.4f, color = 0x55FFD54F, unlit = true)
        }

        // 8. Vehicles, Characters, Projectiles, Cash Rain
        synchronized(sim.simLock) {
            for (v in sim.vehicles) {
                drawer.drawVehicle(v, isNight, isPlayerInside = (v == sim.activeVehicle))
            }

            if (sim.screenMode == UiScreenMode.MAIN_MENU) {
                drawer.drawSheruBhai(
                    x = WorldLayout.MANSION_X - 3.2f,
                    y = 0f,
                    z = -63.5f,
                    yawRad = 0.25f,
                    walkPhase = 0f,
                    punchAnim = 0f,
                    holdingPhone = false,
                    weapon = sim.equippedWeapon,
                    weaponSkin = null,
                    goldAura = sim.goldAuraActive
                )
            } else if (sim.activeVehicle == null) {
                val skin = sim.getWeaponSkin(sim.equippedWeapon)
                drawer.drawSheruBhai(
                    x = sim.playerX,
                    y = sim.playerY,
                    z = sim.playerZ,
                    yawRad = sim.playerYawRad,
                    walkPhase = sim.walkPhase,
                    punchAnim = sim.punchAnim,
                    holdingPhone = sim.isPhoneOpen && !isSelfiePass,
                    weapon = sim.equippedWeapon,
                    weaponSkin = skin,
                    goldAura = sim.goldAuraActive
                )
            }

            // Companions: Bodyguards & Chhotu Sheru
            for (c in sim.companions) {
                if (c.isChhotu) {
                    drawer.drawSheruBhai(c.x, 0f, c.z, c.yawRad, c.walkPhase, 0f, false, sim.equippedWeapon, null, false, scale = 0.56f)
                } else {
                    drawer.drawBodyguardOrNpc(c.x, c.z, c.yawRad, c.walkPhase, 0xFF1A1D24.toInt(), 0xFF424242.toInt(), isAnimalGuard = true)
                }
            }

            // Pedestrians
            for (p in sim.pedestrians) {
                drawer.drawBodyguardOrNpc(p.x, p.z, p.yawRad, p.walkPhase, p.suitColor, p.headColor, isAnimalGuard = false)
            }

            // Projectiles & Explosions
            for (pr in sim.projectiles) {
                drawer.drawSphere(pr.x, pr.y, pr.z, 0.28f, 0.28f, 0.28f, pr.color, 0.5f, unlit = true)
            }
            for (ex in sim.explosions) {
                val t = ex.ageSec / ex.maxAgeSec
                val rad = 1.5f + t * 9.5f
                val col = if (t < 0.4f) 0xFFFFEB3B.toInt() else 0xFFFF5722.toInt()
                drawer.drawSphere(ex.x, ex.y, ex.z, rad, rad, rad, col, 0.1f, unlit = true)
            }

            // Helicopter Dollar Rain Helicopter + Fluttering Cash Bills
            if (sim.heliRainTimer > 0f) {
                val heliSpec = GameCatalog.vehicles.first { it.id == "heli_gold" }
                val tmpHeli = WorldVehicle(0, heliSpec, sim.heliX, sim.heliY, sim.heliZ, sim.worldTimeSec * 0.4f, rotorSpin = sim.worldTimeSec * 26f)
                drawer.drawVehicle(tmpHeli, isNight, false)
            }
            for (b in sim.cashBills) {
                drawer.drawBox(b.x, b.y, b.z, 0.38f, 0.02f, 0.20f, b.rotY, b.rotX, 0xFF4CAF50.toInt(), 0.2f, unlit = true)
            }

            // Dynamic JBullet 3D rigid-body crates & barrels
            for ((propSpec, mat) in sim.physicsWorld.getPropRenderTransforms()) {
                drawer.drawPhysicsProp(propSpec, mat)
            }
        }
    }

    private fun renderSheruMansion(isNight: Boolean) {
        val mx = WorldLayout.MANSION_X
        val mz = WorldLayout.MANSION_Z
        val cream = 0xFFD9D0C1.toInt()
        val marble = 0xFFF2EFE9.toInt()
        val gold = 0xFFD4AF37.toInt()
        val darkSign = 0xFF15181F.toInt()

        // Courtyard Lawn, Marble Driveway & Compound Walls
        drawer.drawBox(mx, -0.02f, -87f, 62f, 0.08f, 58f, 0f, 0f, 0xFF4D7E3E.toInt(), 0.05f)
        drawer.drawBox(mx, 0.02f, -68f, 18f, 0.06f, 22f, 0f, 0f, marble, 0.35f)
        // Swimming Pool
        drawer.drawBox(mx - 20f, 0.04f, -75f, 14f, 0.08f, 9f, 0f, 0f, 0xFF29B6F6.toInt(), 0.85f)
        // 3-Tier Fountain in Front Courtyard
        val fx = mx + 12f
        val fz = -70f
        drawer.drawDisc(fx, 0.08f, fz, 4.4f, 0xFF26A69A.toInt(), 0.8f)
        drawer.drawCylinder(fx, 0.6f, fz, 3.0f, 0.5f, 3.0f, color = marble, metallic = 0.3f)
        drawer.drawCylinder(fx, 1.5f, fz, 1.8f, 0.4f, 1.8f, color = marble, metallic = 0.3f)
        drawer.drawCylinder(fx, 2.3f, fz, 0.9f, 0.4f, 0.9f, color = marble, metallic = 0.3f)
        val sprayH = 1.2f + sin(sim.worldTimeSec * 6f) * 0.35f
        drawer.drawCone(fx, 2.7f + sprayH * 0.5f, fz, 0.7f, sprayH, 0.7f, 0xFFE0F7FA.toInt())

        // Compound Walls + Gold Lion Medallions
        drawer.drawBox(64f, 2.0f, -87f, 1.4f, 4.0f, 58f, 0f, 0f, cream, 0.1f)
        drawer.drawBox(126f, 2.0f, -87f, 1.4f, 4.0f, 58f, 0f, 0f, cream, 0.1f)
        drawer.drawBox(76.5f, 2.0f, WorldLayout.MANSION_GATE_Z, 25f, 4.0f, 1.4f, 0f, 0f, cream, 0.1f)
        drawer.drawBox(113.5f, 2.0f, WorldLayout.MANSION_GATE_Z, 25f, 4.0f, 1.4f, 0f, 0f, cream, 0.1f)
        // Animated Sliding Iron Gate
        val gateSlide = sim.mansionGateOpen * 10.5f
        drawer.drawBox(mx - gateSlide, 1.8f, WorldLayout.MANSION_GATE_Z, 11.5f, 3.4f, 0.35f, 0f, 0f, 0xFF1A1C22.toInt(), 0.5f)
        drawer.drawBox(mx - gateSlide, 2.1f, WorldLayout.MANSION_GATE_Z + 0.22f, 1.6f, 1.6f, 0.1f, 0f, 0f, gold, 0.9f)

        // Mansion Building Shell (Back, Left, Right, Roof, Front flanking doorway)
        drawer.drawBox(mx, 0.04f, mz, 38f, 0.08f, 30f, 0f, 0f, marble, 0.6f) // Marble floor
        drawer.drawBox(mx, 7.6f, mz, 39f, 0.6f, 31f, 0f, 0f, cream, 0.15f) // Ceiling/Roof
        drawer.drawBox(mx, 3.8f, mz - 15f, 38f, 7.6f, 1.0f, 0f, 0f, cream, 0.15f) // Back wall
        drawer.drawBox(mx - 19f, 3.8f, mz, 1.0f, 7.6f, 30f, 0f, 0f, cream, 0.15f) // Left wall
        drawer.drawBox(mx + 19f, 3.8f, mz, 1.0f, 7.6f, 30f, 0f, 0f, cream, 0.15f) // Right wall
        // Front wall split around doorway (x in 92..98)
        drawer.drawBox(84f, 3.8f, WorldLayout.MANSION_DOOR_Z, 16f, 7.6f, 1.0f, 0f, 0f, cream, 0.15f)
        drawer.drawBox(106f, 3.8f, WorldLayout.MANSION_DOOR_Z, 16f, 7.6f, 1.0f, 0f, 0f, cream, 0.15f)
        drawer.drawBox(mx, 6.0f, WorldLayout.MANSION_DOOR_Z, 6.2f, 3.2f, 1.0f, 0f, 0f, cream, 0.15f)

        // Iconic "SHERU BHAI" Black & Gold Crown Marquee above Front Entrance
        drawer.drawBox(mx, 8.8f, WorldLayout.MANSION_DOOR_Z + 0.6f, 14.5f, 5.2f, 0.8f, 0f, 0f, darkSign, 0.6f)
        drawer.drawBox(mx, 11.5f, WorldLayout.MANSION_DOOR_Z + 0.8f, 14.8f, 0.3f, 0.9f, 0f, 0f, gold, 0.9f)
        drawer.drawSphere(mx, 8.6f, WorldLayout.MANSION_DOOR_Z + 1.1f, 2.2f, 2.2f, 0.4f, gold, 0.9f)

        // Mansion Interior Furniture (Rug, Sofas, Table, Staircase, Wall Lion Art, Chandelier)
        drawer.drawBox(mx, 0.09f, mz - 2f, 7.5f, 0.04f, 11f, 0f, 0f, 0xFF8E1B1B.toInt(), 0.1f) // Royal Red Rug
        drawer.drawBox(mx - 4.5f, 0.55f, mz - 2f, 1.8f, 0.9f, 6.2f, 0f, 0f, 0xFFEDE7DC.toInt(), 0.1f) // Sofa
        drawer.drawBox(mx + 4.5f, 0.55f, mz - 2f, 1.8f, 0.9f, 6.2f, 0f, 0f, 0xFFEDE7DC.toInt(), 0.1f) // Sofa 2
        drawer.drawBox(mx, 0.45f, mz - 2f, 2.2f, 0.5f, 3.4f, 0f, 0f, 0xFF3E2723.toInt(), 0.4f) // Coffee Table
        // Grand Staircase on Left Wall
        for (step in 0 until 8) {
            drawer.drawBox(mx - 14f, 0.4f + step * 0.55f, mz - 9f + step * 1.1f, 4.0f, 0.45f, 1.2f, 0f, 0f, marble, 0.4f)
        }
        // Chandelier & Gold Lion Frame on Back Wall
        drawer.drawSphere(mx, 6.4f, mz - 2f, 1.6f, 0.9f, 1.6f, gold, 0.95f, unlit = true)
        drawer.drawBox(mx, 4.2f, mz - 14.4f, 4.2f, 3.2f, 0.25f, 0f, 0f, darkSign, 0.5f)
        drawer.drawSphere(mx, 4.2f, mz - 14.2f, 1.8f, 1.8f, 0.2f, gold, 0.9f)
        // Wall TV
        drawer.drawBox(mx + 18.3f, 3.4f, mz - 2f, 0.25f, 2.8f, 5.2f, 0f, 0f, 0xFF101010.toInt(), 0.9f)

        if (isNight) {
            drawer.drawSphere(mx, 6.2f, mz - 2f, 0.5f, 0.5f, 0.5f, 0xFFFFF176.toInt(), 0.2f, unlit = true)
        }
    }

    private fun renderGunShop(isNight: Boolean) {
        val gx = WorldLayout.GUNSHOP_X
        val gz = 17.5f
        val black = 0xFF171A21.toInt()
        val gold = 0xFFD4AF37.toInt()
        val marble = 0xFFECE9E2.toInt()

        // Floor & Roof & Black-Gold Walls
        drawer.drawBox(gx, 0.04f, gz, 22f, 0.08f, 13f, 0f, 0f, marble, 0.55f)
        drawer.drawBox(gx, 5.4f, gz, 22.8f, 0.6f, 13.8f, 0f, 0f, black, 0.4f)
        drawer.drawBox(gx, 2.7f, 11f, 22f, 5.4f, 0.8f, 0f, 0f, black, 0.35f) // Back wall
        drawer.drawBox(gx - 11f, 2.7f, gz, 0.8f, 5.4f, 13f, 0f, 0f, black, 0.35f) // Left
        drawer.drawBox(gx + 11f, 2.7f, gz, 0.8f, 5.4f, 13f, 0f, 0f, black, 0.35f) // Right
        // Front gold-framed glass pillars flanking entrance (x in 128..136)
        drawer.drawBox(124.5f, 2.7f, 24f, 7f, 5.4f, 0.4f, 0f, 0f, 0x66407088, 0.9f)
        drawer.drawBox(139.5f, 2.7f, 24f, 7f, 5.4f, 0.4f, 0f, 0f, 0x66407088, 0.9f)
        // Gold Roof Sign Strip
        drawer.drawBox(gx, 5.65f, 24.3f, 22.8f, 0.45f, 0.6f, 0f, 0f, gold, 0.9f, unlit = isNight)
        // Counter inside Gun Shop
        drawer.drawBox(gx, 0.65f, 13.4f, 11f, 1.25f, 1.3f, 0f, 0f, black, 0.4f)
        drawer.drawBox(gx, 1.30f, 13.4f, 11.1f, 0.08f, 1.4f, 0f, 0f, gold, 0.9f)

        // Glass Display Cases
        drawer.drawBox(gx - 6.5f, 0.6f, 18.2f, 2.6f, 1.1f, 1.8f, 0f, 0f, black, 0.4f)
        drawer.drawBox(gx + 6.5f, 0.6f, 18.2f, 2.6f, 1.1f, 1.8f, 0f, 0f, black, 0.4f)

        // Fox Shopkeeper in Tuxedo behind Counter!
        drawer.drawBodyguardOrNpc(gx - 1.3f, 12.1f, 0f, 0f, 0xFF1F2128.toInt(), 0xFFD96B27.toInt(), isAnimalGuard = true)

        // Gold Interaction Ring in front of counter
        drawer.drawRing(WorldLayout.GUNSHOP_RING_X, 0.12f, WorldLayout.GUNSHOP_RING_Z, 1.65f, gold, unlit = true)

        // 3D Rotating Weapon on Pedestal (visible both in-world and centered in GUN_SHOP screen!)
        val displaySkin = selectedGunShopSkin()
        drawer.drawRing(gx, 1.38f, 13.4f, 0.72f, gold, unlit = true)
        drawer.drawWeaponModel(
            x = gx,
            y = 1.66f + sin(sim.worldTimeSec * 2.5f) * 0.04f,
            z = 13.4f,
            yawRad = if (sim.screenMode == UiScreenMode.GUN_SHOP) sim.worldTimeSec * 0.9f else PI.toFloat() * 0.5f,
            type = displaySkin.weaponType,
            skin = displaySkin,
            scale = if (sim.screenMode == UiScreenMode.GUN_SHOP) 1.55f else 1.1f
        )
    }
}
