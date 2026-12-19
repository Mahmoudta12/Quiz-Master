package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Quiz;
import quizapp.model.User;
import quizapp.service.AuthService;
import quizapp.service.QuizService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Student screen: published quizzes as cards, with best score and a Start / Retake button. */
public class AvailableQuizzesPage extends Page {
    private final User student;
    private final QuizService service = QuizService.get();
    private final JPanel grid = new JPanel(new GridLayout(0, 2, 18, 18));

    public AvailableQuizzesPage(User student) {
        this.student = student;
        add(header("Available Quizzes", "Pick a quiz and press Start. You can retake any quiz."), BorderLayout.NORTH);
        grid.setOpaque(false);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(grid, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap);
        sp.setBorder(null);
        sp.setViewportBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        add(sp, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        grid.removeAll();
        List<Quiz> quizzes = service.getPublishedQuizzes();
        if (quizzes.isEmpty()) {
            grid.add(Theme.muted("No quizzes are published yet. Please check back later."));
        }
        for (Quiz q : quizzes) {
            grid.add(buildCard(q));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JComponent buildCard(Quiz quiz) {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        User owner = AuthService.get().getById(quiz.getInstructorId());

        JPanel top = Theme.vbox();
        Attempt best = service.bestAttempt(quiz.getId(), student.getId());
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(best == null
                ? new Theme.Badge("NEW", Theme.PRIMARY, Theme.PRIMARY_LIGHT)
                : new Theme.Badge("BEST  " + Math.round(best.getPercent()) + "%",
                        best.isPassed() ? Theme.SUCCESS : Theme.DANGER,
                        best.isPassed() ? Theme.SUCCESS_LIGHT : Theme.DANGER_LIGHT));
        top.add(Theme.left(badgeRow));
        top.add(Box.createVerticalStrut(10));
        top.add(Theme.left(Theme.heading(quiz.getTitle())));
        top.add(Box.createVerticalStrut(4));
        top.add(Theme.left(Theme.muted("by " + (owner == null ? "Unknown" : owner.getFullName()))));
        card.add(top, BorderLayout.NORTH);

        JPanel desc = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        desc.setOpaque(false);
        desc.add(Theme.wrap(quiz.getDescription().isEmpty() ? "No description." : quiz.getDescription(), 270,
                Theme.font(Font.PLAIN, 13), Theme.MUTED));
        card.add(desc, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        String time = quiz.getTimeLimitMinutes() == 0 ? "No limit" : quiz.getTimeLimitMinutes() + " min";
        JLabel meta = Theme.muted(quiz.getQuestionCount() + " questions  \u2022  " + time + "  \u2022  Pass " + quiz.getPassingPercent() + "%");
        bottom.add(meta, BorderLayout.WEST);
        JButton start = Theme.button(best == null ? "Start" : "Retake", Theme.Kind.PRIMARY);
        start.addActionListener(e -> start(quiz));
        bottom.add(start, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void start(Quiz quiz) {
        Window window = SwingUtilities.getWindowAncestor(this);
        Attempt attempt = QuizTakingDialog.run(window, quiz, student);
        if (attempt != null) {
            refresh();
            new ResultDialog(window, quiz, attempt).setVisible(true);
        }
    }
}
