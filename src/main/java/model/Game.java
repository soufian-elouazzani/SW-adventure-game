package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rules of the adventure. This class creates the pyramid and applies every
 * player action. It does not print and it does not know about the window.
 * start() must be called before any other action.
 *
 * An obstacle is passed with the right item, which is then used up, or with the
 * right answer. Having the item in the bag is not enough: the player must think
 * of using it, and the game does not say so. Each failure costs a life and leaves the player in the same room.
 * An item taken cannot be put back. Once passed, an obstacle stays passed.
 */
public class Game {
    private static final String TORCH = "torche";
    private static final String ROPE = "corde";
    private static final String COINS = "pièces d'or";
    private static final String KEY = "clé rouillée";
    private static final String SWORD = "épée";
    private static final String TREASURE = "trésor";

    private Player player;
    /** From the entrance to the treasure: the previous room is the one before in the list. */
    private final List<Room> rooms = new ArrayList<>();
    private boolean finished;
    private boolean won;
    /** Result of the last action, copied into the RoomView. One line per statement, empty when there is nothing to say. */
    private String message;

    /**
     * Begins a new game: new pyramid, empty bag, three lives.
     */
    public void start() {
        rooms.clear();
        createRooms();
        player = new Player(rooms.get(0));
        finished = false;
        won = false;
        message = "Vous arrivez devant la pyramide. Votre sac est vide et vous avez trois vies.";
    }

    /**
     * Goes through the exit of the current room. The guard is checked first,
     * then the riddle, then the item the exit requires.
     */
    public void go() {
        if (finished) {
            return;
        }
        Exit exit = player.getCurrentRoom().getExit();
        if (exit == null) {
            message = "Il n'y a pas de passage.";
            return;
        }
        if (exit.isGuarded()) {
            hurt("Le gardien vous frappe et vous repousse.");
            return;
        }
        if (currentChallenge() != null) {
            message = "La porte est fermée. Répondez à l'énigme pour l'ouvrir.";
            return;
        }
        if (!exit.isLocked()) {
            enterNextRoom("");
            return;
        }
        hurt(switch (exit.getRequiredItem().getName()) {
            case ROPE -> "Vous tombez dans la fosse et remontez péniblement.";
            case TORCH -> "Vous trébuchez dans le noir et vous vous blessez.";
            default -> "Vous forcez la porte, mais un piège se déclenche et vous blesse.";
        });
    }

    /**
     * Returns to the previous room. Obstacles already passed are not played again.
     */
    public void goBack() {
        if (finished) {
            return;
        }
        if (!canGoBack()) {
            message = "Impossible de revenir en arrière.";
            return;
        }
        Room previous = rooms.get(rooms.indexOf(player.getCurrentRoom()) - 1);
        player.setCurrentRoom(previous);
        message = "Vous revenez sur vos pas.";
        talk();
    }

    public void challenge(String response) {
        if (finished) {
            return;
        }
        Challenge challenge = currentChallenge();
        if (challenge == null) {
            message = "Aucun défi n'est en cours.";
            return;
        }
        if (challenge.checkAnswer(response)) {
            Exit exit = player.getCurrentRoom().getExit();
            if (exit.getRequiredItem() == null) {
                exit.setLocked(false);
            }
            if (exit.isLocked()) {
                message = "Bonne réponse ! L'énigme est résolue, mais la porte reste fermée.";
            } else {
                enterNextRoom("Bonne réponse ! La porte s'ouvre.");
            }
            return;
        }
        hurt("Mauvaise réponse.");
    }

    public void take(String name) {
        if (finished) {
            return;
        }
        Room room = player.getCurrentRoom();
        Item item = findItem(room.getItems(), name);
        if (item == null) {
            message = "Il n'y a pas de " + name + " ici.";
            return;
        }
        if (!player.addItem(item)) {
            message = "Votre sac est plein : vous ne pouvez plus rien prendre.";
            return;
        }
        room.removeItem(item);
        message = "Vous ramassez : " + name + ".";
    }

