package com.example.game.physics

import com.bulletphysics.collision.broadphase.DbvtBroadphase
import com.bulletphysics.collision.dispatch.CollisionConfiguration
import com.bulletphysics.collision.dispatch.CollisionDispatcher
import com.bulletphysics.collision.dispatch.CollisionFlags
import com.bulletphysics.collision.dispatch.CollisionObject
import com.bulletphysics.collision.dispatch.CollisionWorld
import com.bulletphysics.collision.dispatch.DefaultCollisionConfiguration
import com.bulletphysics.collision.shapes.BoxShape
import com.bulletphysics.collision.shapes.CapsuleShape
import com.bulletphysics.collision.shapes.CollisionShape
import com.bulletphysics.collision.shapes.CylinderShape
import com.bulletphysics.collision.shapes.StaticPlaneShape
import com.bulletphysics.dynamics.DiscreteDynamicsWorld
import com.bulletphysics.dynamics.RigidBody
import com.bulletphysics.dynamics.RigidBodyConstructionInfo
import com.bulletphysics.dynamics.constraintsolver.SequentialImpulseConstraintSolver
import com.bulletphysics.linearmath.DefaultMotionState
import com.bulletphysics.linearmath.Transform
import com.example.game.model.VehicleBodyStyle
import com.example.game.world.WorldLayout
import javax.vecmath.Matrix4f
import javax.vecmath.Quat4f
import javax.vecmath.Vector3f
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class DynamicPropSpec(
    val id: Int,
    val halfX: Float,
    val halfY: Float,
    val halfZ: Float,
    val color: Int,
    val metallic: Float,
    val isCylinder: Boolean = false
)

class PhysicsWorld3D {
    private val collisionConfig: CollisionConfiguration = DefaultCollisionConfiguration()
    private val dispatcher: CollisionDispatcher = CollisionDispatcher(collisionConfig)
    private val broadphase: DbvtBroadphase = DbvtBroadphase()
    private val solver: SequentialImpulseConstraintSolver = SequentialImpulseConstraintSolver()
    val dynamicsWorld: DiscreteDynamicsWorld = DiscreteDynamicsWorld(
        dispatcher,
        broadphase,
        solver,
        collisionConfig
    )

    private lateinit var playerBody: RigidBody
    private var playerInWorld: Boolean = false
    private lateinit var mansionGateBody: RigidBody

    private val vehicleBodies = HashMap<Int, RigidBody>()
    private val propBodies = ArrayList<Pair<DynamicPropSpec, RigidBody>>()
    private val reusableTransform = Transform()

    companion object {
        private const val PLAYER_HALF_HEIGHT_OFFSET = 0.95f
        private const val GRAVITY_Y = -24f
    }

    init {
        dynamicsWorld.setGravity(Vector3f(0f, GRAVITY_Y, 0f))
        buildStaticEnvironment()
        createPlayerBody(WorldLayout.MANSION_X, 0f, WorldLayout.MANSION_Z + 5f)
        spawnDefaultDynamicProps()
    }

