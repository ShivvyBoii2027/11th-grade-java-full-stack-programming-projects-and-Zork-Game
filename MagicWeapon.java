/*
 *  Steven Park
 * 2026-01-14
 * Period 6
 * Abstract Classes and Interfaces
 */

package com.financetracker;

import java.util.ArrayList;
import java.util.List;



public class MagicWeapon extends Equipment implements Enchantable, Upgradeable {
    private final List<String> enchantments;
    private int upgradeLevel;
    private static final int MAX_UPGRADE_LEVEL = 10;
    private int magicPower;
    
    // Default constructor
    public MagicWeapon(String name, int level, int durability, int price, int magicPower) {
        super(name, level, durability, price);
        this.enchantments = new ArrayList<>();
        this.upgradeLevel = 0;
        this.magicPower = magicPower;
    }

    // Partial constructor
    public MagicWeapon(String name, int level, int durability, int price, List<String> enchantments, int magicPower) {
        super(name, level, durability, price);
        this.enchantments = enchantments;
        this.upgradeLevel = 0;
        this.magicPower = magicPower;
    }

    // Full constructor
    public MagicWeapon(String name, int level, int durability, int price, List<String> enchantments, int upgradeLevel, int magicPower) {
        super(name, level, durability, price);
        this.enchantments = enchantments;
        this.upgradeLevel = upgradeLevel;
        this.magicPower = magicPower;
    }

    @Override
    public void use() {
        this.durability -= 10;
        System.out.println(name + " casts a powerful spell! Magic Power: " + magicPower);
    }

    @Override
    public void addEnchantment(String enchantment) {
        if (!enchantments.contains(enchantment)) {
            enchantments.add(enchantment);
            System.out.println(enchantment + " added to " + name);
        }
    }

    @Override
    public void removeEnchantment(String enchantment) {
        if (enchantments.remove(enchantment)) {
            System.out.println(enchantment + " removed from " + name);
        }
    }

    @Override
    public boolean hasEnchantment(String enchantment) {
        return enchantments.contains(enchantment);
    }

    @Override
    public void upgrade() {
        this.level += 1;
        this.magicPower += 20;
        System.out.println(name + " has been upgraded to level " + level + "! Magic Power increased to " + magicPower);
    }

    @Override
    public void downgrade() {
        if (upgradeLevel > 0) {
            upgradeLevel--;
            level--;
            System.out.println(name + " downgraded to level " + upgradeLevel);
        }
    }

    @Override
    public int getUpgradeLevel() {
        return upgradeLevel;
    }

    @Override
    public boolean canUpgrade() {
        return upgradeLevel < MAX_UPGRADE_LEVEL;
    }

    @Override
    public void displayInfo() {
        System.out.println("Magic Weapon: " + name);
        System.out.println("Level: " + level);
        System.out.println("Durability: " + durability);
        System.out.println("Price: " + price);
        System.out.println("Magic Power: " + magicPower);
    }
} 