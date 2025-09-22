package unit;

import model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testFullConstructor() {
        User u = new User("mike", "mike@example.com", "1234", "Mike", "Mustermann");

        assertEquals("mike", u.getUsername());
        assertEquals("mike@example.com", u.getEmail());
        assertEquals("1234", u.getPassword());
        assertEquals("Mike", u.getFirstName());
        assertEquals("Mustermann", u.getLastName());
    }

    @Test
    public void testConstructorWithoutPassword() {
        User u = new User("lara", "lara@example.com", "Lara", "Test");

        assertEquals("lara", u.getUsername());
        assertEquals("lara@example.com", u.getEmail());
        assertNull(u.getPassword());
        assertEquals("Lara", u.getFirstName());
        assertEquals("Test", u.getLastName());
    }
}