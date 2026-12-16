package model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void gameStartsAtTheEntranceWithThreeLives() {
        RoomView view = new Game().look();

        assertEquals("Entrée", view.getRoomName());
        assertEquals(List.of("nord"), view.getExits());
        assertEquals("images/entree.png", view.getImagePath());
        assertEquals(3, view.getLives());
        assertTrue(view.getInventory().isEmpty());
        assertTrue(view.getItems().contains("torche"));
        assertFalse(view.isFinished());
        assertFalse(view.isWon());
        assertEquals(5, new Game().getRooms().size());
    }

    @Test
    void directionChangesTheRoomAndTheKeyCanBeTaken() {
        Game game = new Game();
        game.take("torche");
        game.go("nord");

        RoomView view = game.look();
        assertEquals("Grand hall", view.getRoomName());
        assertEquals("images/hall.png", view.getImagePath());
        assertTrue(view.getItems().contains("clé rouillée"));

        game.take("clé rouillée");
        view = game.look();
        assertTrue(view.getInventory().contains("clé rouillée"));
        assertFalse(view.getItems().contains("clé rouillée"));
        assertEquals(2, view.getCarriedWeight());
    }

    @Test
    void unknownDirectionDoesNotMove() {
        Game game = new Game();

        game.go("ouest");

        assertEquals("Entrée", game.look().getRoomName());
        assertTrue(game.look().getMessage().contains("pas de passage"));
    }

    @Test
    void archaeologistGivesTheSwordAndAHintOnce() {
        Game game = reachErmitage();

        game.talk();

        assertTrue(game.look().getInventory().contains("épée"));
        assertTrue(game.look().getMessage().toLowerCase().contains("soleil"));
        int size = game.look().getInventory().size();

        game.talk();

        assertEquals(size, game.look().getInventory().size());
        assertFalse(game.look().getMessage().contains("donne"));
    }

    @Test
    void pitStaysShutUntilTheRopeIsUsed() {
        Game game = reachHall();
        game.go("ouest");
        game.take("corde");
        game.go("est");

        game.go("est");

        assertEquals("Grand hall", game.look().getRoomName());
        assertTrue(game.look().getMessage().contains("fosse"));
        assertEquals(3, game.look().getLives());

        game.use("corde");
        game.go("est");
        assertEquals("Couloir", game.look().getRoomName());
    }

    @Test
    void darkCorridorWithoutATorchDoesNotCostALife() {
        Game game = reachCorridor(false, true, false);

        game.go("est");

        assertEquals("Couloir", game.look().getRoomName());
        assertEquals(3, game.look().getLives());
        assertTrue(game.look().isBlinded());
        assertTrue(game.look().getMessage().toLowerCase().contains("torche"));

        game.lookAround();
        assertTrue(game.look().getMessage().toLowerCase().contains("torche"));
        assertEquals(3, game.look().getLives());
    }

    @Test
    void guardStrikeCostsOneLifeAndThreeStrikesLose() {
        Game game = reachCorridor(true, false, false);
        assertFalse(game.look().isBlinded());

        game.go("est");
        assertEquals(2, game.look().getLives());
        assertFalse(game.isFinished());

        game.go("est");
        game.go("est");

        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(0, game.look().getLives());
        assertEquals("Couloir", game.look().getRoomName());
    }

    @Test
    void swordInTheBagAsksToBeUsed() {
        Game game = reachCorridor(true, true, false);

        assertEquals("Gardien momifié", game.look().getCharacterName());
        game.go("est");

        assertEquals(3, game.look().getLives());
        assertEquals("Couloir", game.look().getRoomName());
        assertTrue(game.look().getMessage().contains("épée"));
    }

    @Test
    void wrongAnswerCostsALifeAndTheRightAnswerWins() {
        Game game = openChallenge(false);

        game.challenge("La lune");
        assertEquals(2, game.look().getLives());
        assertEquals("Couloir", game.look().getRoomName());
        assertFalse(game.look().getChallengeChoices().isEmpty());

        game.challenge("Le soleil");

        RoomView view = game.look();
        assertTrue(view.isFinished());
        assertTrue(view.isWon());
        assertEquals("Salle du trésor", view.getRoomName());
        assertTrue(view.getMessage().contains("gagné"));
        assertTrue(view.getItems().contains("trésor"));
        assertTrue(view.getChallengeChoices().isEmpty());

        game.take("trésor");
        assertTrue(game.look().getItems().contains("trésor"));
        assertFalse(game.look().getInventory().contains("trésor"));
    }

    @Test
    void threeWrongAnswersLoseTheGame() {
        Game game = openChallenge(false);

        game.challenge("La lune");
        game.challenge("La torche");
        game.challenge("La lune");

        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(0, game.look().getLives());
        assertEquals("Couloir", game.look().getRoomName());
    }

    @Test
    void amuletAbsorbsOneWrongAnswer() {
        Game game = openChallenge(true);

        game.challenge("La lune");

        assertEquals(3, game.look().getLives());
        assertFalse(game.look().getInventory().contains("amulette"));
        assertTrue(game.look().getMessage().toLowerCase().contains("amulette"));

        game.challenge("La lune");
        assertEquals(2, game.look().getLives());
        assertFalse(game.isFinished());
    }

    @Test
    void keyOpensTheDoorWithoutTheRiddle() {
        Game game = openChallenge(false);

        game.use("clé rouillée");

        assertTrue(game.look().getMessage().contains("ouvre"));
        assertTrue(game.look().getChallengeChoices().isEmpty());

        game.go("est");
        assertTrue(game.isWon());
        assertEquals("Salle du trésor", game.look().getRoomName());
    }

    @Test
    void keyUsedOutsideTheCorridorDoesNothing() {
        Game game = reachHall();
        game.take("clé rouillée");

        game.use("clé rouillée");

        assertEquals("Grand hall", game.look().getRoomName());
        assertTrue(game.look().getMessage().contains("pas utiliser"));
    }

    @Test
    void fullBagRefusesTheSwordUntilCoinsArePutDown() {
        Game game = new Game();
        game.take("torche");
        game.go("nord");
        game.take("clé rouillée");
        game.take("pièces d'or");
        game.go("ouest");
        game.take("corde");
        game.take("amulette");
        assertEquals(5, game.look().getInventory().size());

        game.talk();
        assertFalse(game.look().getInventory().contains("épée"));
        assertTrue(game.look().getMessage().contains("plein"));

        game.use("pièces d'or");
        game.talk();

        assertTrue(game.look().getInventory().contains("épée"));
        assertTrue(game.look().getItems().contains("pièces d'or"));
    }

    @Test
    void observingRevealsTheInscription() {
        Game game = reachHall();

        game.lookAround();

        assertTrue(game.look().getMessage().contains("inscription"));
        assertTrue(game.look().getMessage().toLowerCase().contains("soleil"));
    }

    @Test
    void inventoryMessageListsBagSlotsAndLives() {
        Game game = new Game();

        game.showInventory();
        assertTrue(game.look().getMessage().contains("vide"));
        assertTrue(game.look().getMessage().contains("5"));
        assertTrue(game.look().getMessage().contains("3"));

        game.take("torche");
        game.showInventory();
        assertTrue(game.look().getMessage().contains("torche"));
    }

    @Test
    void talkingToNobodyFails() {
        Game game = new Game();

        game.talk();

        assertTrue(game.look().getMessage().contains("personne"));
    }

    @Test
    void solvedChallengeIsNotPlayedAgain() {
        Challenge challenge = new Challenge("Q ?", "Le soleil", List.of("La lune", "Le soleil"));

        assertFalse(challenge.checkAnswer("La lune"));
        assertTrue(challenge.checkAnswer("Le soleil"));
        assertTrue(challenge.isSolved());
        assertTrue(challenge.checkAnswer("La lune"));
    }

    private Game reachHall() {
        Game game = new Game();
        game.take("torche");
        game.go("nord");
        return game;
    }

    private Game reachErmitage() {
        Game game = reachHall();
        game.take("clé rouillée");
        game.go("ouest");
        return game;
    }

    private Game reachCorridor(boolean withTorch, boolean withSword, boolean withAmulet) {
        Game game = new Game();
        if (withTorch) {
            game.take("torche");
        }
        game.go("nord");
        game.take("clé rouillée");
        game.go("ouest");
        game.take("corde");
        if (withAmulet) {
            game.take("amulette");
        }
        if (withSword) {
            game.talk();
        }
        game.go("est");
        game.use("corde");
        game.go("est");
        return game;
    }

    private Game openChallenge(boolean withAmulet) {
        Game game = reachCorridor(true, true, withAmulet);
        game.use("épée");
        game.go("est");
        return game;
    }
}
