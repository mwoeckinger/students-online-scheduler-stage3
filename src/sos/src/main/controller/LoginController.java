package controller;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.User;
import services.UserService;
import services.UserService;
import util.Session;
import util.ThreadPool;
import util.ViewLoader;



public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private VBox loginBox;
    @FXML private VBox loadingOverlay;

    private final UserService authService;

    public LoginController(UserService authService) {
        this.authService = authService;// AuthService wird über Dependency Injection bereitgestellt
    }

    @FXML
    private void initialize() {

    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        loginButton.setDisable(true); // Button deaktivieren, um Mehrfachklicks zu verhindern
        usernameField.setDisable(true); // Eingabefelder deaktivieren
        passwordField.setDisable(true);
        //Task für den Login-Prozess
        Task<User> loginTask = new Task<>() {
            @Override
            protected User call() throws Exception {
                System.out.println("Client Login-Versuch für Benutzer: " + username);
                User user = null;
                try {
                    user = authService.login(username, password);
                } catch (Exception e) {
                    System.err.println("Login fehlgeschlagen: " + e.getMessage());
                    throw new RuntimeException("Login fehlgeschlagen: " + e.getMessage());
                }
                if (user == null) {
                    System.out.println("Login fehlgeschlagen: Benutzer nicht gefunden oder ungültige Anmeldedaten.");
                } else {
                    System.out.println("Login erfolgreich für Benutzer: " + user.getUsername());
                }

            return user; // Rückgabe des Benutzers, der sich angemeldet hat
            }
        };
        loginTask.setOnRunning(event -> {
            showLoadingOverlay(true);
        });
        loginTask.setOnSucceeded(event -> {
            showLoadingOverlay(false);
            var result = loginTask.getValue();
            handleLoginResult(result);
            loginButton.setDisable(false);
            usernameField.setDisable(false);
            passwordField.setDisable(false);
        });
        loginTask.setOnFailed(event -> {
            showLoadingOverlay(false);
            errorLabel.setText("Fehler beim Login-Versuch" + loginTask.getException().getMessage());
            errorLabel.setVisible(true);
            loginButton.setDisable(false);
            usernameField.setDisable(false);
            passwordField.setDisable(false);
        });

        ThreadPool.run(loginTask); // Task im ThreadPool ausführen
    }

    private void handleLoginResult(User user) {
        if (user != null) {
            errorLabel.setVisible(false);
            Session.setCurrentUser(user); // Aktuellen Benutzer in der Session speichern
            System.out.println("Login erfolgreich – Weiterleitung zur Übersicht...");
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.close();
        } else {
            System.out.println(loginBox.getHeight());
            errorLabel.setText("Fehler beim Login.");
            errorLabel.setVisible(true);
        }
    }


    @FXML
    private void openRegisterView() {
        ViewLoader.changeRoot(loginBox.getScene(), "/view/register_view.fxml",
                new RegisterController(authService));
    }

    private void showLoadingOverlay(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
    }
}