package model;

import java.util.List;

/**
 * A character met in a room. Talking returns the next line of dialogue.
 * A character may offer one item, once.
 */
public class Personnage {
    private final String name;
    private String description;
    private final List<String> dialogue;
    private final Item gift;
    private boolean giftGiven;
    private int spoken;

    public Personnage(String name, String description, List<String> dialogue, Item gift) {
        this.name = name;
        this.description = description;
        this.dialogue = List.copyOf(dialogue);
        this.gift = gift;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void stepAside() {
        description = "Le gardien s'est écarté et ne bloque plus la porte.";
    }

    /**
     * @return the next line, then the last line if the dialogue is exhausted
     */
    public String talk() {
        if (dialogue.isEmpty()) {
            return name + " ne dit rien.";
        }
        String line = dialogue.get(Math.min(spoken, dialogue.size() - 1));
        if (spoken < dialogue.size() - 1) {
            spoken++;
        }
        return line;
    }

    /**
     * @return the gift the first time it is offered, otherwise null
     */
    public Item offerGift() {
        if (gift == null || giftGiven) {
            return null;
        }
        return gift;
    }

    public void markGiftGiven() {
        giftGiven = true;
    }
}
