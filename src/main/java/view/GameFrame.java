package view;

import model.RoomView;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * The window: room image, description, message, bag and action buttons.
 * It displays a RoomView and does not decide whether an action is allowed.
 */
public class GameFrame extends JFrame {
    private static final Color BG = new Color(28, 20, 16);
    private static final Color PANEL = new Color(42, 33, 24);
    private static final Color MESSAGE_BG = new Color(58, 42, 28);
    private static final Color GOLD = new Color(212, 168, 83);
    private static final Color TEXT = new Color(243, 230, 208);
    private static final Color BUTTON = new Color(92, 64, 40);
    private static final Color CHOICE = new Color(138, 90, 32);
    private static final Color QUIT = new Color(92, 48, 40);
    private static final Color WIN = new Color(126, 196, 122);
    private static final Color LOSS = new Color(220, 120, 100);

    private final JLabel roomTitleLabel = new JLabel(" ");
    private final JLabel livesLabel = new JLabel(" ");
    private final JLabel imageLabel = new JLabel("", JLabel.CENTER);
    private final JTextArea descriptionArea = new JTextArea();
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel inventoryLabel = new JLabel(" ");
    private final JPanel challengePanel = new JPanel();
    private final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private controller.GameController controller;

    public GameFrame() {
        super("Raider of the Lost Pyramid");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 700));

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setContentPane(root);

        JLabel title = new JLabel("Raider of the Lost Pyramid");
        title.setFont(new Font(Font.SERIF, Font.BOLD, 26));
        title.setForeground(GOLD);
        roomTitleLabel.setFont(new Font(Font.SERIF, Font.PLAIN, 18));
        roomTitleLabel.setForeground(TEXT);
        livesLabel.setFont(new Font(Font.SERIF, Font.BOLD, 18));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        roomTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(roomTitleLabel);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(livesLabel, BorderLayout.EAST);

        imageLabel.setPreferredSize(new Dimension(900, 320));
        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(12, 10, 9));
        imageLabel.setForeground(GOLD);
        imageLabel.setFont(new Font(Font.SERIF, Font.ITALIC, 28));
        imageLabel.setBorder(BorderFactory.createLineBorder(GOLD, 2));

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(imageLabel, BorderLayout.CENTER);

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font(Font.SERIF, Font.PLAIN, 16));
        descriptionArea.setBackground(PANEL);
        descriptionArea.setForeground(TEXT);
        descriptionArea.setCaretColor(GOLD);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        descriptionArea.setRows(8);

        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, GOLD));
        descriptionScroll.getViewport().setBackground(PANEL);

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        statusLabel.setForeground(GOLD);
        inventoryLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        inventoryLabel.setForeground(TEXT);

        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(MESSAGE_BG);
        messagePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, GOLD),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        messagePanel.add(statusLabel, BorderLayout.CENTER);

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

        buttonPanel.setOpaque(false);
        JLabel credit = new JLabel("ELOUAZZANI Soufian    ·    BOUTI Chaimae");
        credit.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        credit.setForeground(new Color(148, 122, 88));
        credit.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 0));

        JPanel south = new JPanel();
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        south.setOpaque(false);
        messagePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inventoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        challengePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        credit.setAlignmentX(Component.LEFT_ALIGNMENT);
        south.add(messagePanel);
        south.add(Box.createVerticalStrut(6));
        south.add(inventoryLabel);
        south.add(Box.createVerticalStrut(6));
        south.add(challengePanel);
        south.add(buttonPanel);
        south.add(credit);

        add(north, BorderLayout.NORTH);
        add(descriptionScroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    public void setController(controller.GameController controller) {
        this.controller = controller;
    }

    public void show(RoomView room) {
        roomTitleLabel.setText(room.getRoomName());
        livesLabel.setText(formatLives(room.getLives()));
        showImage(room);
        descriptionArea.setText(formatRoom(room));
        descriptionArea.setCaretPosition(0);
        statusLabel.setText(toHtml(room.getMessage() == null ? "" : room.getMessage()));
        if (room.isFinished() && room.isWon()) {
            statusLabel.setForeground(WIN);
        } else if (room.isFinished()) {
            statusLabel.setForeground(LOSS);
        } else {
            statusLabel.setForeground(GOLD);
        }
        inventoryLabel.setText(formatInventory(room));
        rebuildChallenge(room);
        rebuildButtons(room);
        if (!isVisible()) {
            pack();
            setSize(Math.max(getWidth(), 980), Math.max(getHeight(), 860));
            setLocationRelativeTo(null);
            setVisible(true);
        } else {
            revalidate();
            repaint();
        }
    }

    private void showImage(RoomView room) {
        if (room.isBlinded()) {
            imageLabel.setIcon(null);
            imageLabel.setText("Obscurité");
            return;
        }
        ImageIcon icon = loadImage(room.getImagePath());
        if (icon == null) {
            imageLabel.setIcon(null);
            imageLabel.setText(room.getRoomName());
            return;
        }
        imageLabel.setText(null);
        imageLabel.setIcon(icon);
    }

    private String formatRoom(RoomView room) {
        StringBuilder text = new StringBuilder();
        text.append(room.getDescription());
        if (room.getCharacterName() != null) {
            text.append("\n\nPrésent : ").append(room.getCharacterName());
            text.append(" — ").append(room.getCharacterDescription());
        }
        if (!room.getItems().isEmpty()) {
            text.append("\n\nAu sol : ").append(String.join(", ", room.getItems()));
        }
        text.append("\n\nVous pouvez :");
        if (!room.isFinished()) {
            for (String exit : room.getExits()) {
                text.append("\n- aller vers ").append(exit);
            }
            for (String item : room.getItems()) {
                text.append("\n- prendre ").append(item);
            }
            for (String item : room.getInventory()) {
                text.append("\n- utiliser ").append(item);
            }
            if (room.getCharacterName() != null) {
                text.append("\n- parler");
            }
            if (!room.getChallengeChoices().isEmpty()) {
                text.append("\n\nÉnigme : ").append(room.getChallengeQuestion());
                for (String choice : room.getChallengeChoices()) {
                    text.append("\n- répondre ").append(choice);
                }
            }
            text.append("\n- observer");
            text.append("\n- consulter l'inventaire");
        }
        text.append("\n- quitter");
        return text.toString();
    }

    private String formatInventory(RoomView room) {
        String contents = room.getInventory().isEmpty()
                ? "vide"
                : String.join(", ", room.getInventory());
        return "Sac (" + room.getInventory().size() + "/" + room.getMaxWeight() + ") : " + contents;
    }

    private String formatLives(int lives) {
        if (lives <= 0) {
            return "<html><span style='color:#e8d7b0'>Vies </span><span style='color:#d06050'>0</span></html>";
        }
        return "<html><span style='color:#e8d7b0'>Vies </span><span style='color:#e05a48'>"
                + "♥".repeat(lives) + "</span></html>";
    }

    private void rebuildChallenge(RoomView room) {
        challengePanel.removeAll();
        if (room.isFinished() || room.getChallengeChoices().isEmpty()) {
            challengePanel.setVisible(false);
            return;
        }
        JLabel prompt = new JLabel(toHtml(room.getChallengeQuestion()));
        prompt.setForeground(GOLD);
        prompt.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        prompt.setAlignmentX(Component.LEFT_ALIGNMENT);
        prompt.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JPanel choices = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        choices.setOpaque(false);
        choices.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String choice : room.getChallengeChoices()) {
            choices.add(action(choice, CHOICE, () -> controller.onChallenge(choice)));
        }
        challengePanel.add(prompt);
        challengePanel.add(choices);
        challengePanel.setVisible(true);
    }

    private void rebuildButtons(RoomView room) {
        buttonPanel.removeAll();
        if (!room.isFinished()) {
            for (String exit : room.getExits()) {
                buttonPanel.add(action("Aller " + exit, BUTTON, () -> controller.onGo(exit)));
            }
            for (String item : room.getItems()) {
                buttonPanel.add(action("Prendre " + item, BUTTON, () -> controller.onTake(item)));
            }
            for (String item : room.getInventory()) {
                buttonPanel.add(action("Utiliser " + item, BUTTON, () -> controller.onUse(item)));
            }
            if (room.getCharacterName() != null) {
                buttonPanel.add(action("Parler", BUTTON, controller::onTalk));
            }
            buttonPanel.add(action("Observer", BUTTON, controller::onLook));
            buttonPanel.add(action("Inventaire", BUTTON, controller::onInventory));
        }
        buttonPanel.add(action("Quitter", QUIT, controller::onQuit));
        buttonPanel.revalidate();
        buttonPanel.repaint();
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

    private static String toHtml(String text) {
        String escaped = text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
        return "<html><body style='width:820px'>" + escaped + "</body></html>";
    }

    private ImageIcon loadImage(String path) {
        try (InputStream in = GameFrame.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                return null;
            }
            Image scaled = image.getScaledInstance(900, 320, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (IOException ex) {
            return null;
        }
    }
}
