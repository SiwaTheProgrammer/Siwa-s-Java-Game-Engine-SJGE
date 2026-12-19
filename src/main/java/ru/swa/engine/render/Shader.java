package ru.swa.engine.render;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL20.*;

public class Shader {

    private final int program;
    private final FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);

    public Shader(String vertSource, String fragSource) {
        int vert = compile(GL_VERTEX_SHADER, vertSource);
        int frag = compile(GL_FRAGMENT_SHADER, fragSource);

        program = glCreateProgram();
        glAttachShader(program, vert);
        glAttachShader(program,frag);
        glLinkProgram(program);

        if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
            throw new RuntimeException("Shader link failed: " + glGetProgramInfoLog(program));
        }

        glDeleteShader(vert);
        glDeleteShader(frag);
    }

    private int compile(int type, String source) {
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);

        if (glGetShaderi(shader,GL_COMPILE_STATUS) == GL_FALSE) {
            throw new RuntimeException("Shader compile failed: " + glGetShaderInfoLog(shader));
        }
        return shader;
    }

    public void bind() { glUseProgram(program); }
    public void unbind() { glUseProgram(0); }

    public void setUniform(String name, Matrix4f value) {
        int loc = glGetUniformLocation(program, name);
        value.get(matrixBuffer);
        glUniformMatrix4fv(loc, false, matrixBuffer);
    }

    public void setUniform(String name, float r, float g, float b, float a) {
        int loc = glGetUniformLocation(program, name);
        glUniform4f(loc, r, g, b, a);
    }

    public void setUniform(String name, int value) {
        int location = glGetUniformLocation(program, name);
        glUniform1i(location, value);
    }

    public void dispose() {
        glDeleteProgram(program);
    }
}
