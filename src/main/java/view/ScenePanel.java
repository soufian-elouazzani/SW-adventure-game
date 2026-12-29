package view;

import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.Map;

/**
 * The current room, over the whole window. The passage to the next room is
 * the door of the image: a click on it goes forward. An arrow on the left goes back.
 */
class ScenePanel extends ImagePanel {
    private static final Color GOLD = new Color(255, 206, 110);

    private static final String LABEL_ENTER = "Entrer";
    private static final String LABEL_BACK = "Revenir";

    /** Where the door is in each image, as fractions of the image: x, y, width, height. */
    private static final Map<String, Rectangle2D.Double> DOORS = Map.of(
            "images/porte_pyramide.jpg", new Rectangle2D.Double(0.436, 0.324, 0.128, 0.390),
            "images/grand_hall.jpg", new Rectangle2D.Double(0.450, 0.404, 0.101, 0.248),
            "images/fosse.jpg", new Rectangle2D.Double(0.452, 0.267, 0.096, 0.237),
            "images/ermitage.jpg", new Rectangle2D.Double(0.451, 0.297, 0.098, 0.274),
            "images/galerie.jpg", new Rectangle2D.Double(0.468, 0.407, 0.065, 0.162),
            "images/gardien.jpg", new Rectangle2D.Double(0.444, 0.394, 0.111, 0.275));
    private static final Rectangle2D.Double DEFAULT_DOOR = new Rectangle2D.Double(0.440, 0.390, 0.120, 0.270);

    private final DoorButton doorButton;
    private final BackButton backButton;
    private String imagePath;
    private Rectangle2D.Double door = DEFAULT_DOOR;

    /**
     * Add the other components first: the last one added is painted under them.
     */
    ScenePanel(Runnable onDoor, Runnable onBack) {
        super(0.5);
        doorButton = new DoorButton(onDoor);
        backButton = new BackButton(onBack);
    }

    void addPassages() {
        add(backButton, BorderLayout.WEST);
        add(doorButton, BorderLayout.CENTER);
    }

    void showRoom(String path, boolean blinded, boolean exitAvailable, boolean backAvailable) {
        String wanted = blinded ? null : path;
        if (wanted == null || !wanted.equals(imagePath)) {
            setImage(wanted == null ? null : load(wanted));
            imagePath = wanted;
        }
        door = DOORS.getOrDefault(path, DEFAULT_DOOR);
        doorButton.alwaysVisible = blinded;
        doorButton.setVisible(exitAvailable);
        backButton.setVisible(backAvailable);
        revalidate();
    }

    /** The door follows the image when the window changes size, but never leaves the window. */
    @Override
    public void doLayout() {
        super.doLayout();
        Rectangle image = imageBounds();
        int width = (int) (door.width * image.width);
        int x = (int) (image.x + door.x * image.width);
        doorButton.setBounds(
                Math.max(0, Math.min(x, getWidth() - width - 8)),
                (int) (image.y + door.y * image.height),
                width,
                (int) (door.height * image.height));
        backButton.setBounds(14, (int) (getHeight() * 0.42), 116, 48);
    }

    /** Invisible over the door of the image, except when the mouse is on it or in the dark. */
    private static class DoorButton extends JButton {
        private boolean alwaysVisible;

        DoorButton(Runnable command) {
            prepare(this, LABEL_ENTER, command);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (!alwaysVisible && !getModel().isRollover()) {
                return;
            }
            Graphics2D g = smooth(graphics);
            // Slightly narrower at the top, like the doors of the pyramid.
            double inset = 2;
            double slope = getWidth() * 0.04;
            Path2D shape = new Path2D.Double();
            shape.moveTo(inset + slope, inset);
            shape.lineTo(getWidth() - inset - slope, inset);
            shape.lineTo(getWidth() - inset, getHeight() - inset);
            shape.lineTo(inset, getHeight() - inset);
            shape.closePath();
            g.setColor(new Color(20, 8, 2, 130));
            g.fill(shape);
            g.setColor(GOLD);
            g.setStroke(new BasicStroke(4));
            g.draw(shape);
            g.setFont(new Font(Font.SERIF, Font.BOLD, 22));
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(LABEL_ENTER, (getWidth() - metrics.stringWidth(LABEL_ENTER)) / 2, getHeight() / 2);
            g.dispose();
        }
    }

    /** An arrow on the left edge of the window. */
    private static class BackButton extends JButton {
        BackButton(Runnable command) {
            prepare(this, LABEL_BACK, command);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = smooth(graphics);
            boolean hovered = getModel().isRollover();
            int head = 26;
            int bottom = getHeight() - 3;
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(3, getHeight() / 2.0);
            arrow.lineTo(head, 3);
            arrow.lineTo(getWidth() - 3, 3);
            arrow.lineTo(getWidth() - 3, bottom);
            arrow.lineTo(head, bottom);
            arrow.closePath();
            g.setColor(hovered ? new Color(138, 90, 32, 235) : new Color(18, 10, 6, 200));
            g.fill(arrow);
            g.setColor(GOLD);
            g.setStroke(new BasicStroke(2));
            g.draw(arrow);
            g.setFont(new Font(Font.SERIF, Font.BOLD, 18));
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(LABEL_BACK, head + 2, (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
            g.dispose();
        }
    }

    private static void prepare(JButton button, String label, Runnable command) {
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setPreferredSize(new Dimension(0, 0));
        button.setToolTipText(label);
        button.getAccessibleContext().setAccessibleName(label);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> command.run());
    }

    private static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
}
