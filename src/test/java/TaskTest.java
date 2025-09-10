import model.Task;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class TaskTest {

    @Test
    public void testTaskCreation() {
        LocalDate deadline = LocalDate.of(2024, 1, 20);

        Task task = new Task(1, "Тестовая задача", "Описание задачи",
                2, deadline, "Работа");

        assertEquals(1, task.getUserId());
        assertEquals("Тестовая задача", task.getTitle());
        assertEquals("Описание задачи", task.getDescription());
        assertEquals(2, task.getPriority());
        assertEquals(deadline, task.getDeadline());
        assertEquals("Работа", task.getCategory());
        assertFalse(task.isCompleted());
    }

    @Test
    public void testTaskSetters() {
        Task task = new Task();
        LocalDate deadline = LocalDate.now().plusDays(7);

        task.setId(1);
        task.setUserId(1);
        task.setTitle("Новая задача");
        task.setDescription("Новое описание");
        task.setPriority(1);
        task.setDeadline(deadline);
        task.setCategory("Личное");
        task.setCompleted(true);

        assertEquals(1, task.getId());
        assertEquals(1, task.getUserId());
        assertEquals("Новая задача", task.getTitle());
        assertEquals("Новое описание", task.getDescription());
        assertEquals(1, task.getPriority());
        assertEquals(deadline, task.getDeadline());
        assertEquals("Личное", task.getCategory());
        assertTrue(task.isCompleted());
    }

    @Test
    public void testIsOverdue() {
        LocalDate pastDeadline = LocalDate.now().minusDays(1);
        LocalDate futureDeadline = LocalDate.now().plusDays(1);

        Task overdueTask = new Task();
        overdueTask.setDeadline(pastDeadline);
        overdueTask.setCompleted(false);

        Task notOverdueTask = new Task();
        notOverdueTask.setDeadline(futureDeadline);
        notOverdueTask.setCompleted(false);

        Task completedTask = new Task();
        completedTask.setDeadline(pastDeadline);
        completedTask.setCompleted(true);

        assertTrue(overdueTask.isOverdue());
        assertFalse(notOverdueTask.isOverdue());
        assertFalse(completedTask.isOverdue());
    }

    @Test
    public void testTaskToString() {
        LocalDate deadline = LocalDate.of(2024, 1, 20);

        Task task = new Task(1, "Тестовая задача", "Описание",
                2, deadline, "Работа");

        String expected = "Task{id=0, title='Тестовая задача', priority=2, " +
                "deadline=" + deadline + ", completed=false, overdue=" +
                task.isOverdue() + "}";
        assertEquals(expected, task.toString());
    }
}