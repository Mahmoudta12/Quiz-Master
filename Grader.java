package quizapp.model;

import java.util.Map;

/** Pure grading logic. Works on the Question abstraction, so new question types need no changes here. */
public final class Grader {
    private Grader() { }

    public static int score(Quiz quiz, Map<Integer, String> answers) {
        int total = 0;
        for (Question q : quiz.getQuestions()) {
            String given = answers.get(q.getId());
            if (given != null && q.isCorrect(given)) {
                total += q.getPoints();
            }
        }
        return total;
    }

    public static boolean isPassed(int score, int totalPoints, int passingPercent) {
        return totalPoints > 0 && score * 100.0 / totalPoints >= passingPercent;
    }

    public static String letter(double percent) {
        if (percent >= 90) return "A";
        if (percent >= 80) return "B";
        if (percent >= 70) return "C";
        if (percent >= 60) return "D";
        return "F";
    }
}
