package ru.swa.engine.scene;

import ru.swa.engine.render.Renderer;

public interface Scene {
    void init();
    void update(float fixedDt);
    void render(Renderer renderer, float alpha);
    void dispose();
}
