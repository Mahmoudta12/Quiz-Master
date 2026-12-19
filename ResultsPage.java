package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Quiz;
import quizapp.model.User;
import quizapp.service.QuizService;
import quizapp.service.ReportExporter;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Results of the quizzes a user is allowed to see (instructor: own quizzes, admin: all), with filter and CSV export. */
public class ResultsPage extends Page {
    private static final String ALL = "All quizzes";

    private final User user;
    private final QuizService quizzes = QuizService.get();
    private final JComboBox<String> quizFilter = new JComboBox<>();
    private final AttemptTableModel model = new AttemptTableModel();
    private final JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
    private final List<Quiz> filterQuizzes = new ArrayList<>();
    private boolean refreshing;

    public ResultsPage(User user) {
        this.user = user;
        JButton export = Theme.button("Export CSV", Theme.Kind.PRIMARY);
        export.addActionListener(e -> exportCsv());
        quizFilter.setFont(Theme.font(Font.PLAIN, 13));
        quizFilter.setPreferredSize(new Dimension(240, 36));
        quizFilter.addActionListener(e -> {
            if (!refreshing) {
                reload();
            }
        });

        JPanel top = Theme.vbox();
        top.add(Theme.left(header("Results", "Every submitted attempt with scores and pass / fail.", quizFilter, export)));
        top.add(Box.createVerticalStrut(18));
        statsRow.setOpaque(false);
        top.add(Theme.left(statsRow));
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(model);
        Theme.styleTable(table);
        Theme.widths(table, 150, 230, 80, 80, 80, 70, 170);
        Theme.Card card = new Theme.Card(new BorderLayout());
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        refreshing = true;
        Object selected = quizFilter.getSelectedItem();
        quizFilter.removeAllItems();
        quizFilter.addItem(ALL);
        filterQuizzes.clear();
        for (Quiz q : quizzes.getQuizzesFor(user)) {
            filterQuizzes.add(q);
            quizFilter.addItem(q.getTitle());
        }
        if (selected != null) {
            quizFilter.setSelectedItem(selected);
        }
        refreshing = false;
        reload();
    }

    private void reload() {
        List<Attempt> all = quizzes.getAttemptsFor(user);
        int idx = quizFilter.getSelectedIndex();
        List<Attempt> shown = new ArrayList<>();
        if (idx <= 0) {
            shown = all;
        } else {
            Quiz chosen = filterQuizzes.get(idx - 1);
            for (Attempt a : all) {
                if (a.getQuizId() == chosen.getId()) {
                    shown.add(a);
                }
            }
        }
        model.setAttempts(shown);

        QuizService.Stats s = quizzes.statsOf(shown);
        statsRow.removeAll();
        statsRow.add(statCard("Attempts", String.valueOf(s.attempts), Theme.PRIMARY));
        statsRow.add(statCard("Average score", String.format("%.0f%%", s.averagePercent), Theme.TEXT));
        statsRow.add(statCard("Pass rate", String.format("%.0f%%", s.passRate), Theme.SUCCESS));
        statsRow.add(statCard("Highest score", String.format("%.0f%%", s.highestPercent), Theme.WARN));
        statsRow.revalidate();
        statsRow.repaint();
    }

    private void exportCsv() {
        if (model.getRowCount() == 0) {
            Theme.info(this, "There are no results to export yet.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("quiz-results.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ReportExporter.exportCsv(model.getAttempts(), chooser.getSelectedFile());
                Theme.info(this, "Saved " + model.getRowCount() + " results to\n" + chooser.getSelectedFile().getName());
            } catch (IOException ex) {
                Theme.error(this, "Could not save the file: " + ex.getMessage());
            }
        }
    }
}