    private fun buildStaticEnvironment() {
        // Main island ground plane at y = 0
        addStaticBody(
            shape = StaticPlaneShape(Vector3f(0f, 1f, 0f), 0f),
            x = 0f,
            y = 0f,
            z = 0f,
            friction = 0.85f
        )

        // Skyscrapers and landmark buildings
        for (b in WorldLayout.skyscrapers) {
            if (!b.solidCollision) continue
            addStaticBody(
                shape = BoxShape(Vector3f(b.halfW, b.height * 0.5f, b.halfD)),
                x = b.cx,
                y = b.height * 0.5f,
                z = b.cz
            )
        }

        // Mansion walls (open front doorway at x in 92..98, z = MANSION_DOOR_Z)
        val mx = WorldLayout.MANSION_X
        val mz = WorldLayout.MANSION_Z
        val mLeft = mx - WorldLayout.MANSION_HALF_W
        val mRight = mx + WorldLayout.MANSION_HALF_W
        val mBack = mz - WorldLayout.MANSION_HALF_D
        val mFront = WorldLayout.MANSION_DOOR_Z

        addStaticBox(mx, 3.8f, mBack, WorldLayout.MANSION_HALF_W, 3.8f, 0.5f)
        addStaticBox(mLeft, 3.8f, mz, 0.5f, 3.8f, WorldLayout.MANSION_HALF_D)
        addStaticBox(mRight, 3.8f, mz, 0.5f, 3.8f, WorldLayout.MANSION_HALF_D)
        addStaticBox(84f, 3.8f, mFront, 8f, 3.8f, 0.5f)
        addStaticBox(106f, 3.8f, mFront, 8f, 3.8f, 0.5f)
        // Mansion interior coffee table & fountain obstacle
        addStaticBox(mx, 0.45f, mz - 2f, 1.1f, 0.45f, 1.7f)
        addStaticBody(
            shape = CylinderShape(Vector3f(4.2f, 1.4f, 4.2f)),
            x = mx + 12f,
            y = 1.4f,
            z = -70f
        )

        // Mansion compound perimeter walls (gate opening at x in 89..101, z = MANSION_GATE_Z)
        addStaticBox(64f, 2.0f, -87f, 0.7f, 2.0f, 29f)
        addStaticBox(126f, 2.0f, -87f, 0.7f, 2.0f, 29f)
        addStaticBox(76.5f, 2.0f, WorldLayout.MANSION_GATE_Z, 12.5f, 2.0f, 0.7f)
        addStaticBox(113.5f, 2.0f, WorldLayout.MANSION_GATE_Z, 12.5f, 2.0f, 0.7f)

        // Kinematic Mansion Front Gate (slides open on X when player approaches)
        mansionGateBody = createKinematicBox(
            cx = mx,
            cy = 1.8f,
            cz = WorldLayout.MANSION_GATE_Z,
            hx = 5.75f,
            hy = 1.7f,
            hz = 0.25f
        )
        dynamicsWorld.addRigidBody(mansionGateBody)

        // Gun Shop walls & counter (open front doorway at z = 24f, x in 128..136)
        val gx = WorldLayout.GUNSHOP_X
        addStaticBox(gx, 2.7f, 11f, 11f, 2.7f, 0.4f)
        addStaticBox(gx - 11f, 2.7f, 17.5f, 0.4f, 2.7f, 6.5f)
        addStaticBox(gx + 11f, 2.7f, 17.5f, 0.4f, 2.7f, 6.5f)
        addStaticBox(124.5f, 2.7f, 24f, 3.5f, 2.7f, 0.3f)
        addStaticBox(139.5f, 2.7f, 24f, 3.5f, 2.7f, 0.3f)
        addStaticBox(gx, 0.65f, 13.4f, 5.5f, 0.65f, 0.65f) // Shop counter

        // Tree trunks
        for (t in WorldLayout.trees) {
            addStaticBody(
                shape = CylinderShape(Vector3f(0.38f * t.scale, 2.2f * t.scale, 0.38f * t.scale)),
                x = t.x,
                y = 2.2f * t.scale,
                z = t.z
            )
        }
    }

    private fun addStaticBox(cx: Float, cy: Float, cz: Float, hx: Float, hy: Float, hz: Float) {
        addStaticBody(BoxShape(Vector3f(hx, hy, hz)), cx, cy, cz)
    }

    private fun addStaticBody(
        shape: CollisionShape,
        x: Float,
        y: Float,
        z: Float,
        friction: Float = 0.6f
    ): RigidBody {
        val t = Transform().apply {
            setIdentity()
            origin.set(x, y, z)
        }
        val info = RigidBodyConstructionInfo(0f, DefaultMotionState(t), shape, Vector3f(0f, 0f, 0f)).apply {
            this.friction = friction
            this.restitution = 0.05f
        }
        val body = RigidBody(info)
        dynamicsWorld.addRigidBody(body)
        return body
    }

    private fun createKinematicBox(
        cx: Float,
        cy: Float,
        cz: Float,
        hx: Float,
        hy: Float,
        hz: Float
    ): RigidBody {
        val shape = BoxShape(Vector3f(hx, hy, hz))
        val t = Transform().apply {
            setIdentity()
            origin.set(cx, cy, cz)
        }
        val info = RigidBodyConstructionInfo(0f, DefaultMotionState(t), shape, Vector3f(0f, 0f, 0f))
        return RigidBody(info).apply {
            collisionFlags = collisionFlags or CollisionFlags.KINEMATIC_OBJECT
            activationState = CollisionObject.DISABLE_DEACTIVATION
        }
    }

