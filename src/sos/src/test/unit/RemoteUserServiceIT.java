package unit;

import model.User;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import repository.impl.MockUserData;
import services.UserService;
import services.rmi.RemoteUserService;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;

import static org.junit.jupiter.api.Assertions.*;

public class RemoteUserServiceIT {

    private static UserService userService;

    @BeforeAll
    public static void setUp() throws Exception {
        LocateRegistry.createRegistry(1099);
        MockUserData userRepo = new MockUserData();

        // Optional: Vorab-User setzen
        userRepo.createUser(new User("demo", "demo@example.com", "1234", "Demo", "User"));

        userService = new RemoteUserService(userRepo);
        Naming.rebind("UserService", userService);

        userService = (UserService) Naming.lookup("rmi://localhost/UserService");
        assertNotNull(userService);
    }

    @Test
    public void login_validCredentials_returnsUser() throws Exception {
        User user = userService.login("demo", "1234");

        assertAll(
                () -> assertNotNull(user),
                () -> assertEquals("demo", user.getUsername()),
                () -> assertEquals("Demo", user.getFirstName())
        );
    }

    @Test
    public void login_invalidCredentials_returnsNull() throws Exception {
        assertNull(userService.login("demo", "wrong"));
    }

    @Test
    public void register_newUser_successfullyCreates() throws Exception {
        User newUser = new User("testotest", "testotest@example.com", "geheim", "Mike", "Tester");

        assertTrue(userService.register(newUser));

        User stored = userService.login("testotest", "geheim");
        assertEquals("testotest", stored.getUsername());
        assertEquals("Mike", stored.getFirstName());
    }

    @Test
    public void register_duplicateUser_failsWithException() {
        User duplicate = new User("demo", "demo@example.com", "xxx", "X", "X");

        assertThrows(IllegalArgumentException.class, () -> userService.register(duplicate));
    }

    @Test
    public void getFirstName_returnsCorrectValue() throws Exception {
        assertEquals("Demo", userService.getFirstName("demo"));
    }

    @Test
    public void getFullName_returnsCombinedName() throws Exception {
        assertEquals("Demo User", userService.getFullName("demo"));
    }

    @Test
    public void getUserNameByEmail_returnsUsername() throws Exception {
        assertEquals("demo", userService.getUserNameByEmail("demo@example.com"));
    }

    @Test
    public void getEmail_invalidUsername_throwsRemoteException() {
        assertThrows(RemoteException.class, () -> userService.getEmail("ghost"));
    }

    @Test
    public void isValidUserByMail_knownEmail_returnsTrue() throws Exception {
        assertTrue(userService.isValidUserByMail("demo@example.com"));
    }

    @Test
    public void isValidUserByMail_unknownEmail_returnsFalse() throws Exception {
        assertFalse(userService.isValidUserByMail("unknown@invalid.org"));
    }

}