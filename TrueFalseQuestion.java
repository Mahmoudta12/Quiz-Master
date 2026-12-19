package quizapp.model;

import java.util.Arrays;
import java.util.List;

/** True / False question. */
public class TrueFalseQuestion extends Question {
    private static final long serialVersionUID = 1L;

    private final boolean correctValue;

    public TrueFalseQuestion(int id, String text, int points, boolean correctValue) {
        super(id, text, points);
        this.correctValue = correctValue;
    }

    public boolean getCorrectValue() { return correctValue; }

    @Override public String getType() { return "True / False"; }
    @Override public List<String> getOptions() { return Arrays.asList("True", "False"); }
    @Override public boolean isCorrect(String answer) { return getCorrectAnswerText().equals(answer); }
    @Override public String getCorrectAnswerText() { return correctValue ? "True" : "False"; }
}
