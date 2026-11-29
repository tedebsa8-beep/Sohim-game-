package com.example.game.engine

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MeshBuffer(verticesAndNormals: FloatArray, indices: ShortArray) {
    val vao: Int
    private val vbo: Int
    private val ibo: Int
    val indexCount: Int = indices.size

    init {
        val vaos = IntArray(1)
        val vbos = IntArray(2)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(2, vbos, 0)
        vao = vaos[0]
        vbo = vbos[0]
        ibo = vbos[1]

        val vBuf = ByteBuffer.allocateDirect(verticesAndNormals.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(verticesAndNormals)
        vBuf.position(0)

        val iBuf = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .put(indices)
        iBuf.position(0)

        GLES30.glBindVertexArray(vao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, verticesAndNormals.size * 4, vBuf, GLES30.GL_STATIC_DRAW)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 6 * 4, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 6 * 4, 3 * 4)

        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, ibo)
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, indices.size * 2, iBuf, GLES30.GL_STATIC_DRAW)

        GLES30.glBindVertexArray(0)
    }

    fun draw() {
        GLES30.glBindVertexArray(vao)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, indexCount, GLES30.GL_UNSIGNED_SHORT, 0)
        GLES30.glBindVertexArray(0)
    }
}

class MeshLibrary {
    val cube: MeshBuffer = createCube()
    val sphere: MeshBuffer = createSphere(14, 18)
    val cylinder: MeshBuffer = createCylinder(18)
    val cone: MeshBuffer = createCone(16)
    val disc: MeshBuffer = createDisc(28)
    val ring: MeshBuffer = createRing(32, 0.78f, 1.0f)
    val wedge: MeshBuffer = createWedge()

    private fun createCube(): MeshBuffer {
        val h = 0.5f
        val v = floatArrayOf(
            // Front (+Z)
            -h, -h,  h,  0f,  0f,  1f,
             h, -h,  h,  0f,  0f,  1f,
             h,  h,  h,  0f,  0f,  1f,
            -h,  h,  h,  0f,  0f,  1f,
            // Back (-Z)
             h, -h, -h,  0f,  0f, -1f,
            -h, -h, -h,  0f,  0f, -1f,
            -h,  h, -h,  0f,  0f, -1f,
             h,  h, -h,  0f,  0f, -1f,
            // Top (+Y)
            -h,  h,  h,  0f,  1f,  0f,
             h,  h,  h,  0f,  1f,  0f,
             h,  h, -h,  0f,  1f,  0f,
            -h,  h, -h,  0f,  1f,  0f,
            // Bottom (-Y)
            -h, -h, -h,  0f, -1f,  0f,
             h, -h, -h,  0f, -1f,  0f,
             h, -h,  h,  0f, -1f,  0f,
            -h, -h,  h,  0f, -1f,  0f,
            // Right (+X)
             h, -h,  h,  1f,  0f,  0f,
             h, -h, -h,  1f,  0f,  0f,
             h,  h, -h,  1f,  0f,  0f,
             h,  h,  h,  1f,  0f,  0f,
            // Left (-X)
            -h, -h, -h, -1f,  0f,  0f,
            -h, -h,  h, -1f,  0f,  0f,
            -h,  h,  h, -1f,  0f,  0f,
            -h,  h, -h, -1f,  0f,  0f
        )
        val idx = ShortArray(36)
        for (f in 0 until 6) {
            val b = (f * 4).toShort()
            idx[f * 6 + 0] = b
            idx[f * 6 + 1] = (b + 1).toShort()
            idx[f * 6 + 2] = (b + 2).toShort()
            idx[f * 6 + 3] = b
            idx[f * 6 + 4] = (b + 2).toShort()
            idx[f * 6 + 5] = (b + 3).toShort()
        }
        return MeshBuffer(v, idx)
    }

