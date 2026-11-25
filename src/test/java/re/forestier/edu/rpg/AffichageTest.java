package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class AffichageTest {

    @Test
    void afficherJoueur_contientToutesLesInfos() {
        Player p = new Player("Florian", "Grognak", "ARCHER", 100, new ArrayList<>());
        p.xp = 12;
        p.inventory.add(new Item("Magic Bow", "Arc enchanté", 3, 50));

        String affichage = Affichage.displayPlayer(p);

        assertThat(affichage, startsWith("Joueur Grognak joué par Florian"));
        assertThat(affichage, containsString("Niveau : 2 (XP totale : 12)"));
        assertThat(affichage, containsString("Capacités :"));
        assertThat(affichage, containsString("   VIS : 3"));
        assertThat(affichage, containsString("Inventaire :"));
        assertThat(affichage, endsWith("   Magic Bow : Arc enchanté"));
    }

    @Test
    void afficherJoueur_inventaireVide_finitParInventaire() {
        Player p = new Player("Florian", "Grognak", "DWARF", 100, new ArrayList<>());
        String affichage = Affichage.displayPlayer(p);
        assertThat(affichage, endsWith("Inventaire :"));
    }

    @Test
    void constructeursParDefaut() {
        assertThat(new Affichage(), notNullValue());
        assertThat(new UpdatePlayer(), notNullValue());
    }

    @Test
    void displayPlayerMarkdown_avecObjetsEtPointsDeVie() {
        Player p = new Player("Florian", "Grognak", "ARCHER", 100, new ArrayList<>());
        p.healthPoints = 30;
        p.currentHealthPoints = 25;
        p.addItem(new Item("Magic Bow", "Arc enchanté", 3, 50));

        String markdown = Affichage.displayPlayerMarkdown(p);

        assertThat(markdown, startsWith("# 🏹 Grognak"));
        assertThat(markdown, containsString("> **Archer** de niveau **1**, joué par *Florian*"));
        assertThat(markdown, containsString("| 1 | 0 | 10 XP | 25 / 30 | 100 | 3 / 67 |"));
        assertThat(markdown, containsString(
            "| ATK | ■■■□□ 3 |\n| CHA | ■□□□□ 1 |\n| INT | ■□□□□ 1 |\n| VIS | ■■■□□ 3 |"));
        assertThat(markdown, endsWith("* **Magic Bow** — *Arc enchanté* (poids 3, valeur 50)"));
    }

    @Test
    void displayPlayerMarkdown_niveauMax() {
        Player p = new Player("Florian", "Grognak", "DWARF", 100, new ArrayList<>());
        p.xp = 111;

        String markdown = Affichage.displayPlayerMarkdown(p);

        assertThat(markdown, startsWith("# 🪓 Grognak"));
        assertThat(markdown, containsString("| Niveau max |"));
    }
}