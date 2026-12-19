package quizapp.model;

import java.io.Serializable;
import java.util.List;

/**
 * Abstract question. The quiz code only knows about "Question" - every concrete
 * type (MCQ, True/False, Short answer) answers the same four questions in its own way.
 * That is polymorphism: Grader and the UI never need an if/else on the question type.
 */
public abstract class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String text;
    private int points;

    protected Question(int id, String text, int points) {
        this.id = id;
        setText(text);
        setPoints(points);
    }

    /** Human readable type name, e.g. "Multiple Choice". */
    public abstract String getType();

    /** Choices to display. An empty list means "free text answer". */
    public abstract List<String> getOptions();

    /** Is the given answer correct? */
    public abstract boolean isCorrect(String answer);

    /** Text of the right answer (used in the review screen). */
    public abstract String getCorrectAnswerText();

    public int getId() { return id; }
    public String getText() { return text; }
    public int getPoints() { return points; }

    public void setText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Question text cannot be empty.");
        }
        this.text = text.trim();
    }

    public void setPoints(int points) {
        if (points < 1 || points > 100) {
            throw new IllegalArgumentException("Points must be between 1 and 100.");
        }
        this.points = points;
    }
}
