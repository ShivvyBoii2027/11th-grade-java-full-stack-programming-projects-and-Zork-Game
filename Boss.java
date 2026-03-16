
package HolidayZork;

/**
 * Boss - Grinch with special moves and phases
 * Extends the basic Enemy class with additional boss behaviors
 */
public class Boss extends Enemy {
    // Tracks which phase of the battle the boss is in
    private int phase = 1;

    // Constructor for creating a boss enemy
    public Boss(String name, int hp, int attack){
        super(name, hp, attack);
    }

    // Override takeTurn to add special boss behaviors
    @Override
    public int takeTurn(){
        int base = super.takeTurn();

        // Phase 1: Normal attacks
        // Phase 2 (low HP): Stronger attacks sometimes
        if(getHp() < 20 && Math.random() < 0.4) {
            System.out.println("The Grinch uses a vicious swipe!");
            return base + 6; // Extra damage when enraged
        }

        // Chance to taunt and regain health
        if (Math.random() < 0.2) {
            System.out.println("The Grinch taunts and regains a little energy!");
            // Regain some HP using reflection to access private field
            try {
                java.lang.reflect.Field hpField = Enemy.class.getDeclaredField("hp");
                hpField.setAccessible(true);
                hpField.set(this, Math.min(60, getHp()+4));
            } catch(Exception ignored){}
            return 0; // No damage this turn
        }

        return base;
    }
}
