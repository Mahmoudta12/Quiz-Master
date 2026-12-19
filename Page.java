package quizapp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** One screen inside a dashboard. refresh() is called every time the page is shown. */
public abstract class Page extends JPanel {
    protected Page() {
        super(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(26, 30, 26, 30));
    }

    public abstract void refresh();

    /** Page title + subtitle on the left, optional action buttons on the right. */
    protected JPanel header(String title, String subtitle, JComponent... actions) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JPanel texts = Theme.vbox();
        texts.add(Theme.left(Theme.title(title)));
        texts.add(Box.createVerticalStrut(2));
        texts.add(Theme.left(Theme.muted(subtitle)));
        bar.add(texts, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        for (JComponent a : actions) {
            right.add(a);
        }
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** A small statistic card: big number on top, caption below. */
    protected static JComponent statCard(String label, String value, Color accent) {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 4));
        JLabel number = new JLabel(value);
        number.setFont(Theme.font(Font.BOLD, 30));
        number.setForeground(accent);
        JLabel caption = Theme.muted(label);
        card.add(number, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        return card;
    }
}