    /** Aerodynamic wedge sloping down toward +Z (front of vehicle). */
    private fun createWedge(): MeshBuffer {
        val v = ArrayList<Float>()
        val idx = ArrayList<Short>()

        fun addQuad(p0: FloatArray, p1: FloatArray, p2: FloatArray, p3: FloatArray, nx: Float, ny: Float, nz: Float) {
            val base = (v.size / 6).toShort()
            listOf(p0, p1, p2, p3).forEach { p ->
                v.add(p[0]); v.add(p[1]); v.add(p[2])
                v.add(nx); v.add(ny); v.add(nz)
            }
            idx.add(base); idx.add((base + 1).toShort()); idx.add((base + 2).toShort())
            idx.add(base); idx.add((base + 2).toShort()); idx.add((base + 3).toShort())
        }

        val blb = floatArrayOf(-0.5f, -0.5f, -0.5f)
        val brb = floatArrayOf( 0.5f, -0.5f, -0.5f)
        val brf = floatArrayOf( 0.5f, -0.5f,  0.5f)
        val blf = floatArrayOf(-0.5f, -0.5f,  0.5f)
        val tlb = floatArrayOf(-0.42f, 0.5f, -0.5f)
        val trb = floatArrayOf( 0.42f, 0.5f, -0.5f)
        val trf = floatArrayOf( 0.42f, 0.0f,  0.5f)
        val tlf = floatArrayOf(-0.42f, 0.0f,  0.5f)

        // Slope top
        addQuad(tlf, trf, trb, tlb, 0f, 0.89f, 0.45f)
        // Bottom
        addQuad(blb, brb, brf, blf, 0f, -1f, 0f)
        // Back
        addQuad(brb, blb, tlb, trb, 0f, 0f, -1f)
        // Front bumper
        addQuad(blf, brf, trf, tlf, 0f, 0f, 1f)
        // Left
        addQuad(blb, blf, tlf, tlb, -1f, 0.1f, 0f)
        // Right
        addQuad(brf, brb, trb, trf, 1f, 0.1f, 0f)

        return MeshBuffer(v.toFloatArray(), idx.toShortArray())
    }

