package quizapp.ui;

import quizapp.model.Attempt;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Home page of every role: greeting, four stat cards and a table of recent results.
 * Roles only provide their own numbers (abstract methods) - layout is written once.
 */
public abstract class OverviewPage extends Page {
    /** One statistic card. */
    protected static class Stat {
        final String label;
        final String value;
        final Color color;

        public Stat(String label, String value, Color color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private final String userName;
    private final JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
    private final AttemptTableModel model = new AttemptTableModel();

    protected OverviewPage(String userName) {
        this.userName = userName;
        statsRow.setOpaque(false);

        JPanel top = Theme.vbox();
        top.add(Theme.left(header("Hello, " + userName.split(" ")[0] + "!", subtitle())));
        top.add(Box.createVerticalStrut(18));
        top.add(Theme.left(statsRow));
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(model);
        Theme.styleTable(table);
        Theme.widths(table, 150, 230, 80, 80, 80, 70, 170);
        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        card.add(Theme.heading("Recent results"), BorderLayout.NORTH);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    protected abstract String subtitle();
    protected abstract List<Stat> stats();
    protected abstract List<Attempt> recentAttempts();

    @Override
    public void refresh() {
        statsRow.removeAll();
        for (Stat s : stats()) {
            statsRow.add(statCard(s.label, s.value, s.color));
        }
        List<Attempt> recent = recentAttempts();
        model.setAttempts(new ArrayList<>(recent.subList(0, Math.min(8, recent.size()))));
        statsRow.revalidate();
        statsRow.repaint();
    }

    protected String getUserName() { return userName; }
}
