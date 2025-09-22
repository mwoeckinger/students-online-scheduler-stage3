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
import util.ThreadPool;
import util.ViewLoader;

import javax.swing.text.View;


public class RegisterController {
    public Button backButton;
    public Button registerButton;
    @FXML
    private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    private final UserService authService;
    @FXML private VBox loadingOverlay;

    public RegisterController(UserService authService) {
        this.authService = authService; // LoginController wird über Dependency Injection bereitgestellt
    }

    @FXML
    private void handleRegister() {
        // Eingaben lesen
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();

        // Validierung
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty()
                || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Bitte alle Felder ausfüllen.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwörter stimmen nicht überein.");
            return;
        }

        errorLabel.setVisible(false); // Vorherige Fehler ausblenden


        // Registrierung asynchron durchführen
        Task<Boolean> registerTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                return authService.register(new User(username, email, password, firstName, lastName));
            }
        };
        registerTask.setOnRunning(event -> {
            showLoadingOverlay(true); // Lade-Overlay anzeigen
        });
        registerTask.setOnSucceeded(event -> {
            showLoadingOverlay(false); // Lade-Overlay ausblenden
            // Nach erfolgreicher Registrierung zur Login-Seite zurückkehren
            try {
                LoginController loginCtrl = new LoginController(authService);
                ViewLoader.changeRoot(registerButton.getScene(), "/view/login_view.fxml", loginCtrl);
            } catch (Exception e) {
                showError("Fehler beim Laden des Login-Fensters.");
                e.printStackTrace();
            }
        });

        registerTask.setOnFailed(event -> {
            showLoadingOverlay(false); // Lade-Overlay ausblenden
            Throwable ex = registerTask.getException();
            showError("Registrierung fehlgeschlagen: " + ex.getMessage());
            ex.printStackTrace();
        });

        ThreadPool.run(registerTask); // Task im ThreadPool ausführen
    }
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    @FXML
    private void handleBack() throws Exception {
        LoginController loginCtrl = new LoginController(authService);
        showLoadingOverlay(true);
        ViewLoader.changeRoot(backButton.getScene(),"/view/login_view.fxml", loginCtrl);
    }

    private void showLoadingOverlay(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
    }
}

