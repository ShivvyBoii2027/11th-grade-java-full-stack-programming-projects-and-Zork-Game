package HolidayZork;

import java.util.Random;

// World class representing the game world/grid
// Manages all squares/tiles in the 3D world
public class World {
    // World dimensions: 5x5 grid with 5 levels/floors
    public static final int X = 5;
    public static final int Y = 5;
    public static final int Z = 5;  // Changed from 3 to 5 for 5 levels!

    // 3D array storing all squares in the world
    private final Square[][][] tiles = new Square[X][Y][Z];
    // Random number generator for world generation
    private final Random rnd = new Random(42);

    // Constructor builds and customizes the world
    public World() {
        buildEmpty();
        customize();
        scatterExtras();
    }

    // Initialize all tiles with empty/default squares
    private void buildEmpty() {
        for(int x = 0; x < X; x++) {
            for(int y = 0; y < Y; y++) {
                for(int z = 0; z < Z; z++) {
                    Square t = new Square(x, y, z, "Empty Area",
                            "This area hasn't been defined yet.");
                    // Allow movement if not at edges
                    boolean north = y > 0;
                    boolean south = y < Y - 1;
                    boolean west = x > 0;
                    boolean east = x < X - 1;
                    boolean up = z < Z - 1;
                    boolean down = z > 0;
                    t.setMovement(north, south, east, west, up, down);
                    tiles[x][y][z] = t;
                }
            }
        }
    }

    // Customize specific locations with special content
    private void customize() {
        // Default rooms if CSV loading fails
        replaceTile(2, 2, 0, "Elf Workshop Center",
                "You are in Santa's Workshop. Elves work busily all around.");
        replaceTile(2, 0, 0, "Magic Portal",
                "A shimmering portal leads to Christmas Village.");

        replaceTile(2, 2, 1, "Christmas Tree Square",
                "A giant Christmas tree stands in the village center.");
        replaceTile(2, 0, 1, "Santa's Closet",
                "Santa's spare suits are kept here.");

        replaceTile(2, 2, 2, "Reindeer Stable",
                "Flying reindeer are being prepared for Christmas Eve.");

        replaceTile(2, 2, 3, "Cloud Palace Entrance",
                "You stand before a palace made of clouds.");

        replaceTile(2, 2, 4, "Grinch's Lair Entrance",
                "A cold wind howls through the mountain pass.");
    }

    // Scatter enemies and other extras throughout the world
    private void scatterExtras() {
        // Add some default enemies
        for(int i = 0; i < 8; i++) {
            int x = rnd.nextInt(X);
            int y = rnd.nextInt(Y);
            int z = rnd.nextInt(Z - 1); // Not on final level
            Enemy e = new Enemy("Grumpy Snowman", 12 + rnd.nextInt(8), 4 + rnd.nextInt(4));
            get(x, y, z).addEnemy(e);
        }

        // Add a mini-boss on level 3
        Enemy miniboss = new Enemy("Ice Guardian", 30, 8);
        get(4, 4, 3).addEnemy(miniboss);
    }

    // Get square at specific coordinates
    public Square get(int x, int y, int z) {
        if(x < 0 || y < 0 || z < 0 || x >= X || y >= Y || z >= Z) return null;
        return tiles[x][y][z];
    }

    // Set/place a square at specific coordinates
    public void setSquare(int x, int y, int z, Square square) {
        if(x >= 0 && x < X && y >= 0 && y < Y && z >= 0 && z < Z) {
            tiles[x][y][z] = square;
        }
    }

    // Helper method to replace a tile with new content
    private void replaceTile(int x, int y, int z, String name, String clue) {
        Square t = new Square(x, y, z, name, clue);
        boolean north = y > 0;
        boolean south = y < Y - 1;
        boolean west = x > 0;
        boolean east = x < X - 1;
        boolean up = z < Z - 1;
        boolean down = z > 0;
        t.setMovement(north, south, east, west, up, down);
        tiles[x][y][z] = t;
    }
}