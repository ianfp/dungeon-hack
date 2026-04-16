package com.dungeonhack;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

public class MeshMazeGeneratorTest {

    // Mirror the private constants from MeshMazeGenerator so we can compute
    // expected wall positions independently.
    private static final float CELL_SIZE = 1f;
    private static final float WALL_T    = 0.1f;
    private static final float STEP      = CELL_SIZE + WALL_T;
    private static final int   COLS      = (int) ((DungeonHack.WORLD_WIDTH  - WALL_T) / STEP);
    private static final int   ROWS      = (int) ((DungeonHack.WORLD_HEIGHT - WALL_T) / STEP);
    private static final float OFFSET_X  = (DungeonHack.WORLD_WIDTH  - (WALL_T + COLS * STEP)) / 2f;
    private static final float OFFSET_Y  = (DungeonHack.WORLD_HEIGHT - (WALL_T + ROWS * STEP)) / 2f;

    private static final float EPS = 0.001f;

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    void playerStartDoesNotOverlapAnyWall() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        List<Wall> walls = gen.generate();

        Vector2 start = gen.getPlayerStart();
        Rectangle player = new Rectangle(start.x, start.y, Player.SIZE, Player.SIZE);
        assertThat(walls)
            .as("no wall should overlap the player start position")
            .noneMatch(wall -> wall.overlaps(player));
    }

    @Test
    void playerStartIsWithinWorldBounds() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        gen.generate();

        Vector2 start = gen.getPlayerStart();
        assertThat(start.x).as("player start left edge").isGreaterThanOrEqualTo(0f);
        assertThat(start.x + Player.SIZE).as("player start right edge").isLessThanOrEqualTo(DungeonHack.WORLD_WIDTH);
        assertThat(start.y).as("player start bottom edge").isGreaterThanOrEqualTo(0f);
        assertThat(start.y + Player.SIZE).as("player start top edge").isLessThanOrEqualTo(DungeonHack.WORLD_HEIGHT);
    }

    @Test
    void allWallsAreWithinWorldBounds() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        List<Wall> walls = gen.generate();

        for (Wall wall : walls) {
            assertThat(wall.x()).as("wall left edge").isGreaterThanOrEqualTo(-EPS);
            assertThat(wall.y()).as("wall bottom edge").isGreaterThanOrEqualTo(-EPS);
            assertThat(wall.x() + wall.width()).as("wall right edge").isLessThanOrEqualTo(DungeonHack.WORLD_WIDTH + EPS);
            assertThat(wall.y() + wall.height()).as("wall top edge").isLessThanOrEqualTo(DungeonHack.WORLD_HEIGHT + EPS);
        }
    }

    @Test
    void wallDimensionsAreCorrect() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        List<Wall> walls = gen.generate();

        for (Wall wall : walls) {
            float w = wall.width();
            float h = wall.height();
            boolean isHorizontal = approx(w, CELL_SIZE) && approx(h, WALL_T);
            boolean isVertical   = approx(w, WALL_T)    && approx(h, CELL_SIZE);
            boolean isCorner     = approx(w, WALL_T)    && approx(h, WALL_T);
            assertThat(isHorizontal || isVertical || isCorner)
                .as("wall dimensions should be 1.0×0.1, 0.1×1.0, or 0.1×0.1 but were %.3f×%.3f", w, h)
                .isTrue();
        }
    }

    @Test
    void generationIsDeterministic() {
        List<Wall> first  = new MeshMazeGenerator(99L).generate();
        List<Wall> second = new MeshMazeGenerator(99L).generate();

        assertThat(second)
            .as("same seed should produce identical wall list")
            .hasSameSizeAs(first)
            .extracting(w -> rectKey(w.x(), w.y(), w.width(), w.height()))
            .containsExactlyElementsOf(first.stream().map(w -> rectKey(w.x(), w.y(), w.width(), w.height())).toList());
    }

    @Test
    void differentSeedsProduceDifferentMazes() {
        List<Wall> a = new MeshMazeGenerator(1L).generate();
        List<Wall> b = new MeshMazeGenerator(2L).generate();

        List<String> keysA = a.stream().map(w -> rectKey(w.x(), w.y(), w.width(), w.height())).toList();
        List<String> keysB = b.stream().map(w -> rectKey(w.x(), w.y(), w.width(), w.height())).toList();
        assertThat(keysA)
            .as("different seeds should produce different mazes")
            .isNotEqualTo(keysB);
    }

    /**
     * Verifies the maze is solvable: there is a path from the player's starting
     * cell to at least one border cell that has its outer wall removed (the exit).
     *
     * Uses BFS over the cell grid. Two adjacent cells are connected when the wall
     * segment between them is absent from the generated wall list.
     */
    @Test
    void mazeIsSolvable() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        List<Wall> walls = gen.generate();
        Set<String> wallSet = buildWallSet(walls);

        int startCol = COLS / 2;
        int startRow = ROWS / 2;

        boolean[][] visited = new boolean[COLS][ROWS];
        Queue<int[]> queue = new ArrayDeque<>();
        visited[startCol][startRow] = true;
        queue.add(new int[]{startCol, startRow});

        boolean reachedExit = false;

        outer:
        while (!queue.isEmpty()) {
            int[] cell  = queue.poll();
            int   col   = cell[0];
            int   row   = cell[1];

            // North neighbor (row + 1) — separated by hWall[col][row+1]
            if (row == ROWS - 1) {
                if (!wallSet.contains(hWallKey(col, ROWS))) { reachedExit = true; break outer; }
            } else if (!wallSet.contains(hWallKey(col, row + 1)) && !visited[col][row + 1]) {
                visited[col][row + 1] = true;
                queue.add(new int[]{col, row + 1});
            }

            // South neighbor (row - 1) — separated by hWall[col][row]
            if (row == 0) {
                if (!wallSet.contains(hWallKey(col, 0))) { reachedExit = true; break outer; }
            } else if (!wallSet.contains(hWallKey(col, row)) && !visited[col][row - 1]) {
                visited[col][row - 1] = true;
                queue.add(new int[]{col, row - 1});
            }

            // East neighbor (col + 1) — separated by vWall[col+1][row]
            if (col == COLS - 1) {
                if (!wallSet.contains(vWallKey(COLS, row))) { reachedExit = true; break outer; }
            } else if (!wallSet.contains(vWallKey(col + 1, row)) && !visited[col + 1][row]) {
                visited[col + 1][row] = true;
                queue.add(new int[]{col + 1, row});
            }

            // West neighbor (col - 1) — separated by vWall[col][row]
            if (col == 0) {
                if (!wallSet.contains(vWallKey(0, row))) { reachedExit = true; break outer; }
            } else if (!wallSet.contains(vWallKey(col, row)) && !visited[col - 1][row]) {
                visited[col - 1][row] = true;
                queue.add(new int[]{col - 1, row});
            }
        }

        assertThat(reachedExit).as("there should be a path from player start to the world edge").isTrue();
    }

    /**
     * Verifies the outer border is solid except for exactly one exit gap.
     */
    @Test
    void outerWallHasExactlyOneExit() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        Set<String> wallSet = buildWallSet(gen.generate());

        int missing = 0;

        for (int col = 0; col < COLS; col++) {
            if (!wallSet.contains(hWallKey(col, 0)))    missing++;  // bottom border
            if (!wallSet.contains(hWallKey(col, ROWS))) missing++;  // top border
        }
        for (int row = 0; row < ROWS; row++) {
            if (!wallSet.contains(vWallKey(0,    row))) missing++;  // left border
            if (!wallSet.contains(vWallKey(COLS, row))) missing++;  // right border
        }

        assertThat(missing).as("number of exits in the outer wall").isEqualTo(1);
    }

    /**
     * Verifies that every corner square along the outer perimeter is present.
     *
     * The outer wall is a closed rectangle minus one exit gap.  Corner squares
     * sit at every grid intersection on that perimeter.  Each such intersection
     * is always adjacent to at least one outer-border wall segment (at most one
     * segment per intersection can be the exit), so all perimeter corners must
     * be generated regardless of where the exit lands.
     *
     * Perimeter corners checked:
     *   bottom row  — (col, 0)    for col in [0..COLS]
     *   top row     — (col, ROWS) for col in [0..COLS]
     *   left column — (0, row)    for row in [1..ROWS-1]
     *   right column— (COLS, row) for row in [1..ROWS-1]
     */
    @Test
    void outerWallHasAllExteriorCornerSquares() {
        MeshMazeGenerator gen = new MeshMazeGenerator(42L);
        List<Wall> walls = gen.generate();

        // Index only the corner-sized (WALL_T × WALL_T) pieces for fast lookup.
        Set<String> cornerKeys = new HashSet<>();
        for (Wall w : walls) {
            if (approx(w.width(), WALL_T) && approx(w.height(), WALL_T)) {
                cornerKeys.add(rectKey(w.x(), w.y(), WALL_T, WALL_T));
            }
        }

        // Bottom row: corners at (col, 0)
        for (int col = 0; col <= COLS; col++) {
            float x = OFFSET_X + col * STEP;
            float y = OFFSET_Y;
            assertThat(cornerKeys)
                .as("bottom-row corner square at col=%d (x=%.4f, y=%.4f)", col, x, y)
                .contains(rectKey(x, y, WALL_T, WALL_T));
        }

        // Top row: corners at (col, ROWS)
        for (int col = 0; col <= COLS; col++) {
            float x = OFFSET_X + col * STEP;
            float y = OFFSET_Y + ROWS * STEP;
            assertThat(cornerKeys)
                .as("top-row corner square at col=%d (x=%.4f, y=%.4f)", col, x, y)
                .contains(rectKey(x, y, WALL_T, WALL_T));
        }

        // Left column (interior rows): corners at (0, row)
        for (int row = 1; row < ROWS; row++) {
            float x = OFFSET_X;
            float y = OFFSET_Y + row * STEP;
            assertThat(cornerKeys)
                .as("left-column corner square at row=%d (x=%.4f, y=%.4f)", row, x, y)
                .contains(rectKey(x, y, WALL_T, WALL_T));
        }

        // Right column (interior rows): corners at (COLS, row)
        for (int row = 1; row < ROWS; row++) {
            float x = OFFSET_X + COLS * STEP;
            float y = OFFSET_Y + row * STEP;
            assertThat(cornerKeys)
                .as("right-column corner square at row=%d (x=%.4f, y=%.4f)", row, x, y)
                .contains(rectKey(x, y, WALL_T, WALL_T));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Builds a set of canonical string keys for fast wall lookup. */
    private Set<String> buildWallSet(List<Wall> walls) {
        Set<String> set = new HashSet<>();
        for (Wall w : walls) {
            set.add(rectKey(w.x(), w.y(), w.width(), w.height()));
        }
        return set;
    }

    /** Key for a horizontal wall segment below the cell at (col, row). */
    private String hWallKey(int col, int row) {
        float x = OFFSET_X + WALL_T + col * STEP;
        float y = OFFSET_Y + row * STEP;
        return rectKey(x, y, CELL_SIZE, WALL_T);
    }

    /** Key for a vertical wall segment to the left of the cell at (col, row). */
    private String vWallKey(int col, int row) {
        float x = OFFSET_X + col * STEP;
        float y = OFFSET_Y + WALL_T + row * STEP;
        return rectKey(x, y, WALL_T, CELL_SIZE);
    }

    private String rectKey(float x, float y, float w, float h) {
        return String.format("%.5f,%.5f,%.5f,%.5f", x, y, w, h);
    }

    private boolean approx(float a, float b) {
        return Math.abs(a - b) < EPS;
    }
}
