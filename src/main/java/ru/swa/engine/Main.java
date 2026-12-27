package ru.swa.engine;

import ru.swa.engine.core.GameLoop;
import ru.swa.engine.core.Window;
import ru.swa.engine.input.Input;
import ru.swa.engine.render.renderer.Renderer;
import ru.swa.engine.scene.TestScene;

public class Main {
    public static void main(String[] args) {
        Window window = new Window(1280, 720, "My2DEngine");
        Renderer renderer = new Renderer(window);
        TestScene scene = new TestScene();
        Input.init(window.getHandle());

        new GameLoop(window, renderer, scene).start();
    }
}
