package com.blackhole.glowtv;

import android.opengl.Matrix;

/**
 * Sistema de Cámara para TV Wallpapers.
 * Optimizado para vistas pasivas sin interacción táctil.
 */
public class CameraController {

    public enum CameraMode {
        PERSPECTIVE_3_4,      // Vista 3/4 estilo isométrico
        PERSPECTIVE_FRONT,    // Vista frontal directa
        PERSPECTIVE_TOP,      // Vista desde arriba
        PERSPECTIVE_DRAMATIC, // Vista dramática desde abajo
        ORBIT_AUTO            // Órbita automática alrededor del centro
    }

    private CameraMode currentMode = CameraMode.ORBIT_AUTO; // Default para TV: órbita automática

    private float[] position = {4f, 3f, 6f};
    private float[] target = {0f, 0f, 0f};
    private float[] up = {0f, 1f, 0f};

    // Órbita automática
    private float orbitAngle = 0f;
    private float orbitSpeed = 0.15f;      // Más lento para TV
    private float orbitRadius = 10f;
    private float orbitHeightBase = 3f;
    private float orbitHeightVariation = 2f;
    private float orbitHeightSpeed = 0.08f;

    // Proyección
    private float fov = 60f;
    private float nearPlane = 0.1f;
    private float farPlane = 100f;
    private float aspect = 16f/9f; // Aspect ratio típico de TV

    // Matrices
    private final float[] viewMatrix = new float[16];
    private final float[] projMatrix = new float[16];
    private final float[] tempMatrix = new float[16];

    public CameraController() {
        setMode(CameraMode.ORBIT_AUTO);
        updateViewMatrix();
    }

    public void updateProjection(int width, int height) {
        aspect = (float) width / height;
        Matrix.perspectiveM(projMatrix, 0, fov, aspect, nearPlane, farPlane);
    }

    public void update(float deltaTime) {
        if (currentMode == CameraMode.ORBIT_AUTO) {
            orbitAngle += orbitSpeed * deltaTime;

            float x = (float) Math.cos(orbitAngle) * orbitRadius;
            float z = (float) Math.sin(orbitAngle) * orbitRadius;
            float heightWave = (float) Math.sin(orbitAngle * orbitHeightSpeed * 10f);
            float y = orbitHeightBase + heightWave * orbitHeightVariation;

            position[0] = x;
            position[1] = y;
            position[2] = z;

            target[0] = 0f;
            target[1] = 0f;
            target[2] = 0f;

            updateViewMatrix();
        }
    }

    private void updateViewMatrix() {
        Matrix.setLookAtM(
                viewMatrix, 0,
                position[0], position[1], position[2],
                target[0], target[1], target[2],
                up[0], up[1], up[2]
        );
    }

    public void computeMvp(float[] modelMatrix, float[] outMvp) {
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0);
        Matrix.multiplyMM(outMvp, 0, projMatrix, 0, tempMatrix, 0);
    }

    public void setTarget(float x, float y, float z) {
        target[0] = x;
        target[1] = y;
        target[2] = z;
        updateViewMatrix();
    }

    public void setPosition(float x, float y, float z) {
        position[0] = x;
        position[1] = y;
        position[2] = z;
        updateViewMatrix();
    }

    public void setMode(CameraMode mode) {
        currentMode = mode;

        switch (mode) {
            case PERSPECTIVE_3_4:
                position[0] = 5f;
                position[1] = 4f;
                position[2] = 7f;
                target[0] = 0f;
                target[1] = 0f;
                target[2] = 0f;
                up[0] = 0f;
                up[1] = 1f;
                up[2] = 0f;
                fov = 60f;
                break;

            case PERSPECTIVE_FRONT:
                position[0] = 0f;
                position[1] = 0f;
                position[2] = 8f;
                target[0] = 0f;
                target[1] = 0f;
                target[2] = 0f;
                up[0] = 0f;
                up[1] = 1f;
                up[2] = 0f;
                fov = 50f;
                break;

            case PERSPECTIVE_TOP:
                position[0] = 0f;
                position[1] = 10f;
                position[2] = 0.1f;
                target[0] = 0f;
                target[1] = 0f;
                target[2] = 0f;
                up[0] = 0f;
                up[1] = 0f;
                up[2] = -1f;
                fov = 45f;
                break;

            case PERSPECTIVE_DRAMATIC:
                position[0] = 3f;
                position[1] = -2f;
                position[2] = 5f;
                target[0] = 0f;
                target[1] = 0f;
                target[2] = 0f;
                up[0] = 0f;
                up[1] = 1f;
                up[2] = 0f;
                fov = 70f;
                break;

            case ORBIT_AUTO:
                orbitAngle = 0f;
                orbitSpeed = 0.3f;        // Velocidad moderada para TV
                orbitRadius = 8f;
                orbitHeightBase = 2f;
                orbitHeightVariation = 3f;
                orbitHeightSpeed = 0.08f;
                target[0] = 0f;
                target[1] = 0f;
                target[2] = 0f;
                up[0] = 0f;
                up[1] = 1f;
                up[2] = 0f;
                fov = 60f;
                break;
        }

        updateViewMatrix();
    }

    public CameraMode getMode() {
        return currentMode;
    }

    public void setFOV(float fov) {
        this.fov = Math.max(20f, Math.min(120f, fov));
    }

    public float[] getPosition() {
        return position.clone();
    }

    public float[] getTarget() {
        return target.clone();
    }

    public float getFOV() {
        return fov;
    }

    public void setOrbitSpeed(float speed) {
        this.orbitSpeed = speed;
    }
}
