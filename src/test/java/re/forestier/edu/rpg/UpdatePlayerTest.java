package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class UpdatePlayerTest {

    private player newPlayer(String classe) {
        return new player("Florian", "Grognak", classe, 100, new ArrayList<>());
    }

    // Prépare un joueur pour majFinDeTour
    private player joueurAvecPv(String classe, int pvActuels, int pvMax) {
        player p = newPlayer(classe);
        p.currenthealthpoints = pvActuels;
        p.healthpoints = pvMax;
        return p;
    }

    // =============== addXp ===============

    @Test
    void addXp_sansChangementDeNiveau_renvoieFalse() {
        player p = newPlayer("ARCHER");
        boolean aMonte = UpdatePlayer.addXp(p, 5);
        assertThat(aMonte, is(false));
        assertThat(p.getXp(), is(5));
        assertThat(p.inventory, is(empty()));
    }

    @Test
    void addXp_avecChangementDeNiveau_renvoieTrueEtDonneUnObjet() {
        player p = newPlayer("ARCHER");
        boolean aMonte = UpdatePlayer.addXp(p, 10);
        assertThat(aMonte, is(true));
        assertThat(p.retrieveLevel(), is(2));
        assertThat(p.inventory.size(), is(1));
    }

    @Test
    void addXp_archerNiveau2_metAJourLesCapacites() {
        player p = newPlayer("ARCHER");
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("CHA"), is(2));
        assertThat(p.abilities.get("VIS"), is(3)); // inchangé
    }

    @Test
    void addXp_archerProgressionJusquAuNiveau5() {
        player p = newPlayer("ARCHER");
        UpdatePlayer.addXp(p, 27);   // niveau 3
        assertThat(p.abilities.get("ATK"), is(3));
        UpdatePlayer.addXp(p, 30);   // 57 -> niveau 4
        assertThat(p.abilities.get("DEF"), is(2));
        UpdatePlayer.addXp(p, 54);   // 111 -> niveau 5
        assertThat(p.abilities.get("ATK"), is(4));
        assertThat(p.inventory.size(), is(3));
    }

    @Test
    void addXp_dwarfNiveau2_metAJourLesCapacites() {
        player p = newPlayer("DWARF");
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("ALC"), is(5));
    }

    @Test
    void addXp_adventurerNiveau2_capacitesInchangees_bugActuel() {
        // BUG connu : le niveau 2 de l'aventurier ne change rien
        player p = newPlayer("ADVENTURER");
        boolean aMonte = UpdatePlayer.addXp(p, 10);
        assertThat(aMonte, is(true));
        assertThat(p.abilities.get("INT"), is(2));
        assertThat(p.abilities.get("CHA"), is(3));
        assertThat(p.abilities.size(), is(4));
    }

    @Test
    void addXp_adventurerNiveau3() {
        player p = newPlayer("ADVENTURER");
        UpdatePlayer.addXp(p, 27);
        assertThat(p.abilities.get("ATK"), is(5));
        assertThat(p.abilities.get("ALC"), is(1));
    }

    @Test
    void addXp_sautDePlusieursNiveaux_seulLeDernierNiveauEstApplique() {
        player p = newPlayer("ARCHER");
        UpdatePlayer.addXp(p, 111);  // niveau 1 -> 5 d'un coup
        assertThat(p.retrieveLevel(), is(5));
        assertThat(p.inventory.size(), is(1));           // un seul objet
        assertThat(p.abilities.get("ATK"), is(4));       // niveau 5 appliqué
        assertThat(p.abilities.get("DEF"), nullValue()); // niveaux 2 et 4 sautés
    }

    // =============== majFinDeTour ===============

    @Test
    void majFinDeTour_joueurKO_rienNeChange() {
        player p = joueurAvecPv("DWARF", 0, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(0));
    }

    @Test
    void majFinDeTour_joueurKO_afficheUnMessage() {
        PrintStream consoleOriginale = System.out;
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sortie));   // on capture la console
        try {
            player p = joueurAvecPv("DWARF", 0, 100);
            UpdatePlayer.majFinDeTour(p);
        } finally {
            System.setOut(consoleOriginale);      // on la remet toujours en place
        }
        assertThat(sortie.toString(), containsString("Le joueur est KO !"));
    }

    @Test
    void majFinDeTour_dwarfSousLaMoitie_gagne1() {
        player p = joueurAvecPv("DWARF", 40, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(41));
    }

    @Test
    void majFinDeTour_dwarfAvecHolyElixir_gagne2() {
        player p = joueurAvecPv("DWARF", 40, 100);
        p.inventory.add("Holy Elixir");
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(42));
    }

    @Test
    void majFinDeTour_archerSousLaMoitie_gagne1() {
        player p = joueurAvecPv("ARCHER", 40, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(41));
    }

    @Test
    void majFinDeTour_archerAvecMagicBow_bonusSupplementaire() {
        // 40 + 1 = 41, puis 41 + (41/8 - 1) = 41 + 4 = 45
        player p = joueurAvecPv("ARCHER", 40, 100);
        p.inventory.add("Magic Bow");
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(45));
    }

    @Test
    void majFinDeTour_adventurerNiveauInferieurA3_gagne1() {
        // +2 puis -1 car niveau < 3
        player p = joueurAvecPv("ADVENTURER", 40, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(41));
    }

    @Test
    void majFinDeTour_adventurerNiveau3_gagne2() {
        player p = joueurAvecPv("ADVENTURER", 40, 100);
        p.xp = 27; // niveau 3
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(42));
    }

    @Test
    void majFinDeTour_exactementLaMoitie_rienNeChange() {
        player p = joueurAvecPv("DWARF", 50, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(50));
    }

    @Test
    void majFinDeTour_auDessusDuMax_ramenerAuMax() {
        player p = joueurAvecPv("DWARF", 120, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(100));
    }

    @Test
    void majFinDeTour_exactementAuMax_resteAuMax() {
        player p = joueurAvecPv("DWARF", 100, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(100));
    }

    @Test
    void majFinDeTour_soinQuiDepasseLeMax_plafonne() {
        // Cas artificiel : seul moyen d'atteindre le plafonnement final
        // pvMax = 0, pv = -1 -> le nain soigne de 2 -> 1, puis ramené à 0
        player p = joueurAvecPv("DWARF", -1, 0);
        p.inventory.add("Holy Elixir");
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(0));
    }
}