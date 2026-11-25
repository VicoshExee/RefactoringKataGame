package re.forestier.edu.rpg;

import org.junit.jupiter.api.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class ItemTest {

    @Test
    void item_conserveSesProprietes() {
        Item item = new Item("Magic Bow", "Arc enchanté", 3, 50);
        assertThat(item.name(), is("Magic Bow"));
        assertThat(item.description(), is("Arc enchanté"));
        assertThat(item.weight(), is(3));
        assertThat(item.value(), is(50));
    }

    @Test
    void sellPrice_estLaMoitieDeLaValeur() {
        Item item = new Item("Épée", "Tranchante", 10, 20);
        assertThat(item.sellPrice(), is(10));
    }

    @Test
    void sellPrice_valeurImpaire_arrondiALInferieur() {
        Item item = new Item("Combat Edge", "Well, that's an edge", 3, 45);
        assertThat(item.sellPrice(), is(22));
    }
}