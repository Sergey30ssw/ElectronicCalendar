import model.Event;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class EventTest {

    @Test
    public void testEventCreation() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 15, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 15, 11, 0);

        Event event = new Event(1, "Тестовое событие", "Описание события",
                start, end, "Работа", true);

        assertEquals(1, event.getUserId());
        assertEquals("Тестовое событие", event.getTitle());
        assertEquals("Описание события", event.getDescription());
        assertEquals(start, event.getStartTime());
        assertEquals(end, event.getEndTime());
        assertEquals("Работа", event.getCategory());
        assertTrue(event.hasReminder());
    }

    @Test
    public void testEventSetters() {
        Event event = new Event();
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusHours(2);

        event.setId(1);
        event.setUserId(1);
        event.setTitle("Новое событие");
        event.setDescription("Новое описание");
        event.setStartTime(start);
        event.setEndTime(end);
        event.setCategory("Личное");
        event.setHasReminder(false);

        assertEquals(1, event.getId());
        assertEquals(1, event.getUserId());
        assertEquals("Новое событие", event.getTitle());
        assertEquals("Новое описание", event.getDescription());
        assertEquals(start, event.getStartTime());
        assertEquals(end, event.getEndTime());
        assertEquals("Личное", event.getCategory());
        assertFalse(event.hasReminder());
    }

    @Test
    public void testEventToString() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 15, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 15, 11, 0);

        Event event = new Event(1, "Тестовое событие", "Описание",
                start, end, "Работа", true);

        String expected = "Event{id=0, title='Тестовое событие', startTime=" + start +
                ", endTime=" + end + ", category='Работа'}";
        assertEquals(expected, event.toString());
    }
}