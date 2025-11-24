package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLES20;
import android.os.SystemClock;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * StarryBackground - Fondo de estrellas procedurales para TV.
 * Renderiza estrellas brillantes usando shaders sin geometría 3D.
 */
public class StarryBackground implements SceneObject {
    private static final String TAG = "StarryBackground";

    private int programId;
    private FloatBuffer vertexBuffer;
    private FloatBuffer texCoordBuffer;

    private int uTimeLoc;
    private int uResolutionLoc;
    private int uAspectRatioLoc;
    private int uTextureLoc;
    private int aPositionLoc;
    private int aTexCoordLoc;

    private final int textureId;
    private final float timeOffset;

    // Dimensiones de pantalla (serán configuradas por el renderer)
    private int screenWidth = 1920;
    private int screenHeight = 1080;

    public StarryBackground(Context context, TextureManager textureManager, int textureResourceId) {
        Log.d(TAG, "Iniciando creación de fondo estrellado para TV");

        this.timeOffset = SystemClock.uptimeMillis() * 0.001f;
        this.textureId = textureManager.getTexture(textureResourceId);

        programId = ShaderUtils.createProgramFromAssets(context,
            "shaders/starry_vertex.glsl",
            "shaders/starry_fragment.glsl");

        if (programId == 0) {
            Log.e(TAG, "Error: Shader NO se creó!");
            throw new RuntimeException("Error creating shader program");
        }

        Log.d(TAG, "Shader creado, programId=" + programId);

        // Obtener locations
        aPositionLoc = GLES20.glGetAttribLocation(programId, "a_Position");
        aTexCoordLoc = GLES20.glGetAttribLocation(programId, "a_TexCoord");
        uTimeLoc = GLES20.glGetUniformLocation(programId, "u_Time");
        uResolutionLoc = GLES20.glGetUniformLocation(programId, "u_Resolution");
        uAspectRatioLoc = GLES20.glGetUniformLocation(programId, "u_AspectRatio");
        uTextureLoc = GLES20.glGetUniformLocation(programId, "u_Texture");

        // Crear quad fullscreen
        float[] vertices = {
            -1.0f, -1.0f,
             1.0f, -1.0f,
            -1.0f,  1.0f,
             1.0f,  1.0f
        };

        float[] texCoords = {
            0.0f, 1.0f,
            1.0f, 1.0f,
            0.0f, 0.0f,
            1.0f, 0.0f
        };

        vertexBuffer = createFloatBuffer(vertices);
        texCoordBuffer = createFloatBuffer(texCoords);

        Log.d(TAG, "Fondo estrellado inicializado correctamente");
    }

    private FloatBuffer createFloatBuffer(float[] data) {
        ByteBuffer bb = ByteBuffer.allocateDirect(data.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer fb = bb.asFloatBuffer();
        fb.put(data);
        fb.position(0);
        return fb;
    }

    public void setScreenSize(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
    }

    @Override
    public void update(float deltaTime) {
        // Sin animación en el modelo, todo en el shader
    }

    @Override
    public void draw() {
        if (!GLES20.glIsProgram(programId)) {
            return;
        }

        GLES20.glUseProgram(programId);

        // Configuración de depth para skybox
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LEQUAL);
        GLES20.glDepthMask(false);

        // Uniforms
        float time = (SystemClock.uptimeMillis() * 0.001f - timeOffset) % 1000.0f;
        GLES20.glUniform1f(uTimeLoc, time);
        GLES20.glUniform2f(uResolutionLoc, screenWidth, screenHeight);
        GLES20.glUniform1f(uAspectRatioLoc, (float) screenWidth / screenHeight);

        // Textura
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
        GLES20.glUniform1i(uTextureLoc, 0);

        // Atributos
        GLES20.glEnableVertexAttribArray(aPositionLoc);
        GLES20.glVertexAttribPointer(aPositionLoc, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer);

        GLES20.glEnableVertexAttribArray(aTexCoordLoc);
        GLES20.glVertexAttribPointer(aTexCoordLoc, 2, GLES20.GL_FLOAT, false, 0, texCoordBuffer);

        // Dibujar
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

        // Limpiar
        GLES20.glDisableVertexAttribArray(aPositionLoc);
        GLES20.glDisableVertexAttribArray(aTexCoordLoc);

        // Restaurar depth
        GLES20.glDepthMask(true);
        GLES20.glDepthFunc(GLES20.GL_LESS);
    }
}
