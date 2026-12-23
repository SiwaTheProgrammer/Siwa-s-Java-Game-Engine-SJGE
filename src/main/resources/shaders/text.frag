#version 330 core

in vec2 vTexCoord;

out vec4 FragColor;

uniform sampler2D uFontAtlas;
uniform vec4 uColor;

void main() {
    float alpha = texture(uFontAtlas, vTexCoord).r;

    FragColor = vec4(
            uColor.rgb,
            uColor.a * alpha
    );
}
