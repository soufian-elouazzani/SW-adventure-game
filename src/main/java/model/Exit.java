package model;

/**
 * The passage from one room to the next one.
 * It can be locked (one item opens it), guarded (another item makes the
 * guard step aside) and protected by a challenge.
 * Once opened, a passage does not lock again.
 */
public class Exit {
    private boolean locked;
    private boolean guarded;
    private final Item requiredItem;
    private final Item guardRequiredItem;
    private final Room destination;
    private final Challenge challenge;

    public Exit(Room destination) {
        this(destination, null, null, null);
    }

    public Exit(Room destination, Item requiredItem, Item guardRequiredItem, Challenge challenge) {
        this.destination = destination;
        this.requiredItem = requiredItem;
        this.guardRequiredItem = guardRequiredItem;
        this.challenge = challenge;
        this.locked = requiredItem != null || challenge != null;
        this.guarded = guardRequiredItem != null;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean isGuarded() {
        return guarded;
    }

    public void setGuarded(boolean guarded) {
        this.guarded = guarded;
    }

    public Item getRequiredItem() {
        return requiredItem;
    }

    public Item getGuardRequiredItem() {
        return guardRequiredItem;
    }

    public Room getDestination() {
        return destination;
    }

    public Challenge getChallenge() {
        return challenge;
    }

    /**
     * @return true when this exit was locked and the named item opens it
     */
    public boolean unlockWith(String name) {
        if (locked && requiredItem != null && requiredItem.getName().equals(name)) {
            locked = false;
            return true;
        }
        return false;
    }
}
