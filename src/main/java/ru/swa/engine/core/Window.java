package ru.swa.engine.core;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

public class Window {

    private long handle;
    private int width, height;

    public Window(int width, int height, String title) {
        this.width = width;
        this.height = height;

        if (!glfwInit()) throw new IllegalStateException("GLFW init failed");

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE,GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_VISIBLE,GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE,GLFW_TRUE);

        handle = glfwCreateWindow(width,height, title,0, 0);
        if (handle == 0) throw new IllegalStateException("Window creation failed");

        glfwMakeContextCurrent(handle);
        glfwSwapInterval(1); // VSync
        glfwShowWindow(handle);

        GL.createCapabilities();
    }

    public void pollEvents() { glfwPollEvents(); }
    public boolean shouldClose() { return glfwWindowShouldClose(handle); }
    public void swapBuffers() { glfwSwapBuffers(handle); }
    public void cleanup()      { glfwDestroyWindow(handle); glfwTerminate(); }
    public long getHandle() { return handle; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
