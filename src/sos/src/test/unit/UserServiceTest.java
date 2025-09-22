package unit;

import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.UserData;
import services.UserService;
import services.rmi.RemoteUserService;


import java.rmi.RemoteException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    private UserData userData;
    private UserService userService;

    @BeforeEach
    public void setUp() throws RemoteException {
        userData = mock(UserData.class);
        userService = new RemoteUserService(userData);
    }

    @Test
    public void login_validCredentials_returnsUser() throws Exception {
        User user = new User("mike", "mike@example.com", "1234", "Mike", "Mustermann");
        when(userData.getUserWithCredentials("mike", "1234")).thenReturn(user);

        User result = userService.login("mike", "1234");

        assertNotNull(result);
        assertEquals("mike", result.getUsername());
    }

    @Test
    public void login_invalidCredentials_returnsNull() throws Exception {
        when(userData.getUserWithCredentials("mike", "wrong")).thenReturn(null);

        User result = userService.login("mike", "wrong");

        assertNull(result);
    }

    @Test
    public void register_validUser_createsUser() throws Exception {
        User user = new User("lara", "lara@example.com", "secret", "Lara", "Test");
        when(userData.userNameExists("lara")).thenReturn(false);
        when(userData.emailExists("lara@example.com")).thenReturn(false);

        assertTrue(userService.register(user));
        verify(userData).createUser(user);
    }

    @Test
    public void register_existingUsername_throwsException() throws Exception {
        User user = new User("lara", "lara@example.com", "secret", "Lara", "Test");
        when(userData.userNameExists("lara")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.register(user));
    }

    @Test
    public void getFirstName_existingUser_returnsFirstName() throws Exception {
        User user = new User("mike", "mail", "pw", "Mike", "M");
        when(userData.getUserInfoByName("mike")).thenReturn(user);

        assertEquals("Mike", userService.getFirstName("mike"));
    }

    @Test
    public void getEmail_nonExistentUser_throwsException() throws Exception {
        when(userData.getUserInfoByName("ghost")).thenReturn(null);

        Exception ex = assertThrows(Exception.class, () -> userService.getEmail("ghost"));
        assertTrue(ex.getMessage().contains("Benutzer nicht gefunden"));
    }
}
