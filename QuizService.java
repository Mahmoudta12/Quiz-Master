package quizapp.service;

import quizapp.model.Attempt;
import quizapp.model.Instructor;
import quizapp.model.Quiz;
import quizapp.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Everything about quizzes and attempts: create, publish, submit, statistics. */
public class QuizService {
    private static final QuizService INSTANCE = new QuizService();
    private final DataStore store = DataStore.get();

    private QuizService() { }

    public static QuizService get() { return INSTANCE; }

    /** Summary numbers used by the statistic cards. */
    public static class Stats {
        public final int attempts;
        public final double averagePercent;
        public final double passRate;
        public final double highestPercent;

        Stats(int attempts, double averagePercent, double passRate, double highestPercent) {
            this.attempts = attempts;
            this.averagePercent = averagePercent;
            this.passRate = passRate;
            this.highestPercent = highestPercent;
        }
    }

    // ---------------- quizzes ----------------
    /** Admin sees every quiz, an instructor sees only his own. */
    public List<Quiz> getQuizzesFor(User user) {
        List<Quiz> result = new ArrayList<>();
        for (Quiz q : store.getQuizzes()) {
            if (user.canManageUsers() || q.getInstructorId() == user.getId()) {
                result.add(q);
            }
        }
        return result;
    }

    public List<Quiz> getPublishedQuizzes() {
        List<Quiz> result = new ArrayList<>();
        for (Quiz q : store.getQuizzes()) {
            if (q.isPublished()) {
                result.add(q);
            }
        }
        return result;
    }

    public Quiz getQuiz(int id) {
        for (Quiz q : store.getQuizzes()) {
            if (q.getId() == id) {
                return q;
            }
        }
        return null;
    }

    /** Creates an empty quiz (not saved until saveQuiz is called). */
    public Quiz newQuiz(Instructor owner) {
        return new Quiz(store.nextQuizId(), owner.getId(), "Untitled quiz", "", 15, 60);
    }

    public void saveQuiz(Quiz quiz) {
        store.addQuizIfMissing(quiz);
        store.save();
    }

    public void deleteQuiz(Quiz quiz) {
        store.removeQuiz(quiz);
        store.save();
    }

    public void setPublished(Quiz quiz, boolean published) {
        quiz.setPublished(published);
        store.save();
    }

    // ---------------- attempts ----------------
    public Attempt submit(Quiz quiz, User student, Map<Integer, String> answers, int durationSeconds) {
        Attempt a = new Attempt(store.nextAttemptId(), quiz, student, answers, durationSeconds, LocalDateTime.now());
        store.addAttempt(a);
        store.save();
        return a;
    }

    /** Student: own attempts. Instructor: attempts on own quizzes. Admin: everything. Newest first. */
    public List<Attempt> getAttemptsFor(User user) {
        List<Attempt> result = new ArrayList<>();
        for (Attempt a : store.getAttempts()) {
            boolean visible;
            if (user.canManageUsers()) {
                visible = true;
            } else if (user.canManageQuizzes()) {
                Quiz q = getQuiz(a.getQuizId());
                visible = q != null && q.getInstructorId() == user.getId();
            } else {
                visible = a.getStudentId() == user.getId();
            }
            if (visible) {
                result.add(a);
            }
        }
        result.sort(Comparator.comparing(Attempt::getSubmittedAt).reversed());
        return result;
    }

    public Attempt bestAttempt(int quizId, int studentId) {
        Attempt best = null;
        for (Attempt a : store.getAttempts()) {
            if (a.getQuizId() == quizId && a.getStudentId() == studentId
                    && (best == null || a.getPercent() > best.getPercent())) {
                best = a;
            }
        }
        return best;
    }

    public Stats statsOf(List<Attempt> attempts) {
        if (attempts.isEmpty()) {
            return new Stats(0, 0, 0, 0);
        }
        double sum = 0;
        double max = 0;
        int passed = 0;
        for (Attempt a : attempts) {
            sum += a.getPercent();
            max = Math.max(max, a.getPercent());
            if (a.isPassed()) {
                passed++;
            }
        }
        return new Stats(attempts.size(), sum / attempts.size(), passed * 100.0 / attempts.size(), max);
    }
}
