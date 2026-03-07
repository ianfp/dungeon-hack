package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;

public class Wall {

    public static final float SIZE = 48f;
    public final Rectangle bounds;

    public Wall(float x, float y) {
        bounds = new Rectangle(x, y, SIZE, SIZE);
    }
}
