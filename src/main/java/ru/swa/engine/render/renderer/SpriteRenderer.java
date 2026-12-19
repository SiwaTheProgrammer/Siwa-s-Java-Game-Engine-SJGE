package ru.swa.engine.render.renderer;

import org.joml.Matrix4f;
import ru.swa.engine.render.Shader;
import ru.swa.engine.render.ShaderLoader;
import ru.swa.engine.render.Texture;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;


class SpriteRenderer {
    private final int vao;
    private final int vbo;
    private final Shader shader;

    private static final float[] VERTICES = {
            // x, y, u, v

            // First triangle
            0f, 0f, 0f, 0f,
            1f, 0f, 1f, 0f,
            1f, 1f, 1f, 1f,

            // Second triangle
            0f, 0f, 0f, 0f,
            1f, 1f, 1f, 1f,
            0f, 1f, 0f, 1f
    };

    // Reused objects
    private final Matrix4f modelMatrix = new Matrix4f();

    SpriteRenderer() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, VERTICES, GL_STATIC_DRAW);

        // location 0: vec2 aPos
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(
                0, 2, GL_FLOAT, false,
                4 * Float.BYTES, 0
        );

        // location 1: vec2 aTexCoord
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(
                1, 2, GL_FLOAT, false,
                4 * Float.BYTES, 2L * Float.BYTES
        );

        glBindVertexArray(0);

        String vert = ShaderLoader.load("shaders/sprite.vert");
        String frag = ShaderLoader.load("shaders/sprite.frag");

        shader = new Shader(vert, frag);
    }

    /**
     * Draws filled rectangle
     *
     * @param x, y       — bottom left edge
     * @param width, height — size
     * @param rotation   — rotation angle (degree)
     * @param r, g, b, a — color (0..1), a — alpha
     * @param viewProj   — matrix view-projection of camera
     */
    void drawSprite(Texture texture,
                    float x, float y, float width, float height,
                    float rotation,
                    float r, float g, float b, float a,
                    Matrix4f viewProj) {
        if (texture == null || width <= 0 || height <= 0) {
            return;
        }

        modelMatrix.identity()
                .translate(x,y,0)
                .rotateZ((float) Math.toRadians(rotation))
                .scale(width,height,1);

        shader.bind();


        shader.setUniform("uViewProj", viewProj);
        shader.setUniform("uModel", modelMatrix);
        shader.setUniform("uColor", r, g, b, a);
        shader.setUniform("uTexture", 0);

        texture.bind(0);

        glBindVertexArray(vao);
        glDrawArrays(GL_TRIANGLES, 0, 6);
        glBindVertexArray(0);

        texture.unbind();

        shader.unbind();
    }
    void dispose() {
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        shader.dispose();
    }
}
