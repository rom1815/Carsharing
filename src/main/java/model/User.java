package model;

import java.time.LocalDateTime;

public class User {
    private int userId;
    private String fullName;
    private String login;
    private String passwordHash;
    private String role;
    private boolean firstLogin;
    private int failedAttempts;
    private boolean blocked;
    private LocalDateTime lastLogin;

    public User(int userId, String fullName, String login, String passwordHash, String role,
                boolean firstLogin, int failedAttempts, boolean blocked, LocalDateTime lastLogin) {
        this.userId = userId;
        this.fullName = fullName;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.firstLogin = firstLogin;
        this.failedAttempts = failedAttempts;
        this.blocked = blocked;
        this.lastLogin = lastLogin;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public boolean isFirstLogin() {
        return firstLogin;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
}