# Project Overview

## Summary

Let's write a simple, 2D, dungeon crawl-type of game.

## Language and framework

We will write the project in Java 21 and the [LibGDX] game
framework. Our build tool will be whatever LibGDX recommends.
If they don't recommend anything, we'll use Maven.

[LibGDX]: https://libgdx.com/

## Agent guidance

- Do the tasks below if they are not done.
- Mark them as done when they are complete.
- Stop and ask for advice if you need clarification or
  more specific directions.

## Tasks

1. ~~Build the project skeleton files. Include a .editorconfig file with some sensible defaults.~~ ✓
2. ~~Add a small square to the center of the screen to represent the player.~~ ✓
3. ~~Let's control the player using the w, s, a, and d keys for moving north (up), south (down), etc.~~ ✓
4. ~~Make sure the player can't go past the edge of the screen.~~ ✓
5. ~~Replace the square that represents the player with the image at assets/dungeon_hack_player.png. Feel free to move that asset to wherever it belongs.~~ ✓
6. ~~Let's start adding walls and other obstacles. For now, put a few walls in random places -- it doesn't matter where yet. And implement collision detection so our player can't walk thru walls.~~ ✓
7. ~~We notice that when we resize the screen, the walls appear to be scaled appropriately, but their collision boxes are not. The player collides with invisible walls where they used to be, and walks through the visible ones in their new positions. I think it is time to model the player and walls using real world coordinates, namely meters. Then project those coordinates onto GDX's viewport. Can you do this? Let me know if this instruction doesn't make sense, as my grasp of GDX concepts is weak.~~ ✓
8. ~~Let's replace our fixed walls with a maze that is randomly generated every time the game starts. Requirements:
   1. The walls must not intersect the player's start position.
   2. The maze must have a solution; that is, a path from the player's start position to the edge of the world.
   3. Feel free to vary the thickness of the walls to a maximum of 1 meter.~~ ✓
9. ~~The maze is a little too "dense". Let's tweak it as follows: instead of a solid world from which we carve 1-meter blocks, let's start with a fully-connected square mesh. The walls will be 0.1 meter thick and 1 meter long to form a world of square cells. We can use the same algorithm (I think) to carve a maze through the walls. Let me know if that isn't clear, or if you find problems with this approach, or have questions. In fact, let's implement this as a second MazeGenerator implementation and keep the first one -- that way we can swap out different generators.~~ ✓
10. ~~We've added three new views of the player to the assets directory. Show the correct view of the player depending on the direction the player is moving. When the player is moving diagonally, make a decision about which view to show and let me know what you decided and why.~~ ✓
11. ~~When the player reaches the exit, generate a new maze and reset the player back into the starting position.~~ ✓
