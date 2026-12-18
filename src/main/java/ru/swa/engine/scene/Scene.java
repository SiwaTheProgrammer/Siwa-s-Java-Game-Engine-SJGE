package ru.swa.engine.scene;

import ru.swa.engine.render.renderer.Renderer;

public interface Scene {
    void init();
    void update(float fixedDt);
    void render(Renderer renderer, float alpha);
    void dispose();
}
