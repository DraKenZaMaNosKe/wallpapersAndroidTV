package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * MeteorShower - Simplified version for TV
 * Just visual meteors without game mechanics
 */
public class MeteorShower implements SceneObject, CameraAware {
    private static final String TAG = "MeteorShower";

    private static final int MAX_METEORS = 5;
    private static final float SPAWN_INTERVAL = 3.0f;
    private static final float SPAWN_DISTANCE = 10.0f;

    private final Context context;
    private final List<SimpleMeteor> meteors = new ArrayList<>();
    private final Random random = new Random();

    private CameraController camera;
    private Spaceship3D spaceship;
    private EarthShield earthShield;
    private Planeta earth;

    private float spawnTimer = 0f;
    private int shaderProgram;
    private int aPositionHandle;
    private int uMVPMatrixHandle;
    private int uColorHandle;

    private final float[] modelMatrix = new float[16];
    private final float[] mvpMatrix = new float[16];

    // Meteor geometry (simple sphere-like shape)
    private FloatBuffer meteorVertices;
    private int vertexCount;

    public MeteorShower(Context context, TextureManager textureManager,
                        CameraController camera, Planeta earth, EarthShield shield) {
        this.context = context;
        this.camera = camera;
        this.earth = earth;
        this.earthShield = shield;

        createShader();
        createMeteorGeometry();

        Log.d(TAG, "MeteorShower initialized for TV");
    }

    public void setSpaceship(Spaceship3D spaceship) {
        this.spaceship = spaceship;
    }

    @Override
    public void setCameraController(CameraController camera) {
        this.camera = camera;
    }

