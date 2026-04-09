package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;
import java.util.List;

public interface MazeGenerator {
    List<Wall> generate();
    float getPlayerStartX();
    float getPlayerStartY();
    Rectangle getExitRect();
}
