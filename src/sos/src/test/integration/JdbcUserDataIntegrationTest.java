package integration;

import model.User;
import org.junit.jupiter.api.*;
import repository.UserData;
import repository.impl.JdbcSurveyData;
import repository.impl.JdbcUserData;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class JdbcUserDataIntegrationTest {

    private static JdbcUserData dao;

    @BeforeAll
    static void initSchema() throws Exception {
        dao = new JdbcUserData(
                "jdbc:mariadb://localhost:3306/SosDb", "root", "sos"
        );

        // Daten zurücksetzen
        var is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("reset-data.sql");
        assertNotNull(is, "reset-data.sql nicht gefunden unter src/test/resources/scripts/");

        try (var conn = dao.getConnection();
             var stmt = conn.createStatement();
             var in = new BufferedReader(new InputStreamReader(is))) {

            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = in.readLine()) != null) {
                line = line.trim();
                // überspringe Kommentare und leere Zeilen
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sb.append(line).append(' ');
                // am Semikolon ausführen
                if (line.endsWith(";")) {
                    String sql = sb.toString();
                    stmt.execute(sql);
                    sb.setLength(0);
                }
            }
        }
    }


    @Test
    void testGetUserWithCredentialsSuccess() {
        User u = dao.getUserWithCredentials("mike", "1234");
        assertAll("mike credentials",
                () -> assertNotNull(u, "User sollte gefunden werden"),
                () -> assertEquals("mike", u.getUsername()),
                () -> assertEquals("mike@example.com", u.getEmail()),
                () -> assertEquals("Mike", u.getFirstName()),
                () -> assertEquals("Mustermann", u.getLastName())
        );
    }

    @Test
    void testGetUserWithCredentialsFailure() {
        assertNull(dao.getUserWithCredentials("mike", "wrongpw"),
                "Falsches Passwort liefert null");
        assertNull(dao.getUserWithCredentials("unknown", "pw"),
                "Unbekannter Username liefert null");
    }

    @Test
    void testGetUserInfoByName() {
        User u = dao.getUserInfoByName("lara");
        assertAll("lara info",
                () -> assertNotNull(u),
                () -> assertEquals("lara", u.getUsername()),
                () -> assertEquals("lara@example.com", u.getEmail()),
                () -> assertEquals("Lara", u.getFirstName()),
                () -> assertEquals("Beispiel", u.getLastName()),
                () -> assertNull(u.getPassword(), "Password sollte nicht geladen werden")
        );
    }

    @Test
    void testUserNameExistsAndEmailExists() {
        assertTrue(dao.userNameExists("max"),   "max sollte existieren");
        assertFalse(dao.userNameExists("nobody"));
        assertTrue(dao.emailExists("anna@example.com"), "anna's Email da");
        assertFalse(dao.emailExists("no@one.com"));
    }

    @Test
    void testGetUserInfoByMail() {
        User u = dao.getUserInfoByMail("phil@example.com");
        assertAll("phil by mail",
                () -> assertNotNull(u),
                () -> assertEquals("phil", u.getUsername()),
                () -> assertEquals("Philipp", u.getFirstName()),
                () -> assertEquals("Wagner", u.getLastName())
        );
    }

    @Test
    void testCreateUser() {
        String newUser = "joe";
        // Stelle sicher nicht schon vorhanden
        assertFalse(dao.userNameExists(newUser));
        User joe = new User(newUser, "joe@foo.bar", "secret", "Joe", "Tester");
        dao.createUser(joe);

        // und jetzt in der DB
        assertTrue(dao.userNameExists(newUser));
        User loaded = dao.getUserWithCredentials(newUser, "secret");
        assertAll("joe loaded",
                () -> assertNotNull(loaded),
                () -> assertEquals("joe@foo.bar", loaded.getEmail()),
                () -> assertEquals("Joe", loaded.getFirstName()),
                () -> assertEquals("Tester", loaded.getLastName())
        );
    }
}