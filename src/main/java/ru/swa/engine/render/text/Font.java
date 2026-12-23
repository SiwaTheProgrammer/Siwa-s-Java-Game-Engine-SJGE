package ru.swa.engine.render.text;

import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL13.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13.glActiveTexture;
import static org.lwjgl.opengl.GL30.GL_R8;
import static org.lwjgl.stb.STBTruetype.*;

public class Font {

    private static final int ATLAS_WIDTH = 1024;
    private static final int ATLAS_HEIGHT = 1024;

    private final int textureId;
    private final int baseSize;

    private final float scale;
    private final float lineHeight;

    private final Map<Integer, Glyph> glyphs = new HashMap<>();

    private final ByteBuffer fontData;

    public Font(String path, int pixelHeight) {

        if (glGetString(GL_VERSION) == null)
            throw new IllegalStateException("OpenGL context is not active!");
        if (pixelHeight <= 0)
            throw new IllegalArgumentException("Font size must be positive!");

        baseSize = pixelHeight;
        fontData = loadFontData(path);

        ByteBuffer atlas = BufferUtils.createByteBuffer(ATLAS_WIDTH*ATLAS_HEIGHT);

        int atlasX = 1;
        int atlasY = 1;
        int rowHeight = 0;

        try (MemoryStack stack = MemoryStack.stackPush()){
            STBTTFontinfo info = STBTTFontinfo.malloc();

            try {
                if (!stbtt_InitFont(info, fontData))
                    throw new RuntimeException("failed to initialize font: " + path);

                scale = stbtt_ScaleForPixelHeight(info, pixelHeight);

                IntBuffer ascent = stack.mallocInt(1);
                IntBuffer descent = stack.mallocInt(1);
                IntBuffer lineGap = stack.mallocInt(1);

                stbtt_GetFontVMetrics(info,ascent,descent,lineGap);

                lineHeight = (ascent.get(0) - descent.get(0) + lineGap.get(0) * scale);

                IntBuffer w = stack.mallocInt(1);
                IntBuffer h = stack.mallocInt(1);
                IntBuffer xoff = stack.mallocInt(1);
                IntBuffer yoff = stack.mallocInt(1);

                IntBuffer advance   = stack.mallocInt(1);
                IntBuffer bearing   = stack.mallocInt(1);

                // ASCII
                for (int c = 32; c <= 126; c++) {
                    int[] result = bakeGlyph(
                            info, atlas, c,
                            atlasX, atlasY, rowHeight,
                            w, h, xoff, yoff,
                            advance, bearing
                    );

                    atlasX = result[0];
                    atlasY = result[1];
                    rowHeight = result[2];
                }

                // Cyrillic
                for (int c = 0x0400; c <= 0x04FF; c++) {
                    int[] result = bakeGlyph(
                            info, atlas, c,
                            atlasX, atlasY, rowHeight,
                            w, h, xoff, yoff,
                            advance, bearing
                    );

                    atlasX = result[0];
                    atlasY = result[1];
                    rowHeight = result[2];
                }
            } finally {
                info.free();
            }
        }

        // upload font atlas to OpenGL

        textureId = glGenTextures();

        glBindTexture(GL_TEXTURE_2D, textureId);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 1);

        glTexImage2D(GL_TEXTURE_2D, 0, GL_R8, ATLAS_WIDTH, ATLAS_HEIGHT, 0, GL_RED, GL_UNSIGNED_BYTE, atlas);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        glPixelStorei(GL_UNPACK_ALIGNMENT, 4);

        glBindTexture(GL_TEXTURE_2D, 0);
    }

    private int[] bakeGlyph(
            STBTTFontinfo info,
            ByteBuffer atlas,
            int codepoint,
            int atlasX, int atlasY, int rowHeight,
            IntBuffer w, IntBuffer h, IntBuffer xoff, IntBuffer yoff,
            IntBuffer advance, IntBuffer bearing
    ) {
        if (stbtt_FindGlyphIndex(info,codepoint) == 0) {
            return new int[]{atlasX, atlasY, rowHeight};
        }

        w.put(0,0);
        h.put(0,0);
        xoff.put(0,0);
        yoff.put(0,0);

        ByteBuffer bitmap = stbtt_GetCodepointBitmap(
                info, scale, scale, codepoint,
                w, h, xoff, yoff
        );

        int glyphWidth = w.get(0);
        int glyphHeight = h.get(0);

        stbtt_GetCodepointHMetrics(info, codepoint, advance, bearing);

        // Move to next atlas row if necessary
        if (glyphWidth > 0 && glyphHeight > 0) {
            if (atlasX + glyphWidth + 1 > ATLAS_WIDTH) {
                atlasX = 1;
                atlasY += rowHeight + 1;
                rowHeight = 0;
            }

            if (atlasY + glyphHeight + 1>  ATLAS_HEIGHT) {
                throw new RuntimeException("Font atlas is full!");
            }

            // copy glyph bitmap into atlas

            if (bitmap != null) {
                for (int row = 0; row < glyphHeight; row++) {
                    for (int col = 0; col < glyphWidth; col++) {

                        byte value = bitmap.get(row * glyphWidth + col);
                        atlas.put((atlasY + row) * ATLAS_WIDTH + atlasX + col, value);
                    }
                }

                stbtt_FreeBitmap(bitmap);
            }

            rowHeight = Math.max(rowHeight, glyphHeight);
        }

        float u0 = (float) atlasX / ATLAS_WIDTH;
        float v0 = (float) atlasY / ATLAS_HEIGHT;

        float u1 = (float) (atlasX + glyphWidth) / ATLAS_WIDTH;
        float v1 = (float) (atlasY + glyphHeight) / ATLAS_HEIGHT;

        Glyph glyph = new Glyph(
                u0, v0, u1, v1,
                glyphWidth, glyphHeight,
                xoff.get(0), yoff.get(0),
                advance.get(0) * scale
        );

        glyphs.put(codepoint, glyph);

        if (glyphWidth > 0 && glyphHeight > 0) {
            atlasX += glyphWidth + 1;
        }
        return new int[]{atlasX, atlasY, rowHeight};
    }

    private ByteBuffer loadFontData(String path) {

        try {

            byte[] bytes;

            InputStream resource = Font.class.getClassLoader().getResourceAsStream(path);

            if (resource != null) {
                try (resource) {
                    bytes = resource.readAllBytes();
                }
            } else {
                bytes = Files.readAllBytes(Path.of(path));
            }

            ByteBuffer buffer = BufferUtils.createByteBuffer(bytes.length);

            buffer.put(bytes);
            buffer.flip();

            return buffer;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load font: " + path, e
            );
        }
    }

    public Glyph getGlyph(int codepoint) {
        return glyphs.get(codepoint);
    }

    public float getKerning(int first, int second) {
        // Kerning will be added in the next iteration.
        return 0f;
    }

    public float getLineHeight() {
        return lineHeight;
    }

    public int getBaseSize() {
        return baseSize;
    }

    public int getTextureId() {
        return textureId;
    }

    public void bind() {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureId);
    }

    public void dispose() {
        glDeleteTextures(textureId);
    }
}
