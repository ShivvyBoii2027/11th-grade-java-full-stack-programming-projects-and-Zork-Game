
package HolidayZork;

import java.util.List;
import java.util.Scanner;

// Main game controller class that manages the entire game flow
// Handles player input, world interaction, combat, and game state
public class Game {
    // Reference to the game world
    private World world;
    // Reference to the player character
    private Player player;
    // Combat system manager
    private final CombatManager combat;
    // Scanner for reading user input from console
    private final Scanner in = new Scanner(System.in);
    // Flag for final battle state
    private boolean finalBattleActive;
    // Final boss enemy
    private Boss grinch;
    // Game completion flag
    private boolean gameWon;
    // Quest tracking: number of gifts collected
    private int giftsCollected;
    // Total gifts needed to complete quest
    private final int totalGiftsNeeded = 5;

    // NEW: Level locking system for progression
    // Tracks which levels have been completed
    private boolean[] levelCompleted = new boolean[5];
    // Number of enemies to defeat on each level to unlock next level
    private int[] enemiesToDefeatPerLevel = {3, 2, 2, 2, 1};
    // Number of enemies defeated on each level
    private int[] enemiesDefeatedPerLevel = new int[5];

    // NEW: Fun features for holiday atmosphere
    // Points collected from secret Santa surprises
    private int secretSantaPoints = 0;
    // Random holiday messages to enhance Christmas atmosphere
    private String[] holidayMessages = {
            "🎄 The spirit of Christmas fills the air!",
            "🔔 You hear sleigh bells in the distance...",
            "❄️ A gentle snow begins to fall.",
            "🕯️ The warm glow of Christmas lights comforts you.",
            "🎶 You faintly hear carolers singing...",
            "☃️ A friendly snowman waves as you pass!",
            "🌟 A shooting star streaks across the sky!",
            "🍪 The smell of fresh cookies drifts by..."
    };
    // Weather effects for environmental immersion
    private String[] weatherEffects = {
            "❄️ Snowflakes dance around you.",
            "🌬️ A cold wind whistles through.",
            "☀️ A rare winter sunbeam shines through.",
            "🌨️ Light snow begins to fall.",
            "💨 A gust of wind almost blows your hat off!",
            "🌫️ A light fog rolls in..."
    };

    // Constructor initializes game world, player, and all systems
    public Game() {
        System.out.println("🎄 Loading Holiday Zork... 🎄");
        // Attempt to load world from CSV files
        world = CSVLoader.loadWorldFromCSV("src/HolidayZork/locations.csv", "src/HolidayZork/items.csv");
        if (world == null) {
            // Fallback to default world if CSV loading fails
            System.out.println("Using default world configuration.");
            world = new World();
        }

        // Create player with starting position at Elf Workshop and 6 inventory slots
        player = new Player(2, 2, 0, 6);
        combat = new CombatManager(player);
        finalBattleActive = false;
        gameWon = false;
        giftsCollected = 0;

        // Give player starting items
        player.getInventory().add(new Item("starter_cocoa", "Hot Cocoa",
                "Warm cocoa restores 20 HP", Item.Type.DRINK, 20, -1, -1, -1));
        player.getInventory().add(new Item("starter_dagger", "Elfish Dagger",
                "Small dagger (damage +4)", Item.Type.WEAPON, 4, -1, -1, -1));
    }

    // Main game loop - runs until player dies, wins, or quits
    public void start() {
        printTitle();

        boolean running = true;
        while(running && player.isAlive() && !gameWon) {
            // Get current tile player is standing on
            Square tile = world.get(player.getX(), player.getY(), player.getZ());
            if (tile == null) {
                // Create default square if tile is undefined
                tile = createDefaultSquare(player.getX(), player.getY(), player.getZ());
                world.setSquare(player.getX(), player.getY(), player.getZ(), tile);
            }

            // Describe current location
            describe(tile);
            // Check for special events
            checkSpecialEvents();

            // NEW: Random holiday message (15% chance each turn)
            if (Math.random() < 0.15) {
                int msgIndex = (int)(Math.random() * holidayMessages.length);
                System.out.println("\n" + holidayMessages[msgIndex]);
            }

            // NEW: Weather effects (20% chance each turn)
            if (Math.random() < 0.2) {
                int index = (int)(Math.random() * weatherEffects.length);
                System.out.println(weatherEffects[index]);
            }

            // Get player command
            System.out.print("\n🎅 Command> ");
            String line = in.nextLine().trim();
            if(line.isEmpty()) continue;

            // Parse command and arguments
            String[] parts = line.split("\\s+", 2);
            String cmd = parts[0].toLowerCase();
            String arg = parts.length > 1 ? parts[1].trim() : "";

            // Process the command
            boolean continueTurn = processCommand(cmd, arg, tile);
            if (!continueTurn) {
                running = false;
            }

            // Check if final boss is defeated
            if (finalBattleActive && grinch != null && !grinch.isAlive()) {
                winGame();
                gameWon = true;
                running = false;
            }
        }

        // Game over conditions
        if(!player.isAlive()) {
            printGameOver();
        } else if (!gameWon) {
            System.out.println("\n🎅 Thanks for playing Holiday Zork!");
            System.out.println("Merry Christmas! 🎄");
        }
    }

    // NEW: Create default square for undefined areas
    // Generates random content for areas not defined in CSV
    private Square createDefaultSquare(int x, int y, int z) {
        String[] defaultNames = {
                "Mysterious Christmas Area",
                "Forgotten Holiday Spot",
                "Enchanted Winter Space",
                "Magical North Pole Location"
        };
        String[] defaultClues = {
                "This area feels magical and undefined... perhaps it's newly discovered!",
                "The air shimmers with potential. What secrets might be here?",
                "You feel like you're somewhere between reality and Christmas magic.",
                "This place wasn't on any map, but it definitely feels festive!"
        };

        int index = (int)(Math.random() * defaultNames.length);
        Square square = new Square(x, y, z, defaultNames[index], defaultClues[index]);

        // Allow movement in all directions
        boolean canUp = z < 4;
        boolean canDown = z > 0;
        square.setMovement(true, true, true, true, canUp, canDown);

        // 30% chance to have a random item
        if (Math.random() < 0.3) {
            Item[] randomItems = {
                    new Item("mystery_cookie", "Mystery Cookie", "A strangely delicious cookie",
                            Item.Type.FOOD, 10, x, y, z),
                    new Item("sparkle_dust", "Sparkle Dust", "Glittery magical dust",
                            Item.Type.USABLE, 5, x, y, z),
                    new Item("lost_bell", "Lost Jingle Bell", "Tinkles when shaken",
                            Item.Type.USABLE, 0, x, y, z)
            };
            int itemIndex = (int)(Math.random() * randomItems.length);
            square.addGroundItem(randomItems[itemIndex]);
        }

        // 20% chance to have an enemy
        if (Math.random() < 0.2) {
            Enemy randomEnemy = new Enemy("Mystery Creature", 15, 5);
            square.addEnemy(randomEnemy);
        }

        return square;
    }

