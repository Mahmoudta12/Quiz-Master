package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Question;
import quizapp.model.Quiz;
import quizapp.model.User;
import quizapp.service.QuizService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The exam screen: one question at a time, countdown timer, question navigator,
 * automatic submit when the time is over.
 */
public class QuizTakingDialog extends JDialog {
    private final Quiz quiz;
    private final User student;
    private final List<Question> questions;
    private final Map<Integer, String> answers = new HashMap<>();
    private final int limitSeconds;
    private final long startMillis = System.currentTimeMillis();
    private final Timer timer;
    private int index;
    private int elapsed;
    private Attempt result;

    private final JLabel timerLabel = new JLabel();
    private final JLabel counter = Theme.muted("");
    private final Theme.ProgressBar progress = new Theme.ProgressBar();
    private final JPanel questionHolder = new JPanel(new BorderLayout());
    private final JPanel navGrid = new JPanel(new GridLayout(0, 5, 6, 6));
    private final JButton prev = Theme.button("Previous", Theme.Kind.SECONDARY);
    private final JButton next = Theme.button("Next", Theme.Kind.PRIMARY);

    /** Opens the exam and, when the student submits, shows the result screen. */
    public static Attempt run(Window owner, Quiz quiz, User student) {
        String limit = quiz.getTimeLimitMinutes() == 0 ? "no time limit"
                : "a time limit of " + quiz.getTimeLimitMinutes() + " minutes";
        if (!Theme.confirm(owner, "Start \"" + quiz.getTitle() + "\"?\n\n" + quiz.getQuestionCount()
                + " questions  -  " + limit + ".\nThe timer starts as soon as you click Yes.")) {
            return null;
        }
        QuizTakingDialog dialog = new QuizTakingDialog(owner, quiz, student);
        dialog.setVisible(true);
        return dialog.result;
    }

