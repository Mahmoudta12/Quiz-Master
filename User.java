package quizapp.model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Base class of every account in the system.
 *
 * OOP concepts shown here:
 *  - Abstraction   : abstract methods describe WHAT a user can do, subclasses decide HOW.
 *  - Encapsulation : all fields are private; the password is never stored in plain text.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String username;
    private String fullName;
    private String passwordHash;

    protected User(int id, String fullName, String username, String rawPassword) {
        this.id = id;
        setFullName(fullName);
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
        this.username = username.trim().toLowerCase();
        changePassword(rawPassword);
    }

    // ---- abstract behaviour (implemented differently by each role) ----
    public abstract String getRole();
    public abstract boolean canManageQuizzes();
    public abstract boolean canManageUsers();

    /** Extra info shown in the users table (department, student code, ...). */
    public String getDetails() {
        return "";
    }

    // ---- encapsulated state ----
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public boolean checkPassword(String raw) {
        return raw != null && passwordHash.equals(hash(raw));
    }

    public void changePassword(String raw) {
        if (raw == null || raw.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        this.passwordHash = hash(raw);
    }

    private static String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() {
        return fullName + " (" + getRole() + ")";
    }
}
