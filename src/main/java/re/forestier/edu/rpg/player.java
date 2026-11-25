package re.forestier.edu.rpg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class player {
    public String playerName;
    public String avatarName;
    private String avatarClass;

    public Integer money;

    public int healthPoints;
    public int currentHealthPoints;
    protected int xp;

    public HashMap<String, Integer> abilities;
    public ArrayList<String> inventory;

    private static final int[] LEVEL_THRESHOLDS = {10, 27, 57, 111};
    private static final Set<String> VALID_CLASSES = Set.of("ARCHER", "ADVENTURER", "DWARF");

    public player(String playerName, String avatarName, String avatarClass, int money, ArrayList<String> inventory) {
        if (!VALID_CLASSES.contains(avatarClass)) {
            return;
        }

        this.playerName = playerName;
        this.avatarName = avatarName;
        this.avatarClass = avatarClass;
        this.money = money;
        this.inventory = inventory;
        this.abilities = new HashMap<>();
        UpdatePlayer.abilitiesFor(avatarClass, 1).forEach(this.abilities::put);
    }

    public String getAvatarClass() {
        return avatarClass;
    }

    public void removeMoney(int amount) {
        if (money - amount < 0) {
            throw new IllegalArgumentException("Player can't have a negative money!");
        }
        money -= amount;
    }

    public void addMoney(int amount) {
        money += amount;
    }

    public int retrieveLevel() {
        int level = 1;
        for (int threshold : LEVEL_THRESHOLDS) {
            if (xp >= threshold) {
                level++;
            }
        }
        return level;
    }

    public int getXp() {
        return this.xp;
    }
}