    // Print game title and instructions
    private void printTitle() {
        System.out.println("\n🎄" + "=".repeat(60) + "🎄");
        System.out.println("              HOLIDAY ZORK: The Christmas Quest");
        System.out.println("🎄" + "=".repeat(60) + "🎄\n");
        System.out.println("🌟 STORY: You are Sparkle, a young elf at the North Pole.");
        System.out.println("The Grinch has stolen Christmas presents and is hiding");
        System.out.println("on his mountain! Only Santa can defeat him...");
        System.out.println("\n🎯 YOUR QUEST:");
        System.out.println("1. Collect " + totalGiftsNeeded + " Christmas gifts in the Workshop");
        System.out.println("2. Find the Santa Suit in Christmas Village");
        System.out.println("3. Transform into Santa Claus");
        System.out.println("4. Travel through Reindeer Stables and Cloud Kingdom");
        System.out.println("5. Defeat the Grinch on the Mountain Peak!");
        System.out.println("\n✨ NEW FEATURES:");
        System.out.println("• Secret Santa surprises at hidden locations!");
        System.out.println("• Random cookie discoveries!");
        System.out.println("• Holiday weather effects!");
        System.out.println("• Mysterious undiscovered areas!");
        System.out.println("\n📜 Commands: Type HELP at any time");
        System.out.println("\nPress Enter to begin your adventure...");
        in.nextLine();
    }

    // Process player commands
    private boolean processCommand(String cmd, String arg, Square tile) {
        switch(cmd) {
            case "n": move(0, -1, 0); break;
            case "s": move(0, 1, 0); break;
            case "e": move(1, 0, 0); break;
            case "w": move(-1, 0, 0); break;
            case "up": move(0, 0, 1); break;
            case "down": move(0, 0, -1); break;
            case "ne": move(1, -1, 0); break;
            case "nw": move(-1, -1, 0); break;
            case "se": move(1, 1, 0); break;
            case "sw": move(-1, 1, 0); break;
            case "look":
                System.out.println("\n" + tile.getClue());
                lookAround(tile);
                break;
            case "pickup": case "take":
                pickUp(arg, tile);
                break;
            case "drop":
                drop(arg, tile);
                break;
            case "inventory": case "inv":
                showInventory();
                break;
            case "open":
                openChest(arg, tile);
                break;
            case "close":
                closeChest(tile);
                break;
            case "attack":
                if (finalBattleActive && player.getZ() == 4) {
                    return startFinalBattle(tile);
                } else {
                    // Store enemies before combat
                    List<Enemy> enemiesBefore = tile.getEnemies();
                    int beforeCount = (int) enemiesBefore.stream()
                            .filter(e -> e.isAlive())
                            .count();

                    boolean combatResult = combat.engage(tile, false);

                    // Check how many enemies were defeated
                    if (combatResult) {
                        List<Enemy> enemiesAfter = tile.getEnemies();
                        int afterCount = (int) enemiesAfter.stream()
                                .filter(e -> e.isAlive())
                                .count();

                        int defeated = beforeCount - afterCount;
                        if (defeated > 0) {
                            // Remove dead enemies from the square
                            for (Enemy enemy : enemiesBefore) {
                                if (!enemy.isAlive()) {
                                    tile.removeEnemy(enemy);
                                }
                            }

                            // Track enemy defeats
                            for (int i = 0; i < defeated; i++) {
                                trackEnemyDefeat(player.getZ());
                            }
                        }
                    }
                }
                break;
            case "use":
                useItem(arg);
                break;
            case "eat":
                eat(arg);
                break;
            case "drink":
                drink(arg);
                break;
            case "transform":
                transformToSanta();
                break;
            case "choose":
                chooseWeapon(arg);
                break;
            case "status": case "stats":
                showStatus();
                break;
            case "map":
                renderMap();
                break;
            case "save":
                SaveLoad.save("savegame.txt", player);
                break;
            case "load":
                loadGame();
                break;
            case "help":
                printHelp();
                break;
            case "quit": case "exit":
                return confirmQuit();
            default:
                System.out.println("❌ Unknown command. Type HELP.");
                break;
        }
        return true;
    }

    // NEW: Method to track enemy defeats and level progression
    private void trackEnemyDefeat(int level) {
        enemiesDefeatedPerLevel[level]++;
        System.out.println("✅ Enemy defeated! Progress: " + enemiesDefeatedPerLevel[level] +
                "/" + enemiesToDefeatPerLevel[level] + " on Level " + level);

        if (enemiesDefeatedPerLevel[level] >= enemiesToDefeatPerLevel[level] && !levelCompleted[level]) {
            levelCompleted[level] = true;
            System.out.println("\n🎉 LEVEL " + level + " COMPLETE!");
            System.out.println("You've cleared enough enemies to proceed to next floor!");
        }
    }

