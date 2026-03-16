package HolidayZork;

// Item class representing any object that can be picked up, used, or carried
public class Item {
    // Enum defining all possible item types in the game
    public enum Type {
        NONE, KEY, FOOD, DRINK, WEAPON, GIFT, USABLE, SANTA_SUIT, COMBAT_ITEM
    }

    // Item identifier (unique)
    private String id;
    // Display name
    private String name;
    // Description of item
    private String description;
    // Item type/category
    private Type type;
    // Power/effect value (damage for weapons, healing for food, etc.)
    private int power;
    // Current location coordinates
    private int x, y, z;
    // Whether item is currently in player's inventory
    private boolean inInventory;

    // Full constructor for creating items with location
    public Item(String id, String name, String description, Type type, int power, int x, int y, int z) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.power = power;
        this.x = x;
        this.y = y;
        this.z = z;
        this.inInventory = false;
    }

    // Simplified constructor for items without specific location
    public Item(String id, String name, String description, Type type) {
        this(id, name, description, type, 0, -1, -1, -1);
    }

    // Getter methods
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Type getType() { return type; }
    public int getPower() { return power; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getZ() { return z; }
    public boolean isInInventory() { return inInventory; }

    // Set item's location coordinates
    public void setLocation(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    // Set whether item is in inventory
    public void setInInventory(boolean inInventory) { this.inInventory = inInventory; }

    // String representation of item
    @Override
    public String toString() {
        return name + " - " + description + " (" + type + ")";
    }
}
