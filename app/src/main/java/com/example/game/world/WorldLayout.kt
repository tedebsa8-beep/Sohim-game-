package com.example.game.world

import com.example.game.model.PoiLocation
import com.example.game.model.PoiType
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class RoadSegment(
    val x1: Float,
    val z1: Float,
    val x2: Float,
    val z2: Float,
    val width: Float = 14f,
    val isRunway: Boolean = false
)

data class BuildingBox(
    val cx: Float,
    val cz: Float,
    val halfW: Float,
    val halfD: Float,
    val height: Float,
    val wallColor: Int,
    val trimColor: Int = 0xFF2B303A.toInt(),
    val hasWindows: Boolean = true,
    val hasBillboard: Boolean = false,
    val billboardColor: Int = 0xFFE91E63.toInt(),
    val solidCollision: Boolean = true
)

data class TreeProp(
    val x: Float,
    val z: Float,
    val scale: Float,
    val isPalm: Boolean
)

data class NavNode(
    val id: Int,
    val x: Float,
    val z: Float,
    val neighbors: List<Int>
)

object WorldLayout {
    const val ISLAND_RADIUS_X = 270f
    const val ISLAND_RADIUS_Z = 300f

    // Mansion center & interior bounds
    const val MANSION_X = 95f
    const val MANSION_Z = -92f
    const val MANSION_HALF_W = 19f
    const val MANSION_HALF_D = 15f
    const val MANSION_DOOR_Z = MANSION_Z + MANSION_HALF_D // -77f
    const val MANSION_GATE_X = 95f
    const val MANSION_GATE_Z = -58f

    // Gun shop center & counter trigger
    const val GUNSHOP_X = 132f
    const val GUNSHOP_Z = 18f
    const val GUNSHOP_RING_X = 132f
    const val GUNSHOP_RING_Z = 15f

    val pois: List<PoiLocation> = listOf(
        PoiLocation(PoiType.HOUSE, MANSION_X, -70f, "Sheru Bhai's Royal Mansion"),
        PoiLocation(PoiType.TRAIN_STATION, -22f, 18f, "Central Island Rail Hub"),
        PoiLocation(PoiType.AIRPORT, -155f, 75f, "Sheru International Runway"),
        PoiLocation(PoiType.JUNGLE, -145f, 205f, "Emerald Palm Reserve"),
        PoiLocation(PoiType.MILITARY_BASE, -135f, -185f, "Restricted Airfield & Hangars"),
        PoiLocation(PoiType.POLICE_STATION, 32f, -102f, "Sheru City HQ"),
        PoiLocation(PoiType.SHOWROOM, 178f, 44f, "Exotic Hypercar Showroom"),
        PoiLocation(PoiType.SCHOOL, 82f, -18f, "Royal Academy"),
        PoiLocation(PoiType.STADIUM, 118f, 108f, "Sheru Arena"),
        PoiLocation(PoiType.GUN_SHOP, GUNSHOP_X, 28f, "Luxury Weapons & Gold Skins")
    )

    val roads: List<RoadSegment> = listOf(
        // City Grid North-South
        RoadSegment(12f, -140f, 12f, 130f, 13f),
        RoadSegment(62f, -140f, 62f, 130f, 13f),
        RoadSegment(112f, -55f, 112f, 130f, 13f),
        RoadSegment(162f, -140f, 162f, 130f, 14f),
        RoadSegment(212f, -120f, 212f, 100f, 12f),

        // City Grid East-West
        RoadSegment(12f, -135f, 212f, -135f, 13f),
        RoadSegment(12f, -52f, 212f, -52f, 14f),
        RoadSegment(-190f, 4f, 212f, 4f, 14f),
        RoadSegment(12f, 62f, 212f, 62f, 13f),
        RoadSegment(-180f, 130f, 162f, 130f, 13f),

        // West & Airport Connector
        RoadSegment(-190f, -180f, -190f, 180f, 12f),
        RoadSegment(-190f, -180f, 12f, -180f, 12f),
        RoadSegment(-230f, 75f, -55f, 75f, 22f, isRunway = true),
        RoadSegment(-60f, 4f, -60f, 130f, 12f),

        // South Jungle Loop
        RoadSegment(-190f, 180f, 112f, 180f, 12f),
        RoadSegment(112f, 130f, 112f, 180f, 12f),

        // North Lake Road
        RoadSegment(12f, -220f, 12f, -135f, 12f),
        RoadSegment(-135f, -220f, 120f, -220f, 12f),
        RoadSegment(120f, -220f, 162f, -135f, 12f)
    )

