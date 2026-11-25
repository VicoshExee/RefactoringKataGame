package re.forestier.edu.rpg;

public record Item(String name, String description, int weight, int value) {

    public int sellPrice() {
        return (int) (value /2);
    }
}