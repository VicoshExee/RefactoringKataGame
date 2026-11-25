package re.forestier.edu.rpg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class Player {
    public String playerName;
    public String avatarName;
    private String avatarClass;

    public Integer money;

    public int healthPoints;
    public int currentHealthPoints;
    protected int xp;

    public HashMap<String, Integer> abilities;
    public ArrayList<Item> inventory;

    /**
     * XP nécessaire pour atteindre les niveaux 2 à 5.
     * Formule : (niveau - 1) * 10 + (niveau * seuil précédent) / 4.
     */
    private static final int[] LEVEL_THRESHOLDS = {10, 27, 57, 111};
    private static final Set<String> VALID_CLASSES = Set.of("ARCHER", "ADVENTURER", "DWARF","GOBLIN");
    public static final int MAX_WEIGHT = 67;

    /**
     * Si la classe n'est pas ARCHER, ADVENTURER ou DWARF, le joueur n'est pas
     * initialisé : tous ses champs restent à null.
     * Les capacités de niveau 1 sont copiées élément par élément pour conserver
     * l'ordre d'affichage attendu par GlobalTest.
     */
    public Player(String playerName, String avatarName, String avatarClass, int money, ArrayList<Item> inventory) {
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

    /**
     * Lève une IllegalArgumentException si le joueur n'a pas assez d'argent.
     */
    public void removeMoney(int amount) {
        if (money - amount < 0) {
            throw new IllegalArgumentException("Player can't have a negative money!");
        }
        money -= amount;
    }

    public void addMoney(int amount) {
        money += amount;
    }
    
    public boolean hasItem(String itemName) {
        return inventory.stream().anyMatch(item -> item.name().equals(itemName) == true);
    }

    public int currentWeight() {
        int total = 0;
        for (Item item : inventory) {
            total = total + item.weight();
        }
        return total;
    }

    public boolean addItem(Item item) {
        if (currentWeight() + item.weight() > MAX_WEIGHT) {
            return false;
        } else {
            inventory.add(item);
            return true;
        }
    }

    public boolean sell(Item item) {
        if (inventory.contains(item) == false) {
            return false;
        }
        inventory.remove(item);
        addMoney(item.sellPrice());
        return true;
    }

    /**
     * Le niveau va de 1 à 5 ; il est calculé à partir de l'expérience totale.
     */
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
    
    public int xpToNextLevel() {
        int level = retrieveLevel();
        if (level > LEVEL_THRESHOLDS.length) {
            return 0;
        }
        return LEVEL_THRESHOLDS[level - 1] - xp;
    }
}