    // Graph nodes for clean road GPS routing
    val navNodes: List<NavNode> = listOf(
        NavNode(0, 95f, -52f, listOf(1, 2)),       // Mansion gate road
        NavNode(1, 62f, -52f, listOf(0, 3, 6)),
        NavNode(2, 112f, -52f, listOf(0, 4, 7)),
        NavNode(3, 12f, -52f, listOf(1, 5, 8)),
        NavNode(4, 162f, -52f, listOf(2, 9, 10)),
        NavNode(5, 12f, -135f, listOf(3, 11, 12)),
        NavNode(6, 62f, 4f, listOf(1, 7, 8, 13)),
        NavNode(7, 112f, 4f, listOf(2, 6, 9, 14)),
        NavNode(8, 12f, 4f, listOf(3, 5, 6, 15, 16)),
        NavNode(9, 162f, 4f, listOf(4, 7, 17)),
        NavNode(10, 162f, -135f, listOf(4, 11, 18)),
        NavNode(11, 62f, -135f, listOf(5, 10, 1)),
        NavNode(12, 12f, -220f, listOf(5, 18, 19)),
        NavNode(13, 62f, 62f, listOf(6, 14, 15, 20)),
        NavNode(14, 112f, 62f, listOf(7, 13, 17, 21)),
        NavNode(15, 12f, 62f, listOf(8, 13, 22)),
        NavNode(16, -60f, 4f, listOf(8, 23, 24)),
        NavNode(17, 162f, 62f, listOf(9, 14, 21)),
        NavNode(18, 120f, -220f, listOf(10, 12)),
        NavNode(19, -135f, -220f, listOf(12, 25)),
        NavNode(20, 62f, 130f, listOf(13, 21, 22)),
        NavNode(21, 112f, 130f, listOf(14, 17, 20, 26)),
        NavNode(22, 12f, 130f, listOf(15, 20, 24)),
        NavNode(23, -190f, 4f, listOf(16, 25, 27)),
        NavNode(24, -60f, 75f, listOf(16, 22, 28)),
        NavNode(25, -190f, -180f, listOf(19, 23)),
        NavNode(26, 112f, 180f, listOf(21, 27)),
        NavNode(27, -190f, 180f, listOf(23, 26)),
        NavNode(28, -160f, 75f, listOf(24)) // Airport
    )

