package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates a sparse maze using recursive backtracking (DFS).
 *
 * Instead of carving passages through a solid block, this generator starts with
 * a fully-connected square grid of 1m × 1m cells separated by 0.1m-thick wall
 * segments, then selectively removes wall segments to form the maze.
 *
 * Wall segment types:
 *   hWall[col][row] — horizontal strip (CELL_SIZE wide × WALL_T tall) below cell (col, row).
 *                     row=0 is the bottom border; row=ROWS is the top border.
 *   vWall[col][row] — vertical strip (WALL_T wide × CELL_SIZE tall) left of cell (col, row).
 *                     col=0 is the left border; col=COLS is the right border.
 *
 * Corner squares (WALL_T × WALL_T) are placed wherever at least one adjacent
 * wall segment is present, preventing the player from clipping through wall joints.
 */
public class MeshMazeGenerator implements MazeGenerator {

    private static final float CELL_SIZE = 1f;
    private static final float WALL_T = 0.1f;
    private static final float STEP = CELL_SIZE + WALL_T;  // 1.1m between cell origins

    // Number of cells that fit in the world
    private static final int COLS = (int) ((DungeonHack.WORLD_WIDTH - WALL_T) / STEP);   // 14
    private static final int ROWS = (int) ((DungeonHack.WORLD_HEIGHT - WALL_T) / STEP);  // 8

    // Center the grid in the world
    private static final float TOTAL_WIDTH  = WALL_T + COLS * STEP;
    private static final float TOTAL_HEIGHT = WALL_T + ROWS * STEP;
    private static final float OFFSET_X = (DungeonHack.WORLD_WIDTH  - TOTAL_WIDTH)  / 2f;
    private static final float OFFSET_Y = (DungeonHack.WORLD_HEIGHT - TOTAL_HEIGHT) / 2f;

    // Player starts near the center of the cell grid
    private static final int PLAYER_CELL_COL = COLS / 2;  // 7
    private static final int PLAYER_CELL_ROW = ROWS / 2;  // 4

    // hWall[col][row]: horizontal wall below cell (col, row); row in [0, ROWS]
    private final boolean[][] hWall;
    // vWall[col][row]: vertical wall left of cell (col, row); col in [0, COLS]
    private final boolean[][] vWall;

    private final Random random;
    private Rectangle exitRect;

    public MeshMazeGenerator(long seed) {
        hWall = new boolean[COLS][ROWS + 1];
        vWall = new boolean[COLS + 1][ROWS];
        random = new Random(seed);
    }

    @Override
    public List<Wall> generate() {
        // Start with all walls present
        for (int col = 0; col < COLS; col++)
            for (int row = 0; row <= ROWS; row++)
                hWall[col][row] = true;
        for (int col = 0; col <= COLS; col++)
            for (int row = 0; row < ROWS; row++)
                vWall[col][row] = true;

        // Carve passages via DFS starting from the player's cell
        carveMaze(PLAYER_CELL_COL, PLAYER_CELL_ROW, new boolean[COLS][ROWS]);

        // Punch one exit through the outer border so the player can reach the world edge
        carveExit();

        // Build Wall objects
        List<Wall> walls = new ArrayList<>();

        // Horizontal wall segments
        for (int col = 0; col < COLS; col++) {
            for (int row = 0; row <= ROWS; row++) {
                if (hWall[col][row]) {
                    float x = OFFSET_X + WALL_T + col * STEP;
                    float y = OFFSET_Y + row * STEP;
                    walls.add(new Wall(x, y, CELL_SIZE, WALL_T));
                }
            }
        }

        // Vertical wall segments
        for (int col = 0; col <= COLS; col++) {
            for (int row = 0; row < ROWS; row++) {
                if (vWall[col][row]) {
                    float x = OFFSET_X + col * STEP;
                    float y = OFFSET_Y + WALL_T + row * STEP;
                    walls.add(new Wall(x, y, WALL_T, CELL_SIZE));
                }
            }
        }

        // Corner squares — only where at least one adjacent wall segment is present
        for (int col = 0; col <= COLS; col++) {
            for (int row = 0; row <= ROWS; row++) {
                if (hasAdjacentWall(col, row)) {
                    float x = OFFSET_X + col * STEP;
                    float y = OFFSET_Y + row * STEP;
                    walls.add(new Wall(x, y, WALL_T, WALL_T));
                }
            }
        }

        return walls;
    }

    /** Returns true if any wall segment touches the corner at grid position (col, row). */
    private boolean hasAdjacentWall(int col, int row) {
        if (col < COLS  && row <= ROWS - 1 && hWall[col][row])   return true;  // right
        if (col > 0     && row <= ROWS - 1 && hWall[col-1][row]) return true;  // left
        if (row < ROWS  && col <= COLS - 1 && vWall[col][row])   return true;  // above
        if (row > 0     && col <= COLS - 1 && vWall[col][row-1]) return true;  // below
        return false;
    }

    private void carveMaze(int col, int row, boolean[][] visited) {
        visited[col][row] = true;

        int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        shuffleArray(dirs);

        for (int[] dir : dirs) {
            int neighborCol = col + dir[0];
            int neighborRow = row + dir[1];
            if (neighborCol >= 0 && neighborCol < COLS
                    && neighborRow >= 0 && neighborRow < ROWS
                    && !visited[neighborCol][neighborRow]) {
                removeWallBetween(col, row, dir[0], dir[1]);
                carveMaze(neighborCol, neighborRow, visited);
            }
        }
    }

    private void removeWallBetween(int col, int row, int dirCol, int dirRow) {
        if (dirRow == 1)       hWall[col][row + 1] = false;  // moving up: wall above current cell
        else if (dirRow == -1) hWall[col][row]     = false;  // moving down: wall below current cell
        else if (dirCol == 1)  vWall[col + 1][row] = false;  // moving right: wall right of current cell
        else                   vWall[col][row]     = false;  // moving left: wall left of current cell
    }

    private void carveExit() {
        // Encode border walls as {type, col, row} where type: 1=hWall, 0=vWall
        List<int[]> candidates = new ArrayList<>();
        for (int col = 0; col < COLS; col++) {
            candidates.add(new int[]{1, col, ROWS});  // top border
            candidates.add(new int[]{1, col, 0});     // bottom border
        }
        for (int row = 0; row < ROWS; row++) {
            candidates.add(new int[]{0, 0,    row});  // left border
            candidates.add(new int[]{0, COLS, row});  // right border
        }

        Collections.shuffle(candidates, random);
        int[] exit = candidates.getFirst();
        if (exit[0] == 1) {
            hWall[exit[1]][exit[2]] = false;
            float x = OFFSET_X + WALL_T + exit[1] * STEP;
            float y = OFFSET_Y + exit[2] * STEP;
            exitRect = new Rectangle(x, y, CELL_SIZE, WALL_T);
        } else {
            vWall[exit[1]][exit[2]] = false;
            float x = OFFSET_X + exit[1] * STEP;
            float y = OFFSET_Y + WALL_T + exit[2] * STEP;
            exitRect = new Rectangle(x, y, WALL_T, CELL_SIZE);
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
        float cellCenterX = OFFSET_X + WALL_T + PLAYER_CELL_COL * STEP + CELL_SIZE / 2f;
        return cellCenterX - Player.SIZE / 2f;
    }

    @Override
    public float getPlayerStartY() {
        float cellCenterY = OFFSET_Y + WALL_T + PLAYER_CELL_ROW * STEP + CELL_SIZE / 2f;
        return cellCenterY - Player.SIZE / 2f;
    }
}
