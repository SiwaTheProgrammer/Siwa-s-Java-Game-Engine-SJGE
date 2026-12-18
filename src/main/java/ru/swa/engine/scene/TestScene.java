package ru.swa.engine.scene;

import org.joml.Matrix4f;
import ru.swa.engine.render.Camera2D;
import ru.swa.engine.render.renderer.Renderer;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TestScene implements Scene{
    private static final int WIDTH = 1024;
    private static final int HEIGHT = 600;
    private final Camera2D camera = new Camera2D(WIDTH, HEIGHT);
    private float x = 0, y = 0;
    private float vx = 200, vy = 150;
    private final Queue<Point> points = new ConcurrentLinkedQueue<>();
    private float second = 0;

    private record Point(float x, float y){}

    @Override
    public void init() {
        System.out.println("Scene initialized");
    }

    @Override
    public void update(float fixedDt) {
        x += vx * fixedDt;
        y += vy * fixedDt;
        if (x < 0 || x > WIDTH - 64) vx = -vx;
        if (y < 0 || y > HEIGHT - 48)  vy = -vy;

        second += fixedDt;
        if (second > 0.015) {
            second = 0;
            points.add(new Point(x,y));
            if (points.size() > 45) {
                points.poll();
            }
        }
    }

    @Override
    public void render(Renderer renderer, float alpha) {
        Matrix4f viewProj = camera.getViewProjection();

        camera.setPosition(WIDTH/2.0f,HEIGHT/2.0f);


        renderer.drawLine(0,0,x ,y,0.9f,0.1f,0.1f,viewProj);

        // rect trail
        int i = 0;
        for (Point point : points) {
            renderer.drawRect(point.x, point.y, 64, 48, point.x, 0.6f, 0.6f, 0.8f, 0.6f - 0.6f/points.size()*(points.size()-i++), viewProj);
        }

        // debug rect
        renderer.drawRect(x,y, 64, 48, x, 0.7f, 0.7f, 0.9f, 1f,viewProj);

    }

    @Override
    public void dispose() {
        System.out.println("Scene disposed");
    }
}
