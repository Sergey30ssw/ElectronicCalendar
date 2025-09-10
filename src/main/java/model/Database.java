package model;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:database/calendar.db";
    private Connection connection;

    public Database() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            // Создаем папку database, если она не существует
            File databaseDir = new File("database");
            if (!databaseDir.exists()) {
                boolean created = databaseDir.mkdirs();
                if (!created) {
                    System.err.println("Не удалось создать папку database");
                    return;
                }
            }

            connection = DriverManager.getConnection(DB_URL);
            createTables();
            System.out.println("База данных успешно инициализирована");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации базы данных: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        // Таблица пользователей
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username VARCHAR(50) UNIQUE NOT NULL,
                password_hash VARCHAR(255) NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL
            )
        """;

        // Таблица событий
        String createEventsTable = """
            CREATE TABLE IF NOT EXISTS events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title VARCHAR(100) NOT NULL,
                description TEXT,
                start_time DATETIME NOT NULL,
                end_time DATETIME NOT NULL,
                category VARCHAR(50),
                has_reminder BOOLEAN DEFAULT FALSE,
                FOREIGN KEY(user_id) REFERENCES users(id)
            )
        """;

        // Таблица задач
        String createTasksTable = """
            CREATE TABLE IF NOT EXISTS tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title VARCHAR(100) NOT NULL,
                description TEXT,
                priority SMALLINT DEFAULT 0,
                deadline DATE,
                completed BOOLEAN DEFAULT FALSE,
                category VARCHAR(50),
                FOREIGN KEY(user_id) REFERENCES users(id)
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createEventsTable);
            stmt.execute(createTasksTable);
            System.out.println("Таблицы успешно созданы");
        }
    }

    // Проверка соединения
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // Метод для получения соединения (для тестов)
    public Connection getConnection() {
        return connection;
    }

    // Методы для работы с пользователями
    public boolean addUser(User user) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getEmail());
            return pstmt.executeUpdate() > 0;
        }
    }

    public User getUserByUsername(String username) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return null;
        }

        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("email")
                );
            }
        }
        return null;
    }

    public User getUserById(int id) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return null;
        }

        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("email")
                );
            }
        }
        return null;
    }

    public boolean updateUser(User user) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = "UPDATE users SET username = ?, password_hash = ?, email = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getEmail());
            pstmt.setInt(4, user.getId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteUser(int userId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        // Сначала удаляем связанные события и задачи
        String deleteEventsSql = "DELETE FROM events WHERE user_id = ?";
        String deleteTasksSql = "DELETE FROM tasks WHERE user_id = ?";
        String deleteUserSql = "DELETE FROM users WHERE id = ?";

        try (PreparedStatement pstmtEvents = connection.prepareStatement(deleteEventsSql);
             PreparedStatement pstmtTasks = connection.prepareStatement(deleteTasksSql);
             PreparedStatement pstmtUser = connection.prepareStatement(deleteUserSql)) {

            // Удаляем события
            pstmtEvents.setInt(1, userId);
            pstmtEvents.executeUpdate();

            // Удаляем задачи
            pstmtTasks.setInt(1, userId);
            pstmtTasks.executeUpdate();

            // Удаляем пользователя
            pstmtUser.setInt(1, userId);
            return pstmtUser.executeUpdate() > 0;
        }
    }

    // Методы для работы с событиями
    public boolean addEvent(Event event) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = """
            INSERT INTO events (user_id, title, description, start_time, end_time, category, has_reminder)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, event.getUserId());
            pstmt.setString(2, event.getTitle());
            pstmt.setString(3, event.getDescription());
            pstmt.setTimestamp(4, Timestamp.valueOf(event.getStartTime()));
            pstmt.setTimestamp(5, Timestamp.valueOf(event.getEndTime()));
            pstmt.setString(6, event.getCategory());
            pstmt.setBoolean(7, event.hasReminder());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Event> getEventsByUserId(int userId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE user_id = ? ORDER BY start_time";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Event event = new Event();
                event.setId(rs.getInt("id"));
                event.setUserId(rs.getInt("user_id"));
                event.setTitle(rs.getString("title"));
                event.setDescription(rs.getString("description"));
                event.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                event.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                event.setCategory(rs.getString("category"));
                event.setHasReminder(rs.getBoolean("has_reminder"));
                events.add(event);
            }
        }
        return events;
    }

    public Event getEventById(int eventId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return null;
        }

        String sql = "SELECT * FROM events WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Event event = new Event();
                event.setId(rs.getInt("id"));
                event.setUserId(rs.getInt("user_id"));
                event.setTitle(rs.getString("title"));
                event.setDescription(rs.getString("description"));
                event.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                event.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                event.setCategory(rs.getString("category"));
                event.setHasReminder(rs.getBoolean("has_reminder"));
                return event;
            }
        }
        return null;
    }

    public boolean updateEvent(Event event) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = """
            UPDATE events SET title = ?, description = ?, start_time = ?, 
            end_time = ?, category = ?, has_reminder = ? WHERE id = ?
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, event.getTitle());
            pstmt.setString(2, event.getDescription());
            pstmt.setTimestamp(3, Timestamp.valueOf(event.getStartTime()));
            pstmt.setTimestamp(4, Timestamp.valueOf(event.getEndTime()));
            pstmt.setString(5, event.getCategory());
            pstmt.setBoolean(6, event.hasReminder());
            pstmt.setInt(7, event.getId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteEvent(int eventId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = "DELETE FROM events WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Методы для работы с задачами
    public boolean addTask(Task task) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = """
            INSERT INTO tasks (user_id, title, description, priority, deadline, category, completed)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, task.getUserId());
            pstmt.setString(2, task.getTitle());
            pstmt.setString(3, task.getDescription());
            pstmt.setInt(4, task.getPriority());
            pstmt.setDate(5, java.sql.Date.valueOf(task.getDeadline()));
            pstmt.setString(6, task.getCategory());
            pstmt.setBoolean(7, task.isCompleted());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Task> getTasksByUserId(int userId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY deadline, priority DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setPriority(rs.getInt("priority"));
                task.setDeadline(rs.getDate("deadline").toLocalDate());
                task.setCompleted(rs.getBoolean("completed"));
                task.setCategory(rs.getString("category"));
                tasks.add(task);
            }
        }
        return tasks;
    }

    public Task getTaskById(int taskId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return null;
        }

        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, taskId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setPriority(rs.getInt("priority"));
                task.setDeadline(rs.getDate("deadline").toLocalDate());
                task.setCompleted(rs.getBoolean("completed"));
                task.setCategory(rs.getString("category"));
                return task;
            }
        }
        return null;
    }

    public boolean updateTask(Task task) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = """
            UPDATE tasks SET title = ?, description = ?, priority = ?, 
            deadline = ?, category = ?, completed = ? WHERE id = ?
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setInt(3, task.getPriority());
            pstmt.setDate(4, java.sql.Date.valueOf(task.getDeadline()));
            pstmt.setString(5, task.getCategory());
            pstmt.setBoolean(6, task.isCompleted());
            pstmt.setInt(7, task.getId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteTask(int taskId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return false;
        }

        String sql = "DELETE FROM tasks WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Дополнительные методы для расширенного функционала
    public List<Event> searchEvents(int userId, String searchTerm) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE user_id = ? AND (title LIKE ? OR description LIKE ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, "%" + searchTerm + "%");
            pstmt.setString(3, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Event event = new Event();
                event.setId(rs.getInt("id"));
                event.setUserId(rs.getInt("user_id"));
                event.setTitle(rs.getString("title"));
                event.setDescription(rs.getString("description"));
                event.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                event.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                event.setCategory(rs.getString("category"));
                event.setHasReminder(rs.getBoolean("has_reminder"));
                events.add(event);
            }
        }
        return events;
    }

    public List<Task> getTasksByPriority(int userId, int priority) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND priority = ? ORDER BY deadline";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, priority);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setPriority(rs.getInt("priority"));
                task.setDeadline(rs.getDate("deadline").toLocalDate());
                task.setCompleted(rs.getBoolean("completed"));
                task.setCategory(rs.getString("category"));
                tasks.add(task);
            }
        }
        return tasks;
    }

    public List<Task> getTasksByCategory(int userId, String category) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND category = ? ORDER BY deadline";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, category);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setPriority(rs.getInt("priority"));
                task.setDeadline(rs.getDate("deadline").toLocalDate());
                task.setCompleted(rs.getBoolean("completed"));
                task.setCategory(rs.getString("category"));
                tasks.add(task);
            }
        }
        return tasks;
    }

    public List<Task> getOverdueTasks(int userId) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND deadline < DATE('now') AND completed = FALSE ORDER BY deadline";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setPriority(rs.getInt("priority"));
                task.setDeadline(rs.getDate("deadline").toLocalDate());
                task.setCompleted(rs.getBoolean("completed"));
                task.setCategory(rs.getString("category"));
                tasks.add(task);
            }
        }
        return tasks;
    }

    public List<Event> getUpcomingEvents(int userId, int daysAhead) throws SQLException {
        if (!isConnected()) {
            System.err.println("Нет соединения с базой данных");
            return new ArrayList<>();
        }

        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE user_id = ? AND start_time BETWEEN DATETIME('now') AND DATETIME('now', ?) ORDER BY start_time";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, "+" + daysAhead + " days");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Event event = new Event();
                event.setId(rs.getInt("id"));
                event.setUserId(rs.getInt("user_id"));
                event.setTitle(rs.getString("title"));
                event.setDescription(rs.getString("description"));
                event.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                event.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                event.setCategory(rs.getString("category"));
                event.setHasReminder(rs.getBoolean("has_reminder"));
                events.add(event);
            }
        }
        return events;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Соединение с базой данных закрыто");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка закрытия соединения: " + e.getMessage());
        }
    }
}