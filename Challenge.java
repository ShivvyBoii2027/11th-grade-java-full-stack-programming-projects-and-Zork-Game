package HolidayZork;

// This class provides a backup/default world if CSV loading fails
// It's compatible with the new Item.Type enum
public class Challenge {
    // Create a default world with basic items and enemies
    public World createDefaultWorld() {
        World world = new World();

        // Add some default items to the world
        Square square;

        // Level 0 items (Elf Workshop)
        square = world.get(2, 1, 0);
        if (square != null) {
            square.addGroundItem(new Item("toy_list", "Toy List",
                    "Santa's list of toys", Item.Type.GIFT, 0, 2, 1, 0));
        }

        // Level 1 items (Christmas Village - Santa Suit location)
        square = world.get(2, 0, 1);
        if (square != null) {
            square.addGroundItem(new Item("santa_suit", "Santa Suit",
                    "Complete Santa outfit", Item.Type.SANTA_SUIT, 0, 2, 0, 1));
        }

        // Level 4 final battle weapons (Grinch's Mountain)
        square = world.get(2, 2, 4);
        if (square != null) {
            square.addGroundItem(new Item("candy_cane_sword", "Candy Cane Sword",
                    "Enchanted candy cane weapon", Item.Type.COMBAT_ITEM, 8, 2, 2, 4));
            square.addGroundItem(new Item("present_bomb", "Present Bomb",
                    "Explosive gift", Item.Type.COMBAT_ITEM, 10, 2, 2, 4));
        }

        return world;
    }
}
