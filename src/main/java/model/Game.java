package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rules of the adventure. This class creates the pyramid and applies every
 * player action. It does not print and it does not know about the window.
 */
public class Game {
    private final Player player;
    private final List<Room> rooms = new ArrayList<>();
    private Exit pendingExit;
    private String lastMessage;
    private boolean finished;
    private boolean won;

    public Game() {
        player = new Player(createWorld());
        lastMessage = "Bienvenue dans la pyramide. Trouvez le trésor. Vous avez trois vies.";
    }

    public void start() {
        lastMessage = "Vous entrez dans la pyramide. Le sac est vide et il vous reste trois vies.";
    }

    public List<Room> getRooms() {
        return List.copyOf(rooms);
    }

    public RoomView look() {
        Room room = player.getCurrentRoom();
        boolean blinded = isBlind(room);
        Personnage personnage = blinded ? null : room.getPersonnage();
        String characterName = null;
        String characterDescription = null;
        if (personnage != null) {
            characterName = personnage.getName();
            characterDescription = personnage.getDescription();
        }
        String question = null;
        List<String> choices = List.of();
        if (!finished && pendingExit != null && pendingExit.getChallenge() != null) {
            question = pendingExit.getChallenge().getQuestion();
            choices = pendingExit.getChallenge().getChoices();
        }
        String description = blinded
                ? "L'obscurité est presque totale. Vous distinguez à peine vos pieds. Une torche vous permettrait d'y voir."
                : room.getDescription();
        return new RoomView(
                room.getName(),
                description,
                room.getImagePath(),
                blinded,
                room.getExitNames(),
                blinded ? List.of() : room.getItemNames(),
                characterName,
                characterDescription,
                lastMessage,
                player.getItemNames(),
                player.getCarriedWeight(),
                Player.MAX_ITEMS,
                player.getLives(),
                question,
                choices,
                finished,
                won
        );
    }

    public void go(String direction) {
        if (finished) {
            return;
        }
        Room room = player.getCurrentRoom();
        Exit exit = room.getExit(direction);
        if (exit == null) {
            pendingExit = null;
            lastMessage = "Il n'y a pas de passage vers " + direction + ".";
            return;
        }
        if (exit != pendingExit) {
            pendingExit = null;
        }
        if (isBlind(room) && (exit.isGuarded() || exit.getChallenge() != null)) {
            lastMessage = "Il fait trop sombre pour avancer. Il vous faut une torche.";
            return;
        }
        if (exit.isGuarded()) {
            String guardItem = exit.getGuardItemName();
            if (guardItem == null || !player.hasItem(guardItem)) {
                strike();
                return;
            }
            lastMessage = "Le gardien vous barre la route. Utilisez " + guardItem + ".";
            return;
        }
        Challenge challenge = exit.getChallenge();
        if (challenge != null && !challenge.isSolved() && exit.isLocked()) {
            pendingExit = exit;
            lastMessage = "Une épreuve garde cette sortie. Choisissez une réponse.";
            return;
        }
        if (exit.isLocked()) {
            pendingExit = null;
            lastMessage = lockedMessage(exit);
            return;
        }
        pendingExit = null;
        enter(exit, "Vous allez vers " + direction + ".");
    }

    public void challenge(String response) {
        if (finished) {
            return;
        }
        if (pendingExit == null || pendingExit.getChallenge() == null) {
            lastMessage = "Aucun défi n'est en cours.";
            return;
        }
        Challenge challenge = pendingExit.getChallenge();
        if (challenge.checkAnswer(response)) {
            Exit opened = pendingExit;
            opened.open();
            pendingExit = null;
            enter(opened, "Bonne réponse. Le défi est résolu, le passage s'ouvre.");
            return;
        }
        if (player.hasItem("amulette")) {
            player.removeItem("amulette");
            lastMessage = "Mauvaise réponse. L'amulette se brise et absorbe le piège. Vous ne perdez pas de vie.";
            return;
        }
        player.loseLife();
        if (player.getLives() == 0) {
            finished = true;
            won = false;
            pendingExit = null;
            lastMessage = "Mauvaise réponse. Vous n'avez plus de vie. Le raider est mort.";
            return;
        }
        lastMessage = "Mauvaise réponse. Vous perdez une vie. Il vous en reste "
                + player.getLives() + "." + keyHint();
    }

