/*
 *  Steven Park
 * 2026-01-14
 * Period 6
 * Abstract Classes and Interfaces
 */
package com.financetracker;

public abstract class Equipment {

    protected String name;
    protected int level;
    protected int durability;
    protected int price;

    public Equipment(String name, int level, int durability, int price) {
        this.name = name;
        this.level = level;
        this.durability = durability;
        this.price = price;
    }

    // Abstract method that each equipment type must implement
    public abstract void use();

    // Abstract method for upgrading equipment
    public abstract void upgrade();

    // Abstract method for displaying equipment information
    public abstract void displayInfo();

    // Common methods for all equipment
    public void repair() {
        this.durability = 100;
        System.out.println(name + " has been repaired to full durability!");
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getDurability() {
        return durability;
    }

    public int getPrice() {
        return price;
    }
}
