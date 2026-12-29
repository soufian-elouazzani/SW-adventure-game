package view;

import model.RoomView;
import view.StoryPanel.Statement;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The window: a welcome screen, then the game screen. In the game, the image of
 * the room covers the window, with the lives and the general buttons at the top,
 * the actions of the room and the text frame at the bottom.
 * It displays a RoomView and does not decide whether an action is allowed.
 */
public class GameFrame extends JFrame {
    private static final String TITLE = "Raider of the Lost Pyramid";
    private static final String WELCOME_SCREEN = "welcome";
    private static final String GAME_SCREEN = "game";
    private static final String[] RULES = {
            "Trouvez le trésor caché au fond de la pyramide, en passant de salle en salle.",
            "Pour avancer, cliquez sur la porte dans l'image. Pour retourner dans la salle précédente, "
                    + "cliquez sur la flèche « Revenir » à gauche.",
            "Vous avez trois vies. Une mauvaise réponse, ou un passage raté, en retire une. "
                    + "À zéro, la partie est perdue.",
            "Le sac contient trois objets au plus. Choisissez bien : un objet pris ne peut pas être reposé.",
            "Pour utiliser un objet, ouvrez l'inventaire. Un objet utilisé au bon endroit quitte le sac.",
            "Écoutez les personnages : ils donnent des indices, et parfois un objet. Regalez-vous bien!"
    };
    private static final Map<String, String> ARTICLES = Map.of(
            "torche", "la ", "corde", "la ", "pièces d'or", "les ",
            "clé rouillée", "la ", "épée", "l'");

    private static final Color GOLD = new Color(212, 168, 83);
    private static final Color TEXT = new Color(243, 230, 208);
    private static final Color BUTTON = new Color(92, 64, 40);
    private static final Color CHOICE = new Color(138, 90, 32);
    private static final Color QUIT = new Color(92, 48, 40);
    private static final Color WIN = new Color(126, 196, 122);
    private static final Color LOSS = new Color(220, 120, 100);

    private final CardLayout screens = new CardLayout();
    private final BackgroundMusic music = new BackgroundMusic("audio/background.wav");
    /** One sound button per screen, always in the same state. */
    private final JButton welcomeSoundButton = action("", BUTTON, this::toggleSound);
    private final JButton gameSoundButton = action("", BUTTON, this::toggleSound);
    private final JButton inventoryButton = action("Inventaire", BUTTON, () -> controller().onInventory());
    private final JButton quitButton = action("Quitter", QUIT, () -> controller().onQuit());
    /** Takes the place of the quit button when the game is won. */
    private final JButton replayButton = action("Rejouer", CHOICE, () -> controller().onStart());
    private final JLabel livesLabel = new JLabel(" ");
    private final ScenePanel scene = new ScenePanel(() -> controller().onGo(), () -> controller().onBack());
    private final JPanel challengePanel = new JPanel();
    private final JPanel actionPanel = new WrappingPanel();
    private final StoryPanel story = new StoryPanel();
    /** Name of the room on the screen, or null before the first one. */
    private String shownRoom;
    private controller.GameController controller;

    public GameFrame() {
        super(TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 700));

