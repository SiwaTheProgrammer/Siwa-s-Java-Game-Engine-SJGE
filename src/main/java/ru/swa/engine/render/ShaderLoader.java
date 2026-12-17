
package ru.swa.engine.render;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ShaderLoader {

    public static String load(String path) {
        try (InputStream stream =
                     ShaderLoader.class.getClassLoader()
                             .getResourceAsStream(path)) {

            if (stream == null) {
                throw new IllegalArgumentException(
                        "Shader not found: " + path
                );
            }

            return new String(
                    stream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load shader: " + path, e
            );
        }
    }
}
