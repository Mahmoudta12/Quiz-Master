package quizapp.model;

/** Administrator: manages users and can see every result. */
public class Admin extends User {
    private static final long serialVersionUID = 1L;

    public Admin(int id, String fullName, String username, String rawPassword) {
        super(id, fullName, username, rawPassword);
    }

    @Override public String getRole() { return "Admin"; }
    @Override public boolean canManageQuizzes() { return false; }
    @Override public boolean canManageUsers() { return true; }
}
