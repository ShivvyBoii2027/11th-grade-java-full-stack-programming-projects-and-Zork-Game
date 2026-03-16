package HolidayZork;

import java.util.ArrayList;
import java.util.List;

// Standalone inventory class (alternative to Player.Inventory)
// Manages collection of items with capacity limits
public class Inventory {
    // Maximum number of items that can be carried
    private final int capacity;
    // List of items currently in inventory
    private final List<Item> items;

    // Constructor to set inventory capacity
    public Inventory(int capacity) {
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    // Add item to inventory if there is space
    public boolean add(Item it) {
        if (items.size() >= capacity) return false;
        items.add(it);
        return true;
    }

    // Remove item from inventory
    public boolean remove(Item it) {
        return items.remove(it);
    }

    // Find item by name (case-insensitive, partial matches)
    public Item findByName(String query) {
        query = query.toLowerCase();
        for (Item it : items) {
            if (it.getName().toLowerCase().equals(query)) return it;
            if (it.getName().toLowerCase().contains(query)) return it;
        }
        return null;
    }

    // Get copy of all items in inventory
    public List<Item> list() {
        return new ArrayList<>(items);
    }

    // Get current number of items
    public int size() {
        return items.size();
    }

    // Get maximum capacity
    public int capacity() {
        return capacity;
    }

    // Find first item of a specific type
    public Item findFirstOfType(Item.Type type) {
        for (Item it : items) {
            if (it.getType() == type) return it;
        }
        return null;
    }
}
