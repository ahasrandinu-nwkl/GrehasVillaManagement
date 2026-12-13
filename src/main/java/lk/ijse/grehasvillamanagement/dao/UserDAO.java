package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.User;

public class UserDAO {

    // Find user by username
    public User findByUsername(String username) throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    User user = new User();

                    user.setUserId(resultSet.getInt("user_id"));
                    user.setUsername(resultSet.getString("username"));
                    user.setPasswordHash(
                            resultSet.getString("password_hash"));
                    user.setPasswordSalt(
                            resultSet.getString("password_salt"));
                    user.setRole(resultSet.getString("role"));

                    user.setActive(
                            resultSet.getBoolean("is_active")
                            && resultSet.getBoolean("active")
                    );

                    return user;
                }
            }
        }

        return null;
    }

    // Save new user
    public boolean save(User user) throws SQLException {

        String sql = "INSERT INTO users "
                + "(username, password_hash, password_salt, role, "
                + "is_active, active) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getPasswordSalt());
            statement.setString(4, user.getRole());
            statement.setBoolean(5, user.isActive());
            statement.setBoolean(6, user.isActive());

            return statement.executeUpdate() > 0;
        }
    }

    // Check whether username already exists
    public boolean isUsernameExists(String username) throws SQLException {

        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    // Update user details
    public boolean update(User user) throws SQLException {

        String sql = "UPDATE users SET username = ?, role = ?, "
                + "is_active = ?, active = ? WHERE user_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getRole());
            statement.setBoolean(3, user.isActive());
            statement.setBoolean(4, user.isActive());
            statement.setInt(5, user.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    // Change password
    public boolean updatePassword(
            int userId, String passwordHash, String passwordSalt)
            throws SQLException {

        String sql = "UPDATE users SET password_hash = ?, "
                + "password_salt = ? WHERE user_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, passwordHash);
            statement.setString(2, passwordSalt);
            statement.setInt(3, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Deactivate user
    public boolean deactivate(int userId) throws SQLException {

        String sql = "UPDATE users SET is_active = 0, active = 0 "
                + "WHERE user_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Get all users
    public List<User> getAll() throws SQLException {

        List<User> userList = new ArrayList<>();

        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                User user = new User();

                user.setUserId(resultSet.getInt("user_id"));
                user.setUsername(resultSet.getString("username"));
                user.setPasswordHash(
                        resultSet.getString("password_hash"));
                user.setPasswordSalt(
                        resultSet.getString("password_salt"));
                user.setRole(resultSet.getString("role"));

                user.setActive(
                        resultSet.getBoolean("is_active")
                        && resultSet.getBoolean("active")
                );

                userList.add(user);
            }
        }

        return userList;
    }

    // Search users by username
    public List<User> search(String keyword) throws SQLException {

        List<User> userList = new ArrayList<>();

        String sql = "SELECT * FROM users "
                + "WHERE username LIKE ? ORDER BY user_id";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    User user = new User();

                    user.setUserId(resultSet.getInt("user_id"));
                    user.setUsername(resultSet.getString("username"));
                    user.setPasswordHash(
                            resultSet.getString("password_hash"));
                    user.setPasswordSalt(
                            resultSet.getString("password_salt"));
                    user.setRole(resultSet.getString("role"));

                    user.setActive(
                            resultSet.getBoolean("is_active")
                            && resultSet.getBoolean("active")
                    );

                    userList.add(user);
                }
            }
        }

        return userList;
    }
}