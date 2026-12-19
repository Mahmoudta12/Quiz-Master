package quizapp.model;

/** Student: takes published quizzes and reviews his/her own results. */
public class Student extends User {
    private static final long serialVersionUID = 1L;

    private final String studentCode;

    public Student(int id, String fullName, String username, String rawPassword, String studentCode) {
        super(id, fullName, username, rawPassword);
        if (studentCode == null || studentCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Student code cannot be empty.");
        }
        this.studentCode = studentCode.trim();
    }

    public String getStudentCode() { return studentCode; }

    @Override public String getRole() { return "Student"; }
    @Override public boolean canManageQuizzes() { return false; }
    @Override public boolean canManageUsers() { return false; }
    @Override public String getDetails() { return "Code: " + studentCode; }
}
