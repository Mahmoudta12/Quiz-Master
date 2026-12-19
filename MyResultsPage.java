package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Quiz;
import quizapp.model.User;
import quizapp.service.QuizService;

import javax.swing.*;
import java.awt.*;

/** Student screen: own attempts, with a button to review the answers of a chosen attempt. */
public class MyResultsPage extends Page {
    private final User student;
    private final AttemptTableModel model = new AttemptTableModel();
    private final JTable table = new JTable(model);

    public MyResultsPage(User student) {
        this.student = student;
        add(header("My Results", "Every quiz you have taken so far."), BorderLayout.NORTH);
        Theme.styleTable(table);
        Theme.widths(table, 150, 230, 80, 80, 80, 70, 170);
        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        JButton review = Theme.button("Review selected attempt", Theme.Kind.PRIMARY);
        review.addActionListener(e -> reviewSelected());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);
        bar.add(review);
        card.add(bar, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        model.setAttempts(QuizService.get().getAttemptsFor(student));
    }

    private void reviewSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.info(this, "Select an attempt first.");
            return;
        }
        Attempt attempt = model.getAttempt(row);
        Quiz quiz = QuizService.get().getQuiz(attempt.getQuizId());
        if (quiz == null) {
            Theme.error(this, "This quiz no longer exists.");
            return;
        }
        new AttemptReviewDialog(SwingUtilities.getWindowAncestor(this), quiz, attempt).setVisible(true);
    }
}
