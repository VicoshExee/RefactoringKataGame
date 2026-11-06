package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerTest {

    private player newPlayer(String classe) {
        return new player("Florian", "Grognak", classe, 100, new ArrayList<>());
    }

    // Crée un joueur avec une XP donnée et renvoie son niveau
    private int niveauPourXp(int xp) {
        player p = newPlayer("ARCHER");
        p.xp = xp;
        return p.retrieveLevel();
    }

    // ---------- removeMoney ----------

    @Test
    void removeMoney_peutDescendreExactementAZero() {
        player p = newPlayer("ARCHER");
        p.removeMoney(100);
        assertThat(p.money, is(0));
    }

    @Test
    void removeMoney_refuseUnSoldeNegatif() {
        player p = newPlayer("ARCHER");
        assertThrows(IllegalArgumentException.class, () -> p.removeMoney(101));
    }

    @Test
    void removeMoney_retireLeMontant() {
        player p = newPlayer("ARCHER");
        p.removeMoney(30);
        assertThat(p.money, is(70));
    }

    // ---------- Constructeur ----------

    @Test
    void constructeur_classeValide_remplitLesChamps() {
        player p = newPlayer("DWARF");
        assertThat(p.playerName, is("Florian"));
        assertThat(p.Avatar_name, is("Grognak"));
        assertThat(p.getAvatarClass(), is("DWARF"));
        assertThat(p.money, is(100));
        assertThat(p.inventory, is(empty()));
        assertThat(p.getXp(), is(0));
    }

    @Test
    void constructeur_classeInvalide_laisseLesChampsVides() {
        player p = newPlayer("GOBLIN");
        assertThat(p.playerName, nullValue());
        assertThat(p.Avatar_name, nullValue());
        assertThat(p.getAvatarClass(), nullValue());
        assertThat(p.money, nullValue());
        assertThat(p.inventory, nullValue());
        assertThat(p.abilities, nullValue());
    }

    @Test
    void constructeur_archer_capacitesNiveau1() {
        player p = newPlayer("ARCHER");
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.get("CHA"), is(1));
        assertThat(p.abilities.get("VIS"), is(3));
        assertThat(p.abilities.size(), is(4));
    }

    @Test
    void constructeur_dwarf_capacitesNiveau1() {
        player p = newPlayer("DWARF");
        assertThat(p.abilities.get("ALC"), is(4));
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.size(), is(3));
    }

    @Test
    void constructeur_adventurer_capacitesNiveau1() {
        // Comportement ACTUEL (buggé) : les valeurs du niveau 2 (INT=2, CHA=3)
        // écrasent celles du niveau 1 dans abilitiesPerTypeAndLevel()
        player p = newPlayer("ADVENTURER");
        assertThat(p.abilities.get("INT"), is(2));
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.get("CHA"), is(3));
        assertThat(p.abilities.size(), is(4));
    }

    // ---------- addMoney ----------

    @Test
    void addMoney_ajouteLeMontant() {
        player p = newPlayer("ARCHER");
        p.addMoney(50);
        assertThat(p.money, is(150));
    }

    @Test
    void addMoney_zeroNeChangeRien() {
        player p = newPlayer("ARCHER");
        p.addMoney(0);
        assertThat(p.money, is(100));
    }

    // ---------- retrieveLevel (chaque seuil, des deux côtés) ----------

    @Test
    void retrieveLevel_niveau1() {
        assertThat(niveauPourXp(0), is(1));
        assertThat(niveauPourXp(9), is(1));
    }

    @Test
    void retrieveLevel_niveau2() {
        assertThat(niveauPourXp(10), is(2));
        assertThat(niveauPourXp(26), is(2));
    }

    @Test
    void retrieveLevel_niveau3() {
        assertThat(niveauPourXp(27), is(3));
        assertThat(niveauPourXp(56), is(3));
    }

    @Test
    void retrieveLevel_niveau4() {
        assertThat(niveauPourXp(57), is(4));
        assertThat(niveauPourXp(110), is(4));
    }

    @Test
    void retrieveLevel_niveau5() {
        assertThat(niveauPourXp(111), is(5));
        assertThat(niveauPourXp(1000), is(5));
    }

    // ---------- getXp ----------

    @Test
    void getXp_renvoieLXp() {
        player p = newPlayer("ARCHER");
        p.xp = 42;
        assertThat(p.getXp(), is(42));
    }
}