    val skyscrapers: List<BuildingBox> = listOf(
        // Downtown City Towers
        BuildingBox(36f, -24f, 12f, 12f, 48f, 0xFF455A64.toInt(), 0xFF263238.toInt(), hasWindows = true, hasBillboard = true, billboardColor = 0xFFE91E63.toInt()),
        BuildingBox(36f, 34f, 14f, 11f, 36f, 0xFF546E7A.toInt(), 0xFF263238.toInt(), hasWindows = true),
        BuildingBox(188f, -24f, 14f, 14f, 62f, 0xFF37474F.toInt(), 0xFFD4AF37.toInt(), hasWindows = true, hasBillboard = true, billboardColor = 0xFFFF6D00.toInt()),
        BuildingBox(188f, -95f, 13f, 15f, 44f, 0xFF607D8B.toInt(), 0xFF37474F.toInt(), hasWindows = true),
        BuildingBox(36f, -172f, 13f, 12f, 32f, 0xFF78909C.toInt(), 0xFF455A64.toInt(), hasWindows = true),
        BuildingBox(188f, 92f, 12f, 12f, 28f, 0xFF4E5D6C.toInt(), 0xFF222A33.toInt(), hasWindows = true),
        BuildingBox(88f, 34f, 11f, 10f, 22f, 0xFF8D7B68.toInt(), 0xFF3E352B.toInt(), hasWindows = true),
        BuildingBox(-18f, -28f, 13f, 11f, 26f, 0xFF5D6D7E.toInt(), 0xFF2C3E50.toInt(), hasWindows = true),
        BuildingBox(-18f, -95f, 12f, 13f, 38f, 0xFF4A5568.toInt(), 0xFF1A202C.toInt(), hasWindows = true),
        BuildingBox(136f, -95f, 10f, 12f, 24f, 0xFF90A4AE.toInt(), 0xFF455A64.toInt(), hasWindows = true),

        // Police Station
        BuildingBox(34f, -104f, 12f, 10f, 14f, 0xFFE0E4E8.toInt(), 0xFF1E3A8A.toInt(), hasWindows = true),
        // School
        BuildingBox(86f, -24f, 13f, 10f, 11f, 0xFFD7B899.toInt(), 0xFFBF360C.toInt(), hasWindows = true),
        // Train Station
        BuildingBox(-22f, 28f, 16f, 9f, 10f, 0xFFB0BEC5.toInt(), 0xFFD81B60.toInt(), hasWindows = true),
        // Showroom
        BuildingBox(184f, 36f, 14f, 11f, 11f, 0xFF1F2937.toInt(), 0xFF00ACC1.toInt(), hasWindows = true),
        // Airport Control Tower & Terminal
        BuildingBox(-110f, 44f, 18f, 9f, 10f, 0xFFCFD8DC.toInt(), 0xFF6A1B9A.toInt(), hasWindows = true),
        BuildingBox(-85f, 44f, 5f, 5f, 26f, 0xFFECEFF1.toInt(), 0xFF8E24AA.toInt(), hasWindows = true),
        // Military Base Hangars
        BuildingBox(-135f, -185f, 18f, 12f, 10f, 0xFF556B2F.toInt(), 0xFF2E3B1F.toInt(), hasWindows = false),
        BuildingBox(-165f, -155f, 10f, 10f, 18f, 0xFF6B705C.toInt(), 0xFF8B0000.toInt(), hasWindows = true),
        // Stadium Bowl Walls
        BuildingBox(118f, 88f, 24f, 5f, 12f, 0xFFDADADA.toInt(), 0xFF558B2F.toInt(), hasWindows = false),
        BuildingBox(118f, 128f, 24f, 5f, 12f, 0xFFDADADA.toInt(), 0xFF558B2F.toInt(), hasWindows = false),
        BuildingBox(92f, 108f, 5f, 20f, 12f, 0xFFDADADA.toInt(), 0xFF558B2F.toInt(), hasWindows = false),
        BuildingBox(144f, 108f, 5f, 20f, 12f, 0xFFDADADA.toInt(), 0xFF558B2F.toInt(), hasWindows = false)
    )

    val trees: List<TreeProp> = buildList {
        // Mansion palms
        add(TreeProp(72f, -66f, 1.15f, true))
        add(TreeProp(118f, -66f, 1.15f, true))
        add(TreeProp(70f, -110f, 1.25f, true))
        add(TreeProp(122f, -110f, 1.25f, true))
        // Street & coastal trees
        add(TreeProp(52f, -40f, 1.0f, false))
        add(TreeProp(124f, -40f, 1.0f, false))
        add(TreeProp(148f, -20f, 1.1f, true))
        add(TreeProp(74f, 20f, 0.95f, false))
        add(TreeProp(22f, 48f, 1.05f, false))
        add(TreeProp(148f, 76f, 1.1f, true))
        add(TreeProp(-45f, -20f, 1.0f, false))
        add(TreeProp(-85f, -45f, 1.1f, false))
        // Jungle dense cluster
        val jungleCoords = listOf(
            -170f to 165f, -150f to 190f, -130f to 170f, -115f to 205f,
            -165f to 225f, -140f to 235f, -100f to 220f, -85f to 195f,
            -178f to 200f, -125f to 215f, -155f to 160f, -95f to 240f
        )
        jungleCoords.forEachIndexed { idx, (tx, tz) ->
            add(TreeProp(tx, tz, 1.1f + (idx % 3) * 0.25f, idx % 2 == 0))
        }
        // North Lake trees
        add(TreeProp(-15f, -165f, 1.1f, false))
        add(TreeProp(42f, -195f, 1.2f, true))
        add(TreeProp(-10f, -208f, 1.0f, false))
    }

