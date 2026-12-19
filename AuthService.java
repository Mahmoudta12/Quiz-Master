package quizapp.service;

import quizapp.model.Admin;
import quizapp.model.Instructor;
import quizapp.model.Student;
import quizapp.model.User;

import java.util.ArrayList;
import java.util.List;

/** Login, registration and user management. */
public class AuthService {
    private static final AuthService INSTANCE = new AuthService();
    private final DataStore store = DataStore.get();

    private AuthService() { }

    public static AuthService get() { return INSTANCE; }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter your username and password.");
        }
        User user = findByUsername(username);
        if (user == null || !user.checkPassword(password)) {
            throw new IllegalArgumentException("Wrong username or password.");
        }
        return user;
    }

    public Student registerStudent(String fullName, String studentCode, String username, String password) {
        ensureFree(username);
        Student s = new Student(store.nextUserId(), fullName, username, password, studentCode);
        store.addUser(s);
        store.save();
        return s;
    }

    /** Factory used by the admin screen. role = "Admin", "Instructor" or "Student". */
    public User addUser(String role, String fullName, String username, String password, String extra) {
        ensureFree(username);
        User u;
        switch (role) {
            case "Admin":
                u = new Admin(store.nextUserId(), fullName, username, password);
                break;
            case "Instructor":
                u = new Instructor(store.nextUserId(), fullName, username, password, extra);
                break;
            default:
                u = new Student(store.nextUserId(), fullName, username, password, extra);
        }
        store.addUser(u);
        store.save();
        return u;
    }

    public void deleteUser(User user, User requestedBy) {
        if (user.getId() == requestedBy.getId()) {
            throw new IllegalStateException("You cannot delete your own account.");
        }
        store.removeUser(user);
        store.save();
    }

    public List<User> getAllUsers() { return new ArrayList<>(store.getUsers()); }

    public User getById(int id) {
        for (User u : store.getUsers()) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    private User findByUsername(String username) {
        String wanted = username.trim().toLowerCase();
        for (User u : store.getUsers()) {
            if (u.getUsername().equals(wanted)) {
                return u;
            }
        }
        return null;
    }

    private void ensureFree(String username) {
        if (username != null && findByUsername(username) != null) {
            throw new IllegalArgumentException("This username is already taken.");
        }
    }
}
