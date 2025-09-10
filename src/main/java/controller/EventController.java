package controller;

import model.Event;
import model.Database;
import java.time.LocalDateTime;
import java.util.List;
import java.sql.SQLException;

public class EventController {
    private Database database;
    private AuthController authController;

    public EventController(Database database, AuthController authController) {
        this.database = database;
        this.authController = authController;
    }

    public boolean addEvent(String title, String description,
                            LocalDateTime startTime, LocalDateTime endTime,
                            String category, boolean hasReminder) {
        if (authController.getCurrentUser() == null) {
            return false;
        }

        try {
            Event event = new Event(
                    authController.getCurrentUser().getId(),
                    title,
                    description,
                    startTime,
                    endTime,
                    category,
                    hasReminder
            );
            return database.addEvent(event);
        } catch (SQLException e) {
            System.err.println("Ошибка добавления события: " + e.getMessage());
            return false;
        }
    }

    public List<Event> getUserEvents() {
        if (authController.getCurrentUser() == null) {
            return List.of();
        }

        try {
            return database.getEventsByUserId(authController.getCurrentUser().getId());
        } catch (SQLException e) {
            System.err.println("Ошибка получения событий: " + e.getMessage());
            return List.of();
        }
    }

    public boolean updateEvent(Event event) {
        try {
            return database.updateEvent(event);
        } catch (SQLException e) {
            System.err.println("Ошибка обновления события: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEvent(int eventId) {
        try {
            return database.deleteEvent(eventId);
        } catch (SQLException e) {
            System.err.println("Ошибка удаления события: " + e.getMessage());
            return false;
        }
    }

    public List<Event> searchEvents(String searchTerm) {
        if (authController.getCurrentUser() == null) {
            return List.of();
        }

        try {
            return database.searchEvents(authController.getCurrentUser().getId(), searchTerm);
        } catch (SQLException e) {
            System.err.println("Ошибка поиска событий: " + e.getMessage());
            return List.of();
        }
    }
}