    public void take(String itemName) {
        if (finished) {
            return;
        }
        Room room = player.getCurrentRoom();
        if (isBlind(room)) {
            lastMessage = "Il fait trop sombre pour ramasser quoi que ce soit.";
            return;
        }
        Item item = room.removeItem(itemName);
        if (item == null) {
            lastMessage = "Il n'y a pas de " + itemName + " ici.";
            return;
        }
        if (!item.isPortable()) {
            room.addItem(item);
            lastMessage = "Vous ne pouvez pas emporter " + item.getName() + ".";
            return;
        }
        if (!player.addItem(item)) {
            room.addItem(item);
            if (player.getItemNames().size() >= Player.MAX_ITEMS) {
                lastMessage = "Votre sac est plein. Il vous faut libérer une place.";
            } else {
                lastMessage = "Votre sac est trop lourd pour " + item.getName() + ".";
            }
            return;
        }
        lastMessage = "Vous ramassez " + item.getName() + ".";
    }

    public void use(String itemName) {
        if (finished) {
            return;
        }
        if (!player.hasItem(itemName)) {
            lastMessage = "Vous n'avez pas " + itemName + ".";
            return;
        }
        Room room = player.getCurrentRoom();
        boolean guardAlreadyPacified = false;
        for (Exit exit : room.getExits()) {
            if (exit.pacifyWith(itemName)) {
                if (room.getPersonnage() != null) {
                    room.getPersonnage().stepAside();
                }
                lastMessage = "Vous brandissez " + itemName + ". Le gardien recule.";
                return;
            }
            if (exit.isGuardItem(itemName) && !exit.isGuarded()) {
                guardAlreadyPacified = true;
            }
        }
        if (guardAlreadyPacified) {
            lastMessage = "Le gardien s'est déjà écarté.";
            return;
        }
        boolean matchedDoor = false;
        for (Exit exit : room.getExits()) {
            if (!exit.needsItem(itemName)) {
                continue;
            }
            matchedDoor = true;
            if (exit.unlockWith(itemName)) {
                if (pendingExit == exit) {
                    pendingExit = null;
                }
                if ("corde".equals(itemName)) {
                    lastMessage = "Vous fixez la corde. La fosse peut être franchie.";
                } else {
                    lastMessage = "Vous utilisez " + itemName + ". La porte s'ouvre.";
                }
                return;
            }
        }
        if (matchedDoor) {
            lastMessage = "corde".equals(itemName)
                    ? "La fosse est déjà franchie."
                    : "Cette porte est déjà ouverte.";
            return;
        }
        if ("torche".equals(itemName)) {
            if (room.isDark() && !room.isIlluminated()) {
                room.illuminate();
                lastMessage = "Vous allumez la torche. La salle s'éclaire.";
            } else {
                lastMessage = "Vous levez la torche. Il y a déjà assez de lumière.";
            }
            return;
        }
        if ("amulette".equals(itemName)) {
            lastMessage = "Vous serrez l'amulette. Elle peut absorber un piège, une seule fois.";
            return;
        }
        if ("pièces d'or".equals(itemName)) {
            Item dropped = player.removeItem(itemName);
            room.addItem(dropped);
            lastMessage = "Vous reposez les pièces d'or pour libérer une place.";
            return;
        }
        lastMessage = "Vous ne pouvez pas utiliser " + itemName + " ici.";
    }

