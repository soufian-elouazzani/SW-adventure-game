package model;

import java.util.ArrayList;
import java.util.List;

/**
 * The raider controlled by the user: current room, bag and lives.
 */
public class Player {
    public static final int MAX_ITEMS = 5;
    public static final int MAX_WEIGHT = 5;
    public static final int STARTING_LIVES = 3;

    private Room currentRoom;
    private final List<Item> inventory = new ArrayList<>();
    private int lives = STARTING_LIVES;

    public Player(Room startingRoom) {
        this.currentRoom = startingRoom;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room room) {
        this.currentRoom = room;
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public boolean hasItem(String name) {
        return findItem(name) != null;
    }

    public boolean canCarry(Item item) {
        return getCarriedWeight() + item.getWeight() <= MAX_WEIGHT;
    }

    /**
     * @return false when the bag is full or the item is too heavy
     */
    public boolean addItem(Item item) {
        if (item == null || inventory.size() >= MAX_ITEMS || !canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    public Item removeItem(String name) {
        Item item = findItem(name);
        if (item != null) {
            inventory.remove(item);
        }
        return item;
    }

    public int getCarriedWeight() {
        int weight = 0;
        for (Item item : inventory) {
            weight += item.getWeight();
        }
        return weight;
    }

    public List<String> getItemNames() {
        List<String> names = new ArrayList<>();
        for (Item item : inventory) {
            names.add(item.getName());
        }
        return names;
    }

    private Item findItem(String name) {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }
}