    private QuizTakingDialog(Window owner, Quiz quiz, User student) {
        super(owner, quiz.getTitle(), ModalityType.APPLICATION_MODAL);
        this.quiz = quiz;
        this.student = student;
        this.questions = quiz.getQuestions();
        this.limitSeconds = quiz.getTimeLimitMinutes() * 60;
        setSize(1080, 700);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (Theme.confirm(QuizTakingDialog.this, "Leave the quiz? Your answers will NOT be saved.")) {
                    timer.stop();
                    dispose();
                }
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 26, 10, 26));
        Theme.Card questionCard = new Theme.Card(new BorderLayout());
        questionHolder.setOpaque(false);
        questionCard.add(questionHolder, BorderLayout.CENTER);
        body.add(questionCard, BorderLayout.CENTER);
        body.add(buildNavigator(), BorderLayout.EAST);
        root.add(body, BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        timer = new Timer(1000, e -> tick());
        updateTimerLabel();
        renderQuestion();
        timer.start();
    }

    // ------------------------------------------------------------ layout
    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(16, 26, 12, 26)));
        JPanel left = Theme.vbox();
        left.add(Theme.left(Theme.heading(quiz.getTitle())));
        left.add(Theme.left(counter));
        header.add(left, BorderLayout.WEST);
        timerLabel.setFont(Theme.font(Font.BOLD, 20));
        header.add(timerLabel, BorderLayout.EAST);
        JPanel barWrap = new JPanel(new BorderLayout());
        barWrap.setOpaque(false);
        barWrap.setBorder(new EmptyBorder(12, 0, 0, 0));
        barWrap.add(progress, BorderLayout.CENTER);
        header.add(barWrap, BorderLayout.SOUTH);
        return header;
    }

    private JComponent buildNavigator() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(250, 0));
        card.add(Theme.heading("Questions"), BorderLayout.NORTH);
        navGrid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(navGrid, BorderLayout.NORTH);
        card.add(gridWrap, BorderLayout.CENTER);
        JLabel legend = Theme.muted("<html>Blue = current<br>Green = answered<br>White = not answered</html>");
        card.add(legend, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 26, 20, 26));
        prev.addActionListener(e -> go(index - 1));
        next.addActionListener(e -> go(index + 1));
        JButton submit = Theme.button("Submit quiz", Theme.Kind.SUCCESS);
        submit.addActionListener(e -> trySubmit());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(prev);
        left.add(next);
        footer.add(left, BorderLayout.WEST);
        footer.add(submit, BorderLayout.EAST);
        return footer;
    }

    // ------------------------------------------------------------ question rendering
    private void go(int target) {
        if (target >= 0 && target < questions.size()) {
            index = target;
            renderQuestion();
        }
    }

    private void renderQuestion() {
        Question q = questions.get(index);
        JPanel box = Theme.vbox();

        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        meta.setOpaque(false);
        meta.add(new Theme.Badge("Question " + (index + 1) + " of " + questions.size(), Theme.PRIMARY, Theme.PRIMARY_LIGHT));
        meta.add(new Theme.Badge(q.getType(), Theme.MUTED, new Color(0xF3F4F6)));
        meta.add(new Theme.Badge(q.getPoints() + (q.getPoints() == 1 ? " point" : " points"), Theme.WARN, Theme.WARN_LIGHT));
        box.add(Theme.left(meta));
        box.add(Box.createVerticalStrut(18));

        box.add(Theme.wrap(q.getText(), 640, Theme.font(Font.BOLD, 20), Theme.TEXT));
        box.add(Box.createVerticalStrut(24));

        // polymorphism: the screen only asks the question for its options
        List<String> options = q.getOptions();
        if (options.isEmpty()) {
            box.add(Theme.left(buildTextAnswer(q)));
        } else {
            ButtonGroup group = new ButtonGroup();
            for (String option : options) {
                box.add(Theme.left(buildOptionRow(q, option, group)));
                box.add(Box.createVerticalStrut(10));
            }
        }

        questionHolder.removeAll();
        questionHolder.add(box, BorderLayout.NORTH);
        questionHolder.revalidate();
        questionHolder.repaint();
        refreshChrome();
    }

    private JComponent buildOptionRow(Question q, String option, ButtonGroup group) {
        boolean selected = option.equals(answers.get(q.getId()));
        JRadioButton radio = new JRadioButton(option, selected);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
        radio.setFont(Theme.font(Font.PLAIN, 16));
        group.add(radio);

        JPanel row = new JPanel(new BorderLayout());
        row.add(radio, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(660, 54));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Runnable style = () -> {
            boolean on = radio.isSelected();
            row.setBackground(on ? Theme.PRIMARY_LIGHT : Color.WHITE);
            row.setBorder(new CompoundBorder(new LineBorder(on ? Theme.PRIMARY : Theme.BORDER, on ? 2 : 1),
                    new EmptyBorder(on ? 11 : 12, on ? 13 : 14, on ? 11 : 12, 14)));
        };
        style.run();
        radio.addItemListener(e -> style.run());
        radio.addActionListener(e -> {
            answers.put(q.getId(), option);
            refreshChrome();
        });
        row.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { radio.doClick(); }
        });
        return row;
    }

    private JComponent buildTextAnswer(Question q) {
        JTextField field = Theme.textField(30);
        field.setFont(Theme.font(Font.PLAIN, 17));
        field.setMaximumSize(new Dimension(660, 48));
        field.setText(answers.getOrDefault(q.getId(), ""));
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                String t = field.getText();
                if (t.trim().isEmpty()) {
                    answers.remove(q.getId());
                } else {
                    answers.put(q.getId(), t);
                }
                refreshChrome();
            }
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
        SwingUtilities.invokeLater(field::requestFocusInWindow);
        JPanel p = Theme.vbox();
        p.add(Theme.left(Theme.muted("Type your answer:")));
        p.add(Box.createVerticalStrut(6));
        p.add(Theme.left(field));
        return p;
    }

    /** Updates counters, progress bar, navigator and the Previous / Next buttons. */
    private void refreshChrome() {
        counter.setText(answers.size() + " of " + questions.size() + " answered");
        progress.setValue(answers.size() * 100 / questions.size());
        prev.setEnabled(index > 0);
        next.setEnabled(index < questions.size() - 1);

        navGrid.removeAll();
        for (int i = 0; i < questions.size(); i++) {
            Theme.Kind kind = i == index ? Theme.Kind.PRIMARY
                    : answers.containsKey(questions.get(i).getId()) ? Theme.Kind.SUCCESS : Theme.Kind.SECONDARY;
            JButton b = Theme.button(String.valueOf(i + 1), kind);
            b.setBorder(new EmptyBorder(9, 0, 9, 0));
            final int target = i;
            b.addActionListener(e -> go(target));
            navGrid.add(b);
        }
        navGrid.revalidate();
        navGrid.repaint();
    }

    // ------------------------------------------------------------ timer and submit
    private void tick() {
        elapsed++;
        updateTimerLabel();
        if (limitSeconds > 0 && elapsed >= limitSeconds) {
            timer.stop();
            Theme.info(this, "Time is up! Your answers are being submitted.");
            finish();
        }
    }

    private void updateTimerLabel() {
        int seconds = limitSeconds > 0 ? Math.max(0, limitSeconds - elapsed) : elapsed;
        String clock = String.format("%02d:%02d", seconds / 60, seconds % 60);
        boolean low = limitSeconds > 0 && seconds <= 60;
        timerLabel.setText((limitSeconds > 0 ? "Time left  " : "Elapsed  ") + clock);
        timerLabel.setForeground(low ? Theme.DANGER : Theme.TEXT);
    }

    private void trySubmit() {
        int missing = questions.size() - answers.size();
        String message = missing == 0 ? "Submit your answers now?"
                : "You have " + missing + " unanswered question" + (missing == 1 ? "" : "s")
                + ".\nSubmit anyway?";
        if (Theme.confirm(this, message)) {
            finish();
        }
    }

    private void finish() {
        timer.stop();
        int seconds = (int) ((System.currentTimeMillis() - startMillis) / 1000);
        result = QuizService.get().submit(quiz, student, answers, seconds);
        dispose();
    }
}
