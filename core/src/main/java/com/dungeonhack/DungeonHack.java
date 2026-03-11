package com.dungeonhack;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.ArrayList;
import java.util.List;

public class DungeonHack extends ApplicationAdapter {

    public static final float WORLD_WIDTH = 16f;   // meters
    public static final float WORLD_HEIGHT = 9f;   // meters

    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private Player player;
    private List<Wall> walls;

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();

        walls = new ArrayList<>();
        walls.add(new Wall(3f, 2f));
        walls.add(new Wall(11f, 5f));
        walls.add(new Wall(10f, 3f));
        walls.add(new Wall(5f, 6f));
        walls.add(new Wall(2.5f, 5.5f));

        player = new Player(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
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
        viewport.apply();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapes.setProjectionMatrix(camera.combined);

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
