package re.forestier.edu.rpg;

public class Affichage {

    private static final String INDENT = "\n   ";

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
}