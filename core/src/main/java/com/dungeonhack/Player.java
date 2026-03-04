package com.dungeonhack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import static com.badlogic.gdx.math.MathUtils.clamp;

public class Player {

    private static final int SIZE = 16;
    private static final float SPEED = 150f;

    private float x, y;

    public Player(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void update(float delta) {
        if (Gdx.input.isKeyPressed(Keys.W)) y += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.S)) y -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.A)) x -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) x += SPEED * delta;

        x = clamp(x, 0, Gdx.graphics.getWidth() - SIZE);
        y = clamp(y, 0, Gdx.graphics.getHeight() - SIZE);
    }

    public void render(ShapeRenderer renderer) {
        renderer.setColor(1, 1, 1, 1);
        renderer.rect(x, y, SIZE, SIZE);
    }
}
