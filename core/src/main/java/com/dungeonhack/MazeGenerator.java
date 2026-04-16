package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

public interface MazeGenerator {
    List<Wall> generate();
    Vector2 getPlayerStart();
    Rectangle getExitRect();
}
