package model;

import java.util.List;

/**
 * A snapshot of what the view is allowed to show.
 * The window reads this object and does not touch the rooms or the player.
 */
public class RoomView {
    private final String roomName;
    private final String description;
    private final String imagePath;
    private final boolean blinded;
    private final boolean exitAvailable;
    private final boolean backAvailable;
    private final List<String> items;
    private final String characterName;
    private final String message;
    private final List<String> inventory;
    private final int maxItems;
    private final int lives;
    private final String challengeQuestion;
    private final boolean finished;
    private final boolean won;

    public RoomView(String roomName, String description, String imagePath, boolean blinded,
                    boolean exitAvailable, boolean backAvailable, List<String> items,
                    String characterName, String message, List<String> inventory, int maxItems, int lives,
                    String challengeQuestion, boolean finished, boolean won) {
        this.roomName = roomName;
        this.description = description;
        this.imagePath = imagePath;
        this.blinded = blinded;
        this.exitAvailable = exitAvailable;
        this.backAvailable = backAvailable;
        this.items = List.copyOf(items);
        this.characterName = characterName;
        this.message = message;
        this.inventory = List.copyOf(inventory);
        this.maxItems = maxItems;
        this.lives = lives;
        this.challengeQuestion = challengeQuestion;
        this.finished = finished;
        this.won = won;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    /**
     * @return true when the room is too dark for the player to see it
     */
    public boolean isBlinded() {
        return blinded;
    }

    public boolean isExitAvailable() {
        return exitAvailable;
    }

    /**
     * @return true when the player can go back to the previous room
     */
    public boolean isBackAvailable() {
        return backAvailable;
    }

    public List<String> getItems() {
        return items;
    }

    /**
     * @return the character of the room, or null when nobody is there
     */
    public String getCharacterName() {
        return characterName;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getInventory() {
        return inventory;
    }

    public int getMaxItems() {
        return maxItems;
    }

    public int getLives() {
        return lives;
    }

    /**
     * @return the riddle to answer now, or null when there is none
     */
    public String getChallengeQuestion() {
        return challengeQuestion;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isWon() {
        return won;
    }
}