    private fun createSphere(rings: Int, sectors: Int): MeshBuffer {
        val v = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (r in 0..rings) {
            val phi = PI * r / rings
            val y = cos(phi).toFloat() * 0.5f
            val rad = sin(phi).toFloat() * 0.5f
            for (s in 0..sectors) {
                val theta = 2.0 * PI * s / sectors
                val x = (cos(theta) * rad).toFloat()
                val z = (sin(theta) * rad).toFloat()
                val nx = cos(theta).toFloat() * sin(phi).toFloat()
                val ny = cos(phi).toFloat()
                val nz = sin(theta).toFloat() * sin(phi).toFloat()
                v.add(x); v.add(y); v.add(z)
                v.add(nx); v.add(ny); v.add(nz)
            }
        }
        val stride = sectors + 1
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val i0 = (r * stride + s).toShort()
                val i1 = ((r + 1) * stride + s).toShort()
                val i2 = ((r + 1) * stride + s + 1).toShort()
                val i3 = (r * stride + s + 1).toShort()
                idx.add(i0); idx.add(i1); idx.add(i2)
                idx.add(i0); idx.add(i2); idx.add(i3)
            }
        }
        return MeshBuffer(v.toFloatArray(), idx.toShortArray())
    }

    private fun createCylinder(segments: Int): MeshBuffer {
        val v = ArrayList<Float>()
        val idx = ArrayList<Short>()
        // Side ring
        for (i in 0..segments) {
            val a = (2.0 * PI * i / segments).toFloat()
            val x = cos(a) * 0.5f
            val z = sin(a) * 0.5f
            val nx = cos(a)
            val nz = sin(a)
            v.add(x); v.add(0.5f); v.add(z); v.add(nx); v.add(0f); v.add(nz)
            v.add(x); v.add(-0.5f); v.add(z); v.add(nx); v.add(0f); v.add(nz)
        }
        for (i in 0 until segments) {
            val b = (i * 2).toShort()
            idx.add(b); idx.add((b + 1).toShort()); idx.add((b + 3).toShort())
            idx.add(b); idx.add((b + 3).toShort()); idx.add((b + 2).toShort())
        }
        // Top & Bottom caps
        val topCenter = (v.size / 6).toShort()
        v.add(0f); v.add(0.5f); v.add(0f); v.add(0f); v.add(1f); v.add(0f)
        for (i in 0..segments) {
            val a = (2.0 * PI * i / segments).toFloat()
            v.add(cos(a) * 0.5f); v.add(0.5f); v.add(sin(a) * 0.5f)
            v.add(0f); v.add(1f); v.add(0f)
        }
        for (i in 0 until segments) {
            idx.add(topCenter)
            idx.add((topCenter + 1 + i + 1).toShort())
            idx.add((topCenter + 1 + i).toShort())
        }

        val botCenter = (v.size / 6).toShort()
        v.add(0f); v.add(-0.5f); v.add(0f); v.add(0f); v.add(-1f); v.add(0f)
        for (i in 0..segments) {
            val a = (2.0 * PI * i / segments).toFloat()
            v.add(cos(a) * 0.5f); v.add(-0.5f); v.add(sin(a) * 0.5f)
            v.add(0f); v.add(-1f); v.add(0f)
        }
        for (i in 0 until segments) {
            idx.add(botCenter)
            idx.add((botCenter + 1 + i).toShort())
            idx.add((botCenter + 1 + i + 1).toShort())
        }

        return MeshBuffer(v.toFloatArray(), idx.toShortArray())
    }

    private fun createCone(segments: Int): MeshBuffer {
        val v = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val mid = (a0 + a1) * 0.5f
            val nx = cos(mid) * 0.89f
            val nz = sin(mid) * 0.89f
            val ny = 0.45f
            val base = (v.size / 6).toShort()
            v.add(0f); v.add(0.5f); v.add(0f); v.add(nx); v.add(ny); v.add(nz)
            v.add(cos(a1) * 0.5f); v.add(-0.5f); v.add(sin(a1) * 0.5f); v.add(nx); v.add(ny); v.add(nz)
            v.add(cos(a0) * 0.5f); v.add(-0.5f); v.add(sin(a0) * 0.5f); v.add(nx); v.add(ny); v.add(nz)
            idx.add(base); idx.add((base + 1).toShort()); idx.add((base + 2).toShort())
        }
        return MeshBuffer(v.toFloatArray(), idx.toShortArray())
    }

    private fun createDisc(segments: Int): MeshBuffer {
        val v = ArrayList<Float>()
        val idx = ArrayList<Short>()
        v.add(0f); v.add(0f); v.add(0f); v.add(0f); v.add(1f); v.add(0f)
        for (i in 0..segments) {
            val a = (2.0 * PI * i / segments).toFloat()
            v.add(cos(a) * 0.5f); v.add(0f); v.add(sin(a) * 0.5f)
            v.add(0f); v.add(1f); v.add(0f)
        }
        for (i in 0 until segments) {
            idx.add(0)
            idx.add((1 + i + 1).toShort())
            idx.add((1 + i).toShort())
        }
        return MeshBuffer(v.toFloatArray(), idx.toShortArray())
    }

    private fun createRing(segments: Int, innerR: Float, outerR: Float): MeshBuffer {
        val v = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (i in 0..segments) {
            val a = (2.0 * PI * i / segments).toFloat()
            val c = cos(a)
            val s = sin(a)
            v.add(c * innerR); v.add(0f); v.add(s * innerR); v.add(0f); v.add(1f); v.add(0f)
            v.add(c * outerR); v.add(0f); v.add(s * outerR); v.add(0f); v.add(1f); v.add(0f)
        }
        for (i in 0 until segments) {
            val b = (i * 2).toShort()
            idx.add(b); idx.add((b + 2).toShort()); idx.add((b + 1).toShort())
            idx.add((b + 1).toShort()); idx.add((b + 2).toShort()); idx.add((b + 3).toShort())
        }
        return MeshBuffer(v.toFloatArray(), idx.toShortArray())
    }
}
