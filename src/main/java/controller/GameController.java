package controller;

import model.Game;
import model.RoomView;
import view.GameFrame;

/**
 * Receives a user action, asks the model to apply it, then refreshes the view.
 */
public class GameController {
    private final Game game;
    private final GameFrame view;

    public GameController(Game game, GameFrame view) {
        this.game = game;
        this.view = view;
    }

    /**
     * Opens the welcome screen. The game itself begins with onStart().
     */
    public void start() {
        view.showWelcome();
    }

    public void onStart() {
        game.start();
        view.showBeginning(game.look());
    }

    public void onGo() {
        game.go();
        refresh();
    }

    public void onBack() {
        game.goBack();
        refresh();
    }

    public void onTake(String itemName) {
        game.take(itemName);
        refresh();
    }

    public void onUse(String itemName) {
        game.use(itemName);
        refresh();
    }

    public void onChallenge(String response) {
        game.challenge(response);
        refresh();
    }

    public void onLook() {
        refresh();
    }

    /**
     * Opens the bag. The item chosen there, if any, is used at once.
     */
    public void onInventory() {
        game.showInventory();
        String chosen = view.chooseItem(game.look());
        if (chosen != null) {
            onUse(chosen);
        }
    }

    /**
     * Leaves the current game, once confirmed, and goes back to the welcome screen.
     */
    public void onQuit() {
        if (view.confirmQuit()) {
            view.showWelcome();
        }
    }

    private void refresh() {
        RoomView room = game.look();
        view.show(room);
        if (!room.isFinished() || room.isWon()) {
            return;
        }
        if (view.announceDefeat(room)) {
            onStart();
        } else {
            view.showWelcome();
        }
    }
}
