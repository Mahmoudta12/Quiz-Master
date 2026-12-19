package quizapp.ui;

import quizapp.model.Attempt;
import quizapp.model.User;
import quizapp.service.AuthService;
import quizapp.service.DataStore;
import quizapp.service.QuizService;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

/** Admin: overview of the whole system, user management and all results. */
public class AdminDashboard extends BaseDashboard {
    public AdminDashboard(User user) {
        super(user);
    }

    @Override
    protected Color roleColor() { return new Color(0xDC2626); }

    @Override
    protected void buildPages() {
        addPage("Overview", new OverviewPage(user.getFullName()) {
            @Override protected String subtitle() { return "System overview"; }

            @Override
            protected List<Stat> stats() {
                QuizService qs = QuizService.get();
                int students = 0;
                for (User u : AuthService.get().getAllUsers()) {
                    if (!u.canManageQuizzes() && !u.canManageUsers()) {
                        students++;
                    }
                }
                return Arrays.asList(
                        new Stat("Users", String.valueOf(DataStore.get().getUsers().size()), Theme.PRIMARY),
                        new Stat("Students", String.valueOf(students), Theme.TEXT),
                        new Stat("Quizzes", String.valueOf(DataStore.get().getQuizzes().size()), Theme.WARN),
                        new Stat("Attempts", String.valueOf(qs.getAttemptsFor(user).size()), Theme.SUCCESS));
            }

            @Override
            protected List<Attempt> recentAttempts() { return QuizService.get().getAttemptsFor(user); }
        });
        addPage("Users", new UsersPage(user));
        addPage("All Results", new ResultsPage(user));
    }
}
