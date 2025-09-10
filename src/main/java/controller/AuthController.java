package controller;

import model.User;
import model.Database;
import util.PasswordHasher;
import util.Validator;
import java.sql.SQLException;

public class AuthController {
    private Database database;
    private User currentUser;

    public AuthController(Database database) {
        this.database = database;
    }

    public boolean register(String username, String password, String email) {
        if (!Validator.isValidUsername(username) ||
                !Validator.isValidPassword(password) ||
                !Validator.isValidEmail(email)) {
            return false;
        }

        try {
            if (!database.isConnected()) {
                System.err.println("Нет соединения с базой данных");
                return false;
            }

            if (database.getUserByUsername(username) != null) {
                return false; // Пользователь уже существует
            }

            String hashedPassword = PasswordHasher.hashPassword(password);
            User newUser = new User(username, hashedPassword, email);
            return database.addUser(newUser);
        } catch (SQLException e) {
            System.err.println("Ошибка регистрации: " + e.getMessage());
            return false;
        }
    }

    public boolean login(String username, String password) {
        try {
            if (!database.isConnected()) {
                System.err.println("Нет соединения с базой данных");
                return false;
            }

            User user = database.getUserByUsername(username);
            if (user != null && PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
                currentUser = user;
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Ошибка входа: " + e.getMessage());
            return false;
        }
    }

    public boolean updateProfile(String newUsername, String newPassword, String newEmail) {
        if (currentUser == null) {
            return false;
        }

        try {
            if (!database.isConnected()) {
                System.err.println("Нет соединения с базой данных");
                return false;
            }

            currentUser.setUsername(newUsername);
            if (newPassword != null && !newPassword.isEmpty()) {
                currentUser.setPasswordHash(PasswordHasher.hashPassword(newPassword));
            }
            currentUser.setEmail(newEmail);

            return database.updateUser(currentUser);
        } catch (SQLException e) {
            System.err.println("Ошибка обновления профиля: " + e.getMessage());
            return false;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isDatabaseConnected() {
        return database.isConnected();
    }
}