package view;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * A panel entirely covered by an image. The image is never stretched:
 * the part that does not fit in the panel is cropped.
 */
class ImagePanel extends JPanel {
    private static final int LARGE_WIDTH = 2600;

    /** Which side is cropped: 0 keeps the left of the image, 1 keeps the right. */
    private final double horizontalFocus;
    private BufferedImage image;

    ImagePanel(double horizontalFocus) {
        super(new BorderLayout());
        this.horizontalFocus = horizontalFocus;
        setBackground(new Color(12, 10, 9));
    }

    /**
     * @param image the new background, or null for a plain dark one
     */
    void setImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    /**
     * @return where the whole image is drawn, cropped parts included
     */
    Rectangle imageBounds() {
        double imageWidth = image == null ? 16 : image.getWidth();
        double imageHeight = image == null ? 9 : image.getHeight();
        double scale = Math.max(getWidth() / imageWidth, getHeight() / imageHeight);
        int width = (int) Math.ceil(imageWidth * scale);
        int height = (int) Math.ceil(imageHeight * scale);
        return new Rectangle(
                (int) ((getWidth() - width) * horizontalFocus), (getHeight() - height) / 2, width, height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (image == null) {
            return;
        }
        Rectangle bounds = imageBounds();
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, bounds.x, bounds.y, bounds.width, bounds.height, null);
        g.dispose();
    }

    /**
     * A 4K image is loaded at half its size: enough for a window, faster to draw.
     *
     * @return the image, or null when it cannot be read
     */
    static BufferedImage load(String path) {
        try (InputStream in = ImagePanel.class.getClassLoader().getResourceAsStream(path)) {
            BufferedImage full = in == null ? null : ImageIO.read(in);
            if (full == null || full.getWidth() < LARGE_WIDTH) {
                return full;
            }
            BufferedImage half = new BufferedImage(
                    full.getWidth() / 2, full.getHeight() / 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = half.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(full, 0, 0, half.getWidth(), half.getHeight(), null);
            g.dispose();
            return half;
        } catch (IOException ex) {
            return null;
        }
    }
}
