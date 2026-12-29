package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.Timer;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * The text frame at the bottom of the window. It shows one statement at a
 * time, written letter by letter. A click completes the statement being
 * written, or goes to the next one, until the last one.
 */
class StoryPanel extends JPanel {
    /** One text of the frame, under its title. */
    record Statement(String title, String text, Color color) {
    }

    private static final int HEIGHT = 170;
    private static final int LETTER_MS = 28;
    private static final Color GOLD = new Color(212, 168, 83);
    private static final Color HIDDEN = new Color(0, 0, 0, 0);

    private final JLabel title = new JLabel(" ");
    private final JTextPane text = new JTextPane();
    private final JLabel hint = new JLabel(" ", JLabel.RIGHT);
    private final Timer writer = new Timer(LETTER_MS, event -> writeLetter());
    private List<Statement> statements = List.of();
    private int current;
    private int written;
    private int awaited = -1;
    private Runnable onWritten;

    StoryPanel() {
        super(new BorderLayout(0, 4));
        setOpaque(false);
        setPreferredSize(new Dimension(0, HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD, 2),
                BorderFactory.createEmptyBorder(10, 18, 8, 18)));

        title.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        title.setForeground(GOLD);
        hint.setFont(new Font(Font.SERIF, Font.ITALIC, 15));
        hint.setForeground(GOLD);
        text.setEditable(false);
        text.setFocusable(false);
        text.setHighlighter(null);
        text.setOpaque(false);
        text.setBorder(null);

        add(title, BorderLayout.NORTH);
        add(text, BorderLayout.CENTER);
        add(hint, BorderLayout.SOUTH);

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                advance();
            }
        };
        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        setCursor(hand);
        text.setCursor(hand);
        addMouseListener(click);
        text.addMouseListener(click);
    }

    /**
     * Replaces the statements and starts writing the first one.
     */
    void tell(List<Statement> statements) {
        tell(statements, -1, null);
    }

    /**
     * @param awaited  index of a statement
     * @param onWritten called once this statement is completely written
     */
    void tell(List<Statement> statements, int awaited, Runnable onWritten) {
        this.statements = List.copyOf(statements);
        this.awaited = awaited;
        this.onWritten = onWritten;
        write(0);
    }

    void stop() {
        writer.stop();
    }

    private void advance() {
        if (writer.isRunning()) {
            finishWriting();
        } else if (current < statements.size() - 1) {
            write(current + 1);
        }
    }

    /**
     * The whole text is there from the start, but transparent: this way a word
     * never jumps to the next line while it is being written.
     */
    private void write(int index) {
        current = index;
        written = 0;
        Statement statement = statements.get(index);
        title.setText(statement.title());
        hint.setText(" ");
        // French punctuation never starts or ends a line alone. The length does not change.
        text.setText(statement.text().replaceAll("« ", "«\u00a0").replaceAll(" ([»:;?!])", "\u00a0$1"));
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, Font.SERIF);
        StyleConstants.setFontSize(style, 20);
        StyleConstants.setForeground(style, HIDDEN);
        text.getStyledDocument().setCharacterAttributes(0, statement.text().length(), style, true);
        writer.restart();
    }

    private void writeLetter() {
        if (written >= statements.get(current).text().length()) {
            finishWriting();
            return;
        }
        reveal(written, 1);
        written++;
    }

    private void finishWriting() {
        writer.stop();
        reveal(0, statements.get(current).text().length());
        boolean last = current == statements.size() - 1;
        if (statements.size() > 1) {
            hint.setText((current + 1) + " / " + statements.size() + (last ? "" : "   Cliquez pour continuer »"));
        }
        if (current == awaited) {
            awaited = -1;
            onWritten.run();
        }
    }

    private void reveal(int start, int length) {
        SimpleAttributeSet visible = new SimpleAttributeSet();
        StyleConstants.setForeground(visible, statements.get(current).color());
        text.getStyledDocument().setCharacterAttributes(start, length, visible, false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(new Color(18, 10, 6, 215));
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
