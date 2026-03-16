package com.financetracker;



public class Main {

    public static void main(String[] args) {
        // Create a magic weapon
        MagicWeapon staff = new MagicWeapon("Mystic Staff", 1, 100, 1000, 50);

        // Create an armor
        Armor plateArmor = new Armor("Dragon Scale Armor", 1, 100, 800, 30);

        // Test magic weapon
        System.out.println("\n=== Testing Magic Weapon ===");
        staff.displayInfo();
        staff.use();
        staff.upgrade();
        staff.displayInfo();
        staff.repair();

        // Test armor
        System.out.println("\n=== Testing Armor ===");
        plateArmor.displayInfo();
        plateArmor.use();
        plateArmor.upgrade();
        plateArmor.displayInfo();
        plateArmor.repair();
    }
}
