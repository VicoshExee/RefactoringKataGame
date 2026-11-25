package re.forestier.edu.rpg;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Affichage {

    private static final String INDENT = "\n   ";
    private static final int MAX_ABILITY = 5;
    private static final Map<String, String> CLASS_LABELS = Map.of(
        "ADVENTURER", "Aventurier",
        "ARCHER", "Archer",
        "DWARF", "Nain",
        "GOBLIN", "Gobelin"
    );
    private static final Map<String, String> CLASS_ICONS = Map.of(
        "ADVENTURER", "🧭",
        "ARCHER", "🏹",
        "DWARF", "🪓",
        "GOBLIN", "👺"
    );

    /**
     * Les capacités sont affichées dans l'ordre de la HashMap du joueur (ordre non trié),
     * ordre sur lequel repose GlobalTest.
     */
    public static String displayPlayer(Player player) {
        StringBuilder sb = new StringBuilder();

        sb.append("Joueur ").append(player.avatarName)
          .append(" joué par ").append(player.playerName);
        sb.append("\nNiveau : ").append(player.retrieveLevel())
          .append(" (XP totale : ").append(player.xp).append(")");

        sb.append("\n\nCapacités :");
        player.abilities.forEach((name, level) ->
            sb.append(INDENT).append(name).append(" : ").append(level));

        sb.append("\n\nInventaire :");
        player.inventory.forEach(item ->
            sb.append(INDENT).append(item.name()).append(" : ").append(item.description()));
        return sb.toString();
    }

    public static String displayPlayerMarkdown(Player player) {
        StringBuilder sb = new StringBuilder();
        String avatarClass = player.getAvatarClass();

        sb.append("# ").append(CLASS_ICONS.get(avatarClass)).append(" ").append(player.avatarName).append("\n\n");
        sb.append("> **").append(CLASS_LABELS.get(avatarClass))
          .append("** de niveau **").append(player.retrieveLevel())
          .append("**, joué par *").append(player.playerName).append("*\n\n");
        sb.append("---\n\n");

        sb.append("## 📊 Statistiques\n\n");
        sb.append("| Niveau | XP totale | Prochain niveau | PV | Argent | Poids porté |\n");
        sb.append("|:---:|:---:|:---:|:---:|:---:|:---:|\n");
        sb.append("| ").append(player.retrieveLevel())
          .append(" | ").append(player.xp)
          .append(" | ").append(nextLevelText(player))
          .append(" | ").append(player.currentHealthPoints).append(" / ").append(player.healthPoints)
          .append(" | ").append(player.money)
          .append(" | ").append(player.currentWeight()).append(" / ").append(Player.MAX_WEIGHT)
          .append(" |\n\n");

        sb.append("## 💪 Capacités\n\n");
        sb.append("| Capacité | Valeur |\n");
        sb.append("|:---|:---|\n");
        new TreeMap<>(player.abilities).forEach((name, value) ->
            sb.append("| ").append(name).append(" | ").append(abilityBar(value)).append(" ").append(value).append(" |\n"));

        sb.append("\n## 🎒 Inventaire\n\n");
        if (player.inventory.isEmpty()) {
            sb.append("*Aucun objet.*");
        } else {
            sb.append(player.inventory.stream()
                .map(item -> "* **" + item.name() + "** — *" + item.description()
                    + "* (poids " + item.weight() + ", valeur " + item.value() + ")")
                .collect(Collectors.joining("\n")));
        }

        return sb.toString();
    }

    private static String nextLevelText(Player player) {
        int xpNeeded = player.xpToNextLevel();
        return xpNeeded == 0 ? "Niveau max" : xpNeeded + " XP";
    }

    private static String abilityBar(int value) {
        return "■".repeat(value) + "□".repeat(Math.max(0, MAX_ABILITY - value));
    }
}