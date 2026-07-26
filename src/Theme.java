import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Central place for colors, fonts and small custom-drawn widgets used across the app. */
public final class Theme {
    public static final Color BG           = new Color(0x0F, 0x17, 0x2A);
    public static final Color PANEL        = new Color(0x14, 0x1F, 0x38);
    public static final Color CARD         = new Color(0x18, 0x25, 0x45);
    public static final Color BORDER       = new Color(0x23, 0x31, 0x56);
    public static final Color TEXT         = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TEXT_DIM     = new Color(0x8B, 0x97, 0xAE);
    public static final Color TEAL         = new Color(0x14, 0xB8, 0xA6);
    public static final Color TEAL_DARK    = new Color(0x06, 0x28, 0x24);
    public static final Color AMBER        = new Color(0xF5, 0x9E, 0x0B);
    public static final Color DANGER       = new Color(0xF8, 0x71, 0x71);

    public static final Font FONT_H1   = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_H2   = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL= new Font("SansSerif", Font.PLAIN, 11);

    private Theme() {}

    /** A rounded, filled panel used as a "card" container. */
    public static class Card extends JPanel {
        public Card() {
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
            g2.setColor(BORDER);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A flat, rounded button with a hover-friendly filled or ghost style. */
    public static class Button extends JButton {
        private final boolean primary;
        public Button(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(FONT_H2);
            setForeground(primary ? TEAL_DARK : TEXT);
            setFocusPainted(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(primary ? TEAL : new Color(255, 255, 255, 12));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            if (!primary) {
                g2.setColor(BORDER);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JLabel h1(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H1);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel h2(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H2);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel dim(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_DIM);
        return l;
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static void styleField(JComponent f) {
        f.setBackground(BG);
        f.setForeground(TEXT);
        f.setFont(FONT_BODY);
        if (f instanceof javax.swing.text.JTextComponent) {
            ((javax.swing.text.JTextComponent) f).setCaretColor(TEXT);
        }
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)));
    }
}
