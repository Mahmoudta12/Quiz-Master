package quizapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A quiz owned by one instructor. Holds a list of polymorphic Question objects. */
public class Quiz implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int instructorId;
    private String title;
    private String description;
    private int timeLimitMinutes;   // 0 = no limit
    private int passingPercent;
    private boolean published;
    private final List<Question> questions = new ArrayList<>();

    public Quiz(int id, int instructorId, String title, String description,
                int timeLimitMinutes, int passingPercent) {
        this.id = id;
        this.instructorId = instructorId;
        setTitle(title);
        setDescription(description);
        setTimeLimitMinutes(timeLimitMinutes);
        setPassingPercent(passingPercent);
    }

    public int getId() { return id; }
    public int getInstructorId() { return instructorId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public int getPassingPercent() { return passingPercent; }
    public boolean isPublished() { return published; }
    public List<Question> getQuestions() { return Collections.unmodifiableList(questions); }
    public int getQuestionCount() { return questions.size(); }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Quiz title cannot be empty.");
        }
        this.title = title.trim();
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void setTimeLimitMinutes(int minutes) {
        if (minutes < 0 || minutes > 300) {
            throw new IllegalArgumentException("Time limit must be between 0 and 300 minutes.");
        }
        this.timeLimitMinutes = minutes;
    }

    public void setPassingPercent(int percent) {
        if (percent < 1 || percent > 100) {
            throw new IllegalArgumentException("Passing percent must be between 1 and 100.");
        }
        this.passingPercent = percent;
    }

    public void setPublished(boolean published) {
        if (published && questions.isEmpty()) {
            throw new IllegalStateException("Add at least one question before publishing.");
        }
        this.published = published;
    }

    public void setQuestions(List<Question> newQuestions) {
        questions.clear();
        questions.addAll(newQuestions);
        if (questions.isEmpty()) {
            published = false;
        }
    }

    public int getTotalPoints() {
        int sum = 0;
        for (Question q : questions) {
            sum += q.getPoints();
        }
        return sum;
    }

    public int nextQuestionId() {
        int max = 0;
        for (Question q : questions) {
            max = Math.max(max, q.getId());
        }
        return max + 1;
    }
}
