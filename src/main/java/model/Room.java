package model;

import java.util.ArrayList;
import java.util.List;

/**
 * One place in the pyramid: a description, an image, items, at most one
 * character and at most one exit, which leads to the next room.
 */
public class Room {
    private final String name;
    private final String description;
    private final String imagePath;
    private boolean dark;
    private Exit exit;
    private final List<Item> items = new ArrayList<>();
    private Personnage personnage;

    public Room(String name, String description, String imagePath, boolean dark) {
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.dark = dark;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isDark() {
        return dark;
    }

    public void setDark(boolean dark) {
        this.dark = dark;
    }

    /**
     * @return the way to the next room, or null in the last room
     */
    public Exit getExit() {
        return exit;
    }

    public void setExit(Exit exit) {
        this.exit = exit;
    }

    public List<Item> getItems() {
        return items;
    }

    public Personnage getPersonnage() {
        return personnage;
    }

    public void setPersonnage(Personnage personnage) {
        this.personnage = personnage;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }
}
