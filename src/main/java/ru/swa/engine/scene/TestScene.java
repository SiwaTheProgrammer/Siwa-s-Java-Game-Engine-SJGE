package ru.swa.engine.scene;

import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import ru.swa.engine.input.Input;
import ru.swa.engine.render.Camera2D;
import ru.swa.engine.render.Texture;
import ru.swa.engine.render.renderer.Renderer;
import ru.swa.engine.render.text.Font;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TestScene implements Scene{
    private static final int WIDTH = 1024;
    private static final int HEIGHT = 600;
    private final Camera2D camera = new Camera2D(WIDTH, HEIGHT);
    private float x = 0, y = 0;
    private float vx = 200, vy = 150;
    private float waveTime = 0f;
    private final Queue<Point> points = new ConcurrentLinkedQueue<>();
    private float second = 0;
    private Texture testTexture;
    private Font testFont;
    private final float[] triangle= new float[]{
            0f,0f,
            2f,0f,
            1f,1f,
    };
    private final float[] star = new float[] {
            1,0,2,1,2,3,
            2,1,3,0,2,3,
            2,1,4,2,0,2
    };
    private record Point(float x, float y){}

    @Override
    public void init() {

        System.out.println("Scene initialized");
        testTexture = new Texture("src/main/resources/assets/sprites/test.png");
        testFont = new Font("src/main/resources/assets/fonts/arialmt.ttf", 48);
    }

    @Override
    public void update(float fixedDt) {

        if (Input.isKeyDown(GLFW.GLFW_KEY_W)) {
            y+=vy * fixedDt;
        } else if (Input.isKeyDown(GLFW.GLFW_KEY_S)) {
            y -= vy * fixedDt;
        }
        if (Input.isKeyDown(GLFW.GLFW_KEY_D)) {
            x += vx * fixedDt;
        } else if (Input.isKeyDown(GLFW.GLFW_KEY_A)) {
            x -= vx * fixedDt;
        }

        waveTime+= fixedDt;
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
        //camera.setPosition(WIDTH/2.0f,HEIGHT/2.0f);
        Matrix4f viewProj = camera.getViewProjection();

        renderer.drawPolygonOutline(triangle,50,50,10,10, 0,1f,1f,1f,1f,viewProj);
        renderer.drawPolygon(triangle,50,100,10,10, 0,1f,1f,1f,1f,viewProj);
        renderer.drawPolygon(star,50,150,10,10, 180,1f,1f,1f,1f,viewProj);
        renderer.drawPolygonOutline(star,50,200,10,10, 180,1f,1f,1f,1f,viewProj);

        renderer.drawSprite(testTexture, WIDTH/2f, HEIGHT/2f, 500, 400, -waveTime*10, 1f, 1f, 1f, 1f, viewProj);

        renderer.drawLine(0,0,x ,y,0.9f,0.1f,0.1f,viewProj);

        renderer.drawRect(40,500, 50,200, (float) Math.toDegrees(waveTime), 0.2f,0.2f, 0.6f, 1f, viewProj);
        // rect trail
        int i = 0;
        for (Point point : points) {
            renderer.drawRect(point.x, point.y, 64, 48, 0.6f, 0.6f, 0.8f, 0.6f - 0.6f/points.size()*(points.size()-i++), viewProj);
        }


        // debug rect
        renderer.drawRect(x,y, 64, 48,0.7f, 0.7f, 0.9f, 1f,viewProj);


        // debug circles
        renderer.drawCircle((float) (WIDTH/2f + Math.cos(waveTime*2)*HEIGHT/4f),
                (float) (Math.sin(waveTime*2)*HEIGHT/4f + HEIGHT/2f),
                40, 0f,1f, 0f, viewProj);
        renderer.drawText(testFont, "КРУГ",WIDTH/2f - 16,
                (float) (Math.sin(waveTime*2)*HEIGHT/4f + HEIGHT/2f) + 4, 16f, 0f,1f, 0f, 1f, viewProj);
        renderer.drawCircleOutline(WIDTH/2f,
                (float) (Math.sin(waveTime*2)*HEIGHT/4f + HEIGHT/2f),
                40, 0f,1f, 0f, viewProj);
        renderer.drawCircleOutline((float) (-Math.cos(waveTime*2)*HEIGHT/4f +WIDTH/2f),
                (float) (-Math.sin(waveTime*2)*HEIGHT/4f + HEIGHT/2f),
                40, 0f,1f, 0f, viewProj);

        renderer.drawText(testFont, "КРУЖОК",(float) (-Math.cos(waveTime*2)*HEIGHT/4f +WIDTH/2f) -28,
                (float) (-Math.sin(waveTime*2)*HEIGHT/4f + HEIGHT/2f) + 4, 16f, 0f,1f, 0f, 1f, viewProj);

        renderer.drawCircle((float) (WIDTH/2f - Math.cos(waveTime*2)*HEIGHT/4f),
                HEIGHT/2f,
                40, 0f,1f, 0f, viewProj);

        renderer.drawText(testFont, Float.toString(waveTime), WIDTH - 100, 50, 12f, 1f, 1f ,1f , 1f,  viewProj);
    }

    @Override
    public void dispose() {
        if (testTexture != null) {
            testTexture.dispose();
            testTexture = null;
        }

        System.out.println("Scene disposed");

    }
}
