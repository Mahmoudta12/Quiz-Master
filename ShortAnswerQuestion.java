package quizapp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Free-text question. Matching ignores case and extra spaces; several answers may be accepted. */
public class ShortAnswerQuestion extends Question {
    private static final long serialVersionUID = 1L;

    private final List<String> acceptedAnswers = new ArrayList<>();

    public ShortAnswerQuestion(int id, String text, int points, List<String> acceptedAnswers) {
        super(id, text, points);
        for (String a : acceptedAnswers) {
            if (a != null && !a.trim().isEmpty()) {
                this.acceptedAnswers.add(a.trim());
            }
        }
        if (this.acceptedAnswers.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one accepted answer.");
        }
    }

    public List<String> getAcceptedAnswers() { return Collections.unmodifiableList(acceptedAnswers); }

    @Override public String getType() { return "Short Answer"; }
    @Override public List<String> getOptions() { return Collections.emptyList(); }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null) {
            return false;
        }
        String given = answer.trim().replaceAll("\\s+", " ");
        for (String accepted : acceptedAnswers) {
            if (accepted.replaceAll("\\s+", " ").equalsIgnoreCase(given)) {
                return true;
            }
        }
        return false;
    }

    @Override public String getCorrectAnswerText() { return String.join("  /  ", acceptedAnswers); }
}
