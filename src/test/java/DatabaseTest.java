import model.Database;
import model.User;
import model.Event;
import model.Task;
import org.junit.jupiter.api.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DatabaseTest {
    private Database database;

    @BeforeAll
    public void setUp() {
        database = new Database();
        // Не закрываем соединение здесь - оно нужно для тестов
    }

    @BeforeEach
    public void clearTestData() throws SQLException {
        // Очищаем тестовые данные перед каждым тестом
        if (database.isConnected()) {
            try (var stmt = database.getConnection().createStatement()) {
                stmt.execute("DELETE FROM events");
                stmt.execute("DELETE FROM tasks");
                stmt.execute("DELETE FROM users");
            }
        }
    }

    @Test
    public void testDatabaseConnection() {
        assertTrue(database.isConnected(), "Должно быть установлено соединение с базой данных");
    }

    @Test
    public void testAddAndGetUser() throws SQLException {
        User user = new User("testuser", "hashedpassword", "test@example.com");

        boolean addResult = database.addUser(user);
        assertTrue(addResult, "Пользователь должен быть успешно добавлен");

        User retrievedUser = database.getUserByUsername("testuser");
        assertNotNull(retrievedUser, "Пользователь должен быть найден");
        assertEquals("testuser", retrievedUser.getUsername());
        assertEquals("hashedpassword", retrievedUser.getPasswordHash());
        assertEquals("test@example.com", retrievedUser.getEmail());
    }

    @Test
    public void testAddAndGetEvent() throws SQLException {
        // Сначала создаем пользователя
        User user = new User("eventuser", "password", "event@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("eventuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDateTime startTime = LocalDateTime.of(2024, 1, 15, 10, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 1, 15, 11, 0);

        Event event = new Event(retrievedUser.getId(), "Тестовое событие",
                "Описание события", startTime, endTime, "Тест", true);

        boolean addResult = database.addEvent(event);
        assertTrue(addResult, "Событие должно быть успешно добавлено");

        List<Event> events = database.getEventsByUserId(retrievedUser.getId());
        assertFalse(events.isEmpty(), "Список событий не должен быть пустым");
        assertEquals("Тестовое событие", events.get(0).getTitle());
    }

    @Test
    public void testAddAndGetTask() throws SQLException {
        // Сначала создаем пользователя
        User user = new User("taskuser", "password", "task@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("taskuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDate deadline = LocalDate.of(2024, 1, 20);

        Task task = new Task(retrievedUser.getId(), "Тестовая задача",
                "Описание задачи", 1, deadline, "Тест");

        boolean addResult = database.addTask(task);
        assertTrue(addResult, "Задача должна быть успешно добавлена");

        List<Task> tasks = database.getTasksByUserId(retrievedUser.getId());
        assertFalse(tasks.isEmpty(), "Список задач не должен быть пустым");
        assertEquals("Тестовая задача", tasks.get(0).getTitle());
    }

    @Test
    public void testUpdateUser() throws SQLException {
        User user = new User("updateuser", "password", "update@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("updateuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        retrievedUser.setEmail("updated@example.com");
        boolean updateResult = database.updateUser(retrievedUser);
        assertTrue(updateResult, "Пользователь должен быть успешно обновлен");

        User updatedUser = database.getUserByUsername("updateuser");
        assertEquals("updated@example.com", updatedUser.getEmail());
    }

    @Test
    public void testSearchEvents() throws SQLException {
        User user = new User("searchuser", "password", "search@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("searchuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusHours(2);

        Event event = new Event(retrievedUser.getId(), "Важная встреча",
                "Обсуждение проекта", startTime, endTime, "Работа", true);
        database.addEvent(event);

        List<Event> results = database.searchEvents(retrievedUser.getId(), "Важная");
        assertFalse(results.isEmpty(), "Поиск должен вернуть результаты");
        assertEquals("Важная встреча", results.get(0).getTitle());
    }

    @Test
    public void testGetTasksByPriority() throws SQLException {
        User user = new User("priorityuser", "password", "priority@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("priorityuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDate deadline = LocalDate.now().plusDays(5);

        Task highPriorityTask = new Task(retrievedUser.getId(), "Срочная задача",
                "Важная задача", 2, deadline, "Работа");
        Task lowPriorityTask = new Task(retrievedUser.getId(), "Обычная задача",
                "Несрочная задача", 0, deadline, "Личное");

        database.addTask(highPriorityTask);
        database.addTask(lowPriorityTask);

        List<Task> highPriorityTasks = database.getTasksByPriority(retrievedUser.getId(), 2);
        assertEquals(1, highPriorityTasks.size(), "Должна быть одна задача с высоким приоритетом");
        assertEquals("Срочная задача", highPriorityTasks.get(0).getTitle());
    }

    @Test
    public void testDeleteEvent() throws SQLException {
        User user = new User("deleteuser", "password", "delete@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("deleteuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusHours(1);

        Event event = new Event(retrievedUser.getId(), "Удаляемое событие",
                "Описание", startTime, endTime, "Тест", false);
        database.addEvent(event);

        List<Event> events = database.getEventsByUserId(retrievedUser.getId());
        assertEquals(1, events.size(), "Должно быть одно событие");

        boolean deleteResult = database.deleteEvent(events.get(0).getId());
        assertTrue(deleteResult, "Событие должно быть удалено");

        List<Event> eventsAfterDelete = database.getEventsByUserId(retrievedUser.getId());
        assertTrue(eventsAfterDelete.isEmpty(), "Список событий должен быть пустым после удаления");
    }

    @Test
    public void testDeleteTask() throws SQLException {
        User user = new User("deletetaskuser", "password", "deletetask@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("deletetaskuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDate deadline = LocalDate.now().plusDays(3);

        Task task = new Task(retrievedUser.getId(), "Удаляемая задача",
                "Описание", 1, deadline, "Тест");
        database.addTask(task);

        List<Task> tasks = database.getTasksByUserId(retrievedUser.getId());
        assertEquals(1, tasks.size(), "Должна быть одна задача");

        boolean deleteResult = database.deleteTask(tasks.get(0).getId());
        assertTrue(deleteResult, "Задача должна быть удалена");

        List<Task> tasksAfterDelete = database.getTasksByUserId(retrievedUser.getId());
        assertTrue(tasksAfterDelete.isEmpty(), "Список задач должен быть пустым после удаления");
    }

    @Test
    public void testUpdateTaskCompletion() throws SQLException {
        User user = new User("completeuser", "password", "complete@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("completeuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        LocalDate deadline = LocalDate.now().plusDays(2);

        Task task = new Task(retrievedUser.getId(), "Задача для завершения",
                "Описание", 1, deadline, "Тест");
        database.addTask(task);

        List<Task> tasks = database.getTasksByUserId(retrievedUser.getId());
        assertEquals(1, tasks.size(), "Должна быть одна задача");
        assertFalse(tasks.get(0).isCompleted(), "Задача не должна быть завершена изначально");

        // Отмечаем как выполненную
        Task taskToUpdate = tasks.get(0);
        taskToUpdate.setCompleted(true);
        boolean updateResult = database.updateTask(taskToUpdate);
        assertTrue(updateResult, "Задача должна быть обновлена");

        List<Task> updatedTasks = database.getTasksByUserId(retrievedUser.getId());
        assertTrue(updatedTasks.get(0).isCompleted(), "Задача должна быть отмечена как выполненная");
    }

    @Test
    public void testUserNotFound() throws SQLException {
        User user = database.getUserByUsername("nonexistentuser");
        assertNull(user, "Несуществующий пользователь должен возвращать null");
    }

    @Test
    public void testEmptyEventsForNewUser() throws SQLException {
        User user = new User("newuser", "password", "new@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("newuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        List<Event> events = database.getEventsByUserId(retrievedUser.getId());
        assertTrue(events.isEmpty(), "Новый пользователь не должен иметь событий");
    }

    @Test
    public void testEmptyTasksForNewUser() throws SQLException {
        User user = new User("newtaskuser", "password", "newtask@example.com");
        database.addUser(user);
        User retrievedUser = database.getUserByUsername("newtaskuser");
        assertNotNull(retrievedUser, "Пользователь должен быть создан");

        List<Task> tasks = database.getTasksByUserId(retrievedUser.getId());
        assertTrue(tasks.isEmpty(), "Новый пользователь не должен иметь задач");
    }

    @AfterAll
    public void tearDown() {
        if (database != null) {
            database.close();
        }
    }


    }