    fun isOnIsland(x: Float, z: Float): Boolean {
        val nx = x / ISLAND_RADIUS_X
        val nz = z / ISLAND_RADIUS_Z
        return nx * nx + nz * nz <= 1.02f
    }

    fun isInsideMansionCompound(x: Float, z: Float): Boolean {
        return x in 64f..126f && z in -116f..-58f
    }

    fun isInsideMansionBuilding(x: Float, z: Float): Boolean {
        return x in (MANSION_X - MANSION_HALF_W)..(MANSION_X + MANSION_HALF_W) &&
            z in (MANSION_Z - MANSION_HALF_D)..(MANSION_Z + MANSION_HALF_D)
    }

    fun isNearGunShopRing(x: Float, z: Float): Boolean {
        return hypot(x - GUNSHOP_RING_X, z - GUNSHOP_RING_Z) < 3.2f
    }

    fun resolveCollision(x: Float, z: Float, radius: Float): Pair<Float, Float> {
        var rx = x.coerceIn(-ISLAND_RADIUS_X + 8f, ISLAND_RADIUS_X - 8f)
        var rz = z.coerceIn(-ISLAND_RADIUS_Z + 8f, ISLAND_RADIUS_Z - 8f)

        // Collide with skyscrapers & city buildings
        for (b in skyscrapers) {
            if (!b.solidCollision) continue
            val minX = b.cx - b.halfW - radius
            val maxX = b.cx + b.halfW + radius
            val minZ = b.cz - b.halfD - radius
            val maxZ = b.cz + b.halfD + radius
            if (rx in minX..maxX && rz in minZ..maxZ) {
                val dxLeft = abs(rx - minX)
                val dxRight = abs(maxX - rx)
                val dzTop = abs(rz - minZ)
                val dzBottom = abs(maxZ - rz)
                val minPen = min(min(dxLeft, dxRight), min(dzTop, dzBottom))
                when (minPen) {
                    dxLeft -> rx = minX
                    dxRight -> rx = maxX
                    dzTop -> rz = minZ
                    else -> rz = maxZ
                }
            }
        }

        // Mansion walls (leave front doorway open at x in 91..99, z = MANSION_DOOR_Z)
        val mLeft = MANSION_X - MANSION_HALF_W
        val mRight = MANSION_X + MANSION_HALF_W
        val mBack = MANSION_Z - MANSION_HALF_D
        val mFront = MANSION_DOOR_Z

        // Back wall, left wall, right wall of Mansion
        rx = pushOutBox(rx, rz, MANSION_X, mBack, MANSION_HALF_W, 0.8f, radius).first
        rz = pushOutBox(rx, rz, MANSION_X, mBack, MANSION_HALF_W, 0.8f, radius).second

        val leftRes = pushOutBox(rx, rz, mLeft, MANSION_Z, 0.8f, MANSION_HALF_D, radius)
        rx = leftRes.first; rz = leftRes.second

        val rightRes = pushOutBox(rx, rz, mRight, MANSION_Z, 0.8f, MANSION_HALF_D, radius)
        rx = rightRes.first; rz = rightRes.second

        // Mansion front wall left and right of doorway (doorway is x in 92..98)
        val frontLeftRes = pushOutBox(rx, rz, (mLeft + 92f) / 2f, mFront, (92f - mLeft) / 2f, 0.8f, radius)
        rx = frontLeftRes.first; rz = frontLeftRes.second
        val frontRightRes = pushOutBox(rx, rz, (98f + mRight) / 2f, mFront, (mRight - 98f) / 2f, 0.8f, radius)
        rx = frontRightRes.first; rz = frontRightRes.second

        // Mansion compound perimeter walls (gate opening at x in 89..101, z = -58)
        val compLeft = pushOutBox(rx, rz, 64f, -87f, 0.9f, 29f, radius)
        rx = compLeft.first; rz = compLeft.second
        val compRight = pushOutBox(rx, rz, 126f, -87f, 0.9f, 29f, radius)
        rx = compRight.first; rz = compRight.second
        val compFrontL = pushOutBox(rx, rz, 76.5f, MANSION_GATE_Z, 12.5f, 0.9f, radius)
        rx = compFrontL.first; rz = compFrontL.second
        val compFrontR = pushOutBox(rx, rz, 113.5f, MANSION_GATE_Z, 12.5f, 0.9f, radius)
        rx = compFrontR.first; rz = compFrontR.second

        // Gun shop walls (open front doorway at z = 24f, x in 128..136)
        val gsBack = pushOutBox(rx, rz, GUNSHOP_X, 11f, 11f, 0.7f, radius)
        rx = gsBack.first; rz = gsBack.second
        val gsLeft = pushOutBox(rx, rz, GUNSHOP_X - 11f, 17.5f, 0.7f, 6.5f, radius)
        rx = gsLeft.first; rz = gsLeft.second
        val gsRight = pushOutBox(rx, rz, GUNSHOP_X + 11f, 17.5f, 0.7f, 6.5f, radius)
        rx = gsRight.first; rz = gsRight.second
        val gsFrontL = pushOutBox(rx, rz, 124.5f, 24f, 3.5f, 0.6f, radius)
        rx = gsFrontL.first; rz = gsFrontL.second
        val gsFrontR = pushOutBox(rx, rz, 139.5f, 24f, 3.5f, 0.6f, radius)
        rx = gsFrontR.first; rz = gsFrontR.second

        return rx to rz
    }

