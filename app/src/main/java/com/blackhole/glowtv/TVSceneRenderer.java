package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * TVSceneRenderer - Renderer principal para Black Hole Glow TV.
 * Optimizado para pantallas grandes y modo pasivo.
 */
public class TVSceneRenderer implements GLSurfaceView.Renderer {
    private static final String TAG = "TVSceneRenderer";

    private final Context context;
    private TextureManager textureManager;
    private CameraController camera;

    // Scene objects
    private StarryBackground starryBackground;

    // Timing
    private long lastFrameTime;
    private int screenWidth = 1920;
    private int screenHeight = 1080;

    // Estado
    private boolean initialized = false;

    public TVSceneRenderer(Context context) {
        this.context = context;
        this.camera = new CameraController();
        this.camera.setMode(CameraController.CameraMode.ORBIT_AUTO);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        Log.d(TAG, "onSurfaceCreated - Inicializando escena TV");

        // Configuración OpenGL
        GLES20.glClearColor(0.02f, 0.02f, 0.05f, 1.0f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LESS);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glCullFace(GLES20.GL_BACK);

        // Inicializar TextureManager
        textureManager = new TextureManager(context);
        textureManager.initialize();

        // Crear escena
        initializeScene();

        lastFrameTime = System.nanoTime();
        initialized = true;

        Log.d(TAG, "Escena TV inicializada correctamente");
    }

    private void initializeScene() {
        try {
            // Fondo estrellado con textura del universo
            starryBackground = new StarryBackground(
                context,
                textureManager,
                R.drawable.universo03
            );
            Log.d(TAG, "StarryBackground creado");

        } catch (Exception e) {
            Log.e(TAG, "Error inicializando escena: " + e.getMessage(), e);
        }
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        Log.d(TAG, "onSurfaceChanged: " + width + "x" + height);

        screenWidth = width;
        screenHeight = height;

        GLES20.glViewport(0, 0, width, height);
        camera.updateProjection(width, height);

        if (starryBackground != null) {
            starryBackground.setScreenSize(width, height);
        }
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        if (!initialized) return;

        // Calcular delta time
        long currentTime = System.nanoTime();
        float deltaTime = (currentTime - lastFrameTime) / 1_000_000_000.0f;
        lastFrameTime = currentTime;

        // Limitar delta time para evitar saltos
        deltaTime = Math.min(deltaTime, 0.1f);

        // Update
        camera.update(deltaTime);
        if (starryBackground != null) {
            starryBackground.update(deltaTime);
        }

        // Render
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        // Dibujar fondo (primero, sin depth write)
        if (starryBackground != null) {
            starryBackground.draw();
        }

        // Aquí se pueden agregar más objetos 3D (planetas, agujero negro, etc.)
    }

    public void onPause() {
        Log.d(TAG, "onPause");
    }

    public void onResume() {
        Log.d(TAG, "onResume");
        lastFrameTime = System.nanoTime();
    }

    public void setCameraMode(CameraController.CameraMode mode) {
        if (camera != null) {
            camera.setMode(mode);
        }
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }
}