    /**
     * Uses an item of the bag. An item that was useful leaves the bag.
     */
    public void use(String name) {
        if (finished) {
            return;
        }
        Item item = findItem(player.getInventory(), name);
        if (item == null) {
            message = "Vous n'avez pas : " + name + ".";
            return;
        }
        Room room = player.getCurrentRoom();
        Exit exit = room.getExit();
        if (exit != null && exit.isGuarded() && exit.getGuardRequiredItem().getName().equals(name)) {
            exit.setGuarded(false);
            player.getInventory().remove(item);
            message = "Vous frappez le gardien avec votre épée et réussissez à le vaincre. Il reconnaît sa défaite et vous laisse passer.";
            return;
        }
        if (TORCH.equals(name) && room.isDark()) {
            room.setDark(false);
            exit.unlockWith(name);
            player.getInventory().remove(item);
            message = "Vous fixez la torche au mur. La salle s'éclaire. " + room.getDescription();
            return;
        }
        if (exit != null && !exit.isGuarded() && exit.unlockWith(name)) {
            player.getInventory().remove(item);
            if (ROPE.equals(name)) {
                message = "Vous fixez la corde au-dessus de la fosse. Le passage est sûr.";
            } else {
                message = "La clé tourne et reste coincée dans la serrure. " + (currentChallenge() == null
                        ? "La porte s'ouvre."
                        : "La porte attend encore la réponse à l'énigme.");
            }
            return;
        }
        message = switch (name) {
            case COINS -> "Ces pièces brillent, mais elles ne servent à rien ici.";
            case TORCH -> "Il y a déjà assez de lumière.";
            default -> "Vous ne pouvez pas utiliser cet objet ici : " + name + ".";
        };
    }

    /**
     * The character of the room speaks, as a new line of the message, and puts
     * down the item he offers. This happens each time the player walks in.
     */
    public void talk() {
        Room room = player.getCurrentRoom();
        Personnage personnage = room.getPersonnage();
        if (finished || personnage == null || room.isDark()) {
            return;
        }
        String speech = personnage.getName() + " : « " + personnage.talk() + " »";
        message = message.isEmpty() ? speech : message + "\n" + speech;
        Item gift = personnage.offerGift();
        if (gift != null) {
            room.getItems().add(gift);
        }
    }

    public void showInventory() {
        if (finished) {
            return;
        }
        int size = player.getInventory().size();
        message = (size == 0 ? "Votre sac est vide. " : "")
                + "Places restantes : " + (Player.MAX_ITEMS - size) + " sur " + Player.MAX_ITEMS + ".";
    }

    /**
     * @return the current state of the game, ready to be displayed
     */
    public RoomView look() {
        Room room = player.getCurrentRoom();
        Personnage personnage = room.getPersonnage();
        Challenge challenge = currentChallenge();
        return new RoomView(
                room.getName(),
                room.isDark()
                        ? "L'obscurité est totale. Vous ne voyez ni les murs, ni le sol."
                        : room.getDescription(),
                room.getImagePath(),
                room.isDark(),
                !finished && room.getExit() != null,
                !finished && canGoBack(),
                namesOf(room.getItems()),
                personnage == null ? null : personnage.getName(),
                message,
                namesOf(player.getInventory()),
                Player.MAX_ITEMS,
                player.getLives(),
                challenge == null ? null : challenge.getQuestion(),
                finished,
                won
        );
    }

