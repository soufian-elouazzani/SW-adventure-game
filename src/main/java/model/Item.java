package model;

/**
 * An object the player can find in a room or carry in the bag.
 */
public class Item {
    private final String name;

    public Item(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
