package quizapp.ui;

import quizapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shared window for every role: dark sidebar + header + page area.
 * Each role (Admin / Instructor / Student) extends this class and only says WHICH pages it has.
 */
public abstract class BaseDashboard extends JFrame {
    protected final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel pageArea = new JPanel(cards);
    private final JPanel nav = new JPanel();
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    protected BaseDashboard(User user) {
        super("QuizMaster  -  " + user.getRole());
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);
        pageArea.setOpaque(false);
        root.add(pageArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    /** Subclasses call addPage(...) for each screen they offer. */
    protected abstract void buildPages();

    /** Accent color shown on the role badge. */
    protected abstract Color roleColor();

    protected final void addPage(String title, Page page) {
        pages.put(title, page);
        pageArea.add(page, title);
        NavButton b = new NavButton(title);
        b.addActionListener(e -> showPage(title));
        navButtons.put(title, b);
        nav.add(b);
        nav.add(Box.createVerticalStrut(4));
    }

    protected final void showPage(String title) {
        Page p = pages.get(title);
        p.refresh();
        cards.show(pageArea, title);
        navButtons.forEach((name, b) -> b.setActive(name.equals(title)));
    }

    /** Builds the pages, shows the first one and makes the window visible. */
    public final void open() {
        buildPages();
        showPage(pages.keySet().iterator().next());
        setVisible(true);
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(232, 0));
        side.setBorder(new EmptyBorder(26, 16, 20, 16));

        JPanel top = Theme.vbox();
        JLabel brand = new JLabel("QuizMaster");
        brand.setFont(Theme.font(Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        top.add(Theme.left(brand));
        JLabel sub = new JLabel("Quiz & Assessment Manager");
        sub.setFont(Theme.font(Font.PLAIN, 11));
        sub.setForeground(new Color(0xA5B4FC));
        top.add(Theme.left(sub));
        top.add(Box.createVerticalStrut(30));
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        top.add(Theme.left(nav));
        side.add(top, BorderLayout.NORTH);

        JPanel bottom = Theme.vbox();
        JLabel name = new JLabel(user.getFullName());
        name.setFont(Theme.font(Font.BOLD, 14));
        name.setForeground(Color.WHITE);
        bottom.add(Theme.left(name));
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(Theme.left(new Theme.Badge(user.getRole().toUpperCase(), Color.WHITE, roleColor())));
        bottom.add(Box.createVerticalStrut(16));
        JButton logout = Theme.button("Log out", Theme.Kind.SECONDARY);
        logout.addActionListener(e -> logout());
        bottom.add(Theme.left(logout));
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    /** Sidebar item. */
    private static class NavButton extends JButton {
        private boolean active;
        private boolean hover;

        NavButton(String text) {
            super(text);
            setUI(new BasicButtonUI());
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(LEFT);
            setFont(Theme.font(Font.BOLD, 14));
            setForeground(new Color(0xC7D2FE));
            setBorder(new EmptyBorder(11, 16, 11, 16));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(0xC7D2FE));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