    private fun pushOutBox(
        x: Float,
        z: Float,
        cx: Float,
        cz: Float,
        hw: Float,
        hd: Float,
        r: Float
    ): Pair<Float, Float> {
        val minX = cx - hw - r
        val maxX = cx + hw + r
        val minZ = cz - hd - r
        val maxZ = cz + hd + r
        if (x in minX..maxX && z in minZ..maxZ) {
            val dl = abs(x - minX)
            val dr = abs(maxX - x)
            val dt = abs(z - minZ)
            val db = abs(maxZ - z)
            val m = min(min(dl, dr), min(dt, db))
            return when (m) {
                dl -> minX to z
                dr -> maxX to z
                dt -> x to minZ
                else -> x to maxZ
            }
        }
        return x to z
    }

    /** Computes a yellow road-following GPS route from (startX, startZ) to (endX, endZ). */
    fun computeGpsRoute(startX: Float, startZ: Float, endX: Float, endZ: Float): List<Pair<Float, Float>> {
        val startNode = navNodes.minByOrNull { hypot(it.x - startX, it.z - startZ) } ?: return listOf(startX to startZ, endX to endZ)
        val endNode = navNodes.minByOrNull { hypot(it.x - endX, it.z - endZ) } ?: return listOf(startX to startZ, endX to endZ)

        if (startNode.id == endNode.id) {
            return listOf(startX to startZ, endX to endZ)
        }

        val dist = FloatArray(navNodes.size) { Float.MAX_VALUE }
        val prev = IntArray(navNodes.size) { -1 }
        val visited = BooleanArray(navNodes.size)
        dist[startNode.id] = 0f

        for (step in navNodes.indices) {
            var u = -1
            var best = Float.MAX_VALUE
            for (i in navNodes.indices) {
                if (!visited[i] && dist[i] < best) {
                    best = dist[i]
                    u = i
                }
            }
            if (u == -1 || u == endNode.id) break
            visited[u] = true
            val uNode = navNodes[u]
            for (v in uNode.neighbors) {
                val vNode = navNodes[v]
                val w = hypot(vNode.x - uNode.x, vNode.z - uNode.z)
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w
                    prev[v] = u
                }
            }
        }

        val path = ArrayList<Pair<Float, Float>>()
        var cur = endNode.id
        while (cur != -1) {
            path.add(navNodes[cur].x to navNodes[cur].z)
            cur = prev[cur]
        }
        path.reverse()
        val result = ArrayList<Pair<Float, Float>>(path.size + 2)
        result.add(startX to startZ)
        result.addAll(path)
        result.add(endX to endZ)
        return result
    }

    fun nearestPoi(x: Float, z: Float): Pair<PoiLocation, Float> {
        var bestPoi = pois.first()
        var bestDist = Float.MAX_VALUE
        for (p in pois) {
            val d = hypot(p.worldX - x, p.worldZ - z)
            if (d < bestDist) {
                bestDist = d
                bestPoi = p
            }
        }
        return bestPoi to max(0f, bestDist)
    }
}
