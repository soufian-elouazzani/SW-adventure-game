package model;

import java.util.ArrayList;
import java.util.List;

/**
 * A character met in a room. Talking returns the next line of dialogue.
 * A character may offer one item, once.
 */
public class Personnage {
    private final String name;
    private final List<String> dialogue;
    private Item gift;

    public Personnage(String name, List<String> dialogue, Item gift) {
        this.name = name;
        this.dialogue = new ArrayList<>(dialogue);
        this.gift = gift;
    }

    public String getName() {
        return name;
    }

    public Item getGift() {
        return gift;
    }

    /**
     * Each line is said once, except the last one, which is repeated.
     */
    public String talk() {
        if (dialogue.isEmpty()) {
            return name + " ne dit rien.";
        }
        return dialogue.size() > 1 ? dialogue.remove(0) : dialogue.get(0);
    }

    /**
     * Hands over the gift: the character does not own it any more.
     *
     * @return the gift the first time, then null
     */
    public Item offerGift() {
        Item offered = gift;
        gift = null;
        return offered;
    }
}
