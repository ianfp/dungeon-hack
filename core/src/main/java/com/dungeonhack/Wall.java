package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;

public class Wall {

    public static final float SIZE = 1f;  // 1 meter
    public final Rectangle bounds;

    public Wall(float x, float y) {
        bounds = new Rectangle(x, y, SIZE, SIZE);
    }
}
