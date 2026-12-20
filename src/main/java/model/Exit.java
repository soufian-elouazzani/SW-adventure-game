package model;

/**
 * A passage from one room to another.
 * It can be locked (one item opens it), guarded (another item makes the
 * guard step aside) and protected by a challenge.
 * Once opened, a passage does not lock again.
 */
public class Exit {
    private final Room destination;
    private final Item requiredItem;
    private final Item guardRequiredItem;
    private final Challenge challenge;
    private boolean locked;
    private boolean guarded;

    public Exit(Room destination) {
        this(destination, null, null, null);
    }

    public Exit(Room destination, Item requiredItem, Item guardRequiredItem, Challenge challenge) {
        this.destination = destination;
        this.requiredItem = requiredItem;
        this.guardRequiredItem = guardRequiredItem;
        this.challenge = challenge;
        this.locked = requiredItem != null;
        this.guarded = guardRequiredItem != null;
    }

    public Room getDestination() {
        return destination;
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public String getRequiredItemName() {
        return requiredItem == null ? null : requiredItem.getName();
    }

    public String getGuardItemName() {
        return guardRequiredItem == null ? null : guardRequiredItem.getName();
    }

    public boolean isGuarded() {
        return guarded;
    }

    public boolean isLocked() {
        return locked;
    }

    public boolean isGuardItem(String itemName) {
        return guardRequiredItem != null && guardRequiredItem.getName().equals(itemName);
    }

    public boolean needsItem(String itemName) {
        return requiredItem != null && requiredItem.getName().equals(itemName);
    }

    /**
     * @return true when this exit was locked and the given item opens it
     */
    public boolean unlockWith(String itemName) {
        if (locked && needsItem(itemName)) {
            locked = false;
            return true;
        }
        return false;
    }

    /**
     * Opens the passage after a solved challenge. It does not lock again.
     */
    public void open() {
        locked = false;
    }

    /**
     * @return true when the guard was blocking and this item makes him step aside
     */
    public boolean pacifyWith(String itemName) {
        if (guarded && isGuardItem(itemName)) {
            guarded = false;
            return true;
        }
        return false;
    }
}
