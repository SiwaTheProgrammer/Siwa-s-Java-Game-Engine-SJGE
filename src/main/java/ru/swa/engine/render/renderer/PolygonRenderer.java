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
import static org.lwjgl.opengl.GL30.glBindVertexArray;

class PolygonRenderer {
    private final int vao;
    private final int vbo;
    private final Shader shader;

    // Reused objects
    private final Matrix4f modelMatrix = new Matrix4f();

    PolygonRenderer() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        String vert = ShaderLoader.load("shaders/basic.vert");
        String frag = ShaderLoader.load("shaders/basic.frag");

        shader = new Shader(vert, frag);
    }

    void drawPolygon(float[] vertices,
                     float x, float y, float w, float h,
                     float angle,
                     float r, float g, float b, float a,
                     boolean filled,
                     Matrix4f viewProj) {
        if (vertices == null || vertices.length < 6 || vertices.length % 2 != 0
                || (w == 0 && h == 0)) {
            return;
        }

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_DYNAMIC_DRAW);

        // location 0: vec2 aPos
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

        glBindVertexArray(0);

        modelMatrix.identity()
                .translate(x, y, 0)
                .rotateZ((float) Math.toRadians(angle))
                .scale(w, h, 1);

        shader.bind();
        shader.setUniform("uViewProj", viewProj);
        shader.setUniform("uModel", modelMatrix);
        shader.setUniform("uColor", r, g, b, a);

        glBindVertexArray(vao);
        if (filled) {
            glDrawArrays(GL_TRIANGLES, 0, vertices.length / 2);
        } else {
            glDrawArrays(GL_LINE_LOOP, 0, vertices.length / 2);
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
