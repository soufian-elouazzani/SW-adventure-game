package model;

import java.util.ArrayList;
import java.util.List;

/**
 * The raider controlled by the user: current room, bag and lives.
 */
public class Player {
    public static final int MAX_ITEMS = 3;

    private Room currentRoom;
    private final List<Item> inventory = new ArrayList<>();
    private int lives = 3;

    public Player(Room startingRoom) {
        this.currentRoom = startingRoom;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public int getLives() {
        return lives;
    }

    public boolean hasItem(String name) {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return false when the bag is full
     */
    public boolean addItem(Item item) {
        if (item == null || inventory.size() >= MAX_ITEMS) {
            return false;
        }
        return inventory.add(item);
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }
}
