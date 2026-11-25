package re.forestier.edu;
import re.forestier.edu.rpg.Affichage;
import re.forestier.edu.rpg.Item;
import re.forestier.edu.rpg.UpdatePlayer;
import re.forestier.edu.rpg.Player;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Player firstPlayer = new Player("Florian", "Ruzberg de Rivehaute", "DWARF", 200, new ArrayList<>());
        firstPlayer.addMoney(400);
        firstPlayer.healthPoints = 50;
        firstPlayer.currentHealthPoints = 35;
        firstPlayer.addItem(new Item("Holy Elixir", "Recover your HP", 1, 30));

        UpdatePlayer.addXp(firstPlayer, 15);
        System.out.println(Affichage.displayPlayer(firstPlayer));
        System.out.println("------------------");
        UpdatePlayer.addXp(firstPlayer, 20);
        System.out.println(Affichage.displayPlayer(firstPlayer));
        System.out.println("------------------");
        System.out.println(Affichage.displayPlayerMarkdown(firstPlayer));
    }
}