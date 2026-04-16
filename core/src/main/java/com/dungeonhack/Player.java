package com.dungeonhack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static com.badlogic.gdx.math.MathUtils.clamp;

public class Player {

    public static final float SIZE = 0.9f;  // meters
    private static final float SPEED = 3f;   // meters per second

    private enum Direction { SOUTH, NORTH, EAST, WEST }

    private final Map<Direction, Texture> textures = new EnumMap<>(Direction.class);
    private Direction facing = Direction.SOUTH;
    private final Vector2 position = new Vector2();

    public Player() {
        textures.put(Direction.SOUTH, new Texture(Gdx.files.internal("dungeon_hack_player.png")));
        textures.put(Direction.NORTH, new Texture(Gdx.files.internal("dungeon_hack_player_back.png")));
        textures.put(Direction.EAST,  new Texture(Gdx.files.internal("dungeon_hack_player_right.png")));
        textures.put(Direction.WEST,  new Texture(Gdx.files.internal("dungeon_hack_player_left.png")));
    }

    public void update(float delta, List<Wall> walls) {
        float prevX = position.x;
        float prevY = position.y;
        float newX = position.x;
        float newY = position.y;

        if (Gdx.input.isKeyPressed(Keys.A)) newX -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) newX += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.W)) newY += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.S)) newY -= SPEED * delta;

        newX = clamp(newX, 0, DungeonHack.WORLD_WIDTH - SIZE);
        newY = clamp(newY, 0, DungeonHack.WORLD_HEIGHT - SIZE);

        if (canMoveTo(newX, position.y, walls)) position.x = newX;
        if (canMoveTo(position.x, newY, walls)) position.y = newY;

        // Update facing based on actual movement, with horizontal taking priority.
        float dx = position.x - prevX;
        float dy = position.y - prevY;
        if      (dx < 0) facing = Direction.WEST;
        else if (dx > 0) facing = Direction.EAST;
        else if (dy > 0) facing = Direction.NORTH;
        else if (dy < 0) facing = Direction.SOUTH;
    }

    private boolean canMoveTo(float testX, float testY, List<Wall> walls) {
        Rectangle test = new Rectangle(testX, testY, SIZE, SIZE);
        return walls.stream().noneMatch(w -> w.bounds.overlaps(test));
    }

    public Rectangle getBounds() {
        return new Rectangle(position.x, position.y, SIZE, SIZE);
    }

    public void setPosition(Vector2 pos) {
        position.set(pos);
    }

    public void render(SpriteBatch batch) {
        batch.draw(textures.get(facing), position.x, position.y, SIZE, SIZE);
    }

    public void dispose() {
        textures.values().forEach(Texture::dispose);
    }
}
