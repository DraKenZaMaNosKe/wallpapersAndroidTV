package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.util.Log;

import com.blackhole.glowtv.util.ProceduralSphere;

import java.util.ArrayList;
import java.util.List;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * TVSceneRenderer - Renderer optimizado para Android TV
 * Versión simplificada sin interacción táctil ni música
 */
public class TVSceneRenderer implements GLSurfaceView.Renderer {
    private static final String TAG = "TVSceneRenderer";

    public static int screenWidth = 1920;
    public static int screenHeight = 1080;

    private final Context context;
    private final List<SceneObject> sceneObjects = new ArrayList<>();
    private long lastTime = System.nanoTime();
    private CameraController camera;
    private TextureManager textureManager;

    // Objetos de escena
    private StarryBackground starryBackground;
    private Planeta planetaTierra;
    private SolProcedural sol;
    private EarthShield earthShield;
    private Spaceship3D ovni;
    private MeteorShower meteorShower;
    private List<EstrellaBailarina> estrellasBailarinas = new ArrayList<>();

    // Métricas
    private int frameCount = 0;
    private float fpsTimer = 0f;

    public TVSceneRenderer(Context ctx) {
        this.context = ctx;
        Log.d(TAG, "═══════════════════════════════════════════");
        Log.d(TAG, "   BLACK HOLE GLOW TV - INICIALIZANDO");
        Log.d(TAG, "   Device: " + Build.MANUFACTURER + " " + Build.MODEL);
        Log.d(TAG, "═══════════════════════════════════════════");
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        Log.d(TAG, "onSurfaceCreated - Configurando OpenGL");

        // Configuración OpenGL
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LESS);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glCullFace(GLES20.GL_BACK);
        GLES20.glClearColor(0.01f, 0.01f, 0.03f, 1f);

        // Log OpenGL info
        String renderer = GLES20.glGetString(GLES20.GL_RENDERER);
        String version = GLES20.glGetString(GLES20.GL_VERSION);
        Log.d(TAG, "OpenGL Renderer: " + renderer);
        Log.d(TAG, "OpenGL Version: " + version);

        // Crear controladores
        camera = new CameraController();
        camera.setMode(CameraController.CameraMode.ORBIT_AUTO);
        camera.setOrbitSpeed(0.15f); // Velocidad lenta para TV

        textureManager = new TextureManager(context);
        textureManager.initialize();

        // Crear escena
        setupUniverseScene();

