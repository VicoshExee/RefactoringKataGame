package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class UpdatePlayerTest {

    private Player newPlayer(String classe) {
        return new Player("Florian", "Grognak", classe, 100, new ArrayList<>());
    }

    private Player joueurAvecPv(String classe, int pvActuels, int pvMax) {
        Player p = newPlayer(classe);
        p.currentHealthPoints = pvActuels;
        p.healthPoints = pvMax;
        return p;
    }

    @Test
    void addXp_sansChangementDeNiveau_renvoieFalse() {
        Player p = newPlayer("ARCHER");
        boolean aMonte = UpdatePlayer.addXp(p, 5);
        assertThat(aMonte, is(false));
        assertThat(p.getXp(), is(5));
        assertThat(p.inventory, is(empty()));
    }

    @Test
    void addXp_avecChangementDeNiveau_renvoieTrueEtDonneUnObjet() {
        Player p = newPlayer("ARCHER");
        boolean aMonte = UpdatePlayer.addXp(p, 10);
        assertThat(aMonte, is(true));
        assertThat(p.retrieveLevel(), is(2));
        assertThat(p.inventory.size(), is(1));
    }

    @Test
    void addXp_archerNiveau2_metAJourLesCapacites() {
        Player p = newPlayer("ARCHER");
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("CHA"), is(2));
        assertThat(p.abilities.get("VIS"), is(3));
    }

    @Test
    void addXp_archerProgressionJusquAuNiveau5() {
        Player p = newPlayer("ARCHER");
        UpdatePlayer.addXp(p, 27); 
        assertThat(p.abilities.get("ATK"), is(3));
        UpdatePlayer.addXp(p, 30); 
        assertThat(p.abilities.get("DEF"), is(2));
        UpdatePlayer.addXp(p, 54); 
        assertThat(p.abilities.get("ATK"), is(4));
        assertThat(p.inventory.size(), is(3));
    }

    @Test
    void addXp_dwarfNiveau2_metAJourLesCapacites() {
        Player p = newPlayer("DWARF");
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("ALC"), is(5));
    }

        @Test
    void addXp_adventurerNiveau2_metAJourLesCapacites() {
        Player p = newPlayer("ADVENTURER");
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("CHA"), is(2));

        boolean aMonte = UpdatePlayer.addXp(p, 10);

        assertThat(aMonte, is(true));
        assertThat(p.abilities.get("INT"), is(2));
        assertThat(p.abilities.get("CHA"), is(3));
    }

    @Test
    void addXp_adventurerNiveau3() {
        Player p = newPlayer("ADVENTURER");
        UpdatePlayer.addXp(p, 27);
        assertThat(p.abilities.get("ATK"), is(5));
        assertThat(p.abilities.get("ALC"), is(1));
    }

    @Test
    void addXp_sautDePlusieursNiveaux_seulLeDernierNiveauEstApplique() {
        Player p = newPlayer("ARCHER");
        UpdatePlayer.addXp(p, 111);  
        assertThat(p.retrieveLevel(), is(5));
        assertThat(p.inventory.size(), is(1));   
        assertThat(p.abilities.get("ATK"), is(4));
        assertThat(p.abilities.get("DEF"), nullValue());
    }

    @Test
    void majFinDeTour_joueurKO_rienNeChange() {
        Player p = joueurAvecPv("DWARF", 0, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(0));
    }

    @Test
    void majFinDeTour_joueurKO_afficheUnMessage() {
        PrintStream consoleOriginale = System.out;
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sortie));
        try {
            Player p = joueurAvecPv("DWARF", 0, 100);
            UpdatePlayer.endofTurn(p);
        } finally {
            System.setOut(consoleOriginale);
        }
        assertThat(sortie.toString(), containsString("Le joueur est KO !"));
    }

    @Test
    void majFinDeTour_dwarfSousLaMoitie_gagne1() {
        Player p = joueurAvecPv("DWARF", 40, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(41));
    }

    @Test
    void majFinDeTour_dwarfAvecHolyElixir_gagne2() {
        Player p = joueurAvecPv("DWARF", 40, 100);
        p.inventory.add(new Item("Holy Elixir", "Recover your HP", 1, 30));
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(42));
    }

    @Test
    void majFinDeTour_archerSousLaMoitie_gagne1() {
        Player p = joueurAvecPv("ARCHER", 40, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(41));
    }

    @Test
    void majFinDeTour_archerAvecMagicBow_bonusSupplementaire() {
        Player p = joueurAvecPv("ARCHER", 40, 100);
        p.inventory.add(new Item("Magic Bow", "Arc enchanté", 3, 50));
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(45));
    }

    @Test
    void majFinDeTour_adventurerNiveauInferieurA3_gagne1() {
        Player p = joueurAvecPv("ADVENTURER", 40, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(41));
    }

    @Test
    void majFinDeTour_adventurerNiveau3_gagne2() {
        Player p = joueurAvecPv("ADVENTURER", 40, 100);
        p.xp = 27;
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(42));
    }

    @Test
    void majFinDeTour_exactementLaMoitie_rienNeChange() {
        Player p = joueurAvecPv("DWARF", 50, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(50));
    }

    @Test
    void majFinDeTour_auDessusDuMax_ramenerAuMax() {
        Player p = joueurAvecPv("DWARF", 120, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(100));
    }

    @Test
    void majFinDeTour_exactementAuMax_resteAuMax() {
        Player p = joueurAvecPv("DWARF", 100, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(100));
    }

    @Test
    void majFinDeTour_soinQuiDepasseLeMax_plafonne() {
        Player p = joueurAvecPv("DWARF", -1, 0);
        p.inventory.add(new Item("Holy Elixir", "Recover your HP", 1, 30));
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(0));
    }

    @Test
    void addXp_goblinProgressionJusquAuNiveau5() {
        Player p = newPlayer("GOBLIN");
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.get("ALC"), is(4));
        UpdatePlayer.addXp(p, 17);
        assertThat(p.abilities.get("VIS"), is(1));
        UpdatePlayer.addXp(p, 30);
        assertThat(p.abilities.get("DEF"), is(1));
        UpdatePlayer.addXp(p, 54);
        assertThat(p.abilities.get("DEF"), is(2));
        assertThat(p.abilities.get("ATK"), is(4));
        assertThat(p.abilities.get("INT"), is(2));
    }

    @Test
    void majFinDeTour_goblinSousLaMoitie_nEstPasSoigne() {
        Player p = joueurAvecPv("GOBLIN", 40, 100);
        UpdatePlayer.endofTurn(p);
        assertThat(p.currentHealthPoints, is(40));
    }
}