        JButton startButton = action("Commencer le jeu", CHOICE, () -> controller.onStart());
        startButton.setFont(new Font(Font.SERIF, Font.BOLD, 22));
        startButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD, 2),
                BorderFactory.createEmptyBorder(12, 32, 12, 32)));
        refreshSoundButtons();

        scene.add(createTopBar(), BorderLayout.NORTH);
        scene.add(createBottom(), BorderLayout.SOUTH);
        scene.addPassages();

        setLayout(screens);
        add(new WelcomePanel(TITLE, startButton, welcomeSoundButton), WELCOME_SCREEN);
        add(scene, GAME_SCREEN);
    }

    private JPanel createTopBar() {
        livesLabel.setFont(new Font(Font.SERIF, Font.BOLD, 40));
        livesLabel.setForeground(new Color(224, 70, 56));
        livesLabel.setVerticalAlignment(JLabel.TOP);

        // A hidden button leaves no gap in a BoxLayout.
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        for (JButton button : new JButton[]{gameSoundButton, inventoryButton, quitButton, replayButton}) {
            button.setAlignmentX(Component.RIGHT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
            menu.add(button);
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(14, 24, 0, 16));
        top.add(livesLabel, BorderLayout.WEST);
        top.add(menu, BorderLayout.EAST);
        return top;
    }

    private JPanel createBottom() {
        challengePanel.setLayout(new BoxLayout(challengePanel, BoxLayout.Y_AXIS));
        challengePanel.setBackground(new Color(54, 38, 22));
        challengePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GOLD),
                "Énigme",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font(Font.SERIF, Font.BOLD, 14),
                GOLD));
        challengePanel.setVisible(false);
        actionPanel.setOpaque(false);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 40, 24, 40));
        challengePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        story.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(challengePanel);
        bottom.add(actionPanel);
        bottom.add(Box.createVerticalStrut(4));
        bottom.add(story);
        return bottom;
    }

    public void setController(controller.GameController controller) {
        this.controller = controller;
    }

    private controller.GameController controller() {
        return controller;
    }

    /**
     * Shows the welcome screen, when the window opens or after a game.
     * The music starts the first time, then never stops by itself.
     */
    public void showWelcome() {
        story.stop();
        screens.show(getContentPane(), WELCOME_SCREEN);
        openWindow();
        music.start();
    }

    /**
     * Asks the player before leaving the game. Closing the dialog means no.
     *
     * @return true when the player really wants to leave
     */
    public boolean confirmQuit() {
        boolean[] confirmed = {false};
        JDialog dialog = new JDialog(this, "Quitter le jeu", true);
        JButton yes = action("Oui", QUIT, () -> {
            confirmed[0] = true;
            dialog.dispose();
        });
        JButton no = action("Non", BUTTON, dialog::dispose);
        open(dialog, dialogTitle("Êtes-vous sûr de vouloir quitter le jeu ?", TEXT), no, yes, no);
        return confirmed[0];
    }

    /**
     * Tells the player that the game is lost.
     *
     * @return true to play again, false when the dialog is closed
     */
    public boolean announceDefeat(RoomView room) {
        boolean[] again = {false};
        JDialog dialog = new JDialog(this, "Partie perdue", true);
        JButton restart = action("Recommencer", CHOICE, () -> {
            again[0] = true;
            dialog.dispose();
        });

        JPanel texts = new JPanel(new BorderLayout(0, 14));
        texts.setOpaque(false);
        texts.add(dialogTitle("Le raider est mort. Vous avez perdu !", LOSS), BorderLayout.NORTH);
        JLabel cause = new JLabel(toHtml(room.getMessage(), 320));
        cause.setFont(new Font(Font.SERIF, Font.PLAIN, 17));
        cause.setForeground(TEXT);
        texts.add(cause, BorderLayout.CENTER);
        open(dialog, texts, restart, restart);
        return again[0];
    }

    /**
     * Shows the items of the bag, each one with a button to use it.
     *
     * @return the name of the item to use, or null when the dialog is closed
     */
    public String chooseItem(RoomView room) {
        String[] chosen = {null};
        JDialog dialog = new JDialog(this, "Inventaire", true);

        JPanel items = new JPanel(new GridLayout(0, 1, 0, 10));
        items.setOpaque(false);
        for (String item : room.getInventory()) {
            JLabel name = new JLabel(withArticle(item));
            name.setFont(new Font(Font.SERIF, Font.PLAIN, 19));
            name.setForeground(TEXT);
            JPanel row = new JPanel(new BorderLayout(60, 0));
            row.setOpaque(false);
            row.add(name, BorderLayout.CENTER);
            row.add(action("Utiliser", CHOICE, () -> {
                chosen[0] = item;
                dialog.dispose();
            }), BorderLayout.EAST);
            items.add(row);
        }
        JLabel places = new JLabel(room.getMessage());
        places.setFont(new Font(Font.SERIF, Font.ITALIC, 16));
        places.setForeground(GOLD);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(dialogTitle("Votre sac", GOLD), BorderLayout.NORTH);
        content.add(items, BorderLayout.CENTER);
        content.add(places, BorderLayout.SOUTH);
        JButton close = action("Fermer", BUTTON, dialog::dispose);
        open(dialog, content, close, close);
        return chosen[0];
    }

    private static JLabel dialogTitle(String text, Color color) {
        JLabel title = new JLabel(text, JLabel.CENTER);
        title.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        title.setForeground(color);
        return title;
    }

    /** Opens a dialog in the colors of the game and waits until it is closed. Escape closes it. */
    private void open(JDialog dialog, JComponent center, JButton byDefault, JButton... choices) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttons.setOpaque(false);
        for (JButton button : choices) {
            button.setPreferredSize(new Dimension(Math.max(110, button.getPreferredSize().width), 36));
            buttons.add(button);
        }
        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setBackground(new Color(28, 20, 16));
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD, 2),
                BorderFactory.createEmptyBorder(26, 36, 22, 36)));
        content.add(center, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(byDefault);
        dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void toggleSound() {
        music.setMuted(!music.isMuted());
        refreshSoundButtons();
    }

    private void refreshSoundButtons() {
        String label = music.isMuted() ? "Activer le son" : "Couper le son";
        welcomeSoundButton.setText(label);
        gameSoundButton.setText(label);
    }

    private void openWindow() {
        if (isVisible()) {
            return;
        }
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1200, screen.width), Math.min(860, screen.height));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Shows the first room of a new game, with the rules after its description.
     */
    public void showBeginning(RoomView room) {
        shownRoom = null;
        show(room);
    }

    /**
     * Shows the result of an action. The description is told only when the
     * player enters a room. When a character speaks, the player must listen to
     * the end before the doors, the items and the bag are available.
     */
    public void show(RoomView room) {
        boolean beginning = shownRoom == null;
        boolean entering = !room.getRoomName().equals(shownRoom);
        shownRoom = room.getRoomName();

        livesLabel.setText(room.getLives() > 0 ? "♥ ".repeat(room.getLives()).trim() : " ");
        livesLabel.setToolTipText("Vies : " + room.getLives());
        inventoryButton.setVisible(!room.isFinished());
        quitButton.setVisible(!room.isWon());
        replayButton.setVisible(room.isWon());

        List<Statement> statements = messageOf(room);
        int lastSpoken = statements.size() - 1;
        if (entering) {
            statements.add(new Statement(room.getRoomName(), room.getDescription(), TEXT));
        }
        if (beginning) {
            for (String rule : RULES) {
                statements.add(new Statement("Règles du jeu", rule, TEXT));
            }
        }
        if (beginning || room.isWon()) {
            statements.add(new Statement(TITLE, "Un jeu de ELOUAZZANI Soufian et BOUTI Chaimae.", TEXT));
        }

        if (entering && isCharacterVisible(room) && lastSpoken >= 0) {
            showControls(room, false);
            story.tell(statements, lastSpoken, () -> showControls(room, true));
        } else {
            showControls(room, true);
            story.tell(statements);
        }
        screens.show(getContentPane(), GAME_SCREEN);
        openWindow();
    }

    /** The character is always in the room, but nobody can see it in the dark. */
    private boolean isCharacterVisible(RoomView room) {
        return room.getCharacterName() != null && !room.isBlinded();
    }

    /** One statement per line of the message. */
    private List<Statement> messageOf(RoomView room) {
        Color color = new Color(255, 206, 110);
        if (room.isFinished()) {
            color = room.isWon() ? WIN : LOSS;
        }
        List<Statement> statements = new ArrayList<>();
        for (String line : room.getMessage().split("\n")) {
            if (!line.isBlank()) {
                statements.add(new Statement(room.getRoomName(), line, color));
            }
        }
        return statements;
    }

    private void showControls(RoomView room, boolean available) {
        scene.showRoom(room.getImagePath(), room.isBlinded(),
                available && room.isExitAvailable(), available && room.isBackAvailable());
        inventoryButton.setEnabled(available);
        challengePanel.removeAll();
        challengePanel.setVisible(false);
        actionPanel.removeAll();
        if (available) {
            rebuildChallenge(room);
            rebuildActions(room);
        }
        revalidate();
        repaint();
    }

    private void rebuildChallenge(RoomView room) {
        if (room.getChallengeQuestion() == null) {
            return;
        }
        JLabel prompt = new JLabel(toHtml(room.getChallengeQuestion(), 520));
        prompt.setForeground(GOLD);
        prompt.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        prompt.setAlignmentX(Component.LEFT_ALIGNMENT);
        prompt.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JTextField answerField = new JTextField(24);
        answerField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JButton answerButton = action("Répondre", CHOICE, () -> controller.onChallenge(answerField.getText()));
        // An empty answer is a slip, not an attempt: nothing is sent.
        answerButton.setEnabled(false);
        answerField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refresh();
            }

            private void refresh() {
                answerButton.setEnabled(!answerField.getText().isBlank());
            }
        });
        answerField.addActionListener(event -> answerButton.doClick());

        JPanel answerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        answerPanel.setOpaque(false);
        answerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        answerPanel.add(answerField);
        answerPanel.add(answerButton);
        challengePanel.add(prompt);
        challengePanel.add(answerPanel);
        challengePanel.setVisible(true);
    }

    private void rebuildActions(RoomView room) {
        if (room.isFinished()) {
            return;
        }
        for (String item : room.getItems()) {
            actionPanel.add(action("Prendre " + withArticle(item), BUTTON, () -> controller.onTake(item)));
        }
    }

    private static String withArticle(String item) {
        return ARTICLES.getOrDefault(item, "") + item;
    }

    private JButton action(String label, Color background, Runnable command) {
        JButton button = new JButton(label);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(new Color(255, 246, 230));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD.darker(), 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> command.run());
        return button;
    }

    private static String toHtml(String text, int width) {
        String escaped = text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
        return "<html><body style='width:" + width + "px'>" + escaped + "</body></html>";
    }

    /** Buttons in rows: takes the height of all the rows it needs. */
    private static class WrappingPanel extends JPanel {
        private static final int GAP = 8;

        WrappingPanel() {
            super(new FlowLayout(FlowLayout.LEFT, GAP, GAP));
        }

        @Override
        public Dimension getPreferredSize() {
            if (getComponentCount() == 0) {
                return new Dimension(0, 0);
            }
            int available = getParent().getWidth() - 80;
            int x = GAP;
            int rows = 1;
            int height = 0;
            for (Component button : getComponents()) {
                Dimension size = button.getPreferredSize();
                height = Math.max(height, size.height);
                if (x > GAP && x + size.width + GAP > available) {
                    rows++;
                    x = GAP;
                }
                x += size.width + GAP;
            }
            return new Dimension(0, rows * (height + GAP) + GAP);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }
}
