package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.util.Log;

import com.blackhole.glowtv.util.ProceduralSphere;

import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Random;

/**
 * EstrellaBailarina - Simplified version for TV
 * A glowing star that floats around the scene with butterfly-like movement
 */
public class EstrellaBailarina implements SceneObject, CameraAware {
    private static final String TAG = "EstrellaBailarina";

    // Geometry
    private final FloatBuffer vertexBuffer;
    private final FloatBuffer texCoordBuffer;
    private final ShortBuffer indexBuffer;
    private final int indexCount;

    // Shader
    private int programId;
    private int aPosLoc, aTexLoc;
    private int uMvpLoc, uColorLoc, uTimeLoc;

    // Position and movement
    private final float[] position;
    private final float baseScale;
    private float rotation = 0f;
    private final float spinSpeed = 30f;

    // Butterfly movement
    private float velocityX = 0f, velocityY = 0f, velocityZ = 0f;
    private float targetVelocityX = 0f, targetVelocityY = 0f, targetVelocityZ = 0f;
    private float directionChangeTimer = 0f;
    private float movementPhase = 0f;
    private final float baseSpeed = 0.8f;
    private final Random random = new Random();

    // Movement limits
    private static final float MIN_X = -3.0f, MAX_X = 3.0f;
    private static final float MIN_Y = -2.0f, MAX_Y = 2.0f;
    private static final float MIN_Z = -3.0f, MAX_Z = 3.0f;

    // Camera
    private CameraController camera;

    // Matrices
    private final float[] model = new float[16];
    private final float[] mvp = new float[16];

    // Time for animation
    private float time = 0f;

    /**
     * Simplified constructor for TV
     */
    public EstrellaBailarina(Context context, float x, float y, float z, float scale) {
        this.position = new float[]{x, y, z};
        this.baseScale = scale;

        Log.d(TAG, "Creating EstrellaBailarina at (" + x + ", " + y + ", " + z + ")");

        // Create geometry
        ProceduralSphere.Mesh mesh = ProceduralSphere.generateLowPoly(1.0f);
        vertexBuffer = mesh.vertexBuffer;
        texCoordBuffer = mesh.uvBuffer;
        indexBuffer = mesh.indexBuffer;
        indexCount = mesh.indexCount;

        // Create shader
        createShader(context);

        // Pick initial direction
        pickNewDirection();
    }