    // NEW: Check for surprises and secrets at specific locations
    private void checkForSurprises(Square tile) {
        int x = player.getX();
        int y = player.getY();
        int z = player.getZ();

        // Secret Santa surprises at certain coordinates
        if (x == 3 && y == 3 && z == 0 && secretSantaPoints < 1) {
            System.out.println("\n🎁 SECRET SANTA: You found a hidden present!");
            System.out.println("It contains a magical candy cane!");
            player.getInventory().add(new Item("secret_candy", "Magical Candy Cane",
                    "Restores 50 HP and gives +5 attack for next battle",
                    Item.Type.USABLE, 50, x, y, z));
            secretSantaPoints++;
        }

        if (x == 1 && y == 1 && z == 2 && secretSantaPoints < 2) {
            System.out.println("\n🌟 NORTHERN LIGHTS: The aurora borealis shines above!");
            System.out.println("You feel energized and gain +10 max HP!");
            player.heal(10);
            secretSantaPoints++;
        }

        // Random chance for cookie discovery
        if (Math.random() < 0.1 && !tile.hasGroundItems()) {
            System.out.println("\n🍪 You spot a cookie on the floor! Must have been dropped by an elf.");
            tile.addGroundItem(new Item("found_cookie", "Lost Cookie",
                    "A slightly dusty but still tasty cookie", Item.Type.FOOD, 15, x, y, z));
        }

        // Special level-up surprise
        if (z == 3 && x == 4 && y == 2 && secretSantaPoints < 3) {
            System.out.println("\n✨ CLOUD MAGIC: You stand at the highest observatory!");
            System.out.println("The view is breathtaking! You gain wisdom (+5 to all stats temporarily)");
            player.addAttackBonus(5);
            player.addDefenseBonus(5);
            secretSantaPoints++;
        }
    }

    // Describe current location including items, enemies, and exits
    private void describe(Square t) {
        System.out.println("\n" + "📍".repeat(50));
        System.out.println("📍 " + t.getName() + " (Level " + t.getZ() + ": " + getLevelName(t.getZ()) + ")");
        System.out.println("📍".repeat(50));
        System.out.println(t.getClue());

        // NEW: Check for surprises
        checkForSurprises(t);

        // Items on ground
        if (t.hasGroundItems()) {
            System.out.println("\n📦 Items here:");
            for(Item it : t.getGroundItems()) {
                String display = "  • " + it.getName();
                switch(it.getType()) {
                    case WEAPON: case COMBAT_ITEM: display += " ⚔️"; break;
                    case FOOD: display += " 🍪"; break;
                    case DRINK: display += " ☕"; break;
                    case KEY: display += " 🔑"; break;
                    case SANTA_SUIT: display += " 🎅"; break;
                    case GIFT: display += " 🎁"; break;
                    case USABLE: display += " ✨"; break;
                }
                if (it.getPower() > 0) display += " (power: " + it.getPower() + ")";
                System.out.println(display);
            }

            // NEW: Add reminder about leaving items
            if (player.getInventory().size() >= player.getInventory().capacity()) {
                System.out.println("\n💡 Inventory full! You can DROP items or come back later.");
            }
        }

        // Chest
        if (t.getChest() != null) {
            System.out.println("\n🎁 There is a " + t.getChest().getName() + " here" +
                    (t.getChest().isLocked() ? " (🔒 locked)" : " (unlocked)"));
        }

        // Enemies - only show living enemies
        List<Enemy> enemies = t.getEnemies();
        List<Enemy> aliveEnemies = enemies.stream()
                .filter(e -> e.isAlive())
                .toList();

        if(!aliveEnemies.isEmpty()) {
            System.out.println("\n⚠️ Enemies present:");
            for(Enemy e : aliveEnemies) {
                System.out.println("  ⚔️ " + e.getName() + " (HP: " + e.getHp() + ")");
            }
        }

        // Exits
        System.out.println("\n🚪 Exits: " + getExitsString(t));
    }

    // Get friendly name for level number
    private String getLevelName(int level) {
        switch(level) {
            case 0: return "Elf Workshop";
            case 1: return "Christmas Village";
            case 2: return "Reindeer Stables";
            case 3: return "Cloud Kingdom";
            case 4: return "Grinch's Mountain";
            default: return "Mystery Level";
        }
    }

    // Look around current area for detailed examination
    private void lookAround(Square t) {
        System.out.println("\nLooking around carefully...");

        if (t.hasGroundItems()) {
            System.out.println("\nYou examine the items:");
            for(Item it : t.getGroundItems()) {
                System.out.println("  - " + it.getName() + ": " + it.getDescription());
            }
        }

        if (t.getChest() != null) {
            System.out.println("\nYou examine the " + t.getChest().getName() + ":");
            if (t.getChest().isLocked()) {
                System.out.println("  It appears to be locked. You need: " + t.getChest().getRequiredKeyName());
            } else {
                System.out.println("  It's unlocked and ready to open.");
            }
        }

        // Only show alive enemies
        List<Enemy> enemies = t.getEnemies();
        List<Enemy> aliveEnemies = enemies.stream()
                .filter(e -> e.isAlive())
                .toList();

        if(!aliveEnemies.isEmpty()) {
            System.out.println("\nEnemies here:");
            for(Enemy e : aliveEnemies) {
                System.out.println("  - " + e.getName() + ": " + e);
            }
        }

        // NEW: Secret discovery chance (5% chance when looking)
        if (Math.random() < 0.05) {
            System.out.println("\n🔍 You notice something hidden...");
            if (Math.random() < 0.5) {
                System.out.println("It's just dust. But nice detective work!");
            } else {
                System.out.println("You found a hidden candy! (+5 HP)");
                player.heal(5);
            }
        }
    }

    // Get string representation of available exits
    private String getExitsString(Square t) {
        StringBuilder sb = new StringBuilder();
        if (t.canNorth()) sb.append("N ");
        if (t.canSouth()) sb.append("S ");
        if (t.canEast()) sb.append("E ");
        if (t.canWest()) sb.append("W ");
        if (t.canNorthEast()) sb.append("NE ");
        if (t.canNorthWest()) sb.append("NW ");
        if (t.canSouthEast()) sb.append("SE ");
        if (t.canSouthWest()) sb.append("SW ");
        if (t.canUp()) sb.append("UP ");
        if (t.canDown()) sb.append("DOWN ");

        String exits = sb.toString().trim();
        return exits.isEmpty() ? "None" : exits;
    }

