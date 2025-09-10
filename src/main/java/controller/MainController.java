package controller;

import model.Database;
import util.NotificationManager;
import java.util.List;

public class MainController {
    private Database database;
    private AuthController authController;
    private EventController eventController;
    private TaskController taskController;
    private NotificationManager notificationManager;

    public MainController() {
        this.database = new Database();
        this.authController = new AuthController(database);
        this.eventController = new EventController(database, authController);
        this.taskController = new TaskController(database, authController);
        this.notificationManager = new NotificationManager();
    }

    public void initializeNotifications() {
        if (authController.getCurrentUser() != null) {
            notificationManager.scheduleEventReminders(eventController.getUserEvents());
            notificationManager.scheduleTaskReminders(taskController.getUserTasks());
        }
    }

    public AuthController getAuthController() {
        return authController;
    }

    public EventController getEventController() {
        return eventController;
    }

    public TaskController getTaskController() {
        return taskController;
    }

    public void shutdown() {
        notificationManager.stop();
        database.close();
    }
}
