package model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    // ---------- start of the game, moves ----------

    @Test
    void gameStartsAtTheEntranceWithThreeLives() {
        Game game = newGame();
        RoomView view = game.look();

        assertEquals("Entrée", view.getRoomName());
        assertEquals("images/porte_pyramide.jpg", view.getImagePath());
        assertEquals(3, view.getLives());
        assertTrue(view.getInventory().isEmpty());
        assertTrue(view.isExitAvailable());
        assertFalse(view.isBackAvailable());
        assertFalse(view.isFinished());
        assertEquals(7, game.getRooms().size());
    }

    @Test
    void startBeginsANewGame() {
        Game game = reachHermitage();
        game.start();

        assertEquals("Entrée", game.look().getRoomName());
        assertEquals(3, game.look().getLives());
        assertTrue(game.look().getInventory().isEmpty());
        assertEquals(7, game.getRooms().size());
    }

    @Test
    void eachRoomLeadsToTheNextOne() {
        List<Room> rooms = newGame().getRooms();

        for (int i = 0; i < rooms.size() - 1; i++) {
            assertEquals(rooms.get(i + 1), rooms.get(i).getExit().getDestination());
        }
        assertNull(rooms.get(rooms.size() - 1).getExit());
    }

    @Test
    void goingBackDoesNotReplayTheObstacles() {
        Game game = reachHermitage();

        game.goBack();
        assertEquals("Salle de la fosse", game.look().getRoomName());
        game.goBack();
        assertEquals("Grand hall", game.look().getRoomName());
        assertNull(game.look().getChallengeQuestion());
        game.goBack();
        assertEquals("Entrée", game.look().getRoomName());

        game.goBack();
        assertEquals("Entrée", game.look().getRoomName());

        game.go();
        game.go();
        game.go();
        assertEquals("Ermitage", game.look().getRoomName());
        assertEquals(3, game.look().getLives());
    }

    @Test
    void forgottenItemCanBeFetched() {
        Game game = newGame();
        game.go();
        game.challenge("Râ");
        game.goBack();
        game.goBack();

        game.take("torche");

        assertTrue(game.look().getInventory().contains("torche"));
    }

    @Test
    void ceilingFallsBehindThePlayerInTheGallery() {
        Game game = reachGallery("torche");

        assertFalse(game.look().isBackAvailable());
        assertTrue(game.look().getMessage().contains("s'effondre"));

        game.goBack();
        assertEquals("Galerie sombre", game.look().getRoomName());

        game.use("torche");
        game.go();
        assertTrue(game.look().isBackAvailable());
        game.goBack();
        assertEquals("Galerie sombre", game.look().getRoomName());
        assertFalse(game.look().isBackAvailable());
    }

    // ---------- bag ----------

    @Test
    void bagHoldsThreeItemsForGood() {
        Game game = newGame();
        game.take("torche");
        game.go();
        game.take("corde");
        game.take("pièces d'or");
        assertEquals(List.of("torche", "corde", "pièces d'or"), game.look().getInventory());
        game.challenge("Râ");
        game.use("corde");
        game.go();
        game.take("clé rouillée");

        game.take("épée");

        assertEquals(List.of("torche", "pièces d'or", "clé rouillée"), game.look().getInventory());
        assertTrue(game.look().getItems().contains("épée"));
        assertTrue(game.look().getMessage().contains("plein"));
    }

    @Test
    void absentItemsCannotBeTakenOrUsed() {
        Game game = newGame();

        game.take("corde");
        game.use("corde");

        assertTrue(game.look().getInventory().isEmpty());
        assertFalse(game.look().getItems().contains("corde"));
        assertTrue(game.look().getMessage().contains("Vous n'avez pas"));
    }

    @Test
    void usefulItemIsUsedUpButAUselessTryKeepsIt() {
        Game game = newGame();
        game.take("torche");
        game.use("torche");
        assertTrue(game.look().getInventory().contains("torche"));

        game.go();
        game.take("corde");
        game.use("corde");
        assertTrue(game.look().getInventory().contains("corde"));

        game.challenge("Râ");
        game.use("corde");
        assertFalse(game.look().getInventory().contains("corde"));
    }

    @Test
    void inventoryMessageGivesTheFreePlaces() {
        Game game = newGame();
        game.showInventory();
        assertTrue(game.look().getMessage().contains("vide"));

        game.take("torche");
        game.showInventory();
        assertTrue(game.look().getMessage().contains("Places restantes : 2 sur 3"));
    }

    // ---------- obstacles ----------

    @Test
    void hallRiddleOpensTheDoorAndErrorsCostLives() {
        Game game = newGame();
        game.go();
        game.go();
        assertEquals("Grand hall", game.look().getRoomName());
        assertEquals(3, game.look().getLives());

        game.challenge("Osiris");
        assertEquals(2, game.look().getLives());
        assertNotNull(game.look().getChallengeQuestion());

        game.challenge("ra");
        assertEquals("Salle de la fosse", game.look().getRoomName());
    }

    @Test
    void ropeForgottenInTheBagDoesNotPreventTheFall() {
        Game game = reachPit("corde");

        game.go();
        assertEquals("Salle de la fosse", game.look().getRoomName());
        assertEquals(2, game.look().getLives());
        assertFalse(game.look().getMessage().contains("corde"));

        game.use("corde");
        game.go();
        assertEquals("Ermitage", game.look().getRoomName());
        assertEquals(2, game.look().getLives());
    }

    @Test
    void withoutTheRopeThePlayerFallsAndStaysInTheRoom() {
        Game game = reachPit();
        assertTrue(game.look().getMessage().contains("fosse"));

        game.go();
        assertEquals("Salle de la fosse", game.look().getRoomName());
        assertEquals(2, game.look().getLives());
        assertTrue(game.look().getMessage().contains("tombez dans la fosse"));

        game.goBack();
        game.take("corde");
        game.go();
        game.use("corde");
        game.go();
        assertEquals("Ermitage", game.look().getRoomName());
        assertEquals(2, game.look().getLives());
    }

    @Test
    void torchLightsTheGalleryAndShowsTheInscription() {
        Game game = reachGallery("torche");
        assertTrue(game.look().isBlinded());
        assertFalse(game.look().getDescription().contains("inscription"));

        game.use("torche");
        assertTrue(game.look().getMessage().contains("inscription"));
        assertFalse(game.look().isBlinded());
        assertTrue(game.look().getDescription().contains("inscription"));
        assertFalse(game.look().getInventory().contains("torche"));

        game.go();
        assertEquals("Salle du gardien", game.look().getRoomName());
        assertEquals(3, game.look().getLives());
    }

    @Test
    void withoutTheTorchThePlayerCannotCrossTheDark() {
        Game game = reachGallery();

        game.go();
        assertEquals("Galerie sombre", game.look().getRoomName());
        assertEquals(2, game.look().getLives());

        game.go();
        game.go();
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
    }

    @Test
    void swordMakesTheGuardStepAside() {
        Game game = reachGuard("épée");
        assertNull(game.look().getChallengeQuestion());

        game.use("épée");
        assertEquals(3, game.look().getLives());
        assertFalse(game.look().getInventory().contains("épée"));
        assertNotNull(game.look().getChallengeQuestion());
    }

    @Test
    void withoutTheSwordTheGuardStrikesEachTime() {
        Game game = reachGuard();

        game.go();
        game.go();

        assertEquals(1, game.look().getLives());
        assertEquals("Salle du gardien", game.look().getRoomName());
        assertNull(game.look().getChallengeQuestion());
    }

    @Test
    void torchAndSwordForgottenInTheBagCostALifeToo() {
        Game game = reachGallery("torche", "épée");

        game.go();
        assertEquals("Galerie sombre", game.look().getRoomName());
        assertEquals(2, game.look().getLives());

        game.use("torche");
        game.go();
        game.go();
        assertEquals("Salle du gardien", game.look().getRoomName());
        assertEquals(1, game.look().getLives());
        assertTrue(game.look().getInventory().contains("épée"));
    }

    @Test
    void keyDoesNotWorkWhileTheGuardIsThere() {
        Game game = reachGuard("clé rouillée");

        game.use("clé rouillée");

        assertTrue(game.look().getInventory().contains("clé rouillée"));
        assertTrue(game.getRooms().get(5).getExit().isLocked());
    }

    @Test
    void lastDoorNeedsTheRiddleThenTheKey() {
        Game game = reachGuard("épée", "clé rouillée");
        game.use("épée");

        game.challenge("L'Homme");
        assertEquals("Salle du gardien", game.look().getRoomName());
        assertNull(game.look().getChallengeQuestion());
        assertEquals(3, game.look().getLives());

        game.go();
        assertEquals("Salle du gardien", game.look().getRoomName());
        assertEquals(2, game.look().getLives());

        game.use("clé rouillée");
        game.go();

        assertTrue(game.isWon());
        assertEquals("Salle du trésor", game.look().getRoomName());
        assertTrue(game.look().getMessage().contains("gagné"));
        assertFalse(game.look().isBackAvailable());
        assertFalse(game.look().isExitAvailable());

        game.take("trésor");
        assertTrue(game.look().getInventory().isEmpty());
    }

    @Test
    void lastDoorNeedsTheKeyThenTheRiddle() {
        Game game = reachGuard("épée", "clé rouillée");
        game.use("épée");

        game.use("clé rouillée");
        assertNotNull(game.look().getChallengeQuestion());
        game.go();
        assertEquals("Salle du gardien", game.look().getRoomName());
        assertEquals(3, game.look().getLives());

        game.challenge("homme");
        assertTrue(game.isWon());
    }

    @Test
    void playerWhoTakesNothingDiesInThePit() {
        Game game = reachPit();

        game.go();
        game.go();
        game.go();

        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals("Salle de la fosse", game.look().getRoomName());

        game.goBack();
        assertEquals("Salle de la fosse", game.look().getRoomName());
    }

    // ---------- characters ----------

    @Test
    void archaeologistSpeaksWhenThePlayerWalksInAndPutsDownTheSword() {
        Game game = reachHermitage();

        assertTrue(game.look().getMessage().contains("Archéologue blessé : «"));
        assertEquals(List.of("clé rouillée", "épée"), game.look().getItems());

        game.take("épée");
        assertTrue(game.look().getInventory().contains("épée"));
        assertFalse(game.look().getMessage().contains("Archéologue"));

        game.goBack();
        game.go();
        assertTrue(game.look().getMessage().contains("Archéologue blessé : «"));
        assertEquals(List.of("clé rouillée"), game.look().getItems());
    }

    @Test
    void speechComesAfterWhatJustHappened() {
        Game game = reachGuard();

        String[] lines = game.look().getMessage().split("\n");

        assertEquals(2, lines.length);
        assertTrue(lines[0].contains("barre la route"));
        assertTrue(lines[1].startsWith("Gardien momifié : «"));
    }

    @Test
    void nobodySpeaksInAnEmptyRoom() {
        Game game = newGame();
        String before = game.look().getMessage();

        game.talk();

        assertEquals(before, game.look().getMessage());
    }

    // ---------- small classes ----------

    @Test
    void answerIgnoresCaseAccentsAndArticle() {
        assertTrue(new Challenge("Q ?", "homme").checkAnswer(" L'HOMME "));
        assertTrue(new Challenge("Q ?", "Râ").checkAnswer("ra"));
        assertFalse(new Challenge("Q ?", "Râ").checkAnswer(null));
        assertFalse(new Challenge("Q ?", "Râ").checkAnswer(""));
    }

    @Test
    void solvedChallengeIsNotPlayedAgain() {
        Challenge challenge = new Challenge("Q ?", "homme");

        assertFalse(challenge.checkAnswer("chat"));
        assertTrue(challenge.checkAnswer("homme"));
        assertTrue(challenge.isSolved());
        assertTrue(challenge.checkAnswer("chat"));
    }

    // ---------- shortcuts ----------

    private Game newGame() {
        Game game = new Game();
        game.start();
        return game;
    }

    /** Reaches the pit with three lives. The torch and the rope are taken only when asked. */
    private Game reachPit(String... wanted) {
        List<String> items = List.of(wanted);
        Game game = newGame();
        if (items.contains("torche")) {
            game.take("torche");
        }
        game.go();
        if (items.contains("corde")) {
            game.take("corde");
        }
        game.challenge("Râ");
        return game;
    }

    /** Reaches the hermitage with three lives and an empty bag. */
    private Game reachHermitage() {
        Game game = reachPit("corde");
        game.use("corde");
        game.go();
        return game;
    }

    /** Reaches the gallery with three lives and only the wanted items. */
    private Game reachGallery(String... wanted) {
        List<String> items = List.of(wanted);
        Game game = reachPit("corde", items.contains("torche") ? "torche" : "");
        game.use("corde");
        game.go();
        if (items.contains("clé rouillée")) {
            game.take("clé rouillée");
        }
        if (items.contains("épée")) {
            game.take("épée");
        }
        game.go();
        return game;
    }

    /** Reaches the guard with three lives and only the wanted items. */
    private Game reachGuard(String... wanted) {
        String[] items = java.util.Arrays.copyOf(wanted, wanted.length + 1);
        items[wanted.length] = "torche";
        Game game = reachGallery(items);
        game.use("torche");
        game.go();
        return game;
    }
}
