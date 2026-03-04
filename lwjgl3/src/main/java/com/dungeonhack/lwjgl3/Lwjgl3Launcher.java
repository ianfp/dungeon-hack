package com.dungeonhack.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.dungeonhack.DungeonHack;

public class Lwjgl3Launcher {

    public static void main(String[] args) {
        new Lwjgl3Application(new DungeonHack(), getConfig());
    }

    private static Lwjgl3ApplicationConfiguration getConfig() {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Dungeon Hack");
        config.useVsync(true);
        config.setForegroundFPS(60);
        config.setWindowedMode(800, 600);
        return config;
    }
}
