package ru.swa.engine.render.renderer;

import org.joml.Matrix4f;
import ru.swa.engine.core.Window;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import ru.swa.engine.render.Texture;
import ru.swa.engine.render.text.Font;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.GL_MULTISAMPLE;
import static org.lwjgl.opengl.GL13.glEnable;

@SuppressWarnings("unused")
public class Renderer {

    private final Window window;
    private final GLCapabilities caps;

    // Renderers
    private final LineRenderer lineRenderer;
    private final RectRenderer rectRenderer;
    private final CircleRenderer circleRenderer;
    private final PolygonRenderer polygonRenderer;
    private final SpriteRenderer spriteRenderer;
    private final TextRenderer textRenderer;

    // Clear Color
    private float clearR = 0.1f;
    private float clearG = 0.1f;
    private float clearB = 0.1f;
    private float clearA = 1.0f;

    private boolean blendEnabled = false;

    public Renderer(Window window) {
        this.window = window;
        this.caps = GL.getCapabilities();

        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);

        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        glFrontFace(GL_CW);

        if (caps.OpenGL13) {
            glEnable(GL_MULTISAMPLE);
        }

        resize(window.getWidth(),window.getHeight());

        this.lineRenderer = new LineRenderer();
        this.rectRenderer = new RectRenderer();
        this.circleRenderer = new CircleRenderer();
        this.polygonRenderer = new PolygonRenderer();
        this.spriteRenderer = new SpriteRenderer();
        this.textRenderer = new TextRenderer();
    }

    public void clear() {
        glClearColor(clearR,clearB,clearG,clearA);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    }


    /**
     * Casts when window get resized.
     */
    public void resize(int width, int height) {
        glViewport(0,0, width, height);
    }

    /**
     * Turns on alpha-blending for transparent sprites
     * cast before sprite rendering
     */
    public void enableBlend() {
        if (!blendEnabled) {
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
            blendEnabled = true;
        }
    }

    public void disableBlend() {
        if (blendEnabled) {
            glDisable(GL_BLEND);
            blendEnabled = false;
        }
    }

    // --- clear color setters ---

    public void setClearColor(float r, float g, float b, float a) {
        this.clearR = r;
        this.clearG = g;
        this.clearB = b;
        this.clearA = a;
    }

    public void setClearColor(float r, float g, float b) {
        setClearColor(r, g, b, 1.0f);
    }

    // --- state access ---

    public boolean isBlendEnabled() { return blendEnabled; }
    public Window getWindow()       { return window; }
    public GLCapabilities getCaps() { return caps; }

    // --- draw line ---

    public void drawLine(float x1, float y1, float x2, float y2,
                         float r, float g, float b, float a,
                         Matrix4f viewProj) {
        enableBlend();
        lineRenderer.drawLine(x1,y1,x2,y2,r,g,b,a,viewProj);
    }
    public void drawLine(float x1, float y1, float x2, float y2,
                         float r, float g, float b,
                         Matrix4f viewProj) {
        enableBlend();
        lineRenderer.drawLine(x1,y1,x2,y2,r,g,b,1.0f,viewProj);
    }

    // --- draw rect ---
    public void drawRect(float x, float y, float w, float h,
                         float angle,
                         float r, float g, float b, float a,
                         Matrix4f viewProj) {
        enableBlend();
        rectRenderer.drawRect(x,y,w,h,angle, r,g,b,a,viewProj);
    }

    public void drawRect(float x, float y, float w, float h,
                         float r, float g, float b, float a,
                         Matrix4f viewProj) {
        enableBlend();
        rectRenderer.drawRect(x,y,w,h,0.0f, r,g,b,a,viewProj);
    }

    public void drawRect(float x, float y, float w, float h,
                         float r, float g, float b,
                         Matrix4f viewProj) {
        enableBlend();
        rectRenderer.drawRect(x,y,w,h,0.0f,r,g,b,1.0f,viewProj);
    }

    public void drawRect(float x, float y, float w, float h,
                         int rgb, Matrix4f viewProj) {
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        drawRect(x, y, w, h, r, g, b, 1.0f, viewProj);
    }

    // --- draw circle ---
    public void drawCircle(float x, float y, float radius,
                           float r, float g, float b, float a,
                           Matrix4f viewProj) {
        enableBlend();
        circleRenderer.drawCircle(x,y,radius,true,r,g,b,a,viewProj);
    }
    public void drawCircle(float x, float y, float radius,
                           float r, float g, float b,
                           Matrix4f viewProj) {
        enableBlend();
        circleRenderer.drawCircle(x,y,radius,true,r,g,b,1f,viewProj);
    }
    public void drawCircleOutline(float x, float y, float radius,
                           float r, float g, float b, float a,
                           Matrix4f viewProj) {
        enableBlend();
        circleRenderer.drawCircle(x,y,radius,false,r,g,b,a,viewProj);
    }
    public void drawCircleOutline(float x, float y, float radius,
                                  float r, float g, float b,
                                  Matrix4f viewProj) {
        enableBlend();
        circleRenderer.drawCircle(x,y,radius,false,r,g,b,1f,viewProj);
    }

    // --- polygon draw ---

    public void drawPolygon(float[] vertices,
                            float x, float y, float w, float h,
                            float angle,
                            float r, float g, float b, float a,
                            Matrix4f viewProj) {
        enableBlend();
        polygonRenderer.drawPolygon(vertices, x, y, w, h, angle, r, g, b, a, true, viewProj);
    }
    public void drawPolygonOutline(float[] vertices,
                            float x, float y, float w, float h,
                            float angle,
                            float r, float g, float b, float a,
                            Matrix4f viewProj) {
        enableBlend();
        polygonRenderer.drawPolygon(vertices, x, y, w, h, angle, r, g, b, a, false, viewProj);
    }

    // --- sprite draw ---

    public void drawSprite(Texture texture,
                           float x, float y, float width, float height,
                           float rotation,
                           float r, float g, float b, float a,
                           Matrix4f viewProj) {
        enableBlend();
        spriteRenderer.drawSprite(texture,x,y,width,height,rotation,r,g,b,a,viewProj);
    }


    public void drawSprite(Texture texture,
                           float x, float y, float width, float height,
                           float rotation,
                           Matrix4f viewProj) {
        enableBlend();
        spriteRenderer.drawSprite(texture,x,y,width,height,rotation,1f,1f,1f,1f,viewProj);
    }


    public void drawSprite(Texture texture,
                           float x, float y, float width, float height,
                           float r, float g, float b, float a,
                           Matrix4f viewProj) {
        enableBlend();
        spriteRenderer.drawSprite(texture,x,y,width,height,0,r,g,b,a,viewProj);
    }


    public void drawSprite(Texture texture,
                           float x, float y,
                           float r, float g, float b, float a,
                           Matrix4f viewProj) {
        enableBlend();
        spriteRenderer.drawSprite(texture,x,y,1f,1f,0f,r,g,b,a,viewProj);
    }


    public void drawSprite(Texture texture,
                           float x, float y,
                           Matrix4f viewProj) {
        enableBlend();
        spriteRenderer.drawSprite(texture,x,y,texture.getWidth(),texture.getHeight(),0,1f,1f,1f,1f,viewProj);
    }

    // --- text draw ---

    public void drawText(
            Font font,
            String text,
            float x, float baselineY,
            float size,
            float r, float g, float b, float a,
            Matrix4f viewProj
    ) {
        enableBlend();
        textRenderer.drawText(font, text, x, baselineY, size, r, g, b, a, viewProj);
    }

    public void dispose() {
        lineRenderer.dispose();
        rectRenderer.dispose();
        circleRenderer.dispose();
        polygonRenderer.dispose();
        spriteRenderer.dispose();
    }

}
