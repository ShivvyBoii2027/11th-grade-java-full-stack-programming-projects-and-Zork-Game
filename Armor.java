/*
 *  Steven Park
 * 2026-01-14
 * Period 6
 * Abstract Classes and Interfaces
 */
package com.financetracker;

public class Armor extends Equipment {

    private int defense;

    // Default constructor
    public Armor(String name, int level, int durability, int price, int defense) {
        super(name, level, durability, price);
        this.defense = defense;
    }

    @Override
    public void use() {
        this.durability -= 5;
        System.err.println(name + " blocks an attack! Defense: " + defense);
    }

    @Override
    public void upgrade() {
        this.level += 1;
        this.defense += 15;
        System.out.println(name + " has been upgraded to level " + level + "! Defense increased to " + defense);
    }

    @Override
    public void displayInfo() {
        System.out.println("Armor: " + name);
        System.out.println("Level: " + level);
        System.out.println("Durability: " + durability);
        System.out.println("Price: " + price);
        System.out.println("Defense: " + defense);
    }
}
