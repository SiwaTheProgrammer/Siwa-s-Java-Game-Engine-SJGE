package ru.swa.engine.render.renderer;

import org.joml.Matrix4f;
import ru.swa.engine.render.Shader;
import ru.swa.engine.render.ShaderLoader;

import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.*;

class CircleRenderer {

    private final int vao;
    private final int vbo;
    private final Shader shader;

    // Number of circle segments
    private static final int SEGMENTS = 64;

    // Reused objects
    private final Matrix4f modelMatrix = new Matrix4f();

    CircleRenderer() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        float[] vertices = createCircleVertices();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        // location 0: vec2 aPos
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

        glBindVertexArray(0);

        String vert = ShaderLoader.load("shaders/basic.vert");
        String frag = ShaderLoader.load("shaders/basic.frag");

        shader = new Shader(vert, frag);
    }

    private float[] createCircleVertices() {

        float[] vertices = new float[(SEGMENTS + 2) * 2];

        // Center
        vertices[0] = 0f;
        vertices[1] = 0f;

        // Circumference
        for (int i = 0; i <= SEGMENTS; i++) {

            float angle = (float) (
                    2.0 * Math.PI * i / SEGMENTS
            );

            float x = (float) Math.cos(angle);
            float y = (float) Math.sin(angle);

            int index = (i + 1) * 2;

            vertices[index] = x;
            vertices[index + 1] = y;
        }

        return vertices;
    }


    /**
     * Draws filled circle
     *
     * @param x, y       — center
     * @param radius     — circle radius
     * @param filled     — is circle filled
     * @param r, g, b, a — color (0..1), a — alpha
     * @param viewProj   — matrix view-projection of camera
     */
    void drawCircle(float x, float y,
                    float radius,
                    boolean filled,
                    float r, float g, float b, float a,
                    Matrix4f viewProj) {
        if (radius <= 0f) {
            return;
        }

        modelMatrix.identity()
                .translate(x, y, 0)
                .scale(radius, radius, 1);

        // Set uniforms
        shader.bind();

        shader.setUniform("uViewProj", viewProj);
        shader.setUniform("uModel", modelMatrix);
        shader.setUniform("uColor", r, g, b, a);

        glBindVertexArray(vao);
        if (filled) {
            glDrawArrays(GL_TRIANGLE_FAN, 0, SEGMENTS + 2);
        } else {
            glDrawArrays(GL_LINE_LOOP,1, SEGMENTS + 1);
        }

        glBindVertexArray(0);

        shader.unbind();

    }

    void dispose() {
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        shader.dispose();
    }
}
