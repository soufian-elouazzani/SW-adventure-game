
package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.Clip;
import javax.swing.*;

import model.RoomView;

public class GameFrame extends JFrame {

    // ================= ATTRIBUTS =================

    private final JTextArea descriptionArea = new JTextArea();
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel inventoryLabel = new JLabel(" ");

    private final JPanel buttonPanel =
            new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private JPanel welcomePanel;

    private JButton startButton;
    private JButton welcomeMuteButton;
    private JButton gameMuteButton;

    private JButton inventoryButton;
    private JButton quitButton;

    private JLabel heartsLabel;

    private Clip music;
    private boolean muted = false;

    private controller.GameController controller;


    // ================= CONSTRUCTEUR =================

    public GameFrame() {

        super("Raider of the Lost Pyramid");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(700, 600));
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // Configuration de la description
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(
                new Font(Font.SERIF, Font.PLAIN, 18)
        );
        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setOpaque(false);
        descriptionArea.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        // Configuration des informations du joueur
        statusLabel.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 14)
        );
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 0, 10)
        );

        inventoryLabel.setFont(
                new Font(Font.SANS_SERIF, Font.PLAIN, 14)
        );
        inventoryLabel.setForeground(Color.WHITE);
        inventoryLabel.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 5, 10)
        );

        // ================= BARRE SUPERIEURE =================

        // Coeurs à gauche
        heartsLabel = new JLabel("❤️ ❤️ ❤️");
        heartsLabel.setFont(
                new Font("Serif", Font.BOLD, 25)
        );

        JPanel livesPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 20, 15)
        );
        livesPanel.setOpaque(false);
        livesPanel.add(heartsLabel);

        // Bouton Mute
        gameMuteButton = new JButton("MUTE");
        gameMuteButton.addActionListener(
                e -> toggleMusic()
        );

        // Bouton Inventaire
        inventoryButton = new JButton("INVENTAIRE");
        inventoryButton.addActionListener(
                e -> controller.onInventory()
        );

        // Bouton Quitter
        quitButton = new JButton("QUITTER");
        quitButton.addActionListener(
                e -> controller.onQuit()
        );

        // Organisation verticale des boutons
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(
                new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS)
        );
        buttonsPanel.setOpaque(false);

        buttonsPanel.add(gameMuteButton);
        buttonsPanel.add(Box.createVerticalStrut(8));
        buttonsPanel.add(inventoryButton);
        buttonsPanel.add(Box.createVerticalStrut(8));
        buttonsPanel.add(quitButton);

        // Positionnement à droite
        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 20, 15)
        );
        rightPanel.setOpaque(false);
        rightPanel.add(buttonsPanel);

        // Barre supérieure complète
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(livesPanel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);


        // ================= BAS DE LA FENETRE =================

        buttonPanel.setOpaque(false);

        JPanel south = new JPanel();
        south.setLayout(
                new BoxLayout(south, BoxLayout.Y_AXIS)
        );
        south.setOpaque(false);

        south.add(statusLabel);
        south.add(Box.createVerticalStrut(4));
        south.add(inventoryLabel);
        south.add(buttonPanel);


        // ================= ZONE DE DESCRIPTION =================

        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );


        // ================= PANNEAU DU JEU =================

        BackgroundPanel gamePanel = new BackgroundPanel();
        gamePanel.setLayout(new BorderLayout());

        gamePanel.add(topPanel, BorderLayout.NORTH);
        gamePanel.add(scrollPane, BorderLayout.CENTER);
        gamePanel.add(south, BorderLayout.SOUTH);


        // ================= ECRAN D'ACCUEIL =================

        welcomePanel = createWelcomePanel();


        // ================= GESTION DES ECRANS =================

        mainPanel.add(welcomePanel, "WELCOME");
        mainPanel.add(gamePanel, "GAME");

        setContentPane(mainPanel);
    }


    // ================= IMAGE DE FOND =================

    private class BackgroundPanel extends JPanel {

        private BufferedImage background;

        public BackgroundPanel() {

            try (InputStream in =
                         GameFrame.class.getClassLoader()
                                 .getResourceAsStream(
                                         "images/background_intro.jpg"
                                 )) {

                if (in != null) {
                    background = ImageIO.read(in);
                } else {
                    System.out.println(
                            "Image background_intro.jpg introuvable"
                    );
                }

            } catch (IOException e) {
                System.out.println(
                        "Erreur de chargement de l'image : "
                                + e.getMessage()
                );
            }
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (background != null) {

                int panelWidth = getWidth();
                int panelHeight = getHeight();

                double scale = Math.max(
                        (double) panelWidth / background.getWidth(),
                        (double) panelHeight / background.getHeight()
                );

                int width = (int) (background.getWidth() * scale);
                int height = (int) (background.getHeight() * scale);

                int x = (panelWidth - width) / 2;
                int y = (panelHeight - height) / 2;

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR
                );

                g2.drawImage(
                        background,
                        x, y,
                        width, height,
                        this
                );

                g2.dispose();
            }
        }
    }


    // ================= CONTROLLER =================

    public void setController(
            controller.GameController controller
    ) {
        this.controller = controller;
    }


    // ================= ECRAN D'ACCUEIL =================

    private JPanel createWelcomePanel() {

        BackgroundPanel panel = new BackgroundPanel();
        panel.setLayout(new BorderLayout());

        // Titre au centre
        JLabel title = new JLabel(
                "RAIDER OF THE LOST PYRAMID",
                JLabel.CENTER
        );

        title.setFont(
                new Font("Serif", Font.BOLD, 42)
        );
        title.setForeground(Color.WHITE);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(title);

        // Bouton Mute en haut à droite
        welcomeMuteButton = new JButton("MUTE");
        welcomeMuteButton.setFont(
                new Font("Serif", Font.BOLD, 14)
        );

        welcomeMuteButton.addActionListener(
                e -> toggleMusic()
        );

        JPanel topPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 25, 20)
        );
        topPanel.setOpaque(false);
        topPanel.add(welcomeMuteButton);

        // Bouton Commencer en bas au centre
        startButton = new JButton("COMMENCER");
        startButton.setFont(
                new Font("Serif", Font.BOLD, 22)
        );

        startButton.addActionListener(
                e -> controller.onStartGame()
        );

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 100)
        );
        bottomPanel.setOpaque(false);
        bottomPanel.add(startButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }


    // ================= MUSIQUE =================

    private void startMusic() {

        if (music != null) {
            return;
        }

        try {

            InputStream in =
                    GameFrame.class.getClassLoader()
                            .getResourceAsStream(
                                    "audio/background.wav"
                            );

            if (in == null) {
                System.out.println(
                        "Fichier audio introuvable"
                );
                return;
            }

            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(in);

            music = AudioSystem.getClip();
            music.open(audio);

            audio.close();
            in.close();

            if (!muted) {
                music.loop(Clip.LOOP_CONTINUOUSLY);
            }

        } catch (Exception e) {

            System.out.println(
                    "Impossible de lire la musique : "
                            + e.getMessage()
            );
        }
    }


    public void toggleMusic() {

        muted = !muted;

        if (music != null) {

            if (muted) {
                music.stop();
            } else {
                music.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }

        String text = muted ? "UNMUTE" : "MUTE";

        if (welcomeMuteButton != null) {
            welcomeMuteButton.setText(text);
        }

        if (gameMuteButton != null) {
            gameMuteButton.setText(text);
        }
    }


    public void stopMusic() {

        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }


    // ================= AFFICHAGE ACCUEIL =================

    public void showWelcome() {

        cardLayout.show(mainPanel, "WELCOME");

        if (!isVisible()) {
            setLocationRelativeTo(null);
            setVisible(true);
        }

        startMusic();
    }


    // ================= AFFICHAGE DU JEU =================

    public void show(RoomView room) {

        cardLayout.show(mainPanel, "GAME");

        // Mise à jour de la description
        descriptionArea.setText(formatRoom(room));
        descriptionArea.setCaretPosition(0);

        // Mise à jour des informations
        statusLabel.setText(room.getMessage());
        inventoryLabel.setText(formatInventory(room));

        // Mise à jour des actions disponibles
        rebuildButtons(room);

        if (!isVisible()) {
            setLocationRelativeTo(null);
            setVisible(true);
        }

        revalidate();
        repaint();
    }


    // ================= DESCRIPTION DE LA SALLE =================

    private String formatRoom(RoomView room) {

        StringBuilder text = new StringBuilder();

        text.append(room.getRoomName()).append("\n\n");
        text.append(room.getDescription()).append("\n");

        if (room.getCharacterName() != null) {

            text.append("\nPrésent : ")
                    .append(room.getCharacterName());

            text.append(" — ")
                    .append(room.getCharacterDescription());
        }

        if (!room.getItems().isEmpty()) {

            text.append("\nAu sol : ")
                    .append(String.join(", ", room.getItems()));
        }

        if (!room.isFinished()) {

            text.append("\n\nVous pouvez :");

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

            text.append("\n- observer");
            text.append("\n- consulter l'inventaire");
            text.append("\n- quitter");
        }

        return text.toString();
    }


    // ================= INVENTAIRE =================

    private String formatInventory(RoomView room) {

        List<String> inventory = room.getInventory();

        String contents = inventory.isEmpty()
                ? "vide"
                : String.join(", ", inventory);

        return "Sac (" + room.getCarriedWeight()
                + "/" + room.getMaxWeight()
                + ") : " + contents;
    }


    // ================= BOUTONS D'ACTION =================

    private void rebuildButtons(RoomView room) {

        buttonPanel.removeAll();

        if (!room.isFinished()) {

            for (String exit : room.getExits()) {

                buttonPanel.add(
                        action(
                                "Aller " + exit,
                                () -> controller.onGo(exit)
                        )
                );
            }

            for (String item : room.getItems()) {

                buttonPanel.add(
                        action(
                                "Prendre " + item,
                                () -> controller.onTake(item)
                        )
                );
            }

            for (String item : room.getInventory()) {

                buttonPanel.add(
                        action(
                                "Utiliser " + item,
                                () -> controller.onUse(item)
                        )
                );
            }

            if (room.getCharacterName() != null) {

                buttonPanel.add(
                        action(
                                "Parler",
                                controller::onTalk
                        )
                );
            }

            buttonPanel.add(
                    action(
                            "Observer",
                            controller::onLook
                    )
            );
        }

        buttonPanel.revalidate();
        buttonPanel.repaint();
    }


    private JButton action(String label, Runnable command) {

        JButton button = new JButton(label);

        button.addActionListener(
                event -> command.run()
        );

        return button;
    }

}
