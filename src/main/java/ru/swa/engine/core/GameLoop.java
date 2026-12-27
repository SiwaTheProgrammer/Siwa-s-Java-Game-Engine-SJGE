package ru.swa.engine.core;

import jdk.jfr.Description;
import ru.swa.engine.input.Input;
import ru.swa.engine.render.renderer.Renderer;
import ru.swa.engine.scene.Scene;


@SuppressWarnings("unused")
public class GameLoop {

    @Description("Fixed phy steps per second")
    private static final double FIXED_DT = 1.0 / 60.0;

    @Description("Max frame time")
    private static final double MAX_FRAME_TIME = 0.25;

    @Description("Max phy steps per frame")
    private static final int MAX_STEPS = 5;

    private final Window window;
    private final Scene scene;
    private final Renderer renderer;

    private boolean running = false;

    public GameLoop(Window window, Renderer renderer, Scene scene) {
        this.window = window;
        this.renderer = renderer;
        this.scene = scene;

    }

    public void start() {
        running = true;
        run();
    }

    public void stop() {
        running = false;
    }

    private void run() {
        Time.reset();
        double accumulator = 0.0;
        scene.init();

        while (running && !window.shouldClose()) {
            Time.update();
            Input.beginFrame();

            double frameTime = Math.min(Time.getDeltaTime(), MAX_FRAME_TIME);
            accumulator += frameTime;

            int steps = 0;
            while (accumulator >= FIXED_DT && steps < MAX_STEPS) {
                scene.update((float) FIXED_DT);
                accumulator -= FIXED_DT;
                steps++;
            }

            if (steps == MAX_STEPS) {
                accumulator = 0.0;
            }

            float alpha = (float) (accumulator / FIXED_DT);


            renderer.clear();
            scene.render(renderer,alpha);
            window.swapBuffers();

            window.pollEvents();
        }

        scene.dispose();
        window.cleanup();
        renderer.dispose();
    }
}