    private fun createPlayerBody(x: Float, y: Float, z: Float) {
        val shape = CapsuleShape(0.48f, 0.94f)
        val mass = 80f
        val inertia = Vector3f()
        shape.calculateLocalInertia(mass, inertia)
        val t = Transform().apply {
            setIdentity()
            origin.set(x, y + PLAYER_HALF_HEIGHT_OFFSET, z)
        }
        val info = RigidBodyConstructionInfo(mass, DefaultMotionState(t), shape, inertia).apply {
            friction = 0.08f
            restitution = 0.0f
        }
        playerBody = RigidBody(info).apply {
            setAngularFactor(0f)
            activationState = CollisionObject.DISABLE_DEACTIVATION
        }
        dynamicsWorld.addRigidBody(playerBody)
        playerInWorld = true
    }

    private fun spawnDefaultDynamicProps() {
        val propLocations = listOf(
            // Mansion front driveway gold crates & bollards
            Triple(WorldLayout.MANSION_X - 6f, 0.45f, -61f),
            Triple(WorldLayout.MANSION_X - 6f, 1.35f, -61f),
            Triple(WorldLayout.MANSION_X + 14f, 0.45f, -61f),
            // Outside Gun Shop crates & cones
            Triple(WorldLayout.GUNSHOP_X - 7f, 0.45f, 27f),
            Triple(WorldLayout.GUNSHOP_X + 7f, 0.45f, 27f),
            Triple(WorldLayout.GUNSHOP_X + 7f, 1.35f, 27f),
            // Downtown avenue street cones / gold crates
            Triple(104f, 0.45f, -40f),
            Triple(104f, 0.45f, -35f),
            Triple(118f, 0.45f, 40f),
            Triple(118f, 1.35f, 40f),
            // Airport runway barrels
            Triple(-140f, 0.55f, 67f),
            Triple(-138f, 0.55f, 67f)
        )
        propLocations.forEachIndexed { idx, (px, py, pz) ->
            val isBarrel = idx >= 10 || idx % 3 == 2
            val half = if (isBarrel) 0.38f else 0.45f
            val heightHalf = if (isBarrel) 0.52f else 0.45f
            val shape: CollisionShape = if (isBarrel) {
                CylinderShape(Vector3f(half, heightHalf, half))
            } else {
                BoxShape(Vector3f(half, heightHalf, half))
            }
            val mass = 22f
            val inertia = Vector3f()
            shape.calculateLocalInertia(mass, inertia)
            val t = Transform().apply {
                setIdentity()
                origin.set(px, py, pz)
            }
            val info = RigidBodyConstructionInfo(mass, DefaultMotionState(t), shape, inertia).apply {
                friction = 0.65f
                restitution = 0.25f
            }
            val body = RigidBody(info).apply {
                setDamping(0.15f, 0.25f)
            }
            dynamicsWorld.addRigidBody(body)
            val spec = DynamicPropSpec(
                id = idx + 1,
                halfX = half,
                halfY = heightHalf,
                halfZ = half,
                color = when {
                    isBarrel -> 0xFFFF6D00.toInt()
                    idx % 2 == 0 -> 0xFFD4AF37.toInt()
                    else -> 0xFF8D6E63.toInt()
                },
                metallic = if (isBarrel || idx % 2 == 0) 0.7f else 0.15f,
                isCylinder = isBarrel
            )
            propBodies.add(spec to body)
        }
    }

    fun registerVehicle(id: Int, style: VehicleBodyStyle, x: Float, y: Float, z: Float, yawRad: Float) {
        if (vehicleBodies.containsKey(id)) return
        val (hx, hy, hz, mass) = when (style) {
            VehicleBodyStyle.SPORT_BIKE, VehicleBodyStyle.CRUISER_BIKE -> arrayOf(0.45f, 0.55f, 1.15f, 340f)
            VehicleBodyStyle.HELICOPTER -> arrayOf(1.1f, 1.0f, 2.2f, 1900f)
            VehicleBodyStyle.PRIVATE_JET -> arrayOf(2.4f, 1.05f, 3.4f, 2800f)
            VehicleBodyStyle.SUV_CONVOY -> arrayOf(1.05f, 0.85f, 2.25f, 2200f)
            else -> arrayOf(1.02f, 0.68f, 2.20f, 1450f)
        }
        val shape = BoxShape(Vector3f(hx, hy, hz))
        val inertia = Vector3f()
        shape.calculateLocalInertia(mass, inertia)
        val t = Transform().apply {
            setIdentity()
            origin.set(x, y + hy, z)
            setRotation(Quat4f(0f, sin(yawRad * 0.5f), 0f, cos(yawRad * 0.5f)))
        }
        val info = RigidBodyConstructionInfo(mass, DefaultMotionState(t), shape, inertia).apply {
            friction = 0.25f
            restitution = 0.15f
        }
        val body = RigidBody(info).apply {
            setAngularFactor(0f)
            setDamping(0.05f, 0.65f)
            activationState = CollisionObject.DISABLE_DEACTIVATION
        }
        dynamicsWorld.addRigidBody(body)
        vehicleBodies[id] = body
    }

