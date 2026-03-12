package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;

public class Wall {

    public final Rectangle bounds;

    public Wall(float x, float y, float width, float height) {
        bounds = new Rectangle(x, y, width, height);
    }
}
