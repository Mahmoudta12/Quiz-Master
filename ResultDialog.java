package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Grader;
import quizapp.model.Quiz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Shown right after submitting: animated score ring, pass / fail message, option to review answers. */
public class ResultDialog extends JDialog {
    public ResultDialog(Window owner, Quiz quiz, Attempt attempt) {
        super(owner, "Your result", ModalityType.APPLICATION_MODAL);
        setSize(460, 560);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 30, 24, 30));
        setContentPane(root);

        boolean passed = attempt.isPassed();
        Color color = passed ? Theme.SUCCESS : Theme.DANGER;

        JPanel box = Theme.vbox();
        ScoreRing ring = new ScoreRing(attempt.getPercent(), color, "Grade " + Grader.letter(attempt.getPercent()));
        box.add(Theme.left(ring));
        box.add(Box.createVerticalStrut(12));

        JLabel verdict = new JLabel(passed ? "Well done, you passed!" : "Not passed this time");
        verdict.setFont(Theme.font(Font.BOLD, 22));
        verdict.setForeground(color);
        box.add(Theme.left(verdict));
        box.add(Box.createVerticalStrut(6));
        box.add(Theme.left(Theme.muted(quiz.getTitle())));
        box.add(Box.createVerticalStrut(14));
        box.add(Theme.left(line("Score", attempt.getScore() + " / " + attempt.getTotalPoints() + " points")));
        box.add(Theme.left(line("Passing score", quiz.getPassingPercent() + "%")));
        box.add(Theme.left(line("Time taken", attempt.getFormattedDuration())));
        box.add(Box.createVerticalStrut(22));

        JButton review = Theme.button("Review my answers", Theme.Kind.PRIMARY);
        review.addActionListener(e -> new AttemptReviewDialog(this, quiz, attempt).setVisible(true));
        JButton close = Theme.button("Close", Theme.Kind.SECONDARY);
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(review);
        buttons.add(close);
        box.add(Theme.left(buttons));

        root.add(box);
    }

    private JComponent line(String label, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(3, 0, 3, 0));
        p.setMaximumSize(new Dimension(300, 28));
        p.add(Theme.muted(label), BorderLayout.WEST);
        JLabel v = new JLabel(value);
        v.setFont(Theme.font(Font.BOLD, 13));
        p.add(v, BorderLayout.EAST);
        p.setPreferredSize(new Dimension(300, 26));
        return p;
    }
}
