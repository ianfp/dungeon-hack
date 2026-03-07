package com.dungeonhack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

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

    public void update(float delta, List<Wall> walls) {
        float newX = x;
        float newY = y;

        if (Gdx.input.isKeyPressed(Keys.W)) newY += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.S)) newY -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.A)) newX -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) newX += SPEED * delta;

        newX = clamp(newX, 0, Gdx.graphics.getWidth() - texture.getWidth());
        newY = clamp(newY, 0, Gdx.graphics.getHeight() - texture.getHeight());

        Rectangle test = new Rectangle(newX, y, texture.getWidth(), texture.getHeight());
        if (walls.stream().noneMatch(w -> w.bounds.overlaps(test))) {
            x = newX;
        }

        test.set(x, newY, texture.getWidth(), texture.getHeight());
        if (walls.stream().noneMatch(w -> w.bounds.overlaps(test))) {
            y = newY;
        }
    }

    public void render(SpriteBatch batch) {
        batch.draw(texture, x, y);
    }

    public void dispose() {
        texture.dispose();
    }
}
