package quizapp.ui;

import quizapp.model.MCQQuestion;
import quizapp.model.Question;
import quizapp.model.ShortAnswerQuestion;
import quizapp.model.TrueFalseQuestion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Add or edit one question. The form switches with the chosen type; the result is a Question object. */
public class QuestionDialog extends JDialog {
    private static final String MCQ = "Multiple Choice";
    private static final String TF = "True / False";
    private static final String SHORT = "Short Answer";

    private final int questionId;
    private Question result;

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{MCQ, TF, SHORT});
    private final JTextArea text = Theme.textArea(3);
    private final JSpinner points = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final CardLayout typeCards = new CardLayout();
    private final JPanel typePanel = new JPanel(typeCards);
    private final JTextField[] optionFields = new JTextField[4];
    private final JRadioButton[] correctRadios = new JRadioButton[4];
    private final JRadioButton tfTrue = new JRadioButton("True", true);
    private final JRadioButton tfFalse = new JRadioButton("False");
    private final JTextField accepted = Theme.textField(20);
    private final JLabel error = new JLabel(" ");

    /** @param existing question to edit, or null to create a new one with the given id */
    public QuestionDialog(Window owner, Question existing, int newId) {
        super(owner, existing == null ? "Add question" : "Edit question", ModalityType.APPLICATION_MODAL);
        this.questionId = existing == null ? newId : existing.getId();
        setSize(580, 620);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));
        setContentPane(root);

        JPanel form = Theme.vbox();
        form.add(Theme.left(Theme.title(existing == null ? "New question" : "Edit question")));
        form.add(Theme.left(Theme.fieldLabel("Question type")));
        form.add(Theme.left(typeBox));
        form.add(Theme.left(Theme.fieldLabel("Question text")));
        form.add(Theme.left(new JScrollPane(text)));
        form.add(Theme.left(Theme.fieldLabel("Points")));
        points.setMaximumSize(new Dimension(90, 34));
        form.add(Theme.left(points));
        form.add(Box.createVerticalStrut(8));

        typePanel.setOpaque(false);
        typePanel.add(buildMcqPanel(), MCQ);
        typePanel.add(buildTfPanel(), TF);
        typePanel.add(buildShortPanel(), SHORT);
        form.add(Theme.left(typePanel));
        root.add(form, BorderLayout.CENTER);

        typeBox.addActionListener(e -> typeCards.show(typePanel, (String) typeBox.getSelectedItem()));

        error.setForeground(Theme.DANGER);
        JButton cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
        cancel.addActionListener(e -> dispose());
        JButton save = Theme.button("Save question", Theme.Kind.PRIMARY);
        save.addActionListener(e -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(error, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        if (existing != null) {
            fill(existing);
        }
    }

    public Question getResult() { return result; }

    // ------------------------------------------------------------ type panels
    private JComponent buildMcqPanel() {
        JPanel p = Theme.vbox();
        p.add(Theme.left(Theme.fieldLabel("Options  (select the correct one, leave unused options empty)")));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            optionFields[i] = Theme.textField(20);
            correctRadios[i] = new JRadioButton();
            correctRadios[i].setOpaque(false);
            group.add(correctRadios[i]);
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.add(correctRadios[i], BorderLayout.WEST);
            row.add(optionFields[i], BorderLayout.CENTER);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            p.add(Theme.left(row));
            p.add(Box.createVerticalStrut(6));
        }
        correctRadios[0].setSelected(true);
        return p;
    }

    private JComponent buildTfPanel() {
        JPanel p = Theme.vbox();
        p.add(Theme.left(Theme.fieldLabel("Correct answer")));
        ButtonGroup g = new ButtonGroup();
        g.add(tfTrue);
        g.add(tfFalse);
        tfTrue.setOpaque(false);
        tfFalse.setOpaque(false);
        p.add(Theme.left(tfTrue));
        p.add(Theme.left(tfFalse));
        return p;
    }

    private JComponent buildShortPanel() {
        JPanel p = Theme.vbox();
        p.add(Theme.left(Theme.fieldLabel("Accepted answers (separate several with  |  )")));
        p.add(Theme.left(accepted));
        p.add(Theme.left(Theme.muted("Matching ignores capital letters and extra spaces.")));
        return p;
    }

    // ------------------------------------------------------------ load / save
    private void fill(Question q) {
        text.setText(q.getText());
        points.setValue(q.getPoints());
        // polymorphism in action: each type exposes what the form needs
        if (q instanceof MCQQuestion) {
            typeBox.setSelectedItem(MCQ);
            List<String> opts = q.getOptions();
            for (int i = 0; i < opts.size() && i < 4; i++) {
                optionFields[i].setText(opts.get(i));
            }
            correctRadios[((MCQQuestion) q).getCorrectIndex()].setSelected(true);
        } else if (q instanceof TrueFalseQuestion) {
            typeBox.setSelectedItem(TF);
            (((TrueFalseQuestion) q).getCorrectValue() ? tfTrue : tfFalse).setSelected(true);
        } else {
            typeBox.setSelectedItem(SHORT);
            accepted.setText(String.join(" | ", ((ShortAnswerQuestion) q).getAcceptedAnswers()));
        }
        typeBox.setEnabled(false);
        typeCards.show(typePanel, (String) typeBox.getSelectedItem());
    }

    private void save() {
        try {
            String type = (String) typeBox.getSelectedItem();
            int pts = (Integer) points.getValue();
            String q = text.getText();
            if (MCQ.equals(type)) {
                List<String> opts = new ArrayList<>();
                int correct = -1;
                for (int i = 0; i < 4; i++) {
                    String o = optionFields[i].getText().trim();
                    if (!o.isEmpty()) {
                        if (correctRadios[i].isSelected()) {
                            correct = opts.size();
                        }
                        opts.add(o);
                    }
                }
                result = new MCQQuestion(questionId, q, pts, opts, correct);
            } else if (TF.equals(type)) {
                result = new TrueFalseQuestion(questionId, q, pts, tfTrue.isSelected());
            } else {
                result = new ShortAnswerQuestion(questionId, q, pts, Arrays.asList(accepted.getText().split("\\|")));
            }
            dispose();
        } catch (IllegalArgumentException ex) {
            error.setText(ex.getMessage());
        }
    }
}
