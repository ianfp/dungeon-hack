package com.dungeonhack;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class DungeonHack extends ApplicationAdapter {

    private static final int PLAYER_SIZE = 16;
    private static final float SPEED = 150f;

    private ShapeRenderer shapeRenderer;
    private float playerX, playerY;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        playerX = (Gdx.graphics.getWidth() - PLAYER_SIZE) / 2f;
        playerY = (Gdx.graphics.getHeight() - PLAYER_SIZE) / 2f;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Keys.W)) playerY += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.S)) playerY -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.A)) playerX -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) playerX += SPEED * delta;

        float maxX = Gdx.graphics.getWidth() - PLAYER_SIZE;
        float maxY = Gdx.graphics.getHeight() - PLAYER_SIZE;
        playerX = Math.max(0, Math.min(playerX, maxX));
        playerY = Math.max(0, Math.min(playerY, maxY));

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 1, 1, 1);
        shapeRenderer.rect(playerX, playerY, PLAYER_SIZE, PLAYER_SIZE);
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}
