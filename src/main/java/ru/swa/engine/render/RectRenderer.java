package ru.swa.engine.render;

import org.joml.Matrix4f;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class RectRenderer {

    private final int vao;
    private final int vbo;
    private final Shader shader;

    // UNIT QUAD: 2 triangles, 6 vertexes * 2 float = 12 float
    // (0,0) → (1,0) → (1,1) → (0,0) → (1,1) → (0,1)
    private static final float[] QUAD_VERTICES = {
            0f, 0f,
            1f, 0f,
            1f, 1f,
            0f, 0f,
            1f, 1f,
            0f, 1f,
    };

    // Reused objects
    private final Matrix4f modelMatrix = new Matrix4f();

    public RectRenderer() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, QUAD_VERTICES, GL_STATIC_DRAW);

        // location 0: vec2 aPos
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

        glBindVertexArray(0);

        String vert = ShaderLoader.load("shaders/rect.vert");
        String frag = ShaderLoader.load("shaders/rect.frag");

        shader = new Shader(vert, frag);
    }

    /**
     * Draws filled rectangle
     *
     * @param x, y       — bottom left edge
     * @param w, h       — size
     * @param r, g, b, a — color (0..1), a — alpha
     * @param viewProj   — matrix view-projection of camera
     */
    public void drawRect(float x, float y, float w, float h,
                         float rot,
                         float r, float g, float b, float a,
                         Matrix4f viewProj) {

        modelMatrix.identity()
                .translate(x, y, 0)
                .rotateZ((float) Math.toRadians(rot))
                .scale(w, h, 1);

        shader.bind();
        shader.setUniform("uViewProj", viewProj);
        shader.setUniform("uModel", modelMatrix);
        shader.setUniform("uColor", r, g, b, a);

        glBindVertexArray(vao);
        glDrawArrays(GL_TRIANGLES, 0, 6);
        glBindVertexArray(0);

        shader.unbind();
    }

    public void dispose() {
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        shader.dispose();
    }
}