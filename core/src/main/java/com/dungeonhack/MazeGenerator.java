package com.dungeonhack;

import java.util.List;

public interface MazeGenerator {
    List<Wall> generate();
    float getPlayerStartX();
    float getPlayerStartY();
}