    public void talk() {
        if (finished) {
            return;
        }
        if (isBlind(player.getCurrentRoom())) {
            lastMessage = "Il fait trop sombre pour distinguer un interlocuteur.";
            return;
        }
        Personnage personnage = player.getCurrentRoom().getPersonnage();
        if (personnage == null) {
            lastMessage = "Il n'y a personne à qui parler.";
            return;
        }
        String dialogue = personnage.talk();
        Item gift = personnage.offerGift();
        if (gift == null) {
            lastMessage = dialogue;
            return;
        }
        if (!player.addItem(gift)) {
            lastMessage = dialogue + " Votre sac est plein : vous ne pouvez pas prendre " + gift.getName() + ".";
            return;
        }
        personnage.markGiftGiven();
        lastMessage = dialogue + " Il vous donne " + gift.getName() + ".";
    }

    public void lookAround() {
        if (finished) {
            return;
        }
        Room room = player.getCurrentRoom();
        if (isBlind(room)) {
            lastMessage = "Vous observez les lieux, mais l'obscurité reste trop épaisse. Il vous faut une torche.";
            return;
        }
        StringBuilder text = new StringBuilder("Vous observez les lieux. ");
        text.append(room.getDescription());
        if (room.getItemNames().isEmpty()) {
            text.append(" Il n'y a rien à ramasser.");
        } else {
            text.append(" Au sol : ").append(String.join(", ", room.getItemNames())).append(".");
        }
        if (room.getPersonnage() != null) {
            text.append(" Présent : ").append(room.getPersonnage().getName()).append(".");
        }
        if (!room.getExitNames().isEmpty()) {
            text.append(" Sorties : ").append(String.join(", ", room.getExitNames())).append(".");
        }
        if (room.getInscription() != null) {
            text.append(" En examinant les murs, vous découvrez une inscription : ")
                    .append(room.getInscription());
        }
        lastMessage = text.toString();
    }

