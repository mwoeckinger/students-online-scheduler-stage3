package repository.impl;

import model.User;
import repository.UserData;

import java.util.HashMap;
import java.util.Map;

public class MockUserData implements UserData {

    private final Map<String, User> users = new HashMap<>();

    public MockUserData() {
        users.put("mike", new User("mike", "mike@example.com", "1234", "Mike", "Mustermann"));
        users.put("lara", new User("lara", "lara@example.com", "pass", "Lara", "Beispiel"));
        users.put("max", new User("max", "max@example.com", "geheim", "Max", "Müller"));
        users.put("anna", new User("anna", "anna@example.com", "test123", "Anna", "Schmidt"));
        users.put("tom", new User("tom", "tom@example.com", "pw", "Tom", "Huber"));
        users.put("julia", new User("julia", "julia@example.com", "pw", "Julia", "Klein"));
        users.put("leo", new User("leo", "leo@example.com", "pw", "Leonard", "Koch"));
        users.put("nina", new User("nina", "nina@example.com", "nina1", "Nina", "Lehner"));
        users.put("phil", new User("phil", "phil@example.com", "1234", "Philipp", "Wagner"));
        users.put("lisa", new User("lisa", "lisa@example.com", "start", "Lisa", "Bauer"));
        users.put("tobi", new User("tobi", "tobi@example.com", "tobi123", "Tobias", "Graf"));
        users.put("sara", new User("sara", "sara@example.com", "hello", "Sara", "Winter"));
        users.put("ben", new User("ben", "ben@example.com", "benben", "Benjamin", "Keller"));
        users.put("emma", new User("emma", "emma@example.com", "pw", "Emma", "Fuchs"));
        users.put("nick", new User("nick", "nick@example.com", "pw", "Nick", "Meier"));
    }

    @Override
    public User getUserWithCredentials(String username, String password) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user; // Benutzer mit korrekten Anmeldedaten zurückgeben
        }
        return null; // Benutzer nicht gefunden oder falsches Passwort
    }

    @Override
    public User getUserInfoByName(String username) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        // Hier wird nur der Benutzername zurückgegeben, ohne Passwort
        User user = users.get(username);
        if (user != null) {
            return new User(user.getUsername(), user.getEmail(), null, user.getFirstName(), user.getLastName());
        }
        return null; // Benutzer nicht gefunden
    }

    @Override
    public void createUser(User user) throws Exception {
        if (users.containsKey(user.getUsername())) {
            throw new Exception("User already exists");
        }
        users.put(user.getUsername(), user);
    }

    @Override
    public boolean userNameExists(String username) throws Exception {
        return users.containsKey(username);
    }

    @Override
    public boolean emailExists(String email) throws Exception {
        return users.values().stream().anyMatch(u -> u.getEmail().equals(email));
    }

    @Override
    public User getUserInfoByMail(String email) {
        return users.values().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null); // Gibt null zurück, wenn kein Benutzer mit dieser E-Mail gefunden wurde
    }

}