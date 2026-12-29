package view;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

/**
 * The first screen: the pyramid fills the window, with the title of the game,
 * the start button in the middle and the sound button in the top right corner.
 */
class WelcomePanel extends ImagePanel {
    private static final String IMAGE = "images/background_intro.jpg";
    /** The main pyramid is on the left: crop the right side of the image more. */
    private static final double HORIZONTAL_FOCUS = 0.25;

    WelcomePanel(String title, JButton startButton, JButton soundButton) {
        super(HORIZONTAL_FOCUS);
        setImage(load(IMAGE));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 14));
        top.setOpaque(false);
        top.add(soundButton);

        JLabel titleLabel = new ShadowLabel(title);
        titleLabel.setFont(new Font(Font.SERIF, Font.BOLD, 52));
        titleLabel.setForeground(new Color(255, 226, 160));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setOpaque(false);
        column.add(titleLabel);
        column.add(Box.createVerticalStrut(36));
        column.add(startButton);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(column);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    /** A label with a dark shadow, readable on the bright parts of the image. */
    private static class ShadowLabel extends JLabel {
        private static final int OFFSET = 3;

        ShadowLabel(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(getFont());
            int baseline = g.getFontMetrics().getAscent();
            g.setColor(new Color(20, 8, 2, 210));
            g.drawString(getText(), OFFSET, baseline + OFFSET);
            g.setColor(getForeground());
            g.drawString(getText(), 0, baseline);
            g.dispose();
        }
    }
}
