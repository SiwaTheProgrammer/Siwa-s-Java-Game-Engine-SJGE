package ru.swa.engine.core;

@SuppressWarnings("unused")
public class Time {

    private static long startTime = System.nanoTime();
    private static long lastFrameTime = startTime;
    private static double deltaTime = 0.0;
    private static double elapsedTime = 0.0;
    private static long frameCount = 0;

    private Time() {}

    public static void update() {
        long now = System.nanoTime();
        deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
        lastFrameTime = now;
        elapsedTime += deltaTime;
        frameCount++;
    }

    public static double getDeltaTime() { return deltaTime; }
    public static double getElapsedTime() { return elapsedTime; }
    public static long getFrameCount() { return frameCount; }
    public static double getFPS() {
        return deltaTime > 0 ? 1.0 / deltaTime : 0.0;
    }

    public static void reset() {
        startTime = lastFrameTime = System.nanoTime();
        deltaTime = 0;
        elapsedTime = 0;
        frameCount = 0;
    }
}
