#version 330 core

layout(location = 0) in vec2 aPos;

uniform mat4 uModel;
uniform mat4 uViewProj;

void main() {
    gl_Position = uViewProj * uModel * vec4(aPos, 0.0, 1.0);
}