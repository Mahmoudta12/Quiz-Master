package quizapp;

import quizapp.model.*;
import quizapp.service.*;

import java.io.File;
import java.nio.file.Files;
import java.util.*;

/** Console self-test for the model and service layers (no GUI). Run: see README. */
public class SelfTest {
    static int passed = 0, failed = 0;

    static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("  PASS  " + name); }
        else { failed++; System.out.println("  FAIL  " + name); }
    }

    static boolean throwsIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException | IllegalStateException e) { return true; }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Questions (polymorphism)");
        Question mcq = new MCQQuestion(1, "q", 2, Arrays.asList("a", "b", "c"), 1);
        Question tf = new TrueFalseQuestion(2, "q", 1, false);
        Question sa = new ShortAnswerQuestion(3, "q", 3, Arrays.asList("Swing", "javax.swing"));
        check("MCQ correct", mcq.isCorrect("b"));
        check("MCQ wrong", !mcq.isCorrect("a") && !mcq.isCorrect(null));
        check("TF correct", tf.isCorrect("False") && !tf.isCorrect("True"));
        check("Short answer ignores case/spaces", sa.isCorrect("  SWING ") && sa.isCorrect("Javax.Swing"));
        check("Short answer wrong", !sa.isCorrect("awt"));
        check("MCQ needs 2 options", throwsIAE(() -> new MCQQuestion(9, "q", 1, Arrays.asList("only"), 0)));
        check("MCQ rejects duplicate options", throwsIAE(() -> new MCQQuestion(9, "q", 1, Arrays.asList("x", "x"), 0)));
        check("Empty question text rejected", throwsIAE(() -> new TrueFalseQuestion(9, " ", 1, true)));
        check("Points range checked", throwsIAE(() -> new TrueFalseQuestion(9, "q", 0, true)));

        System.out.println("Users (encapsulation + inheritance)");
        User s = new Student(1, "Ali", "ali", "pass1", "2024");
        User i = new Instructor(2, "Dr X", "drx", "pass1", "CS");
        User a = new Admin(3, "Root", "root", "pass1");
        check("Roles", s.getRole().equals("Student") && i.getRole().equals("Instructor") && a.getRole().equals("Admin"));
        check("Permissions", !s.canManageQuizzes() && i.canManageQuizzes() && a.canManageUsers());
        check("Password check", s.checkPassword("pass1") && !s.checkPassword("nope"));
        check("Short password rejected", throwsIAE(() -> new Student(5, "B", "bob", "12", "1")));
        check("Short username rejected", throwsIAE(() -> new Student(5, "B", "bo", "1234", "1")));

        System.out.println("Quiz + Grader");
        Quiz quiz = new Quiz(1, 2, "Test", "", 10, 60);
        check("Cannot publish empty quiz", throwsIAE(() -> quiz.setPublished(true)));
        quiz.setQuestions(Arrays.asList(mcq, tf, sa));
        check("Total points", quiz.getTotalPoints() == 6);
        Map<Integer, String> ans = new HashMap<>();
        ans.put(1, "b"); ans.put(2, "True"); ans.put(3, "swing");
        check("Score = 5 of 6", Grader.score(quiz, ans) == 5);
        check("Pass at 60%", Grader.isPassed(5, 6, 60) && !Grader.isPassed(3, 6, 60));
        check("Letter grades", Grader.letter(95).equals("A") && Grader.letter(65).equals("D") && Grader.letter(10).equals("F"));
        Attempt at = new Attempt(1, quiz, s, ans, 125, java.time.LocalDateTime.now());
        check("Attempt percent/duration", Math.abs(at.getPercent() - 83.33) < 0.1 && at.getFormattedDuration().equals("2:05"));

        System.out.println("Services (seed data, login, submit, stats, CSV)");
        AuthService auth = AuthService.get();
        QuizService quizzes = QuizService.get();
        check("Seed login works", auth.login("admin", "admin123") instanceof Admin);
        check("Wrong password rejected", throwsIAE(() -> auth.login("admin", "bad")));
        check("Usernames are case-insensitive", auth.login("ADMIN", "admin123") != null);
        check("Duplicate username rejected", throwsIAE(() -> auth.registerStudent("X Y", "1", "student", "1234")));
        Student fresh = auth.registerStudent("New Student", "777", "newstu", "abcd");
        check("Register new student", auth.login("newstu", "abcd").getId() == fresh.getId());
        check("Published quizzes seeded", quizzes.getPublishedQuizzes().size() >= 2);
        Quiz q1 = quizzes.getQuiz(1);
        Map<Integer, String> perfect = new HashMap<>();
        for (Question q : q1.getQuestions()) perfect.put(q.getId(), q.getCorrectAnswerText().split("  /  ")[0]);
        Attempt res = quizzes.submit(q1, fresh, perfect, 100);
        check("Perfect attempt = 100% and passed", res.getPercent() == 100.0 && res.isPassed());
        check("Student sees only own attempts", quizzes.getAttemptsFor(fresh).size() == 1);
        check("Instructor sees attempts on own quizzes", quizzes.getAttemptsFor(auth.login("instructor", "teach123")).size() >= 6);
        QuizService.Stats st = quizzes.statsOf(quizzes.getAttemptsFor(fresh));
        check("Stats", st.attempts == 1 && st.highestPercent == 100.0 && st.passRate == 100.0);
        File csv = File.createTempFile("results", ".csv");
        ReportExporter.exportCsv(quizzes.getAttemptsFor(auth.login("admin", "admin123")), csv);
        check("CSV export has header + rows", Files.readAllLines(csv.toPath()).size() > 3);
        csv.delete();
        check("Data file saved", new File("data/quizapp.dat").exists());

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
