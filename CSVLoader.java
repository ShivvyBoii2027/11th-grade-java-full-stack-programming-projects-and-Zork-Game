package HolidayZork;

import java.io.*;
import java.util.*;

// CSVLoader class for loading game world data from CSV files
// Provides fallback if manual world creation fails
public class CSVLoader {

    // Main method to load world from CSV files
    public static World loadWorldFromCSV(String locationsFile, String itemsFile) {
        try {
            World world = new World();

            // Load locations from CSV
            System.out.print("Loading locations from " + locationsFile + "... ");
            int locCount = loadLocations(world, locationsFile);
            System.out.println("Loaded " + locCount + " locations.");

            // Load items from CSV
            System.out.print("Loading items from " + itemsFile + "... ");
            int itemCount = loadItems(world, itemsFile);
            System.out.println("Loaded " + itemCount + " items.");

            return world;

        } catch (IOException e) {
            System.out.println("Error loading CSV files: " + e.getMessage());
            return null;
        }
    }

    // Load location data from CSV file
    private static int loadLocations(World world, String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        int count = 0;

        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] parts = line.split(",");
            if (parts.length >= 11) { // Minimum required fields
                try {
                    // Parse location data from CSV
                    int x = Integer.parseInt(parts[0].trim());
                    int y = Integer.parseInt(parts[1].trim());
                    int z = Integer.parseInt(parts[2].trim());
                    String name = parts[3].trim();
                    String clue = parts[4].trim();

                    // Parse movement permissions
                    boolean north = Boolean.parseBoolean(parts[5].trim());
                    boolean south = Boolean.parseBoolean(parts[6].trim());
                    boolean east = Boolean.parseBoolean(parts[7].trim());
                    boolean west = Boolean.parseBoolean(parts[8].trim());
                    boolean up = Boolean.parseBoolean(parts[9].trim());
                    boolean down = Boolean.parseBoolean(parts[10].trim());

                    // Create square with parsed data
                    Square square = new Square(x, y, z, name, clue);
                    square.setMovement(north, south, east, west, up, down);

                    // Set diagonal movements if provided in CSV
                    if (parts.length >= 15) {
                        boolean ne = Boolean.parseBoolean(parts[11].trim());
                        boolean nw = Boolean.parseBoolean(parts[12].trim());
                        boolean se = Boolean.parseBoolean(parts[13].trim());
                        boolean sw = Boolean.parseBoolean(parts[14].trim());
                        square.setDiagonalMovement(ne, nw, se, sw);
                    }

                    // Add enemy if specified in CSV
                    if (parts.length >= 16 && Boolean.parseBoolean(parts[15].trim())) {
                        // Generate appropriate enemy name based on level
                        String enemyName = "Christmas Critter";
                        if (z == 4) enemyName = "The Grinch";
                        else if (z == 3) enemyName = "Mountain Yeti";
                        else if (z == 2) enemyName = "Cloud Sprite";
                        else if (z == 1) enemyName = "Reindeer Spirit";

                        // Scale enemy stats with level
                        int hp = 15 + z * 5;
                        int attack = 5 + z * 2;
                        Enemy enemy = new Enemy(enemyName, hp, attack);
                        square.addEnemy(enemy);
                    }

                    // Place square in world
                    world.setSquare(x, y, z, square);
                    count++;

                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid location line: " + line);
                }
            }
        }

        reader.close();
        return count;
    }

    // Load item data from CSV file
    private static int loadItems(World world, String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        int count = 0;

        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] parts = line.split(",");
            if (parts.length >= 9) {
                try {
                    // Parse item data from CSV
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String desc = parts[2].trim();
                    Item.Type type = Item.Type.valueOf(parts[3].trim().toUpperCase());
                    int power = Integer.parseInt(parts[4].trim());
                    int x = Integer.parseInt(parts[5].trim());
                    int y = Integer.parseInt(parts[6].trim());
                    int z = Integer.parseInt(parts[7].trim());
                    boolean onGround = Boolean.parseBoolean(parts[8].trim());

                    // Create item object
                    Item item = new Item(id, name, desc, type, power, x, y, z);

                    // Place item on ground if specified
                    if (onGround && x >= 0 && y >= 0 && z >= 0) {
                        Square square = world.get(x, y, z);
                        if (square != null) {
                            square.addGroundItem(item);
                            count++;
                        }
                    }

                } catch (Exception e) {
                    System.out.println("Skipping invalid item line: " + line);
                }
            }
        }

        reader.close();
        return count;
    }
}
