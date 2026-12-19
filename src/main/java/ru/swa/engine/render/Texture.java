
package ru.swa.engine.render;

import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL30.GL_RGBA8;

public class Texture {

    private final int id;
    private final int width;
    private final int height;

    public Texture(String path) {

        if (glGetString(GL_VERSION) == null) {
            throw new IllegalStateException("OpenGL context is not active!");
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {

            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);

            ByteBuffer image = STBImage.stbi_load(
                    path, w, h, channels, 4
            );

            if (image == null) {
                throw new RuntimeException(
                        "Failed to load texture: " + path + "\n"
                                + STBImage.stbi_failure_reason()
                );
            }

            try {
                width = w.get(0);
                height = h.get(0);

                if (width <= 0 || height <= 0) {
                    throw new RuntimeException("Invalid texture dimensions!");
                }

                id = glGenTextures();

                glBindTexture(GL_TEXTURE_2D, id);

                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);

                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
                glPixelStorei(GL_UNPACK_ALIGNMENT, 1);

                glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, image);

                glBindTexture(GL_TEXTURE_2D, 0);

            } finally {
                STBImage.stbi_image_free(image);
            }
        }
    }

    public void bind(int slot) {
        glActiveTexture(GL_TEXTURE0 + slot);
        glBindTexture(GL_TEXTURE_2D, id);
    }

    public void unbind() {
        glBindTexture(GL_TEXTURE_2D, 0);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void dispose() {
        glDeleteTextures(id);
    }
}
