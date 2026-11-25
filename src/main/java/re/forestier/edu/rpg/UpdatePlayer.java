package re.forestier.edu.rpg;

import java.util.Map;
import java.util.Random;
import java.util.List;

public class UpdatePlayer {

    private static final Random RANDOM = new Random();

    private static final List<Item> OBJECT_LIST = List.of(
        new Item("Lookout Ring", "Prevents surprise attacks", 1, 40),
        new Item("Scroll of Stupidity", "INT-2 when applied to an enemy", 1, 20),
        new Item("Draupnir", "Increases XP gained by 100%", 2, 100),
        new Item("Magic Charm", "Magic +10 for 5 rounds", 1, 30),
        new Item("Rune Staff of Curse", "May burn your ennemies... Or yourself. Who knows?", 4, 60),
        new Item("Combat Edge", "Well, that's an edge", 3, 45),
        new Item("Holy Elixir", "Recover your HP", 1, 30)
    );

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
        ),
        "GOBLIN", Map.of(
            1, Map.of("INT", 2, "ATK", 2, "ALC", 1),
            2, Map.of("ATK", 3, "ALC", 4),
            3, Map.of("VIS", 1),
            4, Map.of("DEF", 1),
            5, Map.of("DEF", 2, "ATK", 4)
        )
    );

    /**
     * Chaque niveau ne liste que les capacités ajoutées ou améliorées à ce niveau :
     * elles s'ajoutent à celles déjà acquises (une valeur existante est remplacée).
     */
    public static Map<String, Integer> abilitiesFor(String avatarClass, int level) {
        return ABILITIES_PER_CLASS_AND_LEVEL.get(avatarClass).get(level);
    }

    /**
     * Renvoie true si le joueur change de niveau. Il reçoit alors un objet aléatoire
     * et les capacités de son nouveau niveau : seulement celles du dernier niveau
     * atteint s'il en saute plusieurs.
     */
    public static boolean addXp(Player player, int xp) {
        int currentLevel = player.retrieveLevel();
        player.xp += xp;
        int newLevel = player.retrieveLevel();

        if (newLevel == currentLevel) {
            return false;
        }

        player.inventory.add(OBJECT_LIST.get(RANDOM.nextInt(OBJECT_LIST.size())));
        player.abilities.putAll(abilitiesFor(player.getAvatarClass(), newLevel));
        return true;
    }

    /**
     * Un joueur sous la moitié de ses PV est soigné selon sa classe, puis ses PV
     * sont plafonnés à leur maximum. Un joueur à 0 PV est KO et n'est pas soigné.
     */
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

    /**
     * Archer avec arc magique : +1 PV puis +(PV/8 - 1), soit (PV + 1) / 8 au total.
     * Le cas default est inatteignable (classe toujours valide) mais exigé par le switch.
     */
    private static int healAmount(Player player) {
        int current = player.currentHealthPoints;
        return switch (player.getAvatarClass()) {
            case "DWARF" -> player.hasItem("Holy Elixir") ? 2 : 1;
            case "ARCHER" -> player.hasItem("Magic Bow") ? (current + 1) / 8 : 1;
            case "ADVENTURER" -> player.retrieveLevel() < 3 ? 1 : 2;
            default -> 0;
        };
    }
}