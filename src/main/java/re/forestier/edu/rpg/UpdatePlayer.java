package re.forestier.edu.rpg;

import java.util.Map;
import java.util.Random;

public class UpdatePlayer {

    private static final Random RANDOM = new Random();

    private static final String[] OBJECT_LIST = {
        "Lookout Ring : Prevents surprise attacks",
        "Scroll of Stupidity : INT-2 when applied to an enemy",
        "Draupnir : Increases XP gained by 100%",
        "Magic Charm : Magic +10 for 5 rounds",
        "Rune Staff of Curse : May burn your ennemies... Or yourself. Who knows?",
        "Combat Edge : Well, that's an edge",
        "Holy Elixir : Recover your HP"
    };

    private static final Map<String, Map<Integer, Map<String, Integer>>> ABILITIES_PER_CLASS_AND_LEVEL = Map.of(
        "ADVENTURER", Map.of(
            1, Map.of("INT", 1, "DEF", 1, "ATK", 3, "CHA", 2),
            2, Map.of("INT", 2, "CHA", 3),
            3, Map.of("ATK", 5, "ALC", 1),
            4, Map.of("DEF", 3),
            5, Map.of("VIS", 1, "DEF", 4)
        ),
        "ARCHER", Map.of(
            1, Map.of("INT", 1, "ATK", 3, "CHA", 1, "VIS", 3),
            2, Map.of("DEF", 1, "CHA", 2),
            3, Map.of("ATK", 3),
            4, Map.of("DEF", 2),
            5, Map.of("ATK", 4)
        ),
        "DWARF", Map.of(
            1, Map.of("ALC", 4, "INT", 1, "ATK", 3),
            2, Map.of("DEF", 1, "ALC", 5),
            3, Map.of("ATK", 4),
            4, Map.of("DEF", 2),
            5, Map.of("CHA", 1)
        )
    );

    public static Map<String, Integer> abilitiesFor(String avatarClass, int level) {
        return ABILITIES_PER_CLASS_AND_LEVEL.get(avatarClass).get(level);
    }

    public static boolean addXp(Player player, int xp) {
        int currentLevel = player.retrieveLevel();
        player.xp += xp;
        int newLevel = player.retrieveLevel();

        if (newLevel == currentLevel) {
            return false;
        }

        player.inventory.add(OBJECT_LIST[RANDOM.nextInt(OBJECT_LIST.length)]);
        player.abilities.putAll(abilitiesFor(player.getAvatarClass(), newLevel));
        return true;
    }

    public static void endofTurn(Player player) {
        if (player.currentHealthPoints == 0) {
            System.out.println("Le joueur est KO !");
            return;
        }

        if (player.currentHealthPoints < player.healthPoints / 2) {
            player.currentHealthPoints += healAmount(player);
        }

        player.currentHealthPoints = Math.min(player.currentHealthPoints, player.healthPoints);
    }

    private static int healAmount(Player player) {
        int current = player.currentHealthPoints;
        return switch (player.getAvatarClass()) {
            case "DWARF" -> player.inventory.contains("Holy Elixir") ? 2 : 1;
            case "ARCHER" -> player.inventory.contains("Magic Bow") ? (current + 1) / 8 : 1;
            case "ADVENTURER" -> player.retrieveLevel() < 3 ? 1 : 2;
            default -> 0;
        };
    }
}