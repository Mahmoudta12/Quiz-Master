package quizapp.service;

import quizapp.model.Admin;
import quizapp.model.Attempt;
import quizapp.model.Instructor;
import quizapp.model.MCQQuestion;
import quizapp.model.Question;
import quizapp.model.Quiz;
import quizapp.model.ShortAnswerQuestion;
import quizapp.model.Student;
import quizapp.model.TrueFalseQuestion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Demo accounts, quizzes and results created the first time the app runs. */
final class SampleData {
    private SampleData() { }

    static void fill(DataStore store) {
        store.addUser(new Admin(store.nextUserId(), "System Admin", "admin", "admin123"));
        Instructor dr = new Instructor(store.nextUserId(), "Dr. Ahmed Hassan", "instructor", "teach123", "Computer Science");
        store.addUser(dr);
        Student sara = new Student(store.nextUserId(), "Sara Mohamed", "student", "stud123", "20240001");
        Student omar = new Student(store.nextUserId(), "Omar Khaled", "omar", "omar123", "20240002");
        Student mona = new Student(store.nextUserId(), "Mona Ali", "mona", "mona123", "20240003");
        store.addUser(sara);
        store.addUser(omar);
        store.addUser(mona);

        // ---- Quiz 1 : Java OOP ----
        Quiz oop = new Quiz(store.nextQuizId(), dr.getId(), "Java OOP Fundamentals",
                "Classes, encapsulation, inheritance, abstraction and polymorphism.", 15, 60);
        List<Question> q = new ArrayList<>();
        q.add(new MCQQuestion(1, "Which keyword is used to inherit from a class in Java?", 2,
                Arrays.asList("extends", "implements", "inherits", "super"), 0));
        q.add(new TrueFalseQuestion(2, "A Java class can extend more than one class.", 1, false));
        q.add(new MCQQuestion(3, "Which OOP concept hides the internal state and exposes it through getters and setters?", 2,
                Arrays.asList("Polymorphism", "Encapsulation", "Abstraction", "Inheritance"), 1));
        q.add(new ShortAnswerQuestion(4, "Which keyword creates a new object from a class? (one word)", 2,
                Arrays.asList("new")));
        q.add(new MCQQuestion(5, "Method overriding is an example of:", 2,
                Arrays.asList("Compile-time polymorphism", "Runtime polymorphism", "Encapsulation", "Method hiding"), 1));
        q.add(new TrueFalseQuestion(6, "An abstract class can be instantiated directly with new.", 1, false));
        q.add(new MCQQuestion(7, "Which access modifier makes a field visible only inside its own class?", 2,
                Arrays.asList("public", "protected", "private", "default (package)"), 2));
        q.add(new MCQQuestion(8, "Inside a subclass, what does the keyword super refer to?", 2,
                Arrays.asList("The current object", "The parent class", "The child class", "A static method"), 1));
        q.add(new TrueFalseQuestion(9, "Overloaded methods must have different parameter lists.", 1, true));
        q.add(new ShortAnswerQuestion(10, "Name the Java GUI toolkit used in this course (one word).", 2,
                Arrays.asList("Swing", "javax.swing")));
        oop.setQuestions(q);
        oop.setPublished(true);
        store.addQuizIfMissing(oop);

        // ---- Quiz 2 : Swing ----
        Quiz swing = new Quiz(store.nextQuizId(), dr.getId(), "Java Swing Basics",
                "Short check on windows, layouts and event handling.", 10, 50);
        List<Question> s = new ArrayList<>();
        s.add(new TrueFalseQuestion(1, "JFrame represents a top-level window in Swing.", 1, true));
        s.add(new MCQQuestion(2, "Which layout manager arranges components in five regions (north, south, east, west, centre)?", 2,
                Arrays.asList("FlowLayout", "GridLayout", "BorderLayout", "CardLayout"), 2));
        s.add(new MCQQuestion(3, "Which interface do you implement to react to a button click?", 2,
                Arrays.asList("MouseListener", "ActionListener", "KeyListener", "Runnable"), 1));
        s.add(new ShortAnswerQuestion(4, "Which Swing class is used for a single-line text input?", 2,
                Arrays.asList("JTextField")));
        s.add(new TrueFalseQuestion(5, "Swing components live in the javax.swing package.", 1, true));
        swing.setQuestions(s);
        swing.setPublished(true);
        store.addQuizIfMissing(swing);

        // ---- a few finished attempts so dashboards are not empty ----
        addAttempt(store, oop, sara, 8, 540, 5);
        addAttempt(store, oop, omar, 5, 700, 3);
        addAttempt(store, oop, mona, 10, 410, 2);
        addAttempt(store, swing, sara, 5, 300, 1);
        addAttempt(store, swing, omar, 3, 280, 1);
        store.save();
    }

    /** Builds an attempt where the first {@code correctCount} questions are answered correctly. */
    private static void addAttempt(DataStore store, Quiz quiz, Student st, int correctCount, int seconds, int daysAgo) {
        Map<Integer, String> answers = new HashMap<>();
        int i = 0;
        for (Question q : quiz.getQuestions()) {
            answers.put(q.getId(), i < correctCount ? q.getCorrectAnswerText().split("  /  ")[0] : "wrong answer");
            i++;
        }
        store.addAttempt(new Attempt(store.nextAttemptId(), quiz, st, answers, seconds,
                LocalDateTime.now().minusDays(daysAgo).minusHours(daysAgo)));
    }
}
