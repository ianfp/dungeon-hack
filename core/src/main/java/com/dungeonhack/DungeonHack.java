package com.dungeonhack;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

import java.util.ArrayList;
import java.util.List;

public class DungeonHack extends ApplicationAdapter {

    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private Player player;
    private List<Wall> walls;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();

        walls = new ArrayList<>();
        walls.add(new Wall(200, 150));
        walls.add(new Wall(500, 350));
        walls.add(new Wall(550, 200));
        walls.add(new Wall(300, 420));
        walls.add(new Wall(150, 350));

        float cx = Gdx.graphics.getWidth() / 2f;
        float cy = Gdx.graphics.getHeight() / 2f;
        player = new Player(cx, cy);
    }

    @Override
    public void resize(int width, int height) {
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    }

    @Override
    public void render() {
        update(Gdx.graphics.getDeltaTime());
        draw();
    }

    private void update(float delta) {
        player.update(delta, walls);
    }

    private void draw() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapes.begin(ShapeType.Filled);
        shapes.setColor(0.4f, 0.3f, 0.2f, 1f);
        for (Wall wall : walls) {
            shapes.rect(wall.bounds.x, wall.bounds.y, wall.bounds.width, wall.bounds.height);
        }
        shapes.end();

        batch.begin();
        player.render(batch);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        player.dispose();
    }
}
