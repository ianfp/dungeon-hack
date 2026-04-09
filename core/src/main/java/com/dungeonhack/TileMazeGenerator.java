package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates a dense maze using recursive backtracking (DFS).
 *
 * The maze is represented as a 15×9 tile grid (1m per tile), offset 0.5m from
 * the left edge to center it in the 16m-wide world. Odd-indexed tiles are open
 * cells; even-indexed tiles are walls. The cell grid is therefore 7 columns × 4
 * rows. One gap is carved in the outer border so the player can reach the world
 * edge (satisfying the "maze must have a solution" requirement).
 */
public class TileMazeGenerator implements MazeGenerator {

    private static final int TILE_COLS = 15;
    private static final int TILE_ROWS = 9;
    private static final float TILE_SIZE = 1f;
    private static final float OFFSET_X = 0.5f;  // centers the 15m grid in a 16m world

    private static final int CELL_COLS = (TILE_COLS - 1) / 2;  // 7
    private static final int CELL_ROWS = (TILE_ROWS - 1) / 2;  // 4

    // Player starts at cell (3, 1) — nearest cell to the world center
    private static final int PLAYER_CELL_COL = 3;
    private static final int PLAYER_CELL_ROW = 1;

    private final boolean[][] isWall;  // isWall[col][row] == true → solid wall tile
    private final Random random;
    private Rectangle exitRect;

    public TileMazeGenerator(long seed) {
        isWall = new boolean[TILE_COLS][TILE_ROWS];
        random = new Random(seed);
    }

    @Override
    public List<Wall> generate() {
        // Start with everything as wall
        for (int tileCol = 0; tileCol < TILE_COLS; tileCol++)
            for (int tileRow = 0; tileRow < TILE_ROWS; tileRow++)
                isWall[tileCol][tileRow] = true;

        // Open the cell tiles (odd col AND odd row)
        for (int cellCol = 0; cellCol < CELL_COLS; cellCol++)
            for (int cellRow = 0; cellRow < CELL_ROWS; cellRow++)
                isWall[2 * cellCol + 1][2 * cellRow + 1] = false;

        // Carve passages via DFS starting from the player's cell
        carveMaze(PLAYER_CELL_COL, PLAYER_CELL_ROW, new boolean[CELL_COLS][CELL_ROWS]);

        // Punch one exit through the outer border so the player can reach the world edge
        carveExit();

        // Build Wall objects for every remaining wall tile
        List<Wall> walls = new ArrayList<>();
        for (int tileCol = 0; tileCol < TILE_COLS; tileCol++) {
            for (int tileRow = 0; tileRow < TILE_ROWS; tileRow++) {
                if (isWall[tileCol][tileRow]) {
                    float x = OFFSET_X + tileCol * TILE_SIZE;
                    float y = tileRow * TILE_SIZE;
                    walls.add(new Wall(x, y, TILE_SIZE, TILE_SIZE));
                }
            }
        }
        return walls;
    }

    private void carveMaze(int cellCol, int cellRow, boolean[][] visited) {
        visited[cellCol][cellRow] = true;

        int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        shuffleArray(dirs);

        for (int[] dir : dirs) {
            int neighborCol = cellCol + dir[0];
            int neighborRow = cellRow + dir[1];
            if (neighborCol >= 0 && neighborCol < CELL_COLS
                    && neighborRow >= 0 && neighborRow < CELL_ROWS
                    && !visited[neighborCol][neighborRow]) {
                // Remove the wall tile separating the two cells
                isWall[2 * cellCol + 1 + dir[0]][2 * cellRow + 1 + dir[1]] = false;
                carveMaze(neighborCol, neighborRow, visited);
            }
        }
    }

    private void carveExit() {
        // Collect all border cells with the direction pointing outward
        List<int[]> candidates = new ArrayList<>();
        for (int cellCol = 0; cellCol < CELL_COLS; cellCol++) {
            candidates.add(new int[]{cellCol, CELL_ROWS - 1,  0,  1});  // top row, exit upward
            candidates.add(new int[]{cellCol, 0,              0, -1});  // bottom row, exit downward
        }
        for (int cellRow = 0; cellRow < CELL_ROWS; cellRow++) {
            candidates.add(new int[]{0,             cellRow, -1, 0});  // left col, exit leftward
            candidates.add(new int[]{CELL_COLS - 1, cellRow,  1, 0});  // right col, exit rightward
        }

        Collections.shuffle(candidates, random);
        int[] exit = candidates.getFirst();
        int wallCol = 2 * exit[0] + 1 + exit[2];
        int wallRow = 2 * exit[1] + 1 + exit[3];
        if (wallCol >= 0 && wallCol < TILE_COLS && wallRow >= 0 && wallRow < TILE_ROWS) {
            isWall[wallCol][wallRow] = false;
            exitRect = new Rectangle(OFFSET_X + wallCol * TILE_SIZE, wallRow * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
    }

    @Override
    public Rectangle getExitRect() {
        return exitRect;
    }

    private void shuffleArray(int[][] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int[] tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    @Override
    public float getPlayerStartX() {
        float cellCenterX = OFFSET_X + (2 * PLAYER_CELL_COL + 1.5f) * TILE_SIZE;
        return cellCenterX - Player.SIZE / 2f;
    }

    @Override
    public float getPlayerStartY() {
        float cellCenterY = (2 * PLAYER_CELL_ROW + 1.5f) * TILE_SIZE;
        return cellCenterY - Player.SIZE / 2f;
    }
}
