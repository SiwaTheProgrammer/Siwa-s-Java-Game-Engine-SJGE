package ru.swa.engine.render.renderer;

import org.joml.Matrix4f;
import ru.swa.engine.render.Shader;
import ru.swa.engine.render.ShaderLoader;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.glDeleteBuffers;
import static org.lwjgl.opengl.GL15.glGenBuffers;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.*;

class LineRenderer {

    private final int vao;
    private final int vbo;
    private final Shader shader;

    // 2 vertices: start -> end
    // (0,0) -> (1,1)
    private static final float[] LINE_VERTICES = {
            0f, 0f,
            1f, 1f,
    };

    // Reused objects
    private final Matrix4f modelMatrix = new Matrix4f();

    LineRenderer() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, LINE_VERTICES, GL_STATIC_DRAW);

        // location 0: vec2 aPos
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

        glBindVertexArray(0);

        String vert = ShaderLoader.load("shaders/basic.vert");
        String frag = ShaderLoader.load("shaders/basic.frag");

        shader = new Shader(vert, frag);
    }

    /**
     * Draws filled rectangle
     *
     * @param x1, y1       — start pos
     * @param x2, y2       — end pos
     * @param r, g, b, a — color (0..1), a — alpha
     * @param viewProj   — matrix view-projection of camera
     */
    void drawLine(float x1, float y1, float x2, float y2,
                  float r, float g, float b, float a,
                  Matrix4f viewProj) {

        float dx = x2 - x1;
        float dy = y2 - y1;

        float length = (float) Math.sqrt(dx*dx + dy*dy);

        if (length == 0) { return; }

        float angle = (float) Math.atan2(dy,dx);

        modelMatrix.identity()
                .translate(x1, y1, 0)
                .rotateZ(angle)
                .scale(length, 1f, 1f);

        shader.bind();
        shader.setUniform("uViewProj", viewProj);
        shader.setUniform("uModel", modelMatrix);
        shader.setUniform("uColor", r, g, b, a);

        glBindVertexArray(vao);
        glDrawArrays(GL_LINES, 0, 2);
        glBindVertexArray(0);

        shader.unbind();
    }
    void dispose() {
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        shader.dispose();
    }
}
