package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.Instructor;
import quizapp.model.Quiz;
import quizapp.service.QuizService;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

/** Instructor: overview, quiz builder and results of own quizzes. */
public class InstructorDashboard extends BaseDashboard {
    private final Instructor instructor;

    public InstructorDashboard(Instructor instructor) {
        super(instructor);
        this.instructor = instructor;
    }

    @Override
    protected Color roleColor() { return new Color(0x0891B2); }

    @Override
    protected void buildPages() {
        addPage("Overview", new OverviewPage(instructor.getFullName()) {
            @Override protected String subtitle() { return "Here is how your quizzes are doing."; }

            @Override
            protected List<Stat> stats() {
                QuizService qs = QuizService.get();
                List<Quiz> mine = qs.getQuizzesFor(instructor);
                int published = 0;
                for (Quiz q : mine) {
                    if (q.isPublished()) {
                        published++;
                    }
                }
                QuizService.Stats s = qs.statsOf(qs.getAttemptsFor(instructor));
                return Arrays.asList(
                        new Stat("Quizzes (" + published + " published)", String.valueOf(mine.size()), Theme.PRIMARY),
                        new Stat("Attempts", String.valueOf(s.attempts), Theme.TEXT),
                        new Stat("Average score", String.format("%.0f%%", s.averagePercent), Theme.WARN),
                        new Stat("Pass rate", String.format("%.0f%%", s.passRate), Theme.SUCCESS));
            }

            @Override
            protected List<Attempt> recentAttempts() { return QuizService.get().getAttemptsFor(instructor); }
        });
        addPage("My Quizzes", new QuizzesPage(instructor));
        addPage("Results", new ResultsPage(instructor));
    }
}
