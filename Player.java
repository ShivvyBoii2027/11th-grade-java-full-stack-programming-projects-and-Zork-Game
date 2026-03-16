package HolidayZork;

import java.util.ArrayList;
import java.util.List;

// Main player class that represents the player character
// Handles player state, inventory, combat stats, and transformations
public class Player {
    // Player's current health points
    private int hp;
    // Player's maximum possible health
    private int maxHp;
    // Player's position in the 3D world (x, y, z coordinates)
    private int x, y, z;
    // Player's inventory for storing items
    private final Inventory inventory;
    // Flag indicating if player has found the Santa suit
    private boolean hasSantaSuit;
    // Flag indicating if player has transformed into Santa
    private boolean isSanta;
    // Bonus to attack damage when transformed
    private int attackBonus;
    // Bonus to defense (damage reduction) when transformed
    private int defenseBonus;

    // Constructor to initialize player with starting position and inventory capacity
    public Player(int startX, int startY, int startZ, int capacity) {
        this.hp = 100;
        this.maxHp = 100;
        this.x = startX;
        this.y = startY;
        this.z = startZ;
        this.inventory = new Inventory(capacity);
        this.hasSantaSuit = false;
        this.isSanta = false;
        this.attackBonus = 0;
        this.defenseBonus = 0;
    }

    // Check if player is still alive (HP > 0)
    public boolean isAlive() { return hp > 0; }

    // Get current health points
    public int getHp() { return hp; }

    // Get maximum health points
    public int getMaxHp() { return maxHp; }

    // Get X coordinate
    public int getX() { return x; }

    // Get Y coordinate
    public int getY() { return y; }

    // Get Z coordinate (level/floor)
    public int getZ() { return z; }

    // Get player's inventory
    public Inventory getInventory() { return inventory; }

    // Check if player has collected the Santa suit
    public boolean hasSantaSuit() { return hasSantaSuit; }

    // Check if player is currently transformed into Santa
    public boolean isSanta() { return isSanta; }

    // Get current attack bonus
    public int getAttackBonus() { return attackBonus; }

    // Get current defense bonus
    public int getDefenseBonus() { return defenseBonus; }

    // Apply damage to player, reduced by defense bonus
    // Minimum damage is always at least 1
    public void damage(int dmg) {
        int actualDmg = Math.max(1, dmg - defenseBonus);
        hp -= actualDmg;
        if(hp < 0) hp = 0;
    }

    // Heal player by specified amount, cannot exceed max HP
    public void heal(int amount) {
        hp += amount;
        if(hp > maxHp) hp = maxHp;
    }

    // Move player to new coordinates and update location of all carried items
    public void moveTo(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;

        for (Item item : inventory.list()) {
            item.setLocation(x, y, z);
        }
    }

    // Calculate attack damage including bonuses from weapons and random variation
    public int attackDamage() {
        int base = 10 + attackBonus;
        for (Item item : inventory.list()) {
            if (item.getType() == Item.Type.WEAPON || item.getType() == Item.Type.COMBAT_ITEM) {
                base += item.getPower();
            }
        }
        return base + (int)(Math.random() * 6);
    }

    // Transform player into Santa Claus if they have the Santa suit
    public void transformToSanta() {
        if (hasSantaSuit && !isSanta) {
            isSanta = true;
            maxHp = 150;
            hp = 150;
            attackBonus = 10;
            defenseBonus = 5;
            System.out.println("\n✨ HO HO HO! You put on the Santa Suit and transform into Santa! ✨");
            System.out.println("Your health increases to 150!");
            System.out.println("You gain +10 attack bonus and +5 defense!");
        }
    }

    // Collect the Santa suit and notify player
    public void collectSantaSuit() {
        hasSantaSuit = true;
        System.out.println("\n🎅 You found the Santa Suit! Find a safe place and use TRANSFORM!");
    }

    // Add temporary bonus to attack
    public void addAttackBonus(int bonus) { attackBonus += bonus; }

    // Add temporary bonus to defense
    public void addDefenseBonus(int bonus) { defenseBonus += bonus; }

    // Inner class representing the player's inventory system
    public static class Inventory {
        // List of items currently in inventory
        private final List<Item> items = new ArrayList<>();
        // Maximum number of items that can be carried
        private final int capacity;

        // Constructor to set inventory capacity
        public Inventory(int capacity) {
            this.capacity = capacity;
        }

        // Find an item by name (case-insensitive, partial matches allowed)
        public Item findByName(String name) {
            name = name.toLowerCase();
            for(Item i: items) {
                if(i.getName().toLowerCase().equals(name) ||
                        i.getName().toLowerCase().contains(name)) {
                    return i;
                }
            }
            return null;
        }

        // Add item to inventory if there is space
        public boolean add(Item item) {
            if (items.size() >= capacity) {
                return false;
            }
            items.add(item);
            item.setInInventory(true);
            return true;
        }

        // Remove item from inventory
        public boolean remove(Item item) {
            boolean removed = items.remove(item);
            if (removed) {
                item.setInInventory(false);
            }
            return removed;
        }

        // Get a copy of all items in inventory
        public List<Item> list() {
            return new ArrayList<>(items);
        }

        // Get current number of items in inventory
        public int size() {
            return items.size();
        }

        // Get maximum inventory capacity
        public int capacity() {
            return capacity;
        }

        // Find first item of a specific type
        public Item findFirstOfType(Item.Type type) {
            for(Item it : items) {
                if(it.getType() == type) return it;
            }
            return null;
        }

        // Get all weapons and combat items from inventory
        public List<Item> findWeapons() {
            List<Item> weapons = new ArrayList<>();
            for (Item item : items) {
                if (item.getType() == Item.Type.WEAPON || item.getType() == Item.Type.COMBAT_ITEM) {
                    weapons.add(item);
                }
            }
            return weapons;
        }

        // Count how many items of a specific type are in inventory
        public int countType(Item.Type type) {
            int count = 0;
            for (Item item : items) {
                if (item.getType() == type) count++;
            }
            return count;
        }
    }
}
