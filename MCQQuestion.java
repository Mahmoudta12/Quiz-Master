package quizapp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Multiple choice question with exactly one correct option. */
public class MCQQuestion extends Question {
    private static final long serialVersionUID = 1L;

    private final List<String> options = new ArrayList<>();
    private final int correctIndex;

    public MCQQuestion(int id, String text, int points, List<String> options, int correctIndex) {
        super(id, text, points);
        for (String o : options) {
            if (o == null || o.trim().isEmpty()) {
                throw new IllegalArgumentException("Options cannot be empty.");
            }
            String clean = o.trim();
            if (this.options.contains(clean)) {
                throw new IllegalArgumentException("Options must be different from each other.");
            }
            this.options.add(clean);
        }
        if (this.options.size() < 2) {
            throw new IllegalArgumentException("A multiple choice question needs at least 2 options.");
        }
        if (correctIndex < 0 || correctIndex >= this.options.size()) {
            throw new IllegalArgumentException("Please choose the correct option.");
        }
        this.correctIndex = correctIndex;
    }

    public int getCorrectIndex() { return correctIndex; }

    @Override public String getType() { return "Multiple Choice"; }
    @Override public List<String> getOptions() { return Collections.unmodifiableList(options); }
    @Override public boolean isCorrect(String answer) { return options.get(correctIndex).equals(answer); }
    @Override public String getCorrectAnswerText() { return options.get(correctIndex); }
}
