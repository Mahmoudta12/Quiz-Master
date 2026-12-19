package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.User;
import quizapp.service.QuizService;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

/** Student: overview, available quizzes and own results. */
public class StudentDashboard extends BaseDashboard {
    public StudentDashboard(User user) {
        super(user);
    }

    @Override
    protected Color roleColor() { return new Color(0x16A34A); }

    @Override
    protected void buildPages() {
        addPage("Overview", new OverviewPage(user.getFullName()) {
            @Override protected String subtitle() { return "Ready for your next quiz?"; }

            @Override
            protected List<Stat> stats() {
                QuizService qs = QuizService.get();
                List<Attempt> mine = qs.getAttemptsFor(user);
                int passed = 0;
                for (Attempt a : mine) {
                    if (a.isPassed()) {
                        passed++;
                    }
                }
                QuizService.Stats s = qs.statsOf(mine);
                return Arrays.asList(
                        new Stat("Quizzes taken", String.valueOf(s.attempts), Theme.PRIMARY),
                        new Stat("Passed", String.valueOf(passed), Theme.SUCCESS),
                        new Stat("Average score", String.format("%.0f%%", s.averagePercent), Theme.TEXT),
                        new Stat("Best score", String.format("%.0f%%", s.highestPercent), Theme.WARN));
            }

            @Override
            protected List<Attempt> recentAttempts() { return QuizService.get().getAttemptsFor(user); }
        });
        addPage("Available Quizzes", new AvailableQuizzesPage(user));
        addPage("My Results", new MyResultsPage(user));
    }
}
