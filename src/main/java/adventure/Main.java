package adventure;

import controller.GameController;
import model.Game;
import view.GameFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
                // The window still opens with the platform look and feel.
            }
            Game game = new Game();
            GameFrame frame = new GameFrame();
            GameController controller = new GameController(game, frame);
            frame.setController(controller);
            controller.start();
        });
    }
}