    public void showInventory() {
        if (finished) {
            return;
        }
        int free = Player.MAX_ITEMS - player.getItemNames().size();
        if (player.getItemNames().isEmpty()) {
            lastMessage = "Votre sac est vide. Places restantes : " + free
                    + ". Vies restantes : " + player.getLives() + ".";
            return;
        }
        lastMessage = "Votre sac contient : " + String.join(", ", player.getItemNames())
                + ". Places restantes : " + free
                + ". Vies restantes : " + player.getLives() + ".";
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isWon() {
        return won;
    }

    private void enter(Exit exit, String message) {
        player.setCurrentRoom(exit.getDestination());
        if (player.getCurrentRoom().isGoal()) {
            finished = true;
            won = true;
            lastMessage = "Vous avez trouvé le trésor. Vous avez gagné.";
            return;
        }
        lastMessage = message;
    }

    private void strike() {
        player.loseLife();
        if (player.getLives() == 0) {
            finished = true;
            won = false;
            pendingExit = null;
            lastMessage = "Le gardien vous frappe. Vous n'avez plus de vie. Le raider est mort.";
            return;
        }
        lastMessage = "Le gardien vous frappe. Vous perdez une vie. Il vous en reste " + player.getLives() + ".";
    }

    private String lockedMessage(Exit exit) {
        String itemName = exit.getRequiredItemName();
        if ("corde".equals(itemName)) {
            return "Une fosse barre le passage. Utilisez la corde pour la franchir.";
        }
        if (itemName != null) {
            return "La porte est verrouillée. Il faut une " + itemName + ".";
        }
        return "Le passage est fermé.";
    }

    private String keyHint() {
        if (pendingExit == null) {
            return "";
        }
        String name = pendingExit.getRequiredItemName();
        if (name != null && player.hasItem(name)) {
            return " Vous pouvez utiliser " + name + ".";
        }
        return "";
    }

    private boolean isBlind(Room room) {
        return room.isDark() && !room.isIlluminated() && !player.hasItem("torche");
    }

    private Room createWorld() {
        Item torch = new Item("torche", "Une torche encore utilisable.", true, 1);
        Item key = new Item("clé rouillée", "Une clé rouillée, assez légère pour le sac.", true, 1);
        Item coins = new Item("pièces d'or", "Quelques pièces. Elles n'ouvrent aucune porte.", true, 1);
        Item rope = new Item("corde", "Une corde solide, de quoi franchir une fosse.", true, 1);
        Item amulet = new Item("amulette", "Une amulette qui peut absorber un piège, une seule fois.", true, 1);
        Item sword = new Item("épée", "Une épée courte.", true, 1);
        Item treasure = new Item("trésor", "Un amas d'or, trop lourd pour être emporté.", false, 10);

        Challenge riddle = new Challenge(
                "Quel astre guide le raider dans la nuit de la pyramide ?",
                "Le soleil",
                List.of("La lune", "Le soleil", "La torche"));

        Room entrance = new Room(
                "Entrée",
                "Vous êtes à l'entrée de la pyramide. Une torche est posée au sol. Une porte ouverte mène au nord.",
                "images/entree.png",
                false);
        Room hall = new Room(
                "Grand hall",
                "Un grand hall poussiéreux. Au sud, l'entrée. À l'ouest, une pièce habitée. À l'est, une fosse ouvre sur un couloir.",
                "images/hall.png",
                false);
        Room hermitage = new Room(
                "Ermitage",
                "Une petite pièce éclairée par une lampe à huile. Un archéologue blessé est adossé au mur.",
                "images/ermitage.png",
                false);
        Room corridor = new Room(
                "Couloir",
                "Un couloir de la pyramide. La porte de l'est mène au trésor : un gardien momifié en garde l'accès.",
                "images/couloir.png",
                false);
        Room treasury = new Room(
                "Salle du trésor",
                "La salle du trésor. Un amas d'or emplit la pièce. Il est trop lourd pour être emporté.",
                "images/tresor.png",
                true);

        corridor.setDark(true);
        hall.setInscription("« Râ, le soleil, éclaire celui qui ose. »");
        corridor.setInscription("« Le soleil répond lorsque la clé manque. »");

        entrance.addExit("nord", new Exit(hall));
        hall.addExit("sud", new Exit(entrance));
        hall.addExit("ouest", new Exit(hermitage));
        hermitage.addExit("est", new Exit(hall));
        hall.addExit("est", new Exit(corridor, rope, null, null));
        corridor.addExit("ouest", new Exit(hall));
        corridor.addExit("est", new Exit(treasury, key, sword, riddle));
        treasury.addExit("ouest", new Exit(corridor));

        entrance.addItem(torch);
        hall.addItem(key);
        hall.addItem(coins);
        hermitage.addItem(rope);
        hermitage.addItem(amulet);
        treasury.addItem(treasure);

        hermitage.setPersonnage(new Personnage(
                "Archéologue blessé",
                "Un archéologue blessé, adossé au mur.",
                List.of(
                        "Je suis blessé. Prenez cette épée : le gardien momifié recule devant elle. "
                                + "La porte du trésor s'ouvre avec la clé rouillée, ou si vous répondez que c'est le soleil.",
                        "Souvenez-vous : le soleil."),
                sword));
        corridor.setPersonnage(new Personnage(
                "Gardien momifié",
                "Un gardien momifié bloque la porte de l'est.",
                List.of(
                        "Je garde le trésor. Je ne cède pas le passage. La clé rouillée ouvre la porte, "
                                + "sinon répondez à l'énigme. Chaque erreur vous coûte une vie.",
                        "La clé, ou la bonne réponse. Rien d'autre."),
                null));

        rooms.add(entrance);
        rooms.add(hall);
        rooms.add(hermitage);
        rooms.add(corridor);
        rooms.add(treasury);
        return entrance;
    }
}
