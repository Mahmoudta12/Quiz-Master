package quizapp.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** One submitted try of a quiz by a student (immutable record of the result). */
public class Attempt implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private final int id;
    private final int quizId;
    private final String quizTitle;
    private final int studentId;
    private final String studentName;
    private final Map<Integer, String> answers;
    private final int score;
    private final int totalPoints;
    private final boolean passed;
    private final int durationSeconds;
    private final LocalDateTime submittedAt;

    public Attempt(int id, Quiz quiz, User student, Map<Integer, String> answers,
                   int durationSeconds, LocalDateTime submittedAt) {
        this.id = id;
        this.quizId = quiz.getId();
        this.quizTitle = quiz.getTitle();
        this.studentId = student.getId();
        this.studentName = student.getFullName();
        this.answers = new HashMap<>(answers);
        this.score = Grader.score(quiz, answers);
        this.totalPoints = quiz.getTotalPoints();
        this.passed = Grader.isPassed(score, totalPoints, quiz.getPassingPercent());
        this.durationSeconds = durationSeconds;
        this.submittedAt = submittedAt;
    }

    public int getId() { return id; }
    public int getQuizId() { return quizId; }
    public String getQuizTitle() { return quizTitle; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public Map<Integer, String> getAnswers() { return new HashMap<>(answers); }
    public int getScore() { return score; }
    public int getTotalPoints() { return totalPoints; }
    public boolean isPassed() { return passed; }
    public int getDurationSeconds() { return durationSeconds; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }

    public double getPercent() {
        return totalPoints == 0 ? 0 : score * 100.0 / totalPoints;
    }

    public String getFormattedDate() { return submittedAt.format(FORMAT); }

    public String getFormattedDuration() {
        return String.format("%d:%02d", durationSeconds / 60, durationSeconds % 60);
    }
}