    // Move player in specified direction
    private void move(int dx, int dy, int dz) {
        int nx = player.getX() + dx;
        int ny = player.getY() + dy;
        int nz = player.getZ() + dz;

        Square cur = world.get(player.getX(), player.getY(), player.getZ());
        if (cur == null) {
            // Create default square if current is null
            cur = createDefaultSquare(player.getX(), player.getY(), player.getZ());
            world.setSquare(player.getX(), player.getY(), player.getZ(), cur);
        }

        boolean allowed = true;
        String direction = getDirectionName(dx, dy, dz);

        // NEW: Check if trying to go up without completing level
        if (dz == 1) { // Going up
            int currentLevel = player.getZ();
            if (currentLevel < 4 && !levelCompleted[currentLevel]) {
                System.out.println("\n🚫 You need to defeat " + enemiesToDefeatPerLevel[currentLevel] +
                        " enemies on this level before going up!");
                System.out.println("Enemies defeated: " + enemiesDefeatedPerLevel[currentLevel] +
                        "/" + enemiesToDefeatPerLevel[currentLevel]);
                return;
            }
        }

        // Check bounds
        if (nx < 0 || nx >= World.X || ny < 0 || ny >= World.Y || nz < 0 || nz >= World.Z) {
            System.out.println("❌ You can't go that way - you've reached the edge of the North Pole!");

            // NEW: Funny edge-of-world messages
            String[] edgeMessages = {
                    "There's just a sign that says 'Here be Polar Bears'",
                    "You see nothing but snow and ice for miles",
                    "A gust of wind pushes you back",
                    "An elf pops up: 'Whoa there! That area's not ready yet!'"
            };
            int msgIndex = (int)(Math.random() * edgeMessages.length);
            System.out.println(edgeMessages[msgIndex]);

            return;
        }

        allowed = checkMovementAllowed(cur, dx, dy, dz);

        if(!allowed) {
            System.out.println("❌ You can't go " + direction + " from here.");
            return;
        }

        Square dest = world.get(nx, ny, nz);
        if(dest == null) {
            // Create a new square for undefined destination
            dest = createDefaultSquare(nx, ny, nz);
            world.setSquare(nx, ny, nz, dest);
        }

        player.moveTo(nx, ny, nz);
        System.out.println("✅ You move " + direction + " to Level " + nz + ": " + getLevelName(nz));

        // Special level messages
        printLevelMessage(nz);

        // Auto-engage enemies (except on final battle level)
        List<Enemy> aliveEnemies = dest.getEnemies().stream()
                .filter(e -> e.isAlive())
                .toList();

        if(!aliveEnemies.isEmpty() && !(finalBattleActive && nz == 4)) {
            System.out.println("\n⚔️ Enemies spotted! Combat begins!");

            // Store enemies before combat
            int beforeCount = aliveEnemies.size();

            combat.engage(dest, false);

            // Check how many enemies were defeated
            List<Enemy> enemiesAfter = dest.getEnemies();
            int afterCount = (int) enemiesAfter.stream()
                    .filter(e -> e.isAlive())
                    .count();

            int defeated = beforeCount - afterCount;
            if (defeated > 0) {
                // Remove dead enemies from the square
                for (Enemy enemy : enemiesAfter) {
                    if (!enemy.isAlive()) {
                        dest.removeEnemy(enemy);
                    }
                }

                // Track enemy defeats
                for (int i = 0; i < defeated; i++) {
                    trackEnemyDefeat(player.getZ());
                }
            }
        }
    }

    // Get direction name from delta coordinates
    private String getDirectionName(int dx, int dy, int dz) {
        if (dz == 1) return "up";
        if (dz == -1) return "down";
        if (dx == 1 && dy == -1) return "northeast";
        if (dx == -1 && dy == -1) return "northwest";
        if (dx == 1 && dy == 1) return "southeast";
        if (dx == -1 && dy == 1) return "southwest";
        if (dx == 1) return "east";
        if (dx == -1) return "west";
        if (dy == 1) return "south";
        if (dy == -1) return "north";
        return "";
    }

    // Check if movement is allowed from current square
    private boolean checkMovementAllowed(Square cur, int dx, int dy, int dz) {
        if (dz == 1 && !cur.canUp()) return false;
        if (dz == -1 && !cur.canDown()) return false;
        if (dx == 1 && dy == -1 && !cur.canNorthEast()) return false;
        if (dx == -1 && dy == -1 && !cur.canNorthWest()) return false;
        if (dx == 1 && dy == 1 && !cur.canSouthEast()) return false;
        if (dx == -1 && dy == 1 && !cur.canSouthWest()) return false;
        if (dx == 1 && !cur.canEast()) return false;
        if (dx == -1 && !cur.canWest()) return false;
        if (dy == 1 && !cur.canSouth()) return false;
        if (dy == -1 && !cur.canNorth()) return false;
        return true;
    }

    // Print special message when entering a new level
    private void printLevelMessage(int level) {
        switch(level) {
            case 0:
                System.out.println("🔨 The sound of toy-making fills the air!");
                System.out.println("Elves are busy wrapping presents everywhere!");
                break;
            case 1:
                System.out.println("🏠 Christmas lights twinkle throughout the village!");
                System.out.println("The smell of gingerbread is in the air!");
                break;
            case 2:
                System.out.println("🦌 You hear reindeer hooves on the stable floor!");
                System.out.println("The reindeer are practicing their flying!");
                break;
            case 3:
                System.out.println("☁️ You're walking on clouds! Everything feels light.");
                System.out.println("Angel songs echo in the distance...");
                break;
            case 4:
                System.out.println("🏔️ A cold wind blows from the mountain peaks...");
                System.out.println("You can feel the Grinch's presence nearby!");
                break;
        }
    }

    // Pick up item from ground
    private void pickUp(String arg, Square t) {
        if(arg.isEmpty()) {
            System.out.println("❌ Pick up what?");
            System.out.println("💡 You can leave items and come back for them later!");
            return;
        }

        Item it = t.takeGroundItem(arg);
        if(it == null) {
            System.out.println("❌ No such item here.");
            return;
        }

        // Special item handling
        if (it.getName().toLowerCase().contains("santa suit")) {
            player.collectSantaSuit();
        }

        if (it.getType() == Item.Type.GIFT) {
            giftsCollected++;
            System.out.println("🎁 Christmas Gift collected! (" + giftsCollected + "/" + totalGiftsNeeded + ")");

            // NEW: Special messages for certain gift counts
            if (giftsCollected == 1) {
                System.out.println("✨ One gift collected! The first of many!");
            } else if (giftsCollected == 3) {
                System.out.println("🎉 Three gifts! You're making progress!");
            } else if (giftsCollected == 5) {
                System.out.println("🌟 Five gifts! Halfway there!");
            } else if (giftsCollected == totalGiftsNeeded) {
                System.out.println("🎊 ALL GIFTS COLLECTED! You're ready to face the Grinch!");
                System.out.println("Find the Santa Suit and become Santa!");
            }
        }

        if(!player.getInventory().add(it)) {
            System.out.println("❌ Inventory full! You can only carry " +
                    player.getInventory().capacity() + " items.");
            System.out.println("Drop something with DROP <item> first or come back later.");
            t.addGroundItem(it); // Put it back
        } else {
            System.out.println("✅ Picked up: " + it.getName());

            // NEW: Inventory warning
            if (player.getInventory().size() >= player.getInventory().capacity() - 1) {
                System.out.println("💡 Inventory almost full! You can leave items and come back.");
            }

            if (it.getType() == Item.Type.SANTA_SUIT) {
                System.out.println("\n✨✨✨ YOU FOUND THE SANTA SUIT! ✨✨✨");
                System.out.println("Find a safe place and use TRANSFORM to become Santa!");
            }

            // NEW: Funny pickup messages for certain items
            if (it.getName().toLowerCase().contains("cookie")) {
                System.out.println("🍪 Yum! That looks delicious!");
            } else if (it.getName().toLowerCase().contains("bell")) {
                System.out.println("🔔 It jingles merrily as you pick it up!");
            } else if (it.getName().toLowerCase().contains("candy")) {
                System.out.println("🍬 Sweet! A candy treat!");
            }
        }
    }

