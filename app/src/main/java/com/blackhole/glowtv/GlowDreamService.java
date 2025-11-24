package com.blackhole.glowtv;

import android.service.dreams.DreamService;
import android.util.Log;
import android.view.View;

/**
 * GlowDreamService - Servicio de Screensaver para Android TV.
 * Se activa cuando el dispositivo está en reposo o cargando.
 */
public class GlowDreamService extends DreamService {
    private static final String TAG = "GlowDreamService";

    private TVGLSurfaceView glSurfaceView;

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        Log.d(TAG, "onAttachedToWindow - Iniciando screensaver");

        // Configuración del Dream
        setInteractive(false);      // No interactivo
        setFullscreen(true);        // Pantalla completa
        setScreenBright(true);      // Pantalla brillante

        // Crear GLSurfaceView
        glSurfaceView = new TVGLSurfaceView(this);
        setContentView(glSurfaceView);

        // Ocultar barra de navegación
        glSurfaceView.setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        Log.d(TAG, "Screensaver iniciado");
    }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        Log.d(TAG, "onDreamingStarted");

        if (glSurfaceView != null) {
            glSurfaceView.onResume();
        }
    }

    @Override
    public void onDreamingStopped() {
        super.onDreamingStopped();
        Log.d(TAG, "onDreamingStopped");

        if (glSurfaceView != null) {
            glSurfaceView.onPause();
        }
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Log.d(TAG, "onDetachedFromWindow");

        if (glSurfaceView != null) {
            glSurfaceView.onPause();
            glSurfaceView = null;
        }
    }
}
