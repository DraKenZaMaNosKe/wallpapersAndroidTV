package com.blackhole.glowtv;

/**
 * Interface para todos los objetos renderizables en la escena.
 */
public interface SceneObject {
    void update(float deltaTime);
    void draw();
}