    fun removeVehicle(id: Int) {
        vehicleBodies.remove(id)?.let { body ->
            dynamicsWorld.removeRigidBody(body)
        }
    }

    fun setPlayerActiveInWorld(active: Boolean, x: Float = 0f, y: Float = 0f, z: Float = 0f) {
        if (active && !playerInWorld) {
            setPlayerPose(x, y, z)
            dynamicsWorld.addRigidBody(playerBody)
            playerInWorld = true
        } else if (!active && playerInWorld) {
            dynamicsWorld.removeRigidBody(playerBody)
            playerInWorld = false
        }
    }

    fun setPlayerPose(x: Float, y: Float, z: Float) {
        val t = Transform().apply {
            setIdentity()
            origin.set(x, y + PLAYER_HALF_HEIGHT_OFFSET, z)
        }
        playerBody.proceedToTransform(t)
        playerBody.motionState?.setWorldTransform(t)
        playerBody.setLinearVelocity(Vector3f(0f, 0f, 0f))
        playerBody.activate(true)
    }

    fun applyPlayerMotion(vx: Float, vz: Float, jumpImpulseY: Float?) {
        if (!playerInWorld) return
        val curVel = Vector3f()
        playerBody.getLinearVelocity(curVel)
        val vy = if (jumpImpulseY != null) jumpImpulseY else curVel.y
        playerBody.setLinearVelocity(Vector3f(vx, vy, vz))
        playerBody.activate(true)
    }

    fun getPlayerPosition(): Triple<Float, Float, Float> {
        playerBody.getWorldTransform(reusableTransform)
        val o = reusableTransform.origin
        return Triple(o.x, (o.y - PLAYER_HALF_HEIGHT_OFFSET).coerceAtLeast(0f), o.z)
    }

    fun updateVehicleVelocity(
        id: Int,
        style: VehicleBodyStyle,
        vx: Float,
        vz: Float,
        yawRad: Float,
        isFlying: Boolean,
        targetFlyVy: Float
    ) {
        val body = vehicleBodies[id] ?: return
        body.getWorldTransform(reusableTransform)
        reusableTransform.setRotation(Quat4f(0f, sin(yawRad * 0.5f), 0f, cos(yawRad * 0.5f)))
        body.setWorldTransform(reusableTransform)
        if (isFlying) {
            body.setGravity(Vector3f(0f, 0f, 0f))
        } else {
            body.setGravity(Vector3f(0f, GRAVITY_Y, 0f))
        }
        val curVel = Vector3f()
        body.getLinearVelocity(curVel)
        val vy = if (isFlying) targetFlyVy else curVel.y
        body.setLinearVelocity(Vector3f(vx, vy, vz))
        body.setAngularVelocity(Vector3f(0f, 0f, 0f))
        body.activate(true)
    }

    fun teleportVehicle(id: Int, style: VehicleBodyStyle, x: Float, y: Float, z: Float, yawRad: Float) {
        val body = vehicleBodies[id] ?: return
        val hy = vehicleHalfHeight(style)
        val t = Transform().apply {
            setIdentity()
            origin.set(x, y + hy, z)
            setRotation(Quat4f(0f, sin(yawRad * 0.5f), 0f, cos(yawRad * 0.5f)))
        }
        body.proceedToTransform(t)
        body.motionState?.setWorldTransform(t)
        body.setLinearVelocity(Vector3f(0f, 0f, 0f))
        body.activate(true)
    }

    fun getVehicleTransform(id: Int, style: VehicleBodyStyle): Triple<Float, Float, Float>? {
        val body = vehicleBodies[id] ?: return null
        body.getWorldTransform(reusableTransform)
        val hy = vehicleHalfHeight(style)
        val o = reusableTransform.origin
        return Triple(o.x, (o.y - hy).coerceAtLeast(0f), o.z)
    }

