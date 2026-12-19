package quizapp.ui;

import quizapp.model.Question;
import quizapp.model.Quiz;
import quizapp.service.QuizService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Create or edit a quiz: details on top, question list below. Nothing is saved until "Save quiz". */
public class QuizEditorDialog extends JDialog {
    private final Quiz quiz;
    private final List<Question> questions = new ArrayList<>();
    private boolean saved;

    private final JTextField title = Theme.textField(20);
    private final JTextArea description = Theme.textArea(2);
    private final JSpinner minutes = new JSpinner(new SpinnerNumberModel(15, 0, 300, 5));
    private final JSpinner passing = new JSpinner(new SpinnerNumberModel(60, 1, 100, 5));
    private final QuestionModel model = new QuestionModel();
    private final JTable table = new JTable(model);
    private final JLabel error = new JLabel(" ");

    public QuizEditorDialog(Window owner, Quiz quiz, boolean isNew) {
        super(owner, isNew ? "New quiz" : "Edit quiz", ModalityType.APPLICATION_MODAL);
        this.quiz = quiz;
        setSize(900, 720);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));
        setContentPane(root);

        root.add(buildDetailsCard(isNew), BorderLayout.NORTH);
        root.add(buildQuestionsCard(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        title.setText(isNew ? "" : quiz.getTitle());
        description.setText(quiz.getDescription());
        minutes.setValue(quiz.getTimeLimitMinutes());
        passing.setValue(quiz.getPassingPercent());
        questions.addAll(quiz.getQuestions());
        model.fireTableDataChanged();
    }

    public boolean isSaved() { return saved; }

    // ------------------------------------------------------------ layout
    private JComponent buildDetailsCard(boolean isNew) {
        Theme.Card card = new Theme.Card(new BorderLayout(20, 0));
        JPanel left = Theme.vbox();
        left.add(Theme.left(Theme.heading(isNew ? "Create a new quiz" : "Quiz details")));
        left.add(Theme.left(Theme.fieldLabel("Title")));
        left.add(Theme.left(title));
        left.add(Theme.left(Theme.fieldLabel("Description")));
        left.add(Theme.left(new JScrollPane(description)));
        card.add(left, BorderLayout.CENTER);

        JPanel right = Theme.vbox();
        right.setPreferredSize(new Dimension(190, 0));
        right.add(Box.createVerticalStrut(28));
        right.add(Theme.left(Theme.fieldLabel("Time limit (minutes, 0 = none)")));
        right.add(Theme.left(minutes));
        right.add(Theme.left(Theme.fieldLabel("Passing score (%)")));
        right.add(Theme.left(passing));
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JComponent buildQuestionsCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        JButton add = Theme.button("+ Add question", Theme.Kind.PRIMARY);
        add.addActionListener(e -> addQuestion());
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.heading("Questions"), BorderLayout.WEST);
        head.add(add, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setMinWidth(130);
        table.getColumnModel().getColumn(1).setMaxWidth(130);
        table.getColumnModel().getColumn(3).setMaxWidth(70);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editQuestion();
            }
        });
        card.add(Theme.scroll(table), BorderLayout.CENTER);

        JButton edit = Theme.button("Edit", Theme.Kind.SECONDARY);
        edit.addActionListener(e -> editQuestion());
        JButton up = Theme.button("Move up", Theme.Kind.SECONDARY);
        up.addActionListener(e -> move(-1));
        JButton down = Theme.button("Move down", Theme.Kind.SECONDARY);
        down.addActionListener(e -> move(1));
        JButton delete = Theme.button("Delete", Theme.Kind.DANGER);
        delete.addActionListener(e -> deleteQuestion());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(edit);
        bar.add(up);
        bar.add(down);
        bar.add(delete);
        card.add(bar, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildFooter() {
        error.setForeground(Theme.DANGER);
        JButton cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
        cancel.addActionListener(e -> dispose());
        JButton save = Theme.button("Save quiz", Theme.Kind.SUCCESS);
        save.addActionListener(e -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(error, BorderLayout.WEST);
        p.add(buttons, BorderLayout.EAST);
        return p;
    }

    // ------------------------------------------------------------ actions
    private void addQuestion() {
        int nextId = 1;
        for (Question q : questions) {
            nextId = Math.max(nextId, q.getId() + 1);
        }
        QuestionDialog d = new QuestionDialog(this, null, nextId);
        d.setVisible(true);
        if (d.getResult() != null) {
            questions.add(d.getResult());
            model.fireTableDataChanged();
        }
    }

    private void editQuestion() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.info(this, "Select a question first.");
            return;
        }
        QuestionDialog d = new QuestionDialog(this, questions.get(row), 0);
        d.setVisible(true);
        if (d.getResult() != null) {
            questions.set(row, d.getResult());
            model.fireTableDataChanged();
            table.setRowSelectionInterval(row, row);
        }
    }

    private void deleteQuestion() {
        int row = table.getSelectedRow();
        if (row >= 0 && Theme.confirm(this, "Delete this question?")) {
            questions.remove(row);
            model.fireTableDataChanged();
        }
    }

    private void move(int delta) {
        int row = table.getSelectedRow();
        int target = row + delta;
        if (row < 0 || target < 0 || target >= questions.size()) {
            return;
        }
        Collections.swap(questions, row, target);
        model.fireTableDataChanged();
        table.setRowSelectionInterval(target, target);
    }

    private void save() {
        try {
            quiz.setTitle(title.getText());
            quiz.setDescription(description.getText());
            quiz.setTimeLimitMinutes((Integer) minutes.getValue());
            quiz.setPassingPercent((Integer) passing.getValue());
            if (questions.isEmpty()) {
                throw new IllegalArgumentException("Add at least one question.");
            }
            quiz.setQuestions(questions);
            QuizService.get().saveQuiz(quiz);
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            error.setText(ex.getMessage());
        }
    }

    // ------------------------------------------------------------ table model
    private class QuestionModel extends AbstractTableModel {
        private final String[] columns = {"#", "Type", "Question", "Points"};

        @Override public int getRowCount() { return questions.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int c) { return columns[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            Question q = questions.get(row);
            switch (col) {
                case 0: return row + 1;
                case 1: return q.getType();
                case 2: return q.getText();
                default: return q.getPoints();
            }
        }
    }
}
