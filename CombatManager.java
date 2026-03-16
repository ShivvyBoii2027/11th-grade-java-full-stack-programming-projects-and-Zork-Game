package HolidayZork;

import java.util.List;
import java.util.Scanner;

// CombatManager handles all combat interactions in the game
// Manages turn-based combat between player and enemies
public class CombatManager {
    // Reference to player for combat calculations
    private final Player player;
    // Scanner for combat-specific input
    private final Scanner in;

    // Constructor
    public CombatManager(Player player) {
        this.player = player;
        this.in = new Scanner(System.in);
    }

    // Main combat engagement method
    public boolean engage(Square square, boolean boss) {
        System.out.println("\n--- Combat Encounter! ---");

        if (boss) {
            // Start boss fight with the Grinch
            Boss grinch = new Boss("The Grinch", 150, 20);
            return bossFight(grinch);
        }

        // Get enemies in current square
        List<Enemy> enemies = square.getEnemies();
        if (enemies.isEmpty()) {
            System.out.println("No enemies here.");
            return true;
        }

        // Combat loop continues while player and enemies are alive
        while (player.isAlive() && enemies.stream().anyMatch(Enemy::isAlive)) {
            // Player turn
            System.out.println("\n❤️ Your HP: " + player.getHp() + "/" + player.getMaxHp());
            System.out.println("Enemies:");
            for (int i = 0; i < enemies.size(); i++) {
                Enemy e = enemies.get(i);
                if (e.isAlive()) {
                    System.out.println(" [" + i + "] " + e);
                }
            }

            // Get player action
            System.out.print("Action (attack <index> / use <item> / flee): ");
            String line = in.nextLine().trim();

            if (line.startsWith("attack")) {
                // Attack specific enemy
                String[] parts = line.split("\\s+");
                int idx = 0;
                try {
                    idx = Integer.parseInt(parts[1]);
                } catch (Exception e) {
                    System.out.println("Invalid index.");
                    continue;
                }

                if (idx < 0 || idx >= enemies.size() || !enemies.get(idx).isAlive()) {
                    System.out.println("Invalid target.");
                    continue;
                }

                Enemy target = enemies.get(idx);
                int dmg = player.attackDamage();
                target.damage(dmg);
                System.out.println("You hit " + target.getName() + " for " + dmg + " damage.");

                if (!target.isAlive()) {
                    System.out.println(target.getName() + " falls!");
                }

            } else if (line.startsWith("use")) {
                // Use item during combat
                String[] p = line.split("\\s+", 2);
                if (p.length < 2) {
                    System.out.println("Use what?");
                    continue;
                }
                Item it = player.getInventory().findByName(p[1]);
                if (it == null) {
                    System.out.println("No such item.");
                    continue;
                }
                handleUse(it);

            } else if (line.startsWith("flee")) {
                // Attempt to flee from combat
                System.out.println("You attempt to flee...");
                if (Math.random() < 0.5) {
                    System.out.println("You fled successfully.");
                    return true;
                } else {
                    System.out.println("Failed to flee!");
                }
            } else {
                System.out.println("Unknown action.");
            }

            // Enemies' turn - each alive enemy attacks
            for (Enemy e : enemies) {
                if (!e.isAlive()) continue;
                int dmg = e.takeTurn();
                player.damage(dmg);
                System.out.println(e.getName() + " hits you for " + dmg + " damage.");
                if (!player.isAlive()) break;
            }
        }

        // Determine combat outcome
        boolean success = player.isAlive();
        if (success) {
            System.out.println("You defeated the enemies!");
            enemies.removeIf(e -> !e.isAlive());
        } else {
            System.out.println("You were defeated...");
        }
        return success;
    }

    // Special boss fight method for final battle
    private boolean bossFight(Boss boss) {
        System.out.println("\n--- FINAL BATTLE: " + boss.getName() + " ---");

        while (player.isAlive() && boss.isAlive()) {
            // Display combat status
            System.out.println("\n❤️ Your HP: " + player.getHp() + "/" + player.getMaxHp());
            System.out.println("👹 Boss HP: " + boss.getHp());

            // Get player action
            System.out.print("Action (attack / use <item> / heal): ");
            String line = in.nextLine().trim();

            if (line.startsWith("attack")) {
                // Attack the boss
                int dmg = player.attackDamage();
                boss.damage(dmg);
                System.out.println("You hit the Grinch for " + dmg + " damage!");

            } else if (line.startsWith("use")) {
                // Use item during boss fight
                String[] p = line.split("\\s+", 2);
                if (p.length < 2) {
                    System.out.println("Use what?");
                    continue;
                }
                Item it = player.getInventory().findByName(p[1]);
                if (it == null) {
                    System.out.println("No such item.");
                    continue;
                }
                handleUse(it);

            } else if (line.startsWith("heal")) {
                // Heal using food or drink items
                Item food = player.getInventory().findFirstOfType(Item.Type.FOOD);
                Item drink = player.getInventory().findFirstOfType(Item.Type.DRINK);

                if (food != null) {
                    player.heal(food.getPower());
                    player.getInventory().remove(food);
                    System.out.println("You eat " + food.getName() + " and heal " + food.getPower());
                } else if (drink != null) {
                    player.heal(drink.getPower());
                    player.getInventory().remove(drink);
                    System.out.println("You drink " + drink.getName() + " and heal " + drink.getPower());
                } else {
                    System.out.println("No food or drink to heal with.");
                }
            } else {
                System.out.println("Unknown action.");
            }

            if (!boss.isAlive()) break;

            // Boss attacks
            int dmg = boss.takeTurn();
            player.damage(dmg);
            System.out.println("The Grinch hits you for " + dmg + " damage!");
        }

        // Determine boss fight outcome
        if (player.isAlive()) {
            System.out.println("You defeated the Grinch! Christmas is saved!");
            return true;
        } else {
            System.out.println("The Grinch defeated you...");
            return false;
        }
    }

    // Handle item usage during combat
    private void handleUse(Item it) {
        if (it.getType() == Item.Type.FOOD || it.getType() == Item.Type.DRINK) {
            // Food/drink items heal player
            player.heal(it.getPower());
            player.getInventory().remove(it);
            System.out.println("You used " + it.getName() + " and healed " + it.getPower() + " HP.");
        } else if (it.getType() == Item.Type.USABLE) {
            // Usable items have various effects
            player.heal(it.getPower());
            player.getInventory().remove(it);
            System.out.println("You used " + it.getName() + ". Mysterious effects occur.");
        } else {
            System.out.println("Using that here does nothing.");
        }
    }
}