        Log.d(TAG, "Escena creada con " + sceneObjects.size() + " objetos");
    }

    private void setupUniverseScene() {
        sceneObjects.clear();

        try {
            // 1. FONDO ESTRELLADO
            starryBackground = new StarryBackground(
                context,
                textureManager,
                R.drawable.universo03
            );
            sceneObjects.add(starryBackground);
            Log.d(TAG, "✓ StarryBackground creado");

            // 2. SOL PROCEDURAL (plasma animado)
            sol = new SolProcedural(
                context,
                textureManager,
                -8f, 4f, -15f,  // Posición (lejos a la izquierda y arriba)
                3.0f            // Radio grande
            );
            sol.setCameraController(camera);
            sceneObjects.add(sol);
            Log.d(TAG, "✓ Sol creado en (-8, 4, -15)");

            // 3. TIERRA (centro de la escena)
            planetaTierra = new Planeta(
                context,
                textureManager,
                "shaders/tierra_vertex.glsl",
                "shaders/tierra_fragment.glsl",
                R.drawable.texturaplanetatierra,
                0f, 0f,         // Sin órbita (estático en centro)
                0f,             // Sin velocidad orbital
                0f,             // Sin offset Y
                0f,             // Sin oscilación de escala
                1.0f,           // Escala
                0.15f,          // Velocidad de rotación
                false,          // No usar color sólido
                null,           // Sin color sólido
                1.0f,           // Alpha
                null,           // Sin oscilación
                1.0f            // UV scale
            );
            planetaTierra.setCameraController(camera);
            sceneObjects.add(planetaTierra);
            Log.d(TAG, "✓ Tierra creada en (0, 0, 0)");

            // 4. ESCUDO DE LA TIERRA (para impactos visuales)
            earthShield = new EarthShield(context, 1.1f);
            earthShield.setCameraController(camera);
            sceneObjects.add(earthShield);
            Log.d(TAG, "✓ EarthShield creado");

            // 5. ESTRELLAS BAILARINAS (decoración)
            float[][] starPositions = {
                {2.5f, 1.5f, -3f},
                {-2.0f, 2.0f, -2.5f},
                {1.0f, -1.5f, -4f}
            };
            for (int i = 0; i < 3; i++) {
                EstrellaBailarina estrella = new EstrellaBailarina(
                    context,
                    starPositions[i][0],
                    starPositions[i][1],
                    starPositions[i][2],
                    0.15f + (i * 0.05f)  // Tamaños variados
                );
                estrella.setCameraController(camera);
                estrellasBailarinas.add(estrella);
                sceneObjects.add(estrella);
            }
            Log.d(TAG, "✓ 3 EstrellaBailarina creadas");

            // 6. OVNI (exploración con IA)
            ovni = new Spaceship3D(
                context,
                textureManager,
                2.5f, 1.0f, -1.5f,  // Posición inicial
                0.08f               // Escala
            );
            ovni.setCameraController(camera);
            ovni.setEarthPosition(0f, 0f, 0f);
            ovni.setOrbitParams(2.0f, 0.25f, 0.0f);  // Órbita más amplia para TV
            ovni.setEarthShield(earthShield);
            // Ajustar límites para pantalla TV (más ancha)
            ovni.setMovementLimits(-5.0f, 5.0f, -2.5f, 3.0f, -5.0f, 3.0f);
            sceneObjects.add(ovni);
            Log.d(TAG, "✓ OVNI creado con IA de exploración");

            // 7. LLUVIA DE METEORITOS
            meteorShower = new MeteorShower(
                context,
                textureManager,
                camera,
                planetaTierra,
                earthShield
            );
            meteorShower.setSpaceship(ovni);
            sceneObjects.add(meteorShower);
            Log.d(TAG, "✓ MeteorShower creado");

        } catch (Exception e) {
            Log.e(TAG, "Error creando escena: " + e.getMessage(), e);
        }
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        Log.d(TAG, "onSurfaceChanged: " + width + "x" + height);

        screenWidth = width;
        screenHeight = height;

        GLES20.glViewport(0, 0, width, height);
        camera.updateProjection(width, height);

        // Actualizar StarryBackground con nuevas dimensiones
        if (starryBackground != null) {
            starryBackground.setScreenSize(width, height);
        }
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // Calcular delta time
        long now = System.nanoTime();
        float deltaTime = (now - lastTime) / 1_000_000_000f;
        lastTime = now;

        // Limitar delta time
        deltaTime = Math.min(deltaTime, 0.1f);

        // FPS logging (cada 5 segundos)
        frameCount++;
        fpsTimer += deltaTime;
        if (fpsTimer >= 5.0f) {
            float fps = frameCount / fpsTimer;
            Log.d(TAG, "FPS: " + String.format("%.1f", fps) + " | Objects: " + sceneObjects.size());
            frameCount = 0;
            fpsTimer = 0f;
        }

        // Update cámara
        camera.update(deltaTime);

        // Update todos los objetos
        for (SceneObject obj : sceneObjects) {
            obj.update(deltaTime);
        }

        // Render
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        // Dibujar todos los objetos
        for (SceneObject obj : sceneObjects) {
            obj.draw();
        }
    }

    public void onPause() {
        Log.d(TAG, "onPause");
    }

    public void onResume() {
        Log.d(TAG, "onResume");
        lastTime = System.nanoTime();
    }

    public void setCameraMode(CameraController.CameraMode mode) {
        if (camera != null) {
            camera.setMode(mode);
        }
    }

    public CameraController getCamera() {
        return camera;
    }
}
