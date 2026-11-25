package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerTest {

    private Player newPlayer(String classe) {
        return new Player("Florian", "Grognak", classe, 100, new ArrayList<>());
    }

    private int niveauPourXp(int xp) {
        Player p = newPlayer("ARCHER");
        p.xp = xp;
        return p.retrieveLevel();
    }

    @Test
    void removeMoney_peutDescendreExactementAZero() {
        Player p = newPlayer("ARCHER");
        p.removeMoney(100);
        assertThat(p.money, is(0));
    }

    @Test
    void removeMoney_refuseUnSoldeNegatif() {
        Player p = newPlayer("ARCHER");
        assertThrows(IllegalArgumentException.class, () -> p.removeMoney(101));
    }

    @Test
    void removeMoney_retireLeMontant() {
        Player p = newPlayer("ARCHER");
        p.removeMoney(30);
        assertThat(p.money, is(70));
    }

    @Test
    void constructeur_classeValide_remplitLesChamps() {
        Player p = newPlayer("DWARF");
        assertThat(p.playerName, is("Florian"));
        assertThat(p.avatarName, is("Grognak"));
        assertThat(p.getAvatarClass(), is("DWARF"));
        assertThat(p.money, is(100));
        assertThat(p.inventory, is(empty()));
        assertThat(p.getXp(), is(0));
    }

    @Test
    void constructeur_classeInvalide_laisseLesChampsVides() {
        Player p = newPlayer("NEUILLE");
        assertThat(p.playerName, nullValue());
        assertThat(p.avatarName, nullValue());
        assertThat(p.getAvatarClass(), nullValue());
        assertThat(p.money, nullValue());
        assertThat(p.inventory, nullValue());
        assertThat(p.abilities, nullValue());
    }

    @Test
    void constructeur_archer_capacitesNiveau1() {
        Player p = newPlayer("ARCHER");
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.get("CHA"), is(1));
        assertThat(p.abilities.get("VIS"), is(3));
        assertThat(p.abilities.size(), is(4));
    }

    @Test
    void constructeur_dwarf_capacitesNiveau1() {
        Player p = newPlayer("DWARF");
        assertThat(p.abilities.get("ALC"), is(4));
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.size(), is(3));
    }

        @Test
    void constructeur_adventurer_capacitesNiveau1() {
        Player p = newPlayer("ADVENTURER");
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.get("CHA"), is(2));
        assertThat(p.abilities.size(), is(4));
    }

    @Test
    void addMoney_ajouteLeMontant() {
        Player p = newPlayer("ARCHER");
        p.addMoney(50);
        assertThat(p.money, is(150));
    }

    @Test
    void addMoney_zeroNeChangeRien() {
        Player p = newPlayer("ARCHER");
        p.addMoney(0);
        assertThat(p.money, is(100));
    }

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

    @Test
    void getXp_renvoieLXp() {
        Player p = newPlayer("ARCHER");
        p.xp = 42;
        assertThat(p.getXp(), is(42));
    }

    @Test
    void constructeur_goblin_capacitesNiveau1() {
        Player p = newPlayer("GOBLIN");
        assertThat(p.abilities.get("INT"), is(2));
        assertThat(p.abilities.get("ATK"), is(2));
        assertThat(p.abilities.get("ALC"), is(1));
        assertThat(p.abilities.size(), is(3));
    }

    @Test
    void hasItem_objetPresent_renvoieTrue() {
        Player p = newPlayer("ARCHER");
        p.inventory.add(new Item("Magic Bow", "Arc enchanté", 3, 50));
        assertThat(p.hasItem("Magic Bow"), is(true));
    }

    @Test
    void hasItem_objetAbsent_renvoieFalse() {
        Player p = newPlayer("ARCHER");
        assertThat(p.hasItem("Magic Bow"), is(false));
    }

    @Test
    void currentWeight_additionneLesPoids() {
        Player p = newPlayer("ARCHER");
        p.addItem(new Item("Épée", "Tranchante", 10, 20));
        p.addItem(new Item("Bouclier", "Solide", 15, 30));
        assertThat(p.currentWeight(), is(25));
    }

    @Test
    void addItem_sousLePoidsMax_ajouteLObjet() {
        Player p = newPlayer("ARCHER");
        boolean ajoute = p.addItem(new Item("Épée", "Tranchante", 10, 20));
        assertThat(ajoute, is(true));
        assertThat(p.inventory.size(), is(1));
    }

    @Test
    void addItem_exactementAuPoidsMax_ajouteLObjet() {
        Player p = newPlayer("ARCHER");
        boolean ajoute = p.addItem(new Item("Enclume", "Très lourde", Player.MAX_WEIGHT, 5));
        assertThat(ajoute, is(true));
    }

    @Test
    void addItem_depasseLePoidsMax_echoue() {
        Player p = newPlayer("ARCHER");
        p.addItem(new Item("Enclume", "Très lourde", Player.MAX_WEIGHT, 5));
        boolean ajoute = p.addItem(new Item("Plume", "Légère", 1, 1));
        assertThat(ajoute, is(false));
        assertThat(p.inventory.size(), is(1));
    }

    @Test
    void sell_objetPresent_retireLObjetEtAjouteLaMoitieDeSaValeur() {
        Player p = newPlayer("ARCHER");
        Item epee = new Item("Épée", "Tranchante", 10, 20);
        p.addItem(epee);

        boolean vendu = p.sell(epee);

        assertThat(vendu, is(true));
        assertThat(p.inventory, is(empty()));
        assertThat(p.money, is(110));
    }

    @Test
    void sell_objetAbsent_echoue() {
        Player p = newPlayer("ARCHER");

        boolean vendu = p.sell(new Item("Épée", "Tranchante", 10, 20));

        assertThat(vendu, is(false));
        assertThat(p.money, is(100));
    }

    @Test
    void xpToNextLevel_niveau1() {
        Player p = newPlayer("ARCHER");
        assertThat(p.xpToNextLevel(), is(10));
    }

    @Test
    void xpToNextLevel_justeAvantLeNiveau5() {
        Player p = newPlayer("ARCHER");
        p.xp = 110;
        assertThat(p.xpToNextLevel(), is(1));
    }

    @Test
    void xpToNextLevel_niveauMax_renvoieZero() {
        Player p = newPlayer("ARCHER");
        p.xp = 111;
        assertThat(p.xpToNextLevel(), is(0));
    }
}