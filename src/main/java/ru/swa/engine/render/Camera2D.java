package ru.swa.engine.render;

import org.joml.Matrix4f;

public class Camera2D {

    private final Matrix4f viewProj = new Matrix4f();
    private final Matrix4f view     = new Matrix4f();
    private final Matrix4f projection = new Matrix4f();

    private float x = 0, y = 0;
    private float zoom = 1f;
    private float rotation = 0f;

    private int viewportWidth, viewportHeight;
    private boolean dirty = true;

    public Camera2D(int viewportWidth, int viewportHeight) {
        this.viewportWidth  = viewportWidth;
        this.viewportHeight = viewportHeight;
        updateProjection();
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        dirty = true;
    }

    public void setZoom(float zoom) {
        this.zoom = zoom;
        dirty = true;
    }

    public void setRotation(float radians) {
        this.rotation = radians;
        dirty = true;
    }

    public void resize(int width, int height) {
        this.viewportWidth  = width;
        this.viewportHeight = height;
        updateProjection();
        dirty = true;
    }

    private void updateProjection() {
        // Orthographic projection: world in pixels, center of the screen = (0, 0)
        float halfW = viewportWidth  / 2f;
        float halfH = viewportHeight / 2f;
        projection.identity().ortho(-halfW, halfW, -halfH, halfH, -1f, 1f);
    }

    private void updateViewProj() {
        view.identity()
                .translate(-x, -y, 0)
                .scale(zoom, zoom, 1)
                .rotate(-rotation, 0, 0, 1);

        viewProj.set(projection).mul(view);
        dirty = false;
    }

    /**
     * Returns the view-projection matrix.
     * Recalculated only if the camera has changed (dirty flag).
     */
    public Matrix4f getViewProjection() {
        if (dirty) {
            updateViewProj();
        }
        return viewProj;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getZoom() { return zoom; }
}