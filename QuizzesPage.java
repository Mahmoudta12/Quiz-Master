package quizapp.ui;

import quizapp.model.Instructor;
import quizapp.model.Quiz;
import quizapp.service.QuizService;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Instructor screen: list of own quizzes with create / edit / publish / delete. */
public class QuizzesPage extends Page {
    private final Instructor instructor;
    private final QuizService service = QuizService.get();
    private final QuizModel model = new QuizModel();
    private final JTable table = new JTable(model);

    public QuizzesPage(Instructor instructor) {
        this.instructor = instructor;
        JButton create = Theme.button("+ New quiz", Theme.Kind.PRIMARY);
        create.addActionListener(e -> createQuiz());
        add(header("My Quizzes", "Build quizzes, then publish them so students can take them.", create), BorderLayout.NORTH);

        Theme.styleTable(table);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editSelected();
            }
        });
        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        card.add(Theme.scroll(table), BorderLayout.CENTER);

        JButton edit = Theme.button("Edit", Theme.Kind.SECONDARY);
        edit.addActionListener(e -> editSelected());
        JButton toggle = Theme.button("Publish / Unpublish", Theme.Kind.SUCCESS);
        toggle.addActionListener(e -> togglePublish());
        JButton delete = Theme.button("Delete", Theme.Kind.DANGER);
        delete.addActionListener(e -> deleteSelected());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(edit);
        bar.add(toggle);
        bar.add(delete);
        card.add(bar, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        model.setQuizzes(service.getQuizzesFor(instructor));
    }

    private Quiz selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.info(this, "Select a quiz first.");
            return null;
        }
        return model.get(row);
    }

    private void createQuiz() {
        Quiz quiz = service.newQuiz(instructor);
        QuizEditorDialog d = new QuizEditorDialog(SwingUtilities.getWindowAncestor(this), quiz, true);
        d.setVisible(true);
        refresh();
    }

    private void editSelected() {
        Quiz q = selected();
        if (q != null) {
            new QuizEditorDialog(SwingUtilities.getWindowAncestor(this), q, false).setVisible(true);
            refresh();
        }
    }

    private void togglePublish() {
        Quiz q = selected();
        if (q == null) {
            return;
        }
        try {
            service.setPublished(q, !q.isPublished());
            refresh();
        } catch (IllegalStateException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        Quiz q = selected();
        if (q != null && Theme.confirm(this, "Delete \"" + q.getTitle() + "\" and all its results?")) {
            service.deleteQuiz(q);
            refresh();
        }
    }

    private static class QuizModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Title", "Questions", "Points", "Time", "Pass %", "Status"};
        private List<Quiz> quizzes = new ArrayList<>();

        void setQuizzes(List<Quiz> quizzes) {
            this.quizzes = quizzes;
            fireTableDataChanged();
        }

        Quiz get(int row) { return quizzes.get(row); }

        @Override public int getRowCount() { return quizzes.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            Quiz q = quizzes.get(row);
            switch (col) {
                case 0: return q.getTitle();
                case 1: return q.getQuestionCount();
                case 2: return q.getTotalPoints();
                case 3: return q.getTimeLimitMinutes() == 0 ? "No limit" : q.getTimeLimitMinutes() + " min";
                case 4: return q.getPassingPercent() + "%";
                default: return q.isPublished() ? "Published" : "Draft";
            }
        }
    }
}