    private void createShader() {
        String vertexShader =
            "attribute vec4 a_Position;\n" +
            "uniform mat4 u_MVPMatrix;\n" +
            "void main() {\n" +
            "    gl_Position = u_MVPMatrix * a_Position;\n" +
            "}";

        String fragmentShader =
            "precision mediump float;\n" +
            "uniform vec4 u_Color;\n" +
            "void main() {\n" +
            "    gl_FragColor = u_Color;\n" +
            "}";

        int vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexShader);
        int fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShader);

        shaderProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(shaderProgram, vs);
        GLES20.glAttachShader(shaderProgram, fs);
        GLES20.glLinkProgram(shaderProgram);

        aPositionHandle = GLES20.glGetAttribLocation(shaderProgram, "a_Position");
        uMVPMatrixHandle = GLES20.glGetUniformLocation(shaderProgram, "u_MVPMatrix");
        uColorHandle = GLES20.glGetUniformLocation(shaderProgram, "u_Color");
    }

    private int compileShader(int type, String code) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, code);
        GLES20.glCompileShader(shader);
        return shader;
    }

    private void createMeteorGeometry() {
        // Simple icosahedron-like shape for meteors
        int latitudes = 6;
        int longitudes = 8;
        List<Float> verts = new ArrayList<>();

        for (int lat = 0; lat <= latitudes; lat++) {
            float theta = (float) lat / latitudes * (float) Math.PI;
            float sinTheta = (float) Math.sin(theta);
            float cosTheta = (float) Math.cos(theta);

            for (int lon = 0; lon <= longitudes; lon++) {
                float phi = (float) lon / longitudes * 2.0f * (float) Math.PI;
                float sinPhi = (float) Math.sin(phi);
                float cosPhi = (float) Math.cos(phi);

                float x = cosPhi * sinTheta;
                float y = cosTheta;
                float z = sinPhi * sinTheta;

                verts.add(x);
                verts.add(y);
                verts.add(z);
            }
        }

        float[] vertArray = new float[verts.size()];
        for (int i = 0; i < verts.size(); i++) {
            vertArray[i] = verts.get(i);
        }

        meteorVertices = ByteBuffer.allocateDirect(vertArray.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .put(vertArray);
        meteorVertices.position(0);
        vertexCount = vertArray.length / 3;
    }

    @Override
    public void update(float deltaTime) {
        spawnTimer += deltaTime;

        // Spawn new meteor
        if (spawnTimer >= SPAWN_INTERVAL && meteors.size() < MAX_METEORS) {
            spawnMeteor();
            spawnTimer = 0f;
        }

        // Update meteors
        List<SimpleMeteor> toRemove = new ArrayList<>();
        for (SimpleMeteor meteor : meteors) {
            meteor.update(deltaTime);

            // Check collision with Earth
            float dist = (float) Math.sqrt(
                meteor.x * meteor.x +
                meteor.y * meteor.y +
                meteor.z * meteor.z
            );

            if (dist < 1.2f) {
                // Hit Earth - trigger shield effect
                if (earthShield != null) {
                    earthShield.registerImpact(meteor.x, meteor.y, meteor.z);
                }
                toRemove.add(meteor);
            }

            // Remove if too far or inactive
            if (dist > SPAWN_DISTANCE * 2 || !meteor.active) {
                toRemove.add(meteor);
            }
        }

        meteors.removeAll(toRemove);
    }

    private void spawnMeteor() {
        // Random position on sphere around scene
        float theta = random.nextFloat() * (float) Math.PI * 2;
        float phi = random.nextFloat() * (float) Math.PI * 0.5f + 0.3f;

        float x = SPAWN_DISTANCE * (float) (Math.sin(phi) * Math.cos(theta));
        float y = SPAWN_DISTANCE * (float) (Math.sin(phi) * Math.sin(theta));
        float z = SPAWN_DISTANCE * (float) Math.cos(phi);

        // Velocity towards center (Earth)
        float speed = 1.5f + random.nextFloat() * 2.0f;
        float dist = (float) Math.sqrt(x*x + y*y + z*z);
        float vx = (-x / dist) * speed;
        float vy = (-y / dist) * speed;
        float vz = (-z / dist) * speed;

        // Random size
        float size = 0.05f + random.nextFloat() * 0.1f;

        SimpleMeteor meteor = new SimpleMeteor(x, y, z, vx, vy, vz, size);
        meteors.add(meteor);

        Log.d(TAG, "Spawned meteor at (" + x + ", " + y + ", " + z + ")");
    }

    @Override
    public void draw() {
        if (camera == null || meteors.isEmpty()) return;

        GLES20.glUseProgram(shaderProgram);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);

        meteorVertices.position(0);
        GLES20.glEnableVertexAttribArray(aPositionHandle);
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false, 0, meteorVertices);

        for (SimpleMeteor meteor : meteors) {
            // Build model matrix
            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.translateM(modelMatrix, 0, meteor.x, meteor.y, meteor.z);
            Matrix.scaleM(modelMatrix, 0, meteor.size, meteor.size, meteor.size);

            // Calculate MVP
            camera.computeMvp(modelMatrix, mvpMatrix);

            GLES20.glUniformMatrix4fv(uMVPMatrixHandle, 1, false, mvpMatrix, 0);

            // Orange-red color for meteors
            float glow = 0.5f + 0.5f * (float) Math.sin(meteor.lifetime * 5);
            GLES20.glUniform4f(uColorHandle, 1.0f, 0.4f + glow * 0.3f, 0.1f, 1.0f);

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, vertexCount);
        }

        GLES20.glDisableVertexAttribArray(aPositionHandle);
    }

    /**
     * Simple meteor data class
     */
    private static class SimpleMeteor {
        float x, y, z;
        float vx, vy, vz;
        float size;
        float lifetime = 0f;
        boolean active = true;

        SimpleMeteor(float x, float y, float z, float vx, float vy, float vz, float size) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.size = size;
        }

        void update(float dt) {
            x += vx * dt;
            y += vy * dt;
            z += vz * dt;
            lifetime += dt;

            // Deactivate after 20 seconds
            if (lifetime > 20f) {
                active = false;
            }
        }
    }
}
