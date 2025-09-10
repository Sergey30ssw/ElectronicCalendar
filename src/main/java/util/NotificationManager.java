package util;

import model.Event;
import model.Task;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class NotificationManager {
    private Timer timer;

    public NotificationManager() {
        this.timer = new Timer(true);
    }

    public void scheduleEventReminders(List<Event> events) {
        for (Event event : events) {
            if (event.hasReminder() && event.getStartTime().isAfter(LocalDateTime.now())) {
                long delay = calculateDelay(event.getStartTime());
                if (delay > 0) {
                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            showNotification("Напоминание о событии",
                                    "Событие: " + event.getTitle() +
                                            "\nВремя: " + event.getStartTime());
                        }
                    }, delay);
                }
            }
        }
    }

    public void scheduleTaskReminders(List<Task> tasks) {
        for (Task task : tasks) {
            if (!task.isCompleted() && task.getDeadline() != null) {
                // Напоминание за день до дедлайна
                long delay = calculateTaskDelay(task.getDeadline().atStartOfDay());
                if (delay > 0) {
                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            showNotification("Напоминание о задаче",
                                    "Задача: " + task.getTitle() +
                                            "\nДедлайн: " + task.getDeadline());
                        }
                    }, delay);
                }
            }
        }
    }

    private long calculateDelay(LocalDateTime eventTime) {
        LocalDateTime reminderTime = eventTime.minusMinutes(30); // За 30 минут до события
        return Math.max(0, java.time.Duration.between(LocalDateTime.now(), reminderTime).toMillis());
    }

    private long calculateTaskDelay(LocalDateTime deadline) {
        LocalDateTime reminderTime = deadline.minusDays(1); // За день до дедлайна
        return Math.max(0, java.time.Duration.between(LocalDateTime.now(), reminderTime).toMillis());
    }

    private void showNotification(String title, String message) {
        // Реализация уведомлений (можно использовать SystemTray или другие методы)
        System.out.println("УВЕДОМЛЕНИЕ: " + title + " - " + message);
        // Здесь можно добавить всплывающие уведомления
    }

    public void stop() {
        timer.cancel();
    }
}