    // Drop item from inventory to ground
    private void drop(String arg, Square t) {
        if(arg.isEmpty()) {
            System.out.println("❌ Drop what?");
            return;
        }

        Item it = player.getInventory().findByName(arg);
        if(it == null) {
            System.out.println("❌ You don't have that item.");
            return;
        }

        if (player.isSanta() && it.getName().toLowerCase().contains("santa suit")) {
            System.out.println("❌ You can't drop the Santa Suit while transformed!");
            return;
        }

        if (it.getType() == Item.Type.GIFT) {
            giftsCollected--;
            System.out.println("⚠️ You dropped a Christmas gift! Be careful!");
        }

        player.getInventory().remove(it);
        t.addGroundItem(it);
        System.out.println("✅ Dropped: " + it.getName());
        System.out.println("💡 You can come back later to pick it up!");

        // NEW: Funny drop messages
        if (it.getName().toLowerCase().contains("cookie")) {
            System.out.println("😢 Bye-bye, cookie...");
        } else if (it.getType() == Item.Type.WEAPON) {
            System.out.println("⚔️ Your weapon clatters to the ground.");
        }
    }

    // Display player's inventory
    private void showInventory() {
        System.out.println("\n🎒" + "=".repeat(50));
        System.out.println("               YOUR INVENTORY");
        System.out.println("🎒" + "=".repeat(50));
        System.out.println("Capacity: " + player.getInventory().size() + "/" + player.getInventory().capacity());
        System.out.println("🎁 Gifts Collected: " + giftsCollected + "/" + totalGiftsNeeded);

        if (player.getInventory().size() == 0) {
            System.out.println("\n  (Your inventory is empty)");
            System.out.println("  Maybe you should pick something up? 🎁");
        } else {
            for(Item it : player.getInventory().list()) {
                String display = "  • " + it.getName();
                switch(it.getType()) {
                    case WEAPON: case COMBAT_ITEM: display += " ⚔️"; break;
                    case FOOD: display += " 🍪"; break;
                    case DRINK: display += " ☕"; break;
                    case KEY: display += " 🔑"; break;
                    case SANTA_SUIT: display += " 🎅"; break;
                    case GIFT: display += " 🎁"; break;
                    case USABLE: display += " ✨"; break;
                }
                display += " - " + it.getDescription();
                System.out.println(display);
            }
        }

        if (finalBattleActive) {
            List<Item> weapons = player.getInventory().findWeapons();
            if (!weapons.isEmpty()) {
                System.out.println("\n⚔️ Available Weapons:");
                for (Item weapon : weapons) {
                    System.out.println("  ⚔️ " + weapon.getName() + " (power: " + weapon.getPower() + ")");
                }
            }
        }

        // NEW: Add inventory management tip
        System.out.println("\n💡 Tip: You can DROP items and come back for them later!");
    }

    // Display player status including health, quest progress, and stats
    private void showStatus() {
        System.out.println("\n" + "❤️".repeat(40));
        System.out.print("❤️  Health: " + player.getHp() + "/" + player.getMaxHp() + " ");

        // Health bar visualization
        int bars = (int)((double)player.getHp() / player.getMaxHp() * 20);
        System.out.print("[");
        for (int i = 0; i < 20; i++) {
            System.out.print(i < bars ? "█" : "░");
        }
        System.out.println("]");

        System.out.println("🎁 Gifts Collected: " + giftsCollected + "/" + totalGiftsNeeded);

        // NEW: Add level progress info
        int currentLevel = player.getZ();
        System.out.println("\n📊 LEVEL " + currentLevel + " PROGRESS:");
        System.out.println("   Enemies defeated: " + enemiesDefeatedPerLevel[currentLevel] +
                "/" + enemiesToDefeatPerLevel[currentLevel]);
        if (currentLevel < 4) {
            if (levelCompleted[currentLevel]) {
                System.out.println("   ✅ Level complete - Can go UP!");
            } else {
                System.out.println("   ⚠️  Need " + (enemiesToDefeatPerLevel[currentLevel] -
                        enemiesDefeatedPerLevel[currentLevel]) + " more enemies to unlock next level");
            }
        }

        // NEW: Quest tracker
        System.out.println("\n📋 QUESTS:");
        System.out.println("  " + (giftsCollected >= totalGiftsNeeded ? "✅" : "❌") +
                " Collect " + totalGiftsNeeded + " gifts: " + giftsCollected + "/" + totalGiftsNeeded);
        System.out.println("  " + (player.hasSantaSuit() ? "✅" : "❌") + " Find Santa Suit");
        System.out.println("  " + (player.isSanta() ? "✅" : "❌") + " Transform into Santa");
        System.out.println("  " + (enemiesDefeatedPerLevel[4] >= 1 ? "✅" : "❌") + " Defeat the Grinch");
        System.out.println("  🎅 Secret Santa Points: " + secretSantaPoints + "/3");

        if (player.isSanta()) {
            System.out.println("\n🎅 You are SANTA CLAUS!");
            System.out.println("⚔️ Attack Bonus: +" + player.getAttackBonus());
            System.out.println("🛡️ Defense Bonus: +" + player.getDefenseBonus());
        } else if (player.hasSantaSuit()) {
            System.out.println("\n🎁 You have the Santa Suit! Use TRANSFORM!");
        } else {
            System.out.println("\n🧝 You are an Elf");
        }

        System.out.println("\n📍 Level: " + getLevelName(player.getZ()));
        System.out.println("🎒 Inventory: " + player.getInventory().size() + "/" + player.getInventory().capacity());
        System.out.println("❤️".repeat(40));
    }

