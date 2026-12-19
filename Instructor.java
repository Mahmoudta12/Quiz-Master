package quizapp.model;

/** Instructor: creates quizzes and reviews student results. */
public class Instructor extends User {
    private static final long serialVersionUID = 1L;

    private String department;

    public Instructor(int id, String fullName, String username, String rawPassword, String department) {
        super(id, fullName, username, rawPassword);
        this.department = (department == null || department.trim().isEmpty()) ? "General" : department.trim();
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override public String getRole() { return "Instructor"; }
    @Override public boolean canManageQuizzes() { return true; }
    @Override public boolean canManageUsers() { return false; }
    @Override public String getDetails() { return "Dept: " + department; }
}
