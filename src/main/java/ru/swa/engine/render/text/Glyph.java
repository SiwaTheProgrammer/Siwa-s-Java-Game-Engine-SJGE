package ru.swa.engine.render.text;

public record Glyph(
        float u0, float v0,
        float u1, float v1,
        float width, float height,
        float xOffset, float yOffset,
        float xAdvance
) {}
