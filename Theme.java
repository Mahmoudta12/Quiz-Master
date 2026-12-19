package quizapp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Central place for colors, fonts and small reusable styled components (consistent UI/UX). */
public final class Theme {
    private Theme() { }

    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_DARK = new Color(0x3730A3);
    public static final Color PRIMARY_LIGHT = new Color(0xEEF2FF);
    public static final Color SIDEBAR = new Color(0x1E1B4B);
    public static final Color BG = new Color(0xF5F6FA);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x111827);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xE5E7EB);
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_LIGHT = new Color(0xDCFCE7);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_LIGHT = new Color(0xFEE2E2);
    public static final Color WARN = new Color(0xB45309);
    public static final Color WARN_LIGHT = new Color(0xFEF3C7);

    public enum Kind { PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /** Call once at start-up, before any window is created. */
    public static void install() {
        UIManager.put("nimbusBase", new Color(0x4B5563));
        UIManager.put("nimbusFocus", PRIMARY);
        UIManager.put("nimbusOrange", PRIMARY);   // progress bar colour
        UIManager.put("nimbusSelectionBackground", PRIMARY);
        UIManager.put("control", BG);
        UIManager.put("defaultFont", font(Font.PLAIN, 13));
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));
    }

    // ------------------------------------------------------------------ text helpers
    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 24));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 16));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(new Color(0x374151));
        l.setBorder(new EmptyBorder(10, 0, 4, 0));
        return l;
    }

    /** Multi-line text with a fixed pixel width (wraps words, never clipped, safe for any characters). */
    public static JTextArea wrap(String text, int widthPx, Font font, Color color) {
        JTextArea a = new JTextArea(text) {
            @Override
            public Dimension getPreferredSize() {
                setSize(widthPx, Short.MAX_VALUE);
                return new Dimension(widthPx, super.getPreferredSize().height);
            }

            @Override
            public Dimension getMaximumSize() { return getPreferredSize(); }
        };
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setFocusable(false);
        a.setOpaque(false);
        a.setBorder(null);
        a.setFont(font);
        a.setForeground(color);
        a.setAlignmentX(Component.LEFT_ALIGNMENT);
        return a;
    }

    public static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    public static JPanel vbox() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    // ------------------------------------------------------------------ inputs
    public static void styleField(JTextComponent c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setForeground(TEXT);
        c.setBackground(Color.WHITE);
        c.setCaretColor(PRIMARY);
        setFieldBorder(c, BORDER);
        if (c instanceof JTextField) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        }
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { setFieldBorder(c, PRIMARY); }
            @Override public void focusLost(FocusEvent e) { setFieldBorder(c, BORDER); }
        });
    }

    private static void setFieldBorder(JComponent c, Color color) {
        c.setBorder(new CompoundBorder(new LineBorder(color, 1), new EmptyBorder(8, 10, 8, 10)));
    }

    public static JTextField textField(int columns) {
        JTextField f = new JTextField(columns);
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        styleField(f);
        return f;
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        styleField(a);
        return a;
    }

    // ------------------------------------------------------------------ buttons
    public static JButton button(String text, Kind kind) {
        return new RoundedButton(text, kind);
    }

    private static class RoundedButton extends JButton {
        private final Kind kind;
        private boolean hover;

        RoundedButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setUI(new BasicButtonUI());
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(font(Font.BOLD, 13));
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg;
            Color fg;
            switch (kind) {
                case PRIMARY: bg = hover ? PRIMARY_DARK : PRIMARY; fg = Color.WHITE; break;
                case DANGER: bg = hover ? new Color(0xB91C1C) : DANGER; fg = Color.WHITE; break;
                case SUCCESS: bg = hover ? new Color(0x166534) : new Color(0x16A34A); fg = Color.WHITE; break;
                case GHOST: bg = hover ? PRIMARY_LIGHT : new Color(0, 0, 0, 0); fg = PRIMARY; break;
                default: bg = hover ? new Color(0xF3F4F6) : Color.WHITE; fg = TEXT; break;
            }
            if (!isEnabled()) {
                bg = kind == Kind.SECONDARY || kind == Kind.GHOST ? new Color(0xF3F4F6) : new Color(0xC7C9D1);
                fg = new Color(0x9CA3AF);
            }
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (kind == Kind.SECONDARY) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();
            setForeground(fg);
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ cards and badges
    public static class Card extends JPanel {
        public Card() { this(new BorderLayout()); }

        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(18, 20, 18, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class Badge extends JLabel {
        private final Color background;

        public Badge(String text, Color foreground, Color background) {
            super(text);
            this.background = background;
            setForeground(foreground);
            setFont(font(Font.BOLD, 11));
            setOpaque(false);
            setBorder(new EmptyBorder(3, 10, 3, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ tables
    public static void styleTable(JTable t) {
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFont(font(Font.PLAIN, 13));

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, false, row, col);
                String s = value == null ? "" : value.toString();
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setBackground(selected ? PRIMARY_LIGHT : (row % 2 == 0 ? Color.WHITE : new Color(0xFAFAFC)));
                setForeground(TEXT);
                setFont(font(Font.PLAIN, 13));
                switch (s) {
                    case "Passed": case "Published": setForeground(SUCCESS); setFont(font(Font.BOLD, 13)); break;
                    case "Failed": setForeground(DANGER); setFont(font(Font.BOLD, 13)); break;
                    case "Draft": setForeground(WARN); setFont(font(Font.BOLD, 13)); break;
                    default: break;
                }
                return this;
            }
        });

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 40));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, false, false, row, col);
                setText(value == null ? "" : value.toString().toUpperCase());
                setFont(font(Font.BOLD, 11));
                setForeground(MUTED);
                setBackground(new Color(0xF9FAFB));
                setBorder(new CompoundBorder(new javax.swing.border.MatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 14, 0, 14)));
                setHorizontalAlignment(LEFT);
                return this;
            }
        });
    }

    /** Sets the preferred width of each column (the table still stretches to fill the space). */
    public static void widths(JTable t, int... widths) {
        for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Slim rounded progress bar (0-100). */
    public static class ProgressBar extends JComponent {
        private int value;

        public ProgressBar() { setPreferredSize(new Dimension(10, 8)); }

        public void setValue(int percent) {
            this.value = Math.max(0, Math.min(100, percent));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            g2.setColor(new Color(0xE5E7EB));
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            g2.setColor(PRIMARY);
            g2.fillRoundRect(0, 0, Math.max(h, getWidth() * value / 100), h, h, h);
            g2.dispose();
        }
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Small helper for confirm / error dialogs so wording and look stay consistent. */
    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Oops", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "QuizMaster", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
