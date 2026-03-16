
package HolidayZork;

import java.io.*;

// Save and load system for persisting game state
public class SaveLoad {
    // Save player data to file
    public static void save(String filename, Player p) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            // Save basic player information
            pw.println("x=" + p.getX());
            pw.println("y=" + p.getY());
            pw.println("z=" + p.getZ());
            pw.println("hp=" + p.getHp());
            pw.println("maxhp=" + p.getMaxHp());
            pw.println("santa=" + p.isSanta());
            pw.println("hassuit=" + p.hasSantaSuit());

            // Save inventory information
            pw.println("inv_count=" + p.getInventory().size());
            int i = 0;
            for (Item it : p.getInventory().list()) {
                pw.println("item." + i + ".id=" + it.getId());
                pw.println("item." + i + ".name=" + it.getName());
                pw.println("item." + i + ".type=" + it.getType());
                pw.println("item." + i + ".power=" + it.getPower());
                i++;
            }

            System.out.println("✅ Game saved to " + filename);
        } catch (IOException e) {
            System.out.println("❌ Save failed: " + e.getMessage());
        }
    }

    // Load player data from file
    public static Player load(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            // Default values if not found in save file
            int x = 2, y = 2, z = 0;
            int hp = 100, maxHp = 100;
            boolean isSanta = false, hasSuit = false;
            int invCount = 0;

            // Read file line by line
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("x=")) x = Integer.parseInt(line.substring(2));
                else if (line.startsWith("y=")) y = Integer.parseInt(line.substring(2));
                else if (line.startsWith("z=")) z = Integer.parseInt(line.substring(2));
                else if (line.startsWith("hp=")) hp = Integer.parseInt(line.substring(3));
                else if (line.startsWith("maxhp=")) maxHp = Integer.parseInt(line.substring(6));
                else if (line.startsWith("santa=")) isSanta = Boolean.parseBoolean(line.substring(6));
                else if (line.startsWith("hassuit=")) hasSuit = Boolean.parseBoolean(line.substring(8));
                else if (line.startsWith("inv_count=")) invCount = Integer.parseInt(line.substring(10));
            }

            // Create new player with saved position
            Player p = new Player(x, y, z, 6);
            p.moveTo(x, y, z);

            // Simplified Santa state restoration
            if (isSanta) {
                p = new Player(x, y, z, 6);
                // Note: Full Santa state restoration would need more implementation
            }

            // Restore health
            p.heal(hp - p.getHp());
            System.out.println("✅ Loaded player at Level " + z);
            return p;

        } catch (Exception e) {
            System.out.println("❌ Load failed: " + e.getMessage());
            return null;
        }
    }
}
