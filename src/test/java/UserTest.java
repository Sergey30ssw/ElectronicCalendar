import model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testUserCreation() {
        User user = new User(1, "testuser", "hash123", "test@example.com");

        assertEquals(1, user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("hash123", user.getPasswordHash());
        assertEquals("test@example.com", user.getEmail());
    }

    @Test
    public void testUserSetters() {
        User user = new User();
        user.setId(2);
        user.setUsername("newuser");
        user.setPasswordHash("newhash");
        user.setEmail("new@example.com");

        assertEquals(2, user.getId());
        assertEquals("newuser", user.getUsername());
        assertEquals("newhash", user.getPasswordHash());
        assertEquals("new@example.com", user.getEmail());
    }

    @Test
    public void testUserToString() {
        User user = new User(1, "testuser", "hash123", "test@example.com");
        String expected = "User{id=1, username='testuser', email='test@example.com'}";

        assertEquals(expected, user.toString());
    }
}