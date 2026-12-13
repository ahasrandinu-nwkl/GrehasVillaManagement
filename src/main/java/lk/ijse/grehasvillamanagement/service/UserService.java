package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.UserDAO;
import lk.ijse.grehasvillamanagement.model.User;
import lk.ijse.grehasvillamanagement.util.PasswordUtil;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    // Login
    public User login(String username, String password)
            throws Exception {

        User user = userDAO.findByUsername(username);

        if (user == null || !user.isActive()) {
            return null;
        }

        boolean valid = PasswordUtil.verifyPassword(
                password,
                user.getPasswordSalt(),
                user.getPasswordHash()
        );

        return valid ? user : null;
    }

    // Create new user
    public boolean createUser(
            String username, String password, String role)
            throws Exception {

        if (username == null || username.trim().isEmpty()
                || password == null || password.length() < 8
                || role == null) {
            return false;
        }

        if (!role.equals("ADMIN") && !role.equals("STAFF")) {
            return false;
        }

        if (userDAO.isUsernameExists(username.trim())) {
            return false;
        }

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);

        User user = new User();

        user.setUsername(username.trim());
        user.setPasswordHash(hash);
        user.setPasswordSalt(salt);
        user.setRole(role);
        user.setActive(true);

        return userDAO.save(user);
    }

    // Update user details
    public boolean updateUser(User user) throws SQLException {

        if (user == null
                || user.getUsername() == null
                || user.getUsername().trim().isEmpty()) {
            return false;
        }

        return userDAO.update(user);
    }

    // Change password
    public boolean changePassword(int userId, String newPassword)
            throws Exception {

        if (newPassword == null || newPassword.length() < 8) {
            return false;
        }

        String salt = PasswordUtil.generateSalt();

        String hash = PasswordUtil.hashPassword(
                newPassword, salt
        );

        return userDAO.updatePassword(userId, hash, salt);
    }

    // Deactivate user
    public boolean deactivateUser(int userId) throws SQLException {
        return userDAO.deactivate(userId);
    }

    // Get all users
    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAll();
    }

    // Search users
    public List<User> searchUsers(String keyword)
            throws SQLException {
        return userDAO.search(keyword);
    }
}