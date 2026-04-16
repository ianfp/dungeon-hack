package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;

public class Wall {

    private final Rectangle bounds;

    public Wall(float x, float y, float width, float height) {
        bounds = new Rectangle(x, y, width, height);
    }

    public boolean overlaps(Rectangle other) {
        return bounds.overlaps(other);
    }

    public float x()      { return bounds.x; }
    public float y()      { return bounds.y; }
    public float width()  { return bounds.width; }
    public float height() { return bounds.height; }
}
