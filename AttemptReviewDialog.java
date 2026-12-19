package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Question;
import quizapp.model.Quiz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/** Question-by-question review: your answer, the correct answer and points earned. */
public class AttemptReviewDialog extends JDialog {
    public AttemptReviewDialog(Window owner, Quiz quiz, Attempt attempt) {
        super(owner, "Review - " + quiz.getTitle(), ModalityType.APPLICATION_MODAL);
        setSize(760, 680);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(20, 24, 16, 24));
        setContentPane(root);

        JPanel head = Theme.vbox();
        head.add(Theme.left(Theme.title("Answer review")));
        head.add(Theme.left(Theme.muted(quiz.getTitle() + "  -  " + attempt.getScore() + " / "
                + attempt.getTotalPoints() + " points  -  " + attempt.getFormattedDate())));
        root.add(head, BorderLayout.NORTH);

        JPanel list = Theme.vbox();
        Map<Integer, String> answers = attempt.getAnswers();
        int number = 1;
        for (Question q : quiz.getQuestions()) {
            String given = answers.get(q.getId());
            boolean correct = given != null && q.isCorrect(given);
            list.add(Theme.left(buildCard(number++, q, given, correct)));
            list.add(Box.createVerticalStrut(10));
        }
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.setViewportBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        JButton close = Theme.button("Close", Theme.Kind.PRIMARY);
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.add(close);
        root.add(south, BorderLayout.SOUTH);
    }

    private JComponent buildCard(int number, Question q, String given, boolean correct) {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.wrap("Q" + number + ".  " + q.getText(), 470, Theme.font(Font.BOLD, 15), Theme.TEXT), BorderLayout.WEST);
        JPanel badgeBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeBox.setOpaque(false);
        badgeBox.add(correct
                ? new Theme.Badge("\u2714 Correct  +" + q.getPoints(), Theme.SUCCESS, Theme.SUCCESS_LIGHT)
                : new Theme.Badge("\u2718 Wrong  0", Theme.DANGER, Theme.DANGER_LIGHT));
        top.add(badgeBox, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel body = Theme.vbox();
        body.add(Theme.wrap("Your answer:  " + (given == null ? "(no answer)" : given), 600,
                Theme.font(Font.PLAIN, 13), correct ? Theme.SUCCESS : Theme.DANGER));
        if (!correct) {
            body.add(Box.createVerticalStrut(4));
            body.add(Theme.wrap("Correct answer:  " + q.getCorrectAnswerText(), 600,
                    Theme.font(Font.BOLD, 13), Theme.SUCCESS));
        }
        card.add(body, BorderLayout.CENTER);
        return card;
    }
}
