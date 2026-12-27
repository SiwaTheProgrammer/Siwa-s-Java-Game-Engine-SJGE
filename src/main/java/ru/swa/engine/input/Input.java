package ru.swa.engine.input;

import org.lwjgl.glfw.*;

import java.util.Arrays;

import static org.lwjgl.glfw.GLFW.*;

@SuppressWarnings("unused")
public class Input {
    private final long window;
    private static Input instance;

    // Keyboard
    private final boolean[] keysDown = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] keysPressed = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] keysReleased = new boolean[GLFW_KEY_LAST + 1];

    // Mouse buttons
    private final boolean[] mouseDown = new boolean[GLFW_MOUSE_BUTTON_LAST + 1];
    private final boolean[] mousePressed = new boolean[GLFW_MOUSE_BUTTON_LAST + 1];
    private final boolean[] mouseReleased = new boolean[GLFW_MOUSE_BUTTON_LAST + 1];

    // Mouse position
    private double mouseX;
    private double mouseY;

    // Scroll
    private double scrollX;
    private double scrollY;

    // Text Input
    private final StringBuilder typedText = new StringBuilder();

    // GLFW callbacks
    private final GLFWKeyCallback keyCallback;
    private final GLFWMouseButtonCallback mouseButtonCallback;
    private final GLFWCursorPosCallback cursorPosCallback;
    private final GLFWScrollCallback scrollCallback;
    private final GLFWCharCallback charCallback;
    private final GLFWWindowFocusCallback focusCallback;

    private Input(long window) {
        this.window = window;

        keyCallback = GLFWKeyCallback.create(
                (windowHandle, key, scancode, action, mods) -> {
                    if (!validKey(key)) return;

                    if (action == GLFW_PRESS) {
                        if (!keysDown[key]) {
                            keysPressed[key] = true;
                        }
                        keysDown[key] = true;
                    }
                    if (action == GLFW_RELEASE) {
                        if (keysDown[key]) {
                            keysReleased[key] = true;
                        }
                        keysDown[key] = false;
                    }
                }
        );
        mouseButtonCallback = GLFWMouseButtonCallback.create(
                (windowHandle, button, action, mods) -> {
                    if (!validMouseButton(button)) return;

                    if (action == GLFW_PRESS) {
                        if (!mouseDown[button]) {
                            mousePressed[button] = true;
                        }
                        mouseDown[button] = true;
                    }

                    if (action == GLFW_RELEASE) {
                        if (mouseDown[button]) {
                            mouseReleased[button] = true;
                        }
                        mouseDown[button] = false;
                    }
                }
        );

        cursorPosCallback = GLFWCursorPosCallback.create(
                (windowHandle, x, y) -> {
                    mouseX = x;
                    mouseY = y;
                }
        );

        scrollCallback = GLFWScrollCallback.create(
                (windowHandle, xOffset, yOffset) -> {
                    scrollX += xOffset;
                    scrollY += yOffset;
                }
        );

        charCallback = GLFWCharCallback.create(
                (windowHandle, codepoint) -> typedText.appendCodePoint(codepoint)
        );

        focusCallback = GLFWWindowFocusCallback.create(
                (windowHandle, focused) -> {
                    if (!focused) {
                        releaseAllKeys();
                        releaseAllMouseButtons();
                    }
                }
        );

        glfwSetKeyCallback(window, keyCallback);
        glfwSetMouseButtonCallback(window, mouseButtonCallback);
        glfwSetCursorPosCallback(window, cursorPosCallback);
        glfwSetScrollCallback(window, scrollCallback);
        glfwSetCharCallback(window, charCallback);
        glfwSetWindowFocusCallback(window, focusCallback);
    }

    public static void init(long window) {
        if (instance != null) {
            throw new IllegalStateException("Input already initialized!");
        }

        instance = new Input(window);
    }

    private static Input getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Input is not initialized!");
        }

        return instance;
    }

    public static void beginFrame() {
        instance.beginFrameInternal();
    }


    private void beginFrameInternal() {
        Arrays.fill(keysPressed,false);
        Arrays.fill(keysReleased,false);

        Arrays.fill(mousePressed,false);
        Arrays.fill(mouseReleased,false);

        scrollX = 0;
        scrollY = 0;

        typedText.setLength(0);
    }

    // Keyboard

    public static boolean isKeyDown(int key) {
        return instance.isKeyDownInternal(key);
    }

    public static boolean isKeyPressed(int key) {
        return instance.isKeyPressedInternal(key);
    }

    public static boolean isKeyReleased(int key) {
        return instance.isKeyReleasedInternal(key);
    }

    private boolean isKeyDownInternal(int key) {
        return keysDown[key];
    }

    private boolean isKeyPressedInternal(int key) {
        return keysPressed[key];
    }

    private boolean isKeyReleasedInternal(int key) {
        return keysReleased[key];
    }

    // Mouse buttons
    public static boolean isMouseDown(int button) {
        return instance.isMouseDownInternal(button);
    }
    public static boolean isMousePressed(int button) {
        return instance.isMousePressedInternal(button);
    }
    public static boolean isMouseReleased(int button) {
        return instance.isMouseReleasedInternal(button);
    }

    private boolean isMouseDownInternal(int button) {
        return validMouseButton(button) && mouseDown[button];
    }

    private boolean isMousePressedInternal(int button) {
        return validMouseButton(button) && mousePressed[button];
    }

    private boolean isMouseReleasedInternal(int button) {
        return validMouseButton(button) && mouseReleased[button];
    }

    // Mouse position

    public static double getMouseX() {
        return instance.mouseX;
    }

    public static double getMouseY() {
        return instance.mouseY;
    }

    // Scroll

    public static double getScrollX() {
        return instance.scrollX;
    }

    public static double getScrollY() {
        return instance.scrollY;
    }

    // Text input

    public static String getTypedText() {
        return instance.typedText.toString();
    }

    private boolean validKey(int key) {
        return key >= 0 && key < keysDown.length;
    }

    private boolean validMouseButton(int button) {
        return button >= 0 && button < mouseDown.length;
    }

    private void releaseAllKeys() {
        for (int i = 0; i < keysDown.length; i++) {
            if (keysDown[i]) {
                keysReleased[i] = true;
            }
            keysDown[i] = false;
        }
    }

    private void releaseAllMouseButtons() {
        for (int i = 0; i < mouseDown.length; i++) {
            if (mouseDown[i]) {
                mouseReleased[i] = true;
            }
            mouseDown[i] = false;
        }
    }

    public void dispose() {
        glfwSetKeyCallback(window, null);
        glfwSetMouseButtonCallback(window, null);
        glfwSetCursorPosCallback(window, null);
        glfwSetScrollCallback(window, null);
        glfwSetCharCallback(window, null);
        glfwSetWindowFocusCallback(window, null);

        keyCallback.free();
        mouseButtonCallback.free();
        cursorPosCallback.free();
        scrollCallback.free();
        charCallback.free();
        focusCallback.free();
    }

}
