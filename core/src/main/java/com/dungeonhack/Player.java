package com.dungeonhack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static com.badlogic.gdx.math.MathUtils.clamp;

public class Player {

    private static final float SPEED = 150f;

    private final Texture texture;
    private float x, y;

    public Player(float x, float y) {
        this.x = x;
        this.y = y;
        texture = new Texture(Gdx.files.internal("dungeon_hack_player.png"));
    }

    public void update(float delta) {
        if (Gdx.input.isKeyPressed(Keys.W)) y += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.S)) y -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.A)) x -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) x += SPEED * delta;

        x = clamp(x, 0, Gdx.graphics.getWidth() - texture.getWidth());
        y = clamp(y, 0, Gdx.graphics.getHeight() - texture.getHeight());
    }

    public void render(SpriteBatch batch) {
        batch.draw(texture, x, y);
    }

    public void dispose() {
        texture.dispose();
    }
}
