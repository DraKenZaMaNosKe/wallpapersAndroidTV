package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;
import android.view.KeyEvent;

/**
 * GLSurfaceView personalizado para TV con soporte de control remoto.
 */
public class TVGLSurfaceView extends GLSurfaceView {

    private TVSceneRenderer renderer;

    public TVGLSurfaceView(Context context) {
        super(context);
        init(context);
    }

    public TVGLSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        // Configurar OpenGL ES 2.0
        setEGLContextClientVersion(2);

        // Preservar contexto EGL en pause
        setPreserveEGLContextOnPause(true);

        // Crear renderer
        renderer = new TVSceneRenderer(context);
        setRenderer(renderer);

        // Render continuo para animaciones
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        // Hacer focusable para recibir input del control remoto
        setFocusable(true);
        setFocusableInTouchMode(true);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Manejar input del control remoto
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
                // Cambiar escena anterior
                return true;

            case KeyEvent.KEYCODE_DPAD_DOWN:
                // Cambiar siguiente escena
                return true;

            case KeyEvent.KEYCODE_DPAD_LEFT:
                // Reducir velocidad de órbita
                return true;

            case KeyEvent.KEYCODE_DPAD_RIGHT:
                // Aumentar velocidad de órbita
                return true;

            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                // Cambiar modo de cámara
                return true;

            case KeyEvent.KEYCODE_BACK:
                // Volver / salir
                return false; // Dejar que el sistema maneje
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (renderer != null) {
            renderer.onPause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (renderer != null) {
            renderer.onResume();
        }
    }

    public TVSceneRenderer getSceneRenderer() {
        return renderer;
    }
}