    private void createShader(Context context) {
        String vertexShader =
            "attribute vec4 a_Position;\n" +
            "attribute vec2 a_TexCoord;\n" +
            "uniform mat4 u_MVP;\n" +
            "varying vec2 v_TexCoord;\n" +
            "void main() {\n" +
            "    gl_Position = u_MVP * a_Position;\n" +
            "    v_TexCoord = a_TexCoord;\n" +
            "}";

        String fragmentShader =
            "precision mediump float;\n" +
            "uniform vec4 u_Color;\n" +
            "uniform float u_Time;\n" +
            "varying vec2 v_TexCoord;\n" +
            "void main() {\n" +
            "    // Pulsating glow effect\n" +
            "    float pulse = 0.7 + 0.3 * sin(u_Time * 3.0);\n" +
            "    float dist = distance(v_TexCoord, vec2(0.5, 0.5));\n" +
            "    float glow = 1.0 - smoothstep(0.0, 0.5, dist);\n" +
            "    vec3 finalColor = u_Color.rgb * pulse * (0.8 + glow * 0.5);\n" +
            "    gl_FragColor = vec4(finalColor, u_Color.a * glow);\n" +
            "}";

        int vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexShader);
        int fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShader);

        programId = GLES20.glCreateProgram();
        GLES20.glAttachShader(programId, vs);
        GLES20.glAttachShader(programId, fs);
        GLES20.glLinkProgram(programId);

        aPosLoc = GLES20.glGetAttribLocation(programId, "a_Position");
        aTexLoc = GLES20.glGetAttribLocation(programId, "a_TexCoord");
        uMvpLoc = GLES20.glGetUniformLocation(programId, "u_MVP");
        uColorLoc = GLES20.glGetUniformLocation(programId, "u_Color");
        uTimeLoc = GLES20.glGetUniformLocation(programId, "u_Time");
    }

    private int compileShader(int type, String code) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, code);
        GLES20.glCompileShader(shader);
        return shader;
    }

    @Override
    public void setCameraController(CameraController camera) {
        this.camera = camera;
    }

    @Override
    public void update(float deltaTime) {
        time += deltaTime;
        rotation = (rotation + spinSpeed * deltaTime) % 360f;

        // Butterfly movement
        updateButterflyMovement(deltaTime);
    }

    private void updateButterflyMovement(float dt) {
        // Change direction periodically
        directionChangeTimer += dt;
        if (directionChangeTimer >= 2.0f + random.nextFloat() * 2.0f) {
            directionChangeTimer = 0f;
            pickNewDirection();
        }

        // Smooth velocity towards target
        float smoothing = 0.92f;
        velocityX = velocityX * smoothing + targetVelocityX * (1f - smoothing);
        velocityY = velocityY * smoothing + targetVelocityY * (1f - smoothing);
        velocityZ = velocityZ * smoothing + targetVelocityZ * (1f - smoothing);

        // Add wave motion
        movementPhase += dt * 2.5f;
        float waveX = (float)Math.sin(movementPhase) * 0.2f;
        float waveY = (float)Math.cos(movementPhase * 1.3f) * 0.3f;
        float waveZ = (float)Math.sin(movementPhase * 0.7f) * 0.2f;

        // Update position
        position[0] += (velocityX + waveX) * dt;
        position[1] += (velocityY + waveY) * dt;
        position[2] += (velocityZ + waveZ) * dt;

        // Bounce at limits
        if (position[0] < MIN_X) { position[0] = MIN_X; targetVelocityX = Math.abs(targetVelocityX); }
        if (position[0] > MAX_X) { position[0] = MAX_X; targetVelocityX = -Math.abs(targetVelocityX); }
        if (position[1] < MIN_Y) { position[1] = MIN_Y; targetVelocityY = Math.abs(targetVelocityY); }
        if (position[1] > MAX_Y) { position[1] = MAX_Y; targetVelocityY = -Math.abs(targetVelocityY); }
        if (position[2] < MIN_Z) { position[2] = MIN_Z; targetVelocityZ = Math.abs(targetVelocityZ); }
        if (position[2] > MAX_Z) { position[2] = MAX_Z; targetVelocityZ = -Math.abs(targetVelocityZ); }
    }

    private void pickNewDirection() {
        targetVelocityX = (random.nextFloat() * 2f - 1f) * baseSpeed;
        targetVelocityY = (random.nextFloat() * 2f - 1f) * baseSpeed;
        targetVelocityZ = (random.nextFloat() * 2f - 1f) * baseSpeed;
    }

    @Override
    public void draw() {
        if (camera == null) return;

        GLES20.glUseProgram(programId);

        // Enable blending for glow effect
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
        GLES20.glDisable(GLES20.GL_CULL_FACE);

        // Build model matrix
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, position[0], position[1], position[2]);
        Matrix.scaleM(model, 0, baseScale, baseScale, baseScale);
        Matrix.rotateM(model, 0, rotation, 0, 1, 0);

        // Calculate MVP
        camera.computeMvp(model, mvp);

        // Set uniforms
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvp, 0);
        GLES20.glUniform1f(uTimeLoc, time);

        // Golden/yellow color for stars
        GLES20.glUniform4f(uColorLoc, 1.0f, 0.9f, 0.5f, 1.0f);

        // Set vertex attributes
        vertexBuffer.position(0);
        GLES20.glEnableVertexAttribArray(aPosLoc);
        GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer);

        if (aTexLoc >= 0) {
            texCoordBuffer.position(0);
            GLES20.glEnableVertexAttribArray(aTexLoc);
            GLES20.glVertexAttribPointer(aTexLoc, 2, GLES20.GL_FLOAT, false, 0, texCoordBuffer);
        }

        // Draw
        indexBuffer.position(0);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer);

        // Cleanup
        GLES20.glDisableVertexAttribArray(aPosLoc);
        if (aTexLoc >= 0) {
            GLES20.glDisableVertexAttribArray(aTexLoc);
        }

        // Restore blend mode
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
    }
}
