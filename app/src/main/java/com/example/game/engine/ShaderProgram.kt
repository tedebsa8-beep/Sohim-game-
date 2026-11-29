package com.example.game.engine

import android.opengl.GLES30
import android.util.Log

class ShaderProgram {
    val programId: Int
    val uMvpLocation: Int
    val uModelLocation: Int
    val uColorLocation: Int
    val uCameraPosLocation: Int
    val uLightDirLocation: Int
    val uSunColorLocation: Int
    val uSkyAmbientLocation: Int
    val uGroundAmbientLocation: Int
    val uFogColorLocation: Int
    val uFogDensityLocation: Int
    val uMetallicLocation: Int
    val uUnlitLocation: Int

    init {
        val vertexShader = compileShader(GLES30.GL_VERTEX_SHADER, VERTEX_SHADER_SRC)
        val fragmentShader = compileShader(GLES30.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_SRC)
        programId = GLES30.glCreateProgram()
        GLES30.glAttachShader(programId, vertexShader)
        GLES30.glAttachShader(programId, fragmentShader)
        GLES30.glLinkProgram(programId)

        val linkStatus = IntArray(1)
        GLES30.glGetProgramiv(programId, GLES30.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            val info = GLES30.glGetProgramInfoLog(programId)
            Log.e("ShaderProgram", "Link error: $info")
            GLES30.glDeleteProgram(programId)
        }

        GLES30.glDeleteShader(vertexShader)
        GLES30.glDeleteShader(fragmentShader)

        uMvpLocation = GLES30.glGetUniformLocation(programId, "uMVP")
        uModelLocation = GLES30.glGetUniformLocation(programId, "uModel")
        uColorLocation = GLES30.glGetUniformLocation(programId, "uColor")
        uCameraPosLocation = GLES30.glGetUniformLocation(programId, "uCameraPos")
        uLightDirLocation = GLES30.glGetUniformLocation(programId, "uLightDir")
        uSunColorLocation = GLES30.glGetUniformLocation(programId, "uSunColor")
        uSkyAmbientLocation = GLES30.glGetUniformLocation(programId, "uSkyAmbient")
        uGroundAmbientLocation = GLES30.glGetUniformLocation(programId, "uGroundAmbient")
        uFogColorLocation = GLES30.glGetUniformLocation(programId, "uFogColor")
        uFogDensityLocation = GLES30.glGetUniformLocation(programId, "uFogDensity")
        uMetallicLocation = GLES30.glGetUniformLocation(programId, "uMetallic")
        uUnlitLocation = GLES30.glGetUniformLocation(programId, "uUnlit")
    }

    fun use() {
        GLES30.glUseProgram(programId)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("ShaderProgram", "Shader compile error: ${GLES30.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER_SRC = """#version 300 es
            layout(location = 0) in vec3 aPosition;
            layout(location = 1) in vec3 aNormal;

            uniform mat4 uMVP;
            uniform mat4 uModel;

            out vec3 vWorldPos;
            out vec3 vWorldNormal;

            void main() {
                vec4 worldPos = uModel * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vWorldNormal = mat3(uModel) * aNormal;
                gl_Position = uMVP * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER_SRC = """#version 300 es
            precision mediump float;

            in vec3 vWorldPos;
            in vec3 vWorldNormal;

            uniform vec4 uColor;
            uniform vec3 uCameraPos;
            uniform vec3 uLightDir;
            uniform vec3 uSunColor;
            uniform vec3 uSkyAmbient;
            uniform vec3 uGroundAmbient;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform float uMetallic;
            uniform float uUnlit;

            out vec4 fragColor;

            void main() {
                if (uUnlit > 0.5) {
                    fragColor = uColor;
                    return;
                }

                vec3 N = normalize(vWorldNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos);
                vec3 H = normalize(L + V);

                // Hemisphere ambient (warm ground bounce + cool sky)
                float hemi = N.y * 0.5 + 0.5;
                vec3 ambient = mix(uGroundAmbient, uSkyAmbient, hemi);

                // Sun diffuse
                float diff = max(dot(N, L), 0.0);
                vec3 diffuse = uSunColor * diff;

                // Specular highlight for car paint, gold, marble, glass
                float shininess = mix(18.0, 64.0, uMetallic);
                float specStrength = mix(0.18, 0.85, uMetallic);
                float spec = pow(max(dot(N, H), 0.0), shininess) * specStrength;

                // Rim highlight for crisp 3D silhouettes
                float rim = pow(1.0 - max(dot(N, V), 0.0), 3.0) * (0.12 + 0.25 * uMetallic);

                vec3 litColor = uColor.rgb * (ambient + diffuse) + uSunColor * spec + uSkyAmbient * rim;

                // Subtle distance fog for depth
                float dist = length(uCameraPos - vWorldPos);
                float fogFactor = 1.0 - exp(-pow(dist * uFogDensity, 1.6));
                fogFactor = clamp(fogFactor, 0.0, 0.88);
                vec3 finalRgb = mix(litColor, uFogColor, fogFactor);

                fragColor = vec4(finalRgb, uColor.a);
            }
        """
    }
}
