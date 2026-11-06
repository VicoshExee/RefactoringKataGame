package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class AffichageTest {

    @Test
    void afficherJoueur_contientToutesLesInfos() {
        player p = new player("Florian", "Grognak", "ARCHER", 100, new ArrayList<>());
        p.xp = 12; // niveau 2
        p.inventory.add("Magic Bow");

        String affichage = Affichage.afficherJoueur(p);

        assertThat(affichage, startsWith("Joueur Grognak joué par Florian"));
        assertThat(affichage, containsString("Niveau : 2 (XP totale : 12)"));
        assertThat(affichage, containsString("Capacités :"));
        assertThat(affichage, containsString("   VIS : 3"));
        assertThat(affichage, containsString("Inventaire :"));
        assertThat(affichage, endsWith("   Magic Bow"));
    }

    @Test
    void afficherJoueur_inventaireVide_finitParInventaire() {
        player p = new player("Florian", "Grognak", "DWARF", 100, new ArrayList<>());
        String affichage = Affichage.afficherJoueur(p);
        assertThat(affichage, endsWith("Inventaire :"));
    }

    @Test
    void constructeursParDefaut() {
        // Couvre les constructeurs implicites des classes utilitaires
        assertThat(new Affichage(), notNullValue());
        assertThat(new UpdatePlayer(), notNullValue());
    }
}