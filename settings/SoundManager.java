package com.example.echotune.settings;

import jplay.Sound;

public class SoundManager {

    private static Sound currentSound;
    private static String currentPath;

    public static void play(String path) {
        stop();
        currentSound = new Sound(path);
        currentPath = path;
        currentSound.play();
    }

    public static void stop() {
        if (currentSound != null) {
            currentSound.stop();
            currentSound = null;
            currentPath = null;
        }
    }

    public static boolean isPlaying() {
        return currentSound != null && currentSound.isExecuting();
    }

    public static String getCurrentPath() {
        return currentPath;
    }

}