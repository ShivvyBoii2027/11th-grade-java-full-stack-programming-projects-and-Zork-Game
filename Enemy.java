package HolidayZork;

/**
 * Basic enemy model for the game
 * Represents hostile creatures that player can fight
 * Has simple AI for turn-based combat
 */
public class Enemy {
    // Enemy name
    private final String name;
    // Current health points
    private int hp;
    // Base attack damage
    private final int attack;

    // Constructor to create new enemy
    public Enemy(String name, int hp, int attack){
        this.name = name;
        this.hp = hp;
        this.attack = attack;
    }

    // Get enemy name
    public String getName(){ return name; }

    // Get current health
    public int getHp(){ return hp; }

    // Get base attack damage
    public int getAttack(){ return attack; }

    // Apply damage to enemy
    public void damage(int d){ hp -= d; }

    // Check if enemy is still alive
    public boolean isAlive(){ return hp > 0; }

    // Simple AI: returns damage dealt this turn
    // Can be overridden for special enemy types
    public int takeTurn(){
        // Base attack with small random variation
        return attack + (int)(Math.random()*3);
    }

    // String representation of enemy
    @Override
    public String toString(){ return name + " (HP:" + hp + ", atk:" + attack + ")"; }
}