    // Check for special events that should trigger automatically
    private void checkSpecialEvents() {
        // Check for Santa transformation opportunity
        if (player.hasSantaSuit() && !player.isSanta() && player.getZ() == 1) {
            System.out.println("\n✨ This is a safe place to transform!");
            System.out.print("Do you want to put on the Santa Suit? (yes/no): ");
            String response = in.nextLine().trim().toLowerCase();
            if (response.equals("yes") || response.equals("y")) {
                player.transformToSanta();
            }
        }

        // Check for final battle trigger conditions
        if (player.isSanta() && player.getZ() == 4 && !finalBattleActive && giftsCollected >= totalGiftsNeeded) {
            triggerFinalBattle();
        } else if (player.isSanta() && player.getZ() == 4 && !finalBattleActive) {
            System.out.println("\n⚠️ You need " + totalGiftsNeeded + " gifts to face the Grinch!");
            System.out.println("You have: " + giftsCollected + "/" + totalGiftsNeeded);
        }
    }

    // Trigger the final battle with the Grinch
    private void triggerFinalBattle() {
        System.out.println("\n" + "⚔️".repeat(25));
        System.out.println("       THE GRINCH'S MOUNTAIN PEAK");
        System.out.println("⚔️".repeat(25));
        System.out.println("You've reached the highest point!");
        System.out.println("The Grinch awaits... Christmas hangs in the balance!");

        finalBattleActive = true;
        grinch = new Boss("The Grinch", 150, 20);

        // Place final weapons on battle tile
        Square battleTile = world.get(2, 2, 4);
        if (battleTile != null) {
            battleTile.addGroundItem(new Item("candy_cane_sword", "Candy Cane Sword",
                    "Enchanted candy cane (damage +8)", Item.Type.COMBAT_ITEM, 8, 2, 2, 4));
            battleTile.addGroundItem(new Item("present_bomb", "Present Bomb",
                    "Explosive gift (damage +10)", Item.Type.COMBAT_ITEM, 10, 2, 2, 4));
            battleTile.addGroundItem(new Item("sleigh_blaster", "Sleigh Blaster",
                    "Shoots magical snowballs (damage +12)", Item.Type.COMBAT_ITEM, 12, 2, 2, 4));
        }

        System.out.println("\n⚠️ You need to choose 2 weapons from the ground!");
        System.out.println("Pick them up with PICKUP <weapon>");
        System.out.println("Then use CHOOSE <weapon> to select them!");
        System.out.println("Finally, use ATTACK to begin the battle!");
    }

    // Open a chest, optionally using a key
    private void openChest(String arg, Square t) {
        Square.Chest c = t.getChest();
        if(c == null) {
            System.out.println("❌ No chest here.");
            return;
        }

        if (c.isOpen()) {
            System.out.println("✅ The chest is already open.");
            return;
        }

        Item key = null;
        if(!arg.isEmpty()) {
            key = player.getInventory().findByName(arg);
        } else if (c.isLocked()) {
            key = player.getInventory().findFirstOfType(Item.Type.KEY);
        }

        if(!c.open(key)) {
            if (c.isLocked()) {
                System.out.println("❌ The chest is locked. You need: " + c.getRequiredKeyName());
                System.out.println("Try: OPEN <keyname>");
            }
            return;
        }

        System.out.println("✅ You open the " + c.getName() + "!");
        System.out.println("Inside you find:");

        List<Item> contents = c.getContents();
        if (contents.isEmpty()) {
            System.out.println("  (The chest is empty)");
            System.out.println("  Maybe it was already looted?");
        } else {
            for(Item it : contents) {
                System.out.println("  🎁 " + it.getName() + ": " + it.getDescription());
                t.addGroundItem(it);
            }
            c.lootAndEmpty();
        }
    }

    // Close an open chest
    private void closeChest(Square t) {
        Square.Chest c = t.getChest();
        if(c == null) {
            System.out.println("❌ No chest here.");
            return;
        }

        if (!c.isOpen()) {
            System.out.println("✅ The chest is already closed.");
            return;
        }

        c.close();
        System.out.println("✅ You close the chest.");
    }

    // Use an item from inventory
    private void useItem(String arg) {
        if(arg.isEmpty()) {
            System.out.println("❌ Use what?");
            return;
        }

        Item it = player.getInventory().findByName(arg);
        if(it == null) {
            System.out.println("❌ You don't have that item.");
            return;
        }

        switch(it.getType()) {
            case DRINK:
            case FOOD:
                int oldHp = player.getHp();
                player.heal(it.getPower());
                player.getInventory().remove(it);
                int healed = player.getHp() - oldHp;
                System.out.println("✅ You use " + it.getName() + " and heal " + healed + " HP.");

                // NEW: Funny use messages
                if (it.getName().toLowerCase().contains("cocoa")) {
                    System.out.println("☕ Ahhh, that's warm and delicious!");
                } else if (it.getName().toLowerCase().contains("cookie")) {
                    System.out.println("🍪 Crunch! That hit the spot!");
                }
                break;
            case USABLE:
                System.out.println("✅ You use " + it.getName() + ". " + it.getDescription());
                player.heal(it.getPower());
                player.getInventory().remove(it);
                if (it.getPower() > 0) {
                    System.out.println("✨ You feel magical energy course through you!");
                }
                break;
            case WEAPON:
            case COMBAT_ITEM:
                System.out.println("⚔️ You equip " + it.getName() + ".");
                System.out.println("Damage bonus: +" + it.getPower());
                break;
            case SANTA_SUIT:
                transformToSanta();
                player.getInventory().remove(it);
                break;
            case KEY:
                System.out.println("🔑 You examine the " + it.getName() + ".");
                System.out.println("Try OPEN <chest> with it.");
                break;
            default:
                System.out.println("❌ You can't use that right now.");
        }
    }

    // Transform player into Santa Claus
    private void transformToSanta() {
        if (player.hasSantaSuit() && !player.isSanta()) {
            player.transformToSanta();
        } else if (player.isSanta()) {
            System.out.println("🎅 You're already Santa! HO HO HO!");
        } else {
            System.out.println("❌ You need to find the Santa Suit first!");
        }
    }

