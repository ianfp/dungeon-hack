package com.dungeonhack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

import static com.badlogic.gdx.math.MathUtils.clamp;

public class Player {

    public static final float SIZE = 0.9f;  // meters
    private static final float SPEED = 3f;   // meters per second

    private enum Direction { SOUTH, NORTH, EAST, WEST }

    private final Texture textureSouth;
    private final Texture textureNorth;
    private final Texture textureEast;
    private final Texture textureWest;
    private Direction facing = Direction.SOUTH;
    private float x, y;

    public Player(float x, float y) {
        this.x = x;
        this.y = y;
        textureSouth = new Texture(Gdx.files.internal("dungeon_hack_player.png"));
        textureNorth = new Texture(Gdx.files.internal("dungeon_hack_player_back.png"));
        textureEast  = new Texture(Gdx.files.internal("dungeon_hack_player_right.png"));
        textureWest  = new Texture(Gdx.files.internal("dungeon_hack_player_left.png"));
    }

    public void update(float delta, List<Wall> walls) {
        float prevX = x;
        float prevY = y;
        float newX = x;
        float newY = y;

        if (Gdx.input.isKeyPressed(Keys.A)) newX -= SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) newX += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.W)) newY += SPEED * delta;
        if (Gdx.input.isKeyPressed(Keys.S)) newY -= SPEED * delta;

        newX = clamp(newX, 0, DungeonHack.WORLD_WIDTH - SIZE);
        newY = clamp(newY, 0, DungeonHack.WORLD_HEIGHT - SIZE);

        Rectangle test = new Rectangle(newX, y, SIZE, SIZE);
        if (walls.stream().noneMatch(w -> w.bounds.overlaps(test))) {
            x = newX;
        }

        test.set(x, newY, SIZE, SIZE);
        if (walls.stream().noneMatch(w -> w.bounds.overlaps(test))) {
            y = newY;
        }

        // Update facing based on actual movement, with horizontal taking priority.
        float dx = x - prevX;
        float dy = y - prevY;
        if      (dx < 0) facing = Direction.WEST;
        else if (dx > 0) facing = Direction.EAST;
        else if (dy > 0) facing = Direction.NORTH;
        else if (dy < 0) facing = Direction.SOUTH;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, SIZE, SIZE);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void render(SpriteBatch batch) {
        Texture texture = switch (facing) {
            case NORTH -> textureNorth;
            case EAST  -> textureEast;
            case WEST  -> textureWest;
            default    -> textureSouth;
        };
        batch.draw(texture, x, y, SIZE, SIZE);
    }

    public void dispose() {
        textureSouth.dispose();
        textureNorth.dispose();
        textureEast.dispose();
        textureWest.dispose();
    }
}