    public List<Room> getRooms() {
        return List.copyOf(rooms);
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isWon() {
        return won;
    }

    /**
     * @param before what happened just before, first line of the message
     */
    private void enterNextRoom(String before) {
        Exit exit = player.getCurrentRoom().getExit();
        Room next = exit.getDestination();
        player.setCurrentRoom(next);
        if (findItem(next.getItems(), TREASURE) != null) {
            finished = true;
            won = true;
            message = join(before, "Vous avez trouvé le trésor. Vous avez gagné !");
            return;
        }
        if (next.isDark() && !exit.isLocked() && next.getExit().isLocked()) {
            // The ceiling falls behind the player: nobody goes back through a locked exit.
            exit.setLocked(true);
            before = join(before, "Le plafond s'effondre derrière vous : impossible de revenir.");
        }
        message = join(before, danger(next.getExit()));
        talk();
    }

    private static String join(String first, String second) {
        return first.isEmpty() || second.isEmpty() ? first + second : first + " " + second;
    }

    /** The obstacle of the room. The player has to find out how to pass it. */
    private String danger(Exit exit) {
        if (exit.isGuarded()) {
            return "Un gardien momifié vous barre la route.";
        }
        if (!exit.isLocked()) {
            return "";
        }
        if (exit.getChallenge() != null) {
            return "La porte est fermée par une énigme. Chaque erreur coûte une vie.";
        }
        return ROPE.equals(exit.getRequiredItem().getName())
                ? "Une fosse barre le passage."
                : "Il fait noir.";
    }

    private boolean canGoBack() {
        int index = rooms.indexOf(player.getCurrentRoom());
        return index > 0 && !rooms.get(index - 1).getExit().isLocked();
    }

    /** A failure: the player loses a life and stays in the room. */
    private void hurt(String cause) {
        player.loseLife();
        if (player.getLives() == 0) {
            finished = true;
            message = cause + " C'était votre dernière vie.";
        } else {
            message = cause + " Vous perdez une vie. Il vous en reste " + player.getLives() + ".";
        }
    }

    /**
     * @return the riddle the player can answer now, or null when there is
     * none or when a guard still blocks the way
     */
    private Challenge currentChallenge() {
        Exit exit = player.getCurrentRoom().getExit();
        if (finished || exit == null || exit.isGuarded()) {
            return null;
        }
        Challenge challenge = exit.getChallenge();
        return challenge == null || challenge.isSolved() ? null : challenge;
    }

    private static Item findItem(List<Item> items, String name) {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    private static List<String> namesOf(List<Item> items) {
        List<String> names = new ArrayList<>();
        for (Item item : items) {
            names.add(item.getName());
        }
        return names;
    }

    private void createRooms() {
        Item torch = new Item(TORCH);
        Item rope = new Item(ROPE);
        Item key = new Item(KEY);
        Item sword = new Item(SWORD);

        Room entrance = new Room(
                "Entrée",
                "Vous êtes devant la porte de la pyramide. Une torche est tombée dans le sable.",
                "images/porte_pyramide.jpg",
                false);
        Room hall = new Room(
                "Grand hall",
                "Un grand hall soutenu par des colonnes. Sur le mur, une inscription : "
                        + "« Râ, maître du soleil, veille sur cette porte. »",
                "images/grand_hall.jpg",
                false);
        Room pit = new Room(
                "Salle de la fosse",
                "Une fosse profonde coupe la salle en deux. La porte est de l'autre côté.",
                "images/fosse.jpg",
                false);
        Room hermitage = new Room(
                "Ermitage",
                "Une petite pièce où brûle une lampe à huile. Un archéologue blessé est assis contre le mur.",
                "images/ermitage.jpg",
                false);
        Room gallery = new Room(
                "Galerie sombre",
                "Une longue galerie étroite. Observez les inscriptions sur le mur, elles peuvent vous etre utile ",
                "images/galerie.jpg",
                true);
        Room guardRoom = new Room(
                "Salle du gardien",
                "La dernière porte avant le trésor. Une serrure rouillée, et une énigme gravée dans la pierre.",
                "images/gardien.jpg",
                false);
        Room treasury = new Room(
                "Salle du trésor",
                "Une énorme quantité d'or emplit la salle.",
                "images/tresor.jpg",
                false);

        entrance.setExit(new Exit(hall));
        hall.setExit(new Exit(pit, null, null, new Challenge(
                "Quel dieu égyptien est le maître du soleil ?",
                "Râ")));
        pit.setExit(new Exit(hermitage, rope, null, null));
        hermitage.setExit(new Exit(gallery));
        gallery.setExit(new Exit(guardRoom, torch, null, null));
        guardRoom.setExit(new Exit(treasury, key, sword, new Challenge(
                "Le matin il marche à quatre pattes, à midi sur deux, le soir sur trois. Qui est-ce ? (5 lettres)",
                "homme")));

        // The torch, the sword and the key are all needed to win, and fill the bag.
        // The coins are a trap: they take one of the three places.
        entrance.getItems().add(torch);
        hall.getItems().add(rope);
        hall.getItems().add(new Item(COINS));
        hermitage.getItems().add(key);
        treasury.getItems().add(new Item(TREASURE));

        hermitage.setPersonnage(new Personnage(
                "Archéologue blessé",
                List.of(
                        "Prenez mon épée : sans elle, vous ne pouvez pas battre le gardien. Cette clé aussi ouvre la "
                                + "dernière porte. "),
                sword));
        guardRoom.setPersonnage(new Personnage(
                "Gardien momifié",
                List.of(
                        "Ce trésor est sous ma garde. Quiconque voudra s'en emparer devra d'abord me vaincre !"),
                null));

        rooms.addAll(List.of(entrance, hall, pit, hermitage, gallery, guardRoom, treasury));
    }
}