    // Eat food item from inventory
    private void eat(String arg) {
        Item it = null;
        if(arg.isEmpty()) {
            it = player.getInventory().findFirstOfType(Item.Type.FOOD);
            if (it == null) it = player.getInventory().findFirstOfType(Item.Type.DRINK);
        } else {
            it = player.getInventory().findByName(arg);
        }

        if(it == null || (it.getType() != Item.Type.FOOD && it.getType() != Item.Type.DRINK)) {
            System.out.println("❌ You don't have any food or drink.");
            System.out.println("💡 Look for cookies, cocoa, or other treats!");
            return;
        }

        useItem(it.getName());
    }

    // Drink item from inventory (alias for eat)
    private void drink(String arg) {
        eat(arg);
    }

    // Choose weapon for final battle
    private void chooseWeapon(String arg) {
        if (!finalBattleActive) {
            System.out.println("❌ You can only choose weapons during the final battle!");
            return;
        }

        if(arg.isEmpty()) {
            System.out.println("❌ Choose which weapon?");
            System.out.println("Available weapons:");
            List<Item> weapons = player.getInventory().findWeapons();
            for (Item weapon : weapons) {
                System.out.println("  ⚔️ " + weapon.getName() + " (power: " + weapon.getPower() + ")");
            }
            return;
        }

        Item weapon = player.getInventory().findByName(arg);
        if (weapon == null ||
                (weapon.getType() != Item.Type.WEAPON && weapon.getType() != Item.Type.COMBAT_ITEM)) {
            System.out.println("❌ That's not a valid weapon.");
            return;
        }

        System.out.println("✅ You choose " + weapon.getName() + " for battle!");
        System.out.println("⚔️ Ready to face the Grinch!");
    }

    // Start the final battle with the Grinch
    private boolean startFinalBattle(Square tile) {
        System.out.println("\n" + "⚔️".repeat(30));
        System.out.println("           FINAL BATTLE: SANTA vs THE GRINCH");
        System.out.println("⚔️".repeat(30));
        System.out.println("The Grinch stands before you, ready to steal Christmas!");
        System.out.println("His eyes glow with mischief as he prepares to attack!\n");

        List<Item> weapons = player.getInventory().findWeapons();
        if (weapons.size() < 2) {
            System.out.println("❌ You need at least 2 weapons to fight the Grinch!");
            System.out.println("You only have " + weapons.size() + " weapon(s).");
            System.out.println("Pick up weapons from the ground!");
            return true;
        }

        System.out.println("You have " + weapons.size() + " weapons equipped!");
        System.out.println("Press Enter to begin the battle...");
        in.nextLine();

        return combat.engage(tile, true);
    }

    // Render map of current level
    private void renderMap() {
        int lvl = player.getZ();
        System.out.println("\n🗺️" + "=".repeat(50));
        System.out.println("           MAP - Level " + lvl + ": " + getLevelName(lvl));
        System.out.println("🗺️" + "=".repeat(50));
        System.out.println("Legend: P=You, E=Enemy, I=Item, C=Chest, G=Grinch");
        System.out.println("       W=Workshop, V=Village, R=Stable, C=Cloud, M=Mountain");
        System.out.println("       ?=Mysterious Area");
        System.out.println();

        for(int y = 0; y < World.Y; y++) {
            StringBuilder row = new StringBuilder();
            for(int x = 0; x < World.X; x++) {
                Square t = world.get(x, y, lvl);
                if (t == null) {
                    row.append("[?]");
                    continue;
                }

                if(x == player.getX() && y == player.getY()) {
                    row.append("[P]");
                } else if (finalBattleActive && lvl == 4 && grinch != null && grinch.isAlive()
                        && x == 2 && y == 2) {
                    row.append("[G]");
                } else {
                    // Check for alive enemies only
                    List<Enemy> aliveEnemies = t.getEnemies().stream()
                            .filter(e -> e.isAlive())
                            .toList();

                    if(!aliveEnemies.isEmpty()) {
                        row.append("[E]");
                    } else if(t.hasGroundItems()) {
                        row.append("[I]");
                    } else if(t.getChest() != null) {
                        row.append("[C]");
                    } else if (t.getName().contains("Workshop")) {
                        row.append("[W]");
                    } else if (t.getName().contains("Village")) {
                        row.append("[V]");
                    } else if (t.getName().contains("Stable") || t.getName().contains("Reindeer")) {
                        row.append("[R]");
                    } else if (t.getName().contains("Cloud")) {
                        row.append("[C]");
                    } else if (t.getName().contains("Mountain")) {
                        row.append("[M]");
                    } else if (t.getName().contains("Mysterious") || t.getName().contains("Unknown")) {
                        row.append("[?]");
                    } else {
                        row.append("[ ]");
                    }
                }
            }
            System.out.println(row.toString());
        }
    }

    // Load game from save file
    private void loadGame() {
        Player loaded = SaveLoad.load("savegame.txt");
        if(loaded != null) {
            player = loaded;
            System.out.println("✅ Game loaded successfully!");
            System.out.println("Location: Level " + player.getZ() + " - " + getLevelName(player.getZ()));
        }
    }

    // Confirm quit with player
    private boolean confirmQuit() {
        System.out.print("Are you sure you want to quit? (yes/no): ");
        String response = in.nextLine().trim().toLowerCase();
        return !response.equals("yes") && !response.equals("y");
    }

