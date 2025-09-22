package services.rmi;

import model.User;
import repository.UserData;
import services.UserService;
import util.Session;
import util.Tester;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class RemoteUserService extends UnicastRemoteObject implements UserService {


    private final UserData userRepo;
    public RemoteUserService(UserData userRepo) throws RemoteException {
        super(0);
        this.userRepo = userRepo;
    }
    @Override
    public User login(String username, String password) throws RemoteException {
        System.out.println("Login attempt for user: " + username);
        try {
            User user = userRepo.getUserWithCredentials(username, password);
            if (user != null ) {
                return user; // Login erfolgreich
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Abrufen des Benutzers: " + e.getMessage());
        }
        return null; // Login fehlgeschlagen
    }

    @Override
    public boolean register(User newUser) throws RemoteException {
        if (newUser == null
                || newUser.getFirstName() == null || newUser.getFirstName().isEmpty()
                || newUser.getLastName() == null || newUser.getLastName().isEmpty()
                || newUser.getUsername() == null || newUser.getUsername().isEmpty()
                || newUser.getEmail() == null || newUser.getEmail().isEmpty()
                || newUser.getPassword() == null || newUser.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Alle Felder müssen ausgefüllt sein.");
        }

        try {
            validateAvailability(newUser.getUsername(), newUser.getEmail());
            userRepo.createUser(newUser);
            return true;
        } catch (IllegalArgumentException e) {
            throw e; // bewusst weiterreichen für Tests und UI
        } catch (Exception e) {
            throw new RemoteException("Fehler bei der Registrierung", e);
        }
    }

    private void validateAvailability(String username, String email) throws Exception {
        if (userRepo.userNameExists(username)) {
            throw new IllegalArgumentException("Der Benutzername ist bereits vergeben.");
        }

        if (userRepo.emailExists(email)) {
            throw new IllegalArgumentException("Die E-Mail-Adresse ist bereits vergeben.");
        }
    }


    public String getFirstName(String username) throws RemoteException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Benutzername darf nicht leer sein.");
        }
        try {
            User user = userRepo.getUserInfoByName(username);
            if (user != null) {
                return user.getFirstName();
            } else {
                throw new Exception("Benutzer nicht gefunden.");
            }
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Abrufen des Vornamens: " + e.getMessage(), e);
        }
    }

    public String getLastName(String username) throws RemoteException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Benutzername darf nicht leer sein.");
        }
        try {
            User user = userRepo.getUserInfoByName(username);
            if (user != null) {
                return user.getLastName();
            } else {
                throw new Exception("Benutzer nicht gefunden.");
            }
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Abrufen des Nachnamens: " + e.getMessage(), e);
        }
    }

    public String getEmail(String username) throws RemoteException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Benutzername darf nicht leer sein.");
        }
        try {
            User user = userRepo.getUserInfoByName(username);
            if (user != null) {
                return user.getEmail();
            } else {
                throw new Exception("Benutzer nicht gefunden.");
            }
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Abrufen der E-Mail: " + e.getMessage(), e);
        }
    }

    public String getFullName(String username) throws RemoteException {
        if (username == null || username.isEmpty()) {
            return "Unbekannt";
        }
        try {
            User user = userRepo.getUserInfoByName(username);
            if (user != null) {
                return user.getFirstName() + " " + user.getLastName();
            } else {
                return "Unbekannt";
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Abrufen des vollständigen Namens: " + e.getMessage());
            return "Unbekannt";
        }
    }

    public boolean isValidUserByMail(String email) throws RemoteException {
        if (!Tester.isValidEmail(email)) {
            return false; // kein harter Fehler – einfach ungültig
        }

        try {
            return userRepo.emailExists(email); // true oder false
        } catch (Exception e) {
            // Systemfehler wie DB-Verbindung o. ä.
            throw new RemoteException("Technischer Fehler bei der E-Mail-Überprüfung", e);
        }
    }

    public String getUserNameByEmail(String email) throws RemoteException {
        if (email == null || email.isEmpty()) {
            return "Unbekannt";
        }
        try {
            User user = userRepo.getUserInfoByMail(email);
            if (user != null) {
                return user.getUsername();
            } else {
                return "Unbekannt";
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Abrufen des Benutzernamens: " + e.getMessage());
            return "Unbekannt";
        }
    }
}