    fun getVehicleLinearVelocity(id: Int): Pair<Float, Float>? {
        val body = vehicleBodies[id] ?: return null
        val curVel = Vector3f()
        body.getLinearVelocity(curVel)
        return curVel.x to curVel.z
    }

    private fun vehicleHalfHeight(style: VehicleBodyStyle): Float = when (style) {
        VehicleBodyStyle.SPORT_BIKE, VehicleBodyStyle.CRUISER_BIKE -> 0.55f
        VehicleBodyStyle.HELICOPTER -> 1.0f
        VehicleBodyStyle.PRIVATE_JET -> 1.05f
        VehicleBodyStyle.SUV_CONVOY -> 0.85f
        else -> 0.68f
    }

    fun updateMansionGate(openFraction: Float) {
        val t = Transform().apply {
            setIdentity()
            origin.set(WorldLayout.MANSION_X - openFraction * 10.5f, 1.8f, WorldLayout.MANSION_GATE_Z)
        }
        mansionGateBody.motionState?.setWorldTransform(t)
        mansionGateBody.setWorldTransform(t)
    }

    fun step(dt: Float) {
        dynamicsWorld.stepSimulation(dt, 4, 1f / 60f)

        // Keep player & vehicles inside island bounds
        if (playerInWorld) {
            playerBody.getWorldTransform(reusableTransform)
            val o = reusableTransform.origin
            val clampedX = o.x.coerceIn(-WorldLayout.ISLAND_RADIUS_X + 8f, WorldLayout.ISLAND_RADIUS_X - 8f)
            val clampedZ = o.z.coerceIn(-WorldLayout.ISLAND_RADIUS_Z + 8f, WorldLayout.ISLAND_RADIUS_Z - 8f)
            if (clampedX != o.x || clampedZ != o.z) {
                reusableTransform.origin.set(clampedX, o.y, clampedZ)
                playerBody.setWorldTransform(reusableTransform)
            }
        }
    }

    fun raycast(fromX: Float, fromY: Float, fromZ: Float, toX: Float, toY: Float, toZ: Float): Vector3f? {
        val from = Vector3f(fromX, fromY, fromZ)
        val to = Vector3f(toX, toY, toZ)
        val callback = CollisionWorld.ClosestRayResultCallback(from, to)
        dynamicsWorld.rayTest(from, to, callback)
        return if (callback.hasHit()) Vector3f(callback.hitPointWorld) else null
    }

    fun applyExplosionImpulse(x: Float, y: Float, z: Float, radius: Float, strength: Float) {
        fun impulseBody(body: RigidBody, scale: Float) {
            body.getWorldTransform(reusableTransform)
            val o = reusableTransform.origin
            val dx = o.x - x
            val dy = (o.y - y).coerceAtLeast(0.5f)
            val dz = o.z - z
            val dist = hypot(hypot(dx, dz), dy)
            if (dist in 0.01f..radius) {
                val falloff = 1f - dist / radius
                val imp = strength * falloff * scale
                body.activate(true)
                body.applyCentralImpulse(
                    Vector3f(dx / dist * imp, (dy / dist + 0.65f) * imp, dz / dist * imp)
                )
            }
        }

        vehicleBodies.values.forEach { impulseBody(it, 1.0f) }
        propBodies.forEach { (_, body) -> impulseBody(body, 0.25f) }
    }

    fun getPropRenderTransforms(): List<Pair<DynamicPropSpec, FloatArray>> {
        val mat4 = Matrix4f()
        val list = ArrayList<Pair<DynamicPropSpec, FloatArray>>(propBodies.size)
        for ((spec, body) in propBodies) {
            body.getWorldTransform(reusableTransform)
            reusableTransform.getMatrix(mat4)
            // Column-major float[16] for OpenGL
            val arr = floatArrayOf(
                mat4.m00, mat4.m10, mat4.m20, mat4.m30,
                mat4.m01, mat4.m11, mat4.m21, mat4.m31,
                mat4.m02, mat4.m12, mat4.m22, mat4.m32,
                mat4.m03, mat4.m13, mat4.m23, mat4.m33
            )
            list.add(spec to arr)
        }
        return list
    }

    fun getColliderCount(): Int = dynamicsWorld.numCollisionObjects
}
