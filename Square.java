package HolidayZork;

import java.util.ArrayList;
import java.util.List;

// Square class representing a single tile/location in the game world
public class Square {
    // Coordinates in the 3D world
    private final int x, y, z;
    // Location name
    private final String name;
    // Description/clue about the location
    private final String clue;

    // Movement flags for each direction
    private boolean canNorth, canSouth, canEast, canWest;
    private boolean canNorthEast, canNorthWest, canSouthEast, canSouthWest;
    private boolean canUp, canDown;

    // Items on the ground in this square
    private final List<Item> groundItems = new ArrayList<>();
    // Chest in this square (optional)
    private Chest chest;
    // Enemies in this square
    private final List<Enemy> enemies = new ArrayList<>();

    // Constructor to create new square
    public Square(int x, int y, int z, String name, String clue) {
        this.x = x; this.y = y; this.z = z;
        this.name = name; this.clue = clue;
    }

    // Set basic movement permissions
    public void setMovement(boolean north, boolean south, boolean east, boolean west,
                            boolean up, boolean down) {
        this.canNorth = north; this.canSouth = south;
        this.canEast = east; this.canWest = west;
        this.canUp = up; this.canDown = down;
    }

    // Set diagonal movement permissions
    public void setDiagonalMovement(boolean ne, boolean nw, boolean se, boolean sw) {
        this.canNorthEast = ne; this.canNorthWest = nw;
        this.canSouthEast = se; this.canSouthWest = sw;
    }

    // Movement getter methods
    public boolean canNorth() { return canNorth; }
    public boolean canSouth() { return canSouth; }
    public boolean canEast() { return canEast; }
    public boolean canWest() { return canWest; }
    public boolean canNorthEast() { return canNorthEast; }
    public boolean canNorthWest() { return canNorthWest; }
    public boolean canSouthEast() { return canSouthEast; }
    public boolean canSouthWest() { return canSouthWest; }
    public boolean canUp() { return canUp; }
    public boolean canDown() { return canDown; }

    // Basic getter methods
    public String getName() { return name; }
    public String getClue() { return clue; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getZ() { return z; }

    // Ground items management
    public List<Item> getGroundItems() { return new ArrayList<>(groundItems); }
    public boolean hasGroundItems() { return !groundItems.isEmpty(); }

    // Add item to ground
    public void addGroundItem(Item it) {
        if (it != null) {
            groundItems.add(it);
            it.setLocation(x, y, z);
        }
    }

    // Take/remove item from ground by name
    public Item takeGroundItem(String name) {
        name = name.toLowerCase();
        for (int i = 0; i < groundItems.size(); i++) {
            Item it = groundItems.get(i);
            if (it.getName().toLowerCase().contains(name)) {
                groundItems.remove(i);
                return it;
            }
        }
        return null;
    }

    // Chest management
    public Chest getChest() { return chest; }
    public void placeChest(Chest c) { this.chest = c; }

    // Enemy management
    public List<Enemy> getEnemies() { return new ArrayList<>(enemies); }
    public void addEnemy(Enemy e) { if(e != null) enemies.add(e); }
    public void removeEnemy(Enemy e) { enemies.remove(e); }

    // Inner class representing a chest/container
    public static class Chest {
        private final String name;
        private boolean open;
        private boolean locked;
        private final String requiredKeyName;
        private final List<Item> contents = new ArrayList<>();

        // Constructor for creating a chest
        public Chest(String name, boolean locked, String requiredKeyName) {
            this.name = name;
            this.open = false;
            this.locked = locked;
            this.requiredKeyName = requiredKeyName;
        }

        // Getter methods
        public String getName() { return name; }
        public String getRequiredKeyName() { return requiredKeyName; }
        public boolean isOpen() { return open; }
        public boolean isLocked() { return locked; }
        public List<Item> getContents() { return new ArrayList<>(contents); }

        // Add item to chest contents
        public void add(Item it) { contents.add(it); }

        // Attempt to unlock chest with key
        public boolean unlockWith(Item key) {
            if (!locked) return true;
            if (key == null) return false;
            if (key.getType() == Item.Type.KEY &&
                    key.getName().equalsIgnoreCase(requiredKeyName)) {
                locked = false;
                return true;
            }
            return false;
        }

        // Open chest, optionally using a key
        public boolean open(Item keyIfNeeded) {
            if (locked) {
                if (!unlockWith(keyIfNeeded)) return false;
            }
            open = true;
            return true;
        }

        // Close chest
        public void close() { open = false; }

        // Take all items from chest and empty it
        public List<Item> lootAndEmpty() {
            List<Item> out = new ArrayList<>(contents);
            contents.clear();
            return out;
        }
    }
}