    // Victory sequence when Grinch is defeated
    private void winGame() {
        System.out.println("\n" + "🎉".repeat(30));
        System.out.println("        VICTORY! YOU DEFEATED THE GRINCH!");
        System.out.println("🎉".repeat(30));

        System.out.println("\n🎄" + "=".repeat(60) + "🎄");
        System.out.println("As the Grinch falls, his heart grows three sizes!");
        System.out.println("All the stolen presents magically reappear!");
        System.out.println("Christmas is SAVED!");
        System.out.println("🎄" + "=".repeat(60) + "🎄\n");

        // NEW: Gift locations section
        System.out.println("\n🎁" + "=".repeat(60) + "🎁");
        System.out.println("              STOLEN GIFTS HAVE BEEN RETURNED!");
        System.out.println("🎁" + "=".repeat(60) + "🎁");
        System.out.println("The gifts The Grinch stole are now located at:");
        System.out.println();
        System.out.println("1. 📦 STOLEN GIFTS CAVE - Coordinates (2,3,4)");
        System.out.println("   • Contains: Christmas presents for all good children");
        System.out.println();
        System.out.println("2. 📦 ABANDONED WORKSHOP - Coordinates (3,3,4)");
        System.out.println("   • Contains: Special magical gifts");
        System.out.println();
        System.out.println("3. 📦 GRINCH'S THRONE ROOM - Coordinates (2,0,4)");
        System.out.println("   • Contains: The rarest gifts he kept for himself");
        System.out.println();
        System.out.println("🎁 You can now explore and collect these gifts!");
        System.out.println("🎁 Use PICKUP command to collect them!");

        // NEW: Final stats
        System.out.println("\n📊 FINAL STATISTICS:");
        System.out.println("   Secret Santa Points: " + secretSantaPoints + "/3");
        System.out.println("   Total Gifts Found: " + giftsCollected);
        System.out.println("   Enemies Defeated: " +
                (enemiesDefeatedPerLevel[0] + enemiesDefeatedPerLevel[1] +
                        enemiesDefeatedPerLevel[2] + enemiesDefeatedPerLevel[3] + 1));
        System.out.println("   Final Health: " + player.getHp() + "/" + player.getMaxHp());

        System.out.println("\nThe elves cheer as you deliver presents worldwide!");
        System.out.println("Children everywhere wake up to find gifts under their trees!");
        System.out.println("\n🎅 HO HO HO! MERRY CHRISTMAS TO ALL! 🎅");

        System.out.println("\n" + "⭐".repeat(60));
        System.out.println("           CONGRATULATIONS! YOU WIN!");
        System.out.println("              THANK YOU FOR PLAYING!");
        System.out.println("⭐".repeat(60));
    }

    // Game over sequence when player is defeated
    private void printGameOver() {
        System.out.println("\n💀" + "=".repeat(50) + "💀");
        System.out.println("           GAME OVER - You have been defeated");
        System.out.println( "=".repeat(50) + "💀");
        System.out.println("\nThe Grinch stole Christmas...");
        System.out.println("But maybe next year, another hero will rise!");
        System.out.println("\n📊 Your Progress:");
        System.out.println("   Secret Santa Points: " + secretSantaPoints);
        System.out.println("   Gifts Collected: " + giftsCollected + "/" + totalGiftsNeeded);
        System.out.println("   Level Reached: " + getLevelName(player.getZ()));
    }

    // Print help menu with all commands
    private void printHelp() {
        System.out.println("\n🎄" + "=".repeat(60) + "🎄");
        System.out.println("                     GAME COMMANDS");
        System.out.println("🎄" + "=".repeat(60) + "🎄");

        System.out.println("\n📍 MOVEMENT:");
        System.out.println("  N, S, E, W           - Basic directions");
        System.out.println("  NE, NW, SE, SW       - Diagonal directions");
        System.out.println("  UP, DOWN             - Change levels");

        System.out.println("\n🎮 ACTIONS:");
        System.out.println("  LOOK                 - Look around carefully");
        System.out.println("  PICKUP/TAKE <item>   - Pick up an item");
        System.out.println("  DROP <item>          - Drop an item");
        System.out.println("  INVENTORY/INV        - Show inventory");
        System.out.println("  STATUS               - Show health and stats");

        System.out.println("\n🎁 INTERACTION:");
        System.out.println("  OPEN <key?>          - Open a chest");
        System.out.println("  CLOSE                - Close a chest");
        System.out.println("  USE <item>           - Use an item");
        System.out.println("  EAT <food>           - Eat food to heal");
        System.out.println("  DRINK <drink>        - Drink to heal");
        System.out.println("  TRANSFORM            - Become Santa");

        System.out.println("\n⚔️ COMBAT:");
        System.out.println("  CHOOSE <weapon>      - Choose weapon for final battle");
        System.out.println("  ATTACK               - Attack enemies");

        System.out.println("\n🗺️ SYSTEM:");
        System.out.println("  MAP                  - Show map");
        System.out.println("  SAVE                 - Save game");
        System.out.println("  LOAD                 - Load game");
        System.out.println("  HELP                 - Show this help");
        System.out.println("  QUIT/EXIT            - End game");

        // NEW: Help section for level system
        System.out.println("\n🏰 LEVEL SYSTEM:");
        System.out.println("• Defeat enemies on each level to unlock the next floor");
        System.out.println("• Level 0: Defeat 3 enemies to unlock Level 1");
        System.out.println("• Level 1: Defeat 2 enemies to unlock Level 2");
        System.out.println("• Level 2: Defeat 2 enemies to unlock Level 3");
        System.out.println("• Level 3: Defeat 2 enemies to unlock Level 4");
        System.out.println("• Level 4: Defeat the Grinch to win the game!");
        System.out.println("• You can always go DOWN to previous levels");
        System.out.println("• Check progress with STATUS command");

        // NEW: Help section for inventory management
        System.out.println("\n🎒 INVENTORY MANAGEMENT:");
        System.out.println("• You can leave items on the ground and come back later");
        System.out.println("• Items stay where you drop them");
        System.out.println("• Use MAP to remember locations");
        System.out.println("• Inventory capacity: 6 items");

        // NEW: Help section for new features
        System.out.println("\n✨ NEW FEATURES:");
        System.out.println("• Secret Santa surprises at hidden locations!");
        System.out.println("• Look for them at (3,3,0) and (1,1,2)");
        System.out.println("• Random cookie discoveries while exploring!");
        System.out.println("• Holiday weather and messages!");
        System.out.println("• Mysterious areas with random items!");

        System.out.println("\n🎯 OBJECTIVE:");
        System.out.println("1. Collect " + totalGiftsNeeded + " gifts in Elf Workshop (Level 0)");
        System.out.println("2. Find Santa Suit in Christmas Village (Level 1)");
        System.out.println("3. Use TRANSFORM to become Santa");
        System.out.println("4. Travel through Reindeer Stables (Level 2)");
        System.out.println("5. Gather magic in Cloud Kingdom (Level 3)");
        System.out.println("6. Defeat the Grinch on Mountain Peak (Level 4)");

        System.out.println("\n🎄" + "=".repeat(60) + "🎄");
    }
}
