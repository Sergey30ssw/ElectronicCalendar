package controller;

import model.Task;
import model.Database;
import java.time.LocalDate;
import java.util.List;
import java.sql.SQLException;

public class TaskController {
    private Database database;
    private AuthController authController;

    public TaskController(Database database, AuthController authController) {
        this.database = database;
        this.authController = authController;
    }

    public boolean addTask(String title, String description, int priority,
                           LocalDate deadline, String category) {
        if (authController.getCurrentUser() == null) {
            return false;
        }

        try {
            Task task = new Task(
                    authController.getCurrentUser().getId(),
                    title,
                    description,
                    priority,
                    deadline,
                    category
            );
            return database.addTask(task);
        } catch (SQLException e) {
            System.err.println("Ошибка добавления задачи: " + e.getMessage());
            return false;
        }
    }

    public List<Task> getUserTasks() {
        if (authController.getCurrentUser() == null) {
            return List.of();
        }

        try {
            return database.getTasksByUserId(authController.getCurrentUser().getId());
        } catch (SQLException e) {
            System.err.println("Ошибка получения задач: " + e.getMessage());
            return List.of();
        }
    }

    public List<Task> getTasksByPriority(int priority) {
        if (authController.getCurrentUser() == null) {
            return List.of();
        }

        try {
            return database.getTasksByPriority(authController.getCurrentUser().getId(), priority);
        } catch (SQLException e) {
            System.err.println("Ошибка получения задач по приоритету: " + e.getMessage());
            return List.of();
        }
    }

    public boolean updateTask(Task task) {
        try {
            return database.updateTask(task);
        } catch (SQLException e) {
            System.err.println("Ошибка обновления задачи: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteTask(int taskId) {
        try {
            return database.deleteTask(taskId);
        } catch (SQLException e) {
            System.err.println("Ошибка удаления задачи: " + e.getMessage());
            return false;
        }
    }

    public boolean markTaskCompleted(int taskId, boolean completed) {
        List<Task> tasks = getUserTasks();
        for (Task task : tasks) {
            if (task.getId() == taskId) {
                task.setCompleted(completed);
                return updateTask(task);
            }
        }
        return false;
    }
}
