package com.example.game.engine

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.game.model.VehicleBodyStyle
import com.example.game.model.WeaponSkin
import com.example.game.model.WeaponType
import com.example.game.physics.DynamicPropSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws articulated 3D characters, vehicles, weapons, and props using MeshLibrary & ShaderProgram.
 */
class SheruModelDrawer(
    private val shader: ShaderProgram,
    private val meshes: MeshLibrary
) {
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private val vpMatrix = FloatArray(16)

    fun setViewProjection(vp: FloatArray) {
        System.arraycopy(vp, 0, vpMatrix, 0, 16)
    }

    fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float = 0f,
        pitchRad: Float = 0f,
        color: Int,
        metallic: Float = 0.1f,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        if (yawRad != 0f) Matrix.rotateM(model, 0, yawRad * 57.29578f, 0f, 1f, 0f)
        if (pitchRad != 0f) Matrix.rotateM(model, 0, pitchRad * 57.29578f, 1f, 0f, 0f)
        Matrix.scaleM(model, 0, sx, sy, sz)
        commitAndDraw(meshes.cube, color, metallic, unlit)
    }

    fun drawWedge(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float,
        color: Int,
        metallic: Float = 0.65f
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.rotateM(model, 0, yawRad * 57.29578f, 0f, 1f, 0f)
        Matrix.scaleM(model, 0, sx, sy, sz)
        commitAndDraw(meshes.wedge, color, metallic, false)
    }

    fun drawSphere(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Int,
        metallic: Float = 0.1f,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)
        commitAndDraw(meshes.sphere, color, metallic, unlit)
    }

    fun drawCylinder(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float = 0f,
        rollRad: Float = 0f,
        pitchRad: Float = 0f,
        color: Int,
        metallic: Float = 0.2f,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        if (yawRad != 0f) Matrix.rotateM(model, 0, yawRad * 57.29578f, 0f, 1f, 0f)
        if (pitchRad != 0f) Matrix.rotateM(model, 0, pitchRad * 57.29578f, 1f, 0f, 0f)
        if (rollRad != 0f) Matrix.rotateM(model, 0, rollRad * 57.29578f, 0f, 0f, 1f)
        Matrix.scaleM(model, 0, sx, sy, sz)
        commitAndDraw(meshes.cylinder, color, metallic, unlit)
    }

    fun drawCone(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Int
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)
        commitAndDraw(meshes.cone, color, 0.05f, false)
    }

    fun drawDisc(x: Float, y: Float, z: Float, radius: Float, color: Int, metallic: Float = 0.1f) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, radius * 2f, 1f, radius * 2f)
        commitAndDraw(meshes.disc, color, metallic, false)
    }

    fun drawRing(x: Float, y: Float, z: Float, radius: Float, color: Int, unlit: Boolean = true) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, radius, 1f, radius)
        commitAndDraw(meshes.ring, color, 0.8f, unlit)
    }

    fun drawPhysicsProp(spec: DynamicPropSpec, rigidBodyMatrix: FloatArray) {
        System.arraycopy(rigidBodyMatrix, 0, model, 0, 16)
        Matrix.scaleM(model, 0, spec.halfX * 2f, spec.halfY * 2f, spec.halfZ * 2f)
        commitAndDraw(if (spec.isCylinder) meshes.cylinder else meshes.cube, spec.color, spec.metallic, false)
    }

    private fun commitAndDraw(mesh: MeshBuffer, color: Int, metallic: Float, unlit: Boolean) {
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, model, 0)
        GLES30.glUniformMatrix4fv(shader.uMvpLocation, 1, false, mvp, 0)
        GLES30.glUniformMatrix4fv(shader.uModelLocation, 1, false, model, 0)

        val a = ((color ushr 24) and 0xFF) / 255f
        val r = ((color ushr 16) and 0xFF) / 255f
        val g = ((color ushr 8) and 0xFF) / 255f
        val b = (color and 0xFF) / 255f
        GLES30.glUniform4f(shader.uColorLocation, r, g, b, a)
        GLES30.glUniform1f(shader.uMetallicLocation, metallic)
        GLES30.glUniform1f(shader.uUnlitLocation, if (unlit) 1f else 0f)
        mesh.draw()
    }

    fun drawSheruBhai(
        x: Float, y: Float, z: Float,
        yawRad: Float,
        walkPhase: Float,
        punchAnim: Float,
        holdingPhone: Boolean,
        weapon: WeaponType,
        weaponSkin: WeaponSkin?,
        goldAura: Boolean,
        scale: Float = 1.0f
    ) {
        val suitWhite = if (goldAura) 0xFFF7E5A4.toInt() else 0xFFF3F1EC.toInt()
        val goldTrim = 0xFFD4AF37.toInt()
        val pawTan = 0xFFC7B8A8.toInt()
        val maneWhite = 0xFFEEECE6.toInt()
        val lionFace = 0xFFE5DFD5.toInt()

        val sinY = sin(yawRad)
        val cosY = cos(yawRad)

        fun localToWorld(lx: Float, ly: Float, lz: Float): Triple<Float, Float, Float> {
            val wx = x + (lx * cosY + lz * sinY) * scale
            val wy = y + ly * scale
            val wz = z + (-lx * sinY + lz * cosY) * scale
            return Triple(wx, wy, wz)
        }

        val legSwing = sin(walkPhase) * 0.42f
        val armSwing = -sin(walkPhase) * 0.36f

        // Ground shadow disc
        drawDisc(x, 0.03f, z, 0.55f * scale, 0x66000000, 0f)

        // Left & Right Legs (white trousers + white dress shoes)
        val (llx, lly, llz) = localToWorld(-0.14f, 0.45f, legSwing * 0.35f)
        drawBox(llx, lly, llz, 0.19f * scale, 0.78f * scale, 0.21f * scale, yawRad, legSwing, suitWhite, 0.1f)
        val (rlx, rly, rlz) = localToWorld(0.14f, 0.45f, -legSwing * 0.35f)
        drawBox(rlx, rly, rlz, 0.19f * scale, 0.78f * scale, 0.21f * scale, yawRad, -legSwing, suitWhite, 0.1f)

        // Torso (white luxury suit jacket + vest)
        val (tx, ty, tz) = localToWorld(0f, 1.15f, 0f)
        drawBox(tx, ty, tz, 0.50f * scale, 0.66f * scale, 0.28f * scale, yawRad, 0f, suitWhite, 0.12f)
        // Gold pocket trim & lapels
        val (gx, gy, gz) = localToWorld(0f, 1.24f, 0.145f)
        drawBox(gx, gy, gz, 0.24f * scale, 0.28f * scale, 0.03f * scale, yawRad, 0f, goldTrim, 0.85f)
        // Gold chain necklace + lion medallion
        val (cx, cy, cz) = localToWorld(0f, 1.38f, 0.16f)
        drawBox(cx, cy, cz, 0.16f * scale, 0.16f * scale, 0.04f * scale, yawRad, 0f, goldTrim, 0.92f)

        // Left Arm
        val (lax, lay, laz) = localToWorld(-0.34f, 1.13f, armSwing * 0.28f)
        drawBox(lax, lay, laz, 0.15f * scale, 0.58f * scale, 0.16f * scale, yawRad, armSwing, suitWhite, 0.1f)
        val (lhx, lhy, lhz) = localToWorld(-0.34f, 0.82f, armSwing * 0.38f)
        drawSphere(lhx, lhy, lhz, 0.12f * scale, 0.12f * scale, 0.12f * scale, pawTan, 0.1f)

        // Right Arm (raised if holding phone, punching, or aiming gun)
        val rPitch = when {
            holdingPhone -> -1.05f
            punchAnim > 0f -> -1.4f * punchAnim
            weapon != WeaponType.FISTS -> -1.25f
            else -> -armSwing
        }
        val rFwd = when {
            holdingPhone -> 0.24f
            punchAnim > 0f -> 0.35f * punchAnim
            weapon != WeaponType.FISTS -> 0.26f
            else -> -armSwing * 0.28f
        }
        val (rax, ray, raz) = localToWorld(0.34f, if (holdingPhone || weapon != WeaponType.FISTS) 1.24f else 1.13f, rFwd)
        drawBox(rax, ray, raz, 0.15f * scale, 0.58f * scale, 0.16f * scale, yawRad, rPitch, suitWhite, 0.1f)
        // Gold watch on wrist
        val (wx, wy, wz) = localToWorld(0.34f, if (holdingPhone || weapon != WeaponType.FISTS) 1.22f else 0.92f, rFwd + 0.18f)
        drawBox(wx, wy, wz, 0.16f * scale, 0.08f * scale, 0.17f * scale, yawRad, 0f, goldTrim, 0.9f)

        if (holdingPhone) {
            val (px, py, pz) = localToWorld(0.28f, 1.38f, 0.50f)
            drawBox(px, py, pz, 0.12f * scale, 0.22f * scale, 0.02f * scale, yawRad, -0.3f, goldTrim, 0.85f)
            val (psx, psy, psz) = localToWorld(0.28f, 1.38f, 0.485f)
            drawBox(psx, psy, psz, 0.10f * scale, 0.19f * scale, 0.01f * scale, yawRad, -0.3f, 0xFFFAF6EE.toInt(), 0.2f, unlit = true)
        } else if (weapon != WeaponType.FISTS) {
            val (gx2, gy2, gz2) = localToWorld(0.34f, 1.24f, 0.56f)
            drawWeaponModel(gx2, gy2, gz2, yawRad, weapon, weaponSkin, scale * 0.9f)
        }

        // White Lion Mane (layered spheres behind & around head)
        val (mx, my, mz) = localToWorld(0f, 1.66f, -0.05f)
        drawSphere(mx, my, mz, 0.46f * scale, 0.52f * scale, 0.42f * scale, maneWhite, 0.05f)
        val (mx2, my2, mz2) = localToWorld(0f, 1.54f, -0.08f)
        drawSphere(mx2, my2, mz2, 0.42f * scale, 0.36f * scale, 0.34f * scale, 0xFFE3DFD6.toInt(), 0.05f)

        // Lion Head + Snout + Ears + Eyes + Nose
        val (hx, hy, hz) = localToWorld(0f, 1.68f, 0.05f)
        drawSphere(hx, hy, hz, 0.31f * scale, 0.32f * scale, 0.33f * scale, lionFace, 0.1f)
        // Snout
        val (sx, sy, sz) = localToWorld(0f, 1.62f, 0.20f)
        drawBox(sx, sy, sz, 0.15f * scale, 0.13f * scale, 0.16f * scale, yawRad, 0f, 0xFFF2EDE4.toInt(), 0.08f)
        // Nose
        val (nx, ny, nz) = localToWorld(0f, 1.66f, 0.285f)
        drawBox(nx, ny, nz, 0.07f * scale, 0.045f * scale, 0.04f * scale, yawRad, 0f, 0xFF3E2D27.toInt(), 0.2f)
        // Eyes
        val (lex, ley, lez) = localToWorld(-0.08f, 1.72f, 0.195f)
        drawSphere(lex, ley, lez, 0.045f * scale, 0.04f * scale, 0.04f * scale, 0xFF1A1412.toInt(), 0.5f)
        val (rex, rey, rez) = localToWorld(0.08f, 1.72f, 0.195f)
        drawSphere(rex, rey, rez, 0.045f * scale, 0.04f * scale, 0.04f * scale, 0xFF1A1412.toInt(), 0.5f)
        // Ears
        val (elx, ely, elz) = localToWorld(-0.15f, 1.84f, 0.02f)
        drawSphere(elx, ely, elz, 0.09f * scale, 0.09f * scale, 0.06f * scale, maneWhite, 0.05f)
        val (erx, ery, erz) = localToWorld(0.15f, 1.84f, 0.02f)
        drawSphere(erx, ery, erz, 0.09f * scale, 0.09f * scale, 0.06f * scale, maneWhite, 0.05f)
    }

    fun drawBodyguardOrNpc(
        x: Float, z: Float, yawRad: Float, walkPhase: Float,
        suitColor: Int, headColor: Int, isAnimalGuard: Boolean
    ) {
        val sinY = sin(yawRad)
        val cosY = cos(yawRad)
        val legSwing = sin(walkPhase) * 0.38f

        drawDisc(x, 0.03f, z, 0.45f, 0x55000000, 0f)
        drawBox(x - 0.13f * cosY, 0.42f, z + 0.13f * sinY, 0.17f, 0.76f, 0.18f, yawRad, legSwing, suitColor, 0.1f)
        drawBox(x + 0.13f * cosY, 0.42f, z - 0.13f * sinY, 0.17f, 0.76f, 0.18f, yawRad, -legSwing, suitColor, 0.1f)
        drawBox(x, 1.12f, z, 0.46f, 0.64f, 0.25f, yawRad, 0f, suitColor, 0.15f)
        drawBox(x - 0.30f * cosY, 1.10f, z + 0.30f * sinY, 0.13f, 0.54f, 0.14f, yawRad, -legSwing, suitColor, 0.1f)
        drawBox(x + 0.30f * cosY, 1.10f, z - 0.30f * sinY, 0.13f, 0.54f, 0.14f, yawRad, legSwing, suitColor, 0.1f)
        drawSphere(x, 1.63f, z, 0.27f, 0.29f, 0.28f, headColor, 0.15f)

        if (isAnimalGuard) {
            // Fox/Wolf ears & dark sunglasses
            drawCone(x - 0.09f * cosY, 1.82f, z + 0.09f * sinY, 0.08f, 0.13f, 0.08f, headColor)
            drawCone(x + 0.09f * cosY, 1.82f, z - 0.09f * sinY, 0.08f, 0.13f, 0.08f, headColor)
            drawBox(x + 0.13f * sinY, 1.66f, z + 0.13f * cosY, 0.20f, 0.06f, 0.05f, yawRad, 0f, 0xFF111111.toInt(), 0.7f)
        }
    }

    fun drawWeaponModel(
        x: Float, y: Float, z: Float,
        yawRad: Float,
        type: WeaponType,
        skin: WeaponSkin?,
        scale: Float = 1f
    ) {
        val pri = (skin?.primaryColorHex ?: 0xFFD4AF37).toInt()
        val acc = (skin?.accentColorHex ?: 0xFF212121).toInt()
        val bar = (skin?.barrelColorHex ?: 0xFFB8860B).toInt()
        val sinY = sin(yawRad)
        val cosY = cos(yawRad)

        when (type) {
            WeaponType.PISTOL -> {
                drawBox(x, y, z, 0.06f * scale, 0.08f * scale, 0.32f * scale, yawRad, 0f, pri, 0.85f)
                drawBox(x - sinY * 0.09f * scale, y - 0.08f * scale, z - cosY * 0.09f * scale, 0.055f * scale, 0.14f * scale, 0.07f * scale, yawRad, 0.2f, acc, 0.3f)
            }
            WeaponType.RIFLE -> {
                drawBox(x, y, z, 0.08f * scale, 0.11f * scale, 0.78f * scale, yawRad, 0f, pri, 0.7f)
                drawBox(x + sinY * 0.05f * scale, y - 0.12f * scale, z + cosY * 0.05f * scale, 0.06f * scale, 0.22f * scale, 0.09f * scale, yawRad, -0.25f, bar, 0.8f)
                drawBox(x - sinY * 0.28f * scale, y - 0.03f * scale, z - cosY * 0.28f * scale, 0.07f * scale, 0.13f * scale, 0.22f * scale, yawRad, 0f, acc, 0.3f)
            }
            WeaponType.SNIPER -> {
                drawBox(x, y, z, 0.07f * scale, 0.10f * scale, 1.05f * scale, yawRad, 0f, pri, 0.75f)
                drawCylinder(x, y + 0.09f * scale, z, 0.06f * scale, 0.34f * scale, 0.06f * scale, yawRad, 0f, PI.toFloat() / 2f, acc, 0.85f)
            }
            WeaponType.MINIGUN -> {
                drawCylinder(x - sinY * 0.15f * scale, y, z - cosY * 0.15f * scale, 0.22f * scale, 0.36f * scale, 0.22f * scale, yawRad, 0f, PI.toFloat() / 2f, acc, 0.75f)
                for (i in 0 until 4) {
                    val a = i * (PI.toFloat() / 2f)
                    val bx = x + sinY * 0.26f * scale + cosY * cos(a) * 0.06f * scale
                    val by = y + sin(a) * 0.06f * scale
                    val bz = z + cosY * 0.26f * scale - sinY * cos(a) * 0.06f * scale
                    drawCylinder(bx, by, bz, 0.038f * scale, 0.56f * scale, 0.038f * scale, yawRad, 0f, PI.toFloat() / 2f, pri, 0.9f)
                }
            }
            WeaponType.RPG -> {
                drawCylinder(x, y, z, 0.11f * scale, 0.96f * scale, 0.11f * scale, yawRad, 0f, PI.toFloat() / 2f, pri, 0.6f)
                drawCone(x + sinY * 0.52f * scale, y, z + cosY * 0.52f * scale, 0.15f * scale, 0.24f * scale, 0.15f * scale, acc)
            }
            WeaponType.GRENADE -> {
                drawSphere(x, y, z, 0.13f * scale, 0.16f * scale, 0.13f * scale, pri, 0.8f)
            }
            WeaponType.STICKY_BOMB -> {
                drawBox(x, y, z, 0.14f * scale, 0.08f * scale, 0.22f * scale, yawRad, 0f, pri, 0.65f)
                drawBox(x, y + 0.045f * scale, z, 0.07f * scale, 0.02f * scale, 0.07f * scale, yawRad, 0f, acc, 0.9f, unlit = true)
            }
            WeaponType.FISTS -> {}
        }
    }

    fun drawVehicle(v: WorldVehicle, isNight: Boolean, isPlayerInside: Boolean) {
        val bodyPri = if (v.isGoldOverride) 0xFFD4AF37.toInt() else v.spec.primaryColor
        val bodySec = if (v.isGoldOverride) 0xFF1B1914.toInt() else v.spec.secondaryColor
        val wheelCol = if (v.isGoldOverride) 0xFFFFD54F.toInt() else v.spec.wheelColor

        val x = v.x
        val y = v.y
        val z = v.z
        val yaw = v.yawRad
        val sinY = sin(yaw)
        val cosY = cos(yaw)

        fun pt(lx: Float, ly: Float, lz: Float): Triple<Float, Float, Float> {
            return Triple(
                x + lx * cosY + lz * sinY,
                y + ly,
                z - lx * sinY + lz * cosY
            )
        }

        // Ground shadow
        drawDisc(x, 0.04f, z, 2.2f, 0x55000000, 0f)

        when (v.spec.style) {
            VehicleBodyStyle.F1_RACER -> {
                // Sleek F1 chassis + front/rear wings + 4 open wheels
                drawBox(x, y + 0.36f, z, 0.95f, 0.36f, 4.1f, yaw, 0f, bodyPri, 0.82f)
                val (nx, ny, nz) = pt(0f, 0.32f, 1.55f)
                drawWedge(nx, ny, nz, 0.85f, 0.35f, 1.3f, yaw, bodyPri, 0.85f)
                // Front & Rear Wings
                val (fwx, fwy, fwz) = pt(0f, 0.22f, 2.25f)
                drawBox(fwx, fwy, fwz, 1.95f, 0.09f, 0.45f, yaw, 0f, bodySec, 0.5f)
                val (rwx, rwy, rwz) = pt(0f, 0.85f, -1.95f)
                drawBox(rwx, rwy, rwz, 1.85f, 0.10f, 0.50f, yaw, 0f, bodySec, 0.5f)
                // Cockpit halo
                val (hx, hy, hz) = pt(0f, 0.65f, -0.1f)
                drawSphere(hx, hy, hz, 0.72f, 0.35f, 0.95f, 0xFF15181F.toInt(), 0.85f)
                drawCarWheels(x, y, z, yaw, 0.92f, 1.45f, 0.72f, 0.34f, wheelCol)
            }
            VehicleBodyStyle.HYPERCAR, VehicleBodyStyle.SUPERCAR -> {
                // Main lower body + sloped aerodynamic hood + glass cabin + rear wing
                drawBox(x, y + 0.44f, z - 0.1f, 1.96f, 0.48f, 4.2f, yaw, 0f, bodyPri, 0.86f)
                val (fx, fy, fz) = pt(0f, 0.45f, 1.45f)
                drawWedge(fx, fy, fz, 1.92f, 0.44f, 1.35f, yaw, bodyPri, 0.88f)
                // Teardrop dark glass cabin
                val (cx, cy, cz) = pt(0f, 0.84f, -0.15f)
                drawSphere(cx, cy, cz, 1.54f, 0.58f, 2.1f, bodySec, 0.92f)
                // Rear spoiler
                val (sx, sy, sz) = pt(0f, 0.88f, -2.0f)
                drawBox(sx, sy, sz, 1.86f, 0.08f, 0.32f, yaw, 0f, bodySec, 0.7f)
                // Headlights & Taillights
                val lightCol = if (isNight) 0xFFFFF8E1.toInt() else 0xFFE0F7FA.toInt()
                val (hl1x, hl1y, hl1z) = pt(-0.68f, 0.46f, 2.12f)
                val (hl2x, hl2y, hl2z) = pt(0.68f, 0.46f, 2.12f)
                drawBox(hl1x, hl1y, hl1z, 0.34f, 0.11f, 0.08f, yaw, 0f, lightCol, 0.2f, unlit = true)
                drawBox(hl2x, hl2y, hl2z, 0.34f, 0.11f, 0.08f, yaw, 0f, lightCol, 0.2f, unlit = true)
                val (tlx, tly, tlz) = pt(0f, 0.52f, -2.20f)
                drawBox(tlx, tly, tlz, 1.72f, 0.08f, 0.06f, yaw, 0f, 0xFFFF1744.toInt(), 0.2f, unlit = true)
                drawCarWheels(x, y, z, yaw, 0.96f, 1.35f, 0.74f, 0.28f, wheelCol)
            }
            VehicleBodyStyle.LUXURY_CONVERTIBLE -> {
                drawBox(x, y + 0.50f, z, 1.98f, 0.56f, 4.7f, yaw, 0f, bodyPri, 0.78f)
                val (gx, gy, gz) = pt(0f, 0.54f, 2.36f)
                drawBox(gx, gy, gz, 0.95f, 0.36f, 0.08f, yaw, 0f, bodySec, 0.92f)
                val (wx, wy, wz) = pt(0f, 0.92f, 0.55f)
                drawBox(wx, wy, wz, 1.65f, 0.38f, 0.08f, yaw, -0.35f, 0xFF90CAF9.toInt(), 0.9f)
                drawCarWheels(x, y, z, yaw, 0.98f, 1.48f, 0.74f, 0.26f, wheelCol)
            }
            VehicleBodyStyle.SUV_CONVOY -> {
                drawBox(x, y + 0.68f, z, 2.04f, 0.85f, 4.5f, yaw, 0f, bodyPri, 0.75f)
                val (cx, cy, cz) = pt(0f, 1.32f, -0.25f)
                drawBox(cx, cy, cz, 1.88f, 0.62f, 2.8f, yaw, 0f, bodySec, 0.85f)
                drawCarWheels(x, y, z, yaw, 1.02f, 1.42f, 0.84f, 0.32f, wheelCol)
            }
            VehicleBodyStyle.SPORT_BIKE, VehicleBodyStyle.CRUISER_BIKE -> {
                drawBox(x, y + 0.58f, z, 0.42f, 0.44f, 1.65f, yaw, 0f, bodyPri, 0.8f)
                val (hx, hy, hz) = pt(0f, 0.92f, 0.62f)
                drawBox(hx, hy, hz, 0.72f, 0.08f, 0.10f, yaw, 0f, bodySec, 0.7f)
                // Front & rear wheels
                val (fwx, fwy, fwz) = pt(0f, 0.35f, 0.80f)
                val (rwx, rwy, rwz) = pt(0f, 0.35f, -0.80f)
                drawCylinder(fwx, fwy, fwz, 0.68f, 0.16f, 0.68f, yaw, PI.toFloat() / 2f, 0f, 0xFF151515.toInt(), 0.2f)
                drawCylinder(rwx, rwy, rwz, 0.68f, 0.18f, 0.68f, yaw, PI.toFloat() / 2f, 0f, 0xFF151515.toInt(), 0.2f)
                drawCylinder(fwx, fwy, fwz, 0.42f, 0.18f, 0.42f, yaw, PI.toFloat() / 2f, 0f, wheelCol, 0.85f)
                drawCylinder(rwx, rwy, rwz, 0.42f, 0.20f, 0.42f, yaw, PI.toFloat() / 2f, 0f, wheelCol, 0.85f)
            }
            VehicleBodyStyle.HELICOPTER -> {
                // Skids
                val (sk1x, sk1y, sk1z) = pt(-0.85f, 0.10f, 0f)
                val (sk2x, sk2y, sk2z) = pt(0.85f, 0.10f, 0f)
                drawBox(sk1x, sk1y, sk1z, 0.12f, 0.10f, 3.2f, yaw, 0f, 0xFF222222.toInt(), 0.6f)
                drawBox(sk2x, sk2y, sk2z, 0.12f, 0.10f, 3.2f, yaw, 0f, 0xFF222222.toInt(), 0.6f)
                // Cabin & Tail Boom
                drawSphere(x, y + 1.15f, z + 0.35f, 1.8f, 1.45f, 3.2f, bodyPri, 0.82f)
                val (tx, ty, tz) = pt(0f, 1.25f, -2.1f)
                drawBox(tx, ty, tz, 0.36f, 0.36f, 3.2f, yaw, 0f, bodySec, 0.7f)
                // Spinning Main Rotor
                drawBox(x, y + 2.08f, z + 0.2f, 6.2f, 0.05f, 0.24f, yaw + v.rotorSpin, 0f, 0xFF212121.toInt(), 0.7f)
                drawBox(x, y + 2.08f, z + 0.2f, 0.24f, 0.05f, 6.2f, yaw + v.rotorSpin, 0f, 0xFF212121.toInt(), 0.7f)
            }
            VehicleBodyStyle.PRIVATE_JET -> {
                // Fuselage
                drawCylinder(x, y + 1.05f, z, 1.2f, 6.4f, 1.2f, yaw, 0f, PI.toFloat() / 2f, bodyPri, 0.85f)
                // Nose cone
                val (nx, ny, nz) = pt(0f, 1.05f, 3.65f)
                drawBox(nx, ny, nz, 0.75f, 0.65f, 1.1f, yaw, 0f, bodySec, 0.85f)
                // Swept Wings
                drawBox(x, y + 0.92f, z - 0.3f, 7.6f, 0.14f, 1.65f, yaw, 0f, bodyPri, 0.8f)
                // Tail Fin
                val (tx, ty, tz) = pt(0f, 1.95f, -2.5f)
                drawBox(tx, ty, tz, 0.16f, 1.6f, 1.1f, yaw, 0f, bodySec, 0.8f)
                drawCarWheels(x, y, z, yaw, 0.8f, 1.6f, 0.42f, 0.18f, wheelCol)
            }
        }

        // Draw Sheru Bhai seated inside vehicle!
        if (isPlayerInside) {
            val (sx, sy, sz) = pt(0f, 0.66f, 0.05f)
            drawSphere(sx, sy + 0.32f, sz, 0.32f, 0.34f, 0.34f, 0xFFEEECE6.toInt(), 0.1f)
            drawSphere(sx, sy + 0.32f, sz + 0.06f * cosY, 0.24f, 0.24f, 0.24f, 0xFFE5DFD5.toInt(), 0.1f)
        }
    }

    private fun drawCarWheels(
        cx: Float, cy: Float, cz: Float,
        yaw: Float,
        halfTrack: Float,
        halfWheelbase: Float,
        diameter: Float,
        width: Float,
        rimColor: Int
    ) {
        val sinY = sin(yaw)
        val cosY = cos(yaw)
        val offsets = listOf(
            -halfTrack to halfWheelbase,
            halfTrack to halfWheelbase,
            -halfTrack to -halfWheelbase,
            halfTrack to -halfWheelbase
        )
        for ((ox, oz) in offsets) {
            val wx = cx + ox * cosY + oz * sinY
            val wy = cy + diameter * 0.5f
            val wz = cz - ox * sinY + oz * cosY
            drawCylinder(wx, wy, wz, diameter, width, diameter, yaw, PI.toFloat() / 2f, 0f, 0xFF151515.toInt(), 0.2f)
            drawCylinder(wx, wy, wz, diameter * 0.62f, width + 0.03f, diameter * 0.62f, yaw, PI.toFloat() / 2f, 0f, rimColor, 0.9f)
        }
    }
}
