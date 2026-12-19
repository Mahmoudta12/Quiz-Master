package quizapp.service;

import quizapp.model.Attempt;
import quizapp.model.Quiz;
import quizapp.model.User;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Single place where all data lives (Singleton). Everything is saved to data/quizapp.dat
 * with Java serialization, so the app remembers users, quizzes and results between runs.
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final File FILE = new File("data/quizapp.dat");
    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Quiz> quizzes = new ArrayList<>();
    private final List<Attempt> attempts = new ArrayList<>();
    private int nextUserId = 1;
    private int nextQuizId = 1;
    private int nextAttemptId = 1;

    private DataStore() { }

    public static synchronized DataStore get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static DataStore load() {
        if (FILE.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
                return (DataStore) in.readObject();
            } catch (Exception e) {
                System.err.println("Could not read saved data (" + e + "). Starting with fresh sample data.");
            }
        }
        DataStore fresh = new DataStore();
        SampleData.fill(fresh);
        fresh.save();
        return fresh;
    }

    public synchronized void save() {
        try {
            File parent = FILE.getAbsoluteFile().getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
                out.writeObject(this);
            }
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    // ---------- ids ----------
    public int nextUserId() { return nextUserId++; }
    public int nextQuizId() { return nextQuizId++; }
    public int nextAttemptId() { return nextAttemptId++; }

    // ---------- read ----------
    public List<User> getUsers() { return Collections.unmodifiableList(users); }
    public List<Quiz> getQuizzes() { return Collections.unmodifiableList(quizzes); }
    public List<Attempt> getAttempts() { return Collections.unmodifiableList(attempts); }

    // ---------- write ----------
    void addUser(User u) { users.add(u); }
    void addQuizIfMissing(Quiz q) { if (!quizzes.contains(q)) quizzes.add(q); }
    void addAttempt(Attempt a) { attempts.add(a); }

    void removeQuiz(Quiz quiz) {
        quizzes.remove(quiz);
        attempts.removeIf(a -> a.getQuizId() == quiz.getId());
    }

    /** Removes a user together with everything that belongs to him/her. */
    void removeUser(User user) {
        users.remove(user);
        attempts.removeIf(a -> a.getStudentId() == user.getId());
        List<Quiz> owned = new ArrayList<>();
        for (Quiz q : quizzes) {
            if (q.getInstructorId() == user.getId()) {
                owned.add(q);
            }
        }
        for (Iterator<Quiz> it = owned.iterator(); it.hasNext(); ) {
            removeQuiz(it.next());
        }
    }
}
