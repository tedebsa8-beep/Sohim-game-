package com.example

import com.example.game.model.GameCatalog
import com.example.game.model.PoiType
import com.example.game.model.VehicleBodyStyle
import com.example.game.model.VehicleCategory
import com.example.game.physics.PhysicsWorld3D
import com.example.game.world.WorldLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun gpsRouteConnectsHouseToAirport() {
        val house = WorldLayout.pois.first { it.type == PoiType.HOUSE }
        val airport = WorldLayout.pois.first { it.type == PoiType.AIRPORT }
        val route = WorldLayout.computeGpsRoute(house.worldX, house.worldZ, airport.worldX, airport.worldZ)
        assertTrue("Route should contain intermediate road nodes", route.size >= 4)
        assertEquals(house.worldX, route.first().first, 0.01f)
        assertEquals(airport.worldX, route.last().first, 0.01f)
    }

    @Test
    fun mansionDoorwayAndGunShopRingAreWalkable() {
        // Mansion doorway center (x=95, z=-77) should remain unobstructed
        val (dx, dz) = WorldLayout.resolveCollision(WorldLayout.MANSION_X, WorldLayout.MANSION_DOOR_Z, 0.5f)
        assertEquals(WorldLayout.MANSION_X, dx, 0.2f)
        assertEquals(WorldLayout.MANSION_DOOR_Z, dz, 0.2f)

        // Gun shop ring trigger check
        assertTrue(WorldLayout.isNearGunShopRing(WorldLayout.GUNSHOP_RING_X, WorldLayout.GUNSHOP_RING_Z))
        assertFalse(WorldLayout.isNearGunShopRing(0f, 0f))
    }

    @Test
    fun catalogHasAllVehicleCategoriesAndSkins() {
        assertEquals(16, GameCatalog.vehicles.count { it.category == VehicleCategory.CARS })
        assertTrue(GameCatalog.vehicles.any { it.category == VehicleCategory.BIKES })
        assertTrue(GameCatalog.vehicles.any { it.category == VehicleCategory.AIRCRAFT })
        assertTrue(GameCatalog.weaponSkins.any { it.name == "Jungle Rifle" })
        assertTrue(GameCatalog.weaponSkins.any { it.name == "Fire Minigun" })
    }

    @Test
    fun jbulletPhysicsHandlesGroundGravityAndSkyscraperCollision() {
        val physics = PhysicsWorld3D()
        assertTrue("World should populate static, player, and prop colliders", physics.getColliderCount() > 30)

        // Drop player from y = 4.0 and verify gravity settles onto ground plane y ~ 0
        physics.setPlayerPose(WorldLayout.MANSION_X, 4.0f, WorldLayout.MANSION_Z + 5f)
        repeat(90) {
            physics.applyPlayerMotion(0f, 0f, null)
            physics.step(1f / 60f)
        }
        val (_, settledY, _) = physics.getPlayerPosition()
        assertEquals(0f, settledY, 0.15f)

        // Place player near downtown skyscraper (cx=36f, cz=-24f, halfW=12f, halfD=12f) and push into wall
        physics.setPlayerPose(36f, 0f, -10.5f)
        repeat(60) {
            physics.applyPlayerMotion(0f, -10f, null)
            physics.step(1f / 60f)
        }
        val (_, _, blockedZ) = physics.getPlayerPosition()
        // Wall front face is at cz + halfD = -12f; capsule radius is ~0.48f, so player must not penetrate inside wall
        assertTrue("Player should be blocked outside skyscraper face z >= -12f, was $blockedZ", blockedZ >= -12.0f)
    }

    @Test
    fun jbulletRaycastAndExplosionImpulseWorkOnOpenWorldObjects() {
        val physics = PhysicsWorld3D()
        // Ray aimed directly at skyscraper (cx=36f, cz=-24f, halfW=12f, halfD=12f -> face at z=-12f)
        val hit = physics.raycast(36f, 2f, 0f, 36f, 2f, -30f)
        assertNotNull("Raycast should hit skyscraper wall", hit)
        assertEquals(-12f, hit!!.z, 0.25f)

        // Register a dynamic vehicle and apply an explosion impulse nearby
        physics.registerVehicle(999, VehicleBodyStyle.HYPERCAR, 100f, 0f, 100f, 0f)
        physics.applyExplosionImpulse(97f, 0.5f, 100f, 15f, 9000f)
        repeat(15) {
            physics.step(1f / 60f)
        }
        val pos = physics.getVehicleTransform(999, VehicleBodyStyle.HYPERCAR)
        assertNotNull(pos)
        assertTrue("Vehicle should be pushed away (+X) by explosion impulse, x=${pos!!.first}", pos.first > 100.2f)
    }
}
