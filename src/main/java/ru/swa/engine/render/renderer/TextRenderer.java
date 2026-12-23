package ru.swa.engine.render.renderer;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import ru.swa.engine.render.Shader;
import ru.swa.engine.render.ShaderLoader;
import ru.swa.engine.render.text.Font;
import ru.swa.engine.render.text.Glyph;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

class TextRenderer {
    private final int vao;
    private final int vbo;
    private final Shader shader;

    // x, y, u, v
    private FloatBuffer vertices;

    private static final int FLOATS_PER_VERTEX = 4;
    private static final int VERTICES_PER_GLYPH = 6;

    private static final int INITIAL_CAPACITY = 256;

    TextRenderer() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        vertices = BufferUtils.createFloatBuffer(INITIAL_CAPACITY * VERTICES_PER_GLYPH * FLOATS_PER_VERTEX);

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, (long) vertices.capacity() * Float.BYTES, GL_STATIC_DRAW);

        // location 0: vec2 aPos
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 4 * Float.BYTES, 0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 4 * Float.BYTES, 2L * Float.BYTES);


        // Texture coordinates
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(
                1,
                2,
                GL_FLOAT,
                false,
                FLOATS_PER_VERTEX * Float.BYTES,
                2L * Float.BYTES
        );

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);

        String vert = ShaderLoader.load("shaders/text.vert");
        String frag = ShaderLoader.load("shaders/text.frag");

        shader = new Shader(vert, frag);
    }

    void drawText(
            Font font,
            String text,
            float x, float baselineY,
            float size,
            float r, float g, float b, float a,
            Matrix4f viewProj
    ) {
        if (font == null || text == null || text.isEmpty()) {
            return;
        }

        int[] codepoints = text.codePoints().toArray();

        ensureCapacity(codepoints.length);

        vertices.clear();

        float scale = size / font.getBaseSize();

        float cursorX = x;
        float cursorY = baselineY;

        int previousCodepoint = -1;
        int glyphCount = 0;

        for (int codepoint: codepoints) {
            // new line
            if (codepoint == '\n') {
                cursorX = x;
                cursorY -= font.getLineHeight() * scale;
                previousCodepoint = -1;
                continue;
            }
            Glyph glyph = font.getGlyph(codepoint);

            // Fallback to '?'
            if (glyph == null) {
                glyph = font.getGlyph('?');

                if (glyph == null)
                    continue;

                codepoint = '?';
            }

            // kerning
            if (previousCodepoint != -1) {
                cursorX += font.getKerning(previousCodepoint, codepoint) * scale;
            }

            float xpos = cursorX + glyph.xOffset() * scale;

            // Y-axis points down
            float top = cursorY + glyph.yOffset() * scale;

            float w = glyph.width() * scale;
            float h = glyph.height() * scale;

            float x0 = xpos;
            float y0 = top;

            float x1 = xpos + w;
            float y1 = top + h;

            // Skip geometry for spaces and empty glyphs
            if (w > 0 && h > 0) {

                float u0 = glyph.u0();
                float v0 = glyph.v0();

                float u1 = glyph.u1();
                float v1 = glyph.v1();

                // first triangle
                putVertex(x0, y0, u0, v0);
                putVertex(x1, y0, u1, v0);
                putVertex(x1, y1, u1, v1);

                // second triangle
                putVertex(x0, y0, u0, v0);
                putVertex(x1, y1, u1, v1);
                putVertex(x0, y1, u0, v1);
                glyphCount++;
            }

            cursorX += glyph.xAdvance() * scale;
            previousCodepoint = codepoint;
        }
        if (glyphCount == 0) {
            return;
        }

        vertices.flip();

        // upload all characters at once
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        glBufferData(GL_ARRAY_BUFFER, vertices, GL_DYNAMIC_DRAW);

        // alpha blending
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        shader.bind();

        shader.setUniform("uViewProj", viewProj);
        shader.setUniform("uColor", r, g, b, a);
        shader.setUniform("uFontAtlas", 0);

        glActiveTexture(GL_TEXTURE0);
        font.bind();

        glBindVertexArray(vao);

        glDrawArrays(
                GL_TRIANGLES,
                0,
                glyphCount * VERTICES_PER_GLYPH
        );

        glBindVertexArray(0);

        glBindTexture(GL_TEXTURE_2D, 0);

        shader.unbind();
    }

    private void putVertex(
            float x, float y,
            float u, float v
    ) {
        vertices.put(x); vertices.put(y);
        vertices.put(u); vertices.put(v);
    }

    private void ensureCapacity(int characterCount) {

        int required = characterCount
                * VERTICES_PER_GLYPH
                * FLOATS_PER_VERTEX;

        if (vertices.capacity() >= required) {
            return;
        }

        int newCapacity = Math.max(
                required,
                vertices.capacity() * 2
        );

        vertices = BufferUtils.createFloatBuffer(newCapacity);
    }

}
