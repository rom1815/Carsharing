package service;

import database.DatabaseConnection;
import model.User;

import java.sql.*;
import java.time.LocalDateTime;

public class AuthService {

    public User findUserByLogin(String login) throws SQLException {
        String sql = """
                SELECT user_id, full_name, login, password_hash, role,
                       first_login, failed_attempts, is_blocked, last_login
                FROM users
                WHERE login = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, login);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Timestamp lastLoginTimestamp = resultSet.getTimestamp("last_login");

                LocalDateTime lastLogin = lastLoginTimestamp == null
                        ? null
                        : lastLoginTimestamp.toLocalDateTime();

                return new User(
                        resultSet.getInt("user_id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("login"),
                        resultSet.getString("password_hash"),
                        resultSet.getString("role"),
                        resultSet.getBoolean("first_login"),
                        resultSet.getInt("failed_attempts"),
                        resultSet.getBoolean("is_blocked"),
                        lastLogin
                );
            }
        }

        return null;
    }

    public boolean checkPassword(User user, String password) {
        return user.getPasswordHash().equals(password);
    }

    public boolean isInactiveForMonth(User user) {
        if (user.getLastLogin() == null) {
            return false;
        }

        return user.getLastLogin().isBefore(LocalDateTime.now().minusMonths(1));
    }

    public void increaseFailedAttempts(User user) throws SQLException {
        int newAttempts = user.getFailedAttempts() + 1;
        boolean shouldBlock = newAttempts >= 3;

        String sql = """
                UPDATE users
                SET failed_attempts = ?, is_blocked = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newAttempts);
            statement.setBoolean(2, shouldBlock);
            statement.setInt(3, user.getUserId());
            statement.executeUpdate();
        }
    }

    public void blockUser(User user) throws SQLException {
        String sql = """
                UPDATE users
                SET is_blocked = TRUE
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getUserId());
            statement.executeUpdate();
        }
    }

    public void resetLoginData(User user) throws SQLException {
        String sql = """
                UPDATE users
                SET failed_attempts = 0,
                    last_login = CURRENT_TIMESTAMP
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getUserId());
            statement.executeUpdate();
        }
    }

    public void changePassword(User user, String newPassword) throws SQLException {
        String sql = """
                UPDATE users
                SET password_hash = ?,
                    first_login = FALSE,
                    failed_attempts = 0,
                    last_login = CURRENT_TIMESTAMP
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newPassword);
            statement.setInt(2, user.getUserId());
            statement.executeUpdate();
        }
    }

    public boolean loginExists(String login) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE login = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, login);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        }

        return false;
    }

    public void addUser(String fullName, String phone, String email, String login,
                        String password, String role, String driverLicenseNumber) throws SQLException {
        String sql = """
            INSERT INTO users (
                full_name, phone, email, login, password_hash, role, driver_license_number
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setString(3, email);
            statement.setString(4, login);
            statement.setString(5, password);
            statement.setString(6, role);
            statement.setString(7, driverLicenseNumber);

            statement.executeUpdate();
        }
    }

    public void unblockUser(String login) throws SQLException {
        String sql = """
            UPDATE users
            SET is_blocked = FALSE,
                failed_attempts = 0
            WHERE login = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, login);
            statement.executeUpdate();
        }
    }

    public void updateUser(String login, String fullName, String phone, String email,
                           String role, String driverLicenseNumber) throws SQLException {
        String sql = """
            UPDATE users
            SET full_name = ?,
                phone = ?,
                email = ?,
                role = ?,
                driver_license_number = ?
            WHERE login = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setString(3, email);
            statement.setString(4, role);
            statement.setString(5, driverLicenseNumber);
            statement.setString(6, login);

            statement.executeUpdate();
        }
    }
}