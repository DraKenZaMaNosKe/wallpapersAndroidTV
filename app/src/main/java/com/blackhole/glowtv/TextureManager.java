package com.blackhole.glowtv;

import android.content.Context;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestor de texturas con carga bajo demanda y caché.
 */
public class TextureManager implements TextureLoader {

    private final Context context;
    private final Map<Integer, Integer> textureCache = new HashMap<>();
    private boolean initialized = false;

    public TextureManager(Context ctx) {
        this.context = ctx.getApplicationContext();
    }

    public boolean initialize() {
        if (initialized) return true;
        initialized = true;
        Log.d("TextureManager", "Inicializado sin texturas precargadas.");
        return true;
    }

    @Override
    public int getTexture(int resourceId) {
        if (!initialized) initialize();

        Integer texId = textureCache.get(resourceId);
        if (texId == null) {
            try {
                texId = ShaderUtils.loadTexture(context, resourceId);
                textureCache.put(resourceId, texId);
                Log.d("TextureManager", "Textura cargada: resId=" + resourceId + " → texId=" + texId);
            } catch (RuntimeException e) {
                Log.e("TextureManager", "Error cargando textura resId=" + resourceId, e);
                return 0;
            }
        }
        return texId;
    }

    public void clearCache() {
        textureCache.clear();
        initialized = false;
    }
}
