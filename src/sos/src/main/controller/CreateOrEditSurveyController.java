package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.DateOption;
import model.Membership;
import model.Survey;
import services.SurveyService;
import services.UserService;
import util.Session;
import util.Tester;
import util.ThreadPool;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CreateOrEditSurveyController implements EmbeddedController {

    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField participantEmailField;
    @FXML private ListView<String> participantListView;
    @FXML private DatePicker datePicker;
    @FXML private TextField startTimeField;
    @FXML private TextField endTimeField;
    @FXML private CheckBox allDayCheckBox;
    @FXML private ListView<DateOption> dateOptionListView;
    @FXML private Label idLabel;
    @FXML private TextField locationField;
    @FXML private ChoiceBox<String> statusChoiceBox;
    @FXML private VBox loadingOverlay;
    @FXML private Label viewTitle;
    @FXML private Button createSurveyButton;
    @FXML private Button deleteSurveyButton;


    private final ObservableList<String> participants = FXCollections.observableArrayList();
    private final ObservableList<DateOption> dateOptions = FXCollections.observableArrayList();
    private final ObservableList<String> dateOptionDisplayList = FXCollections.observableArrayList();

    private final SurveyService surveyService;
    private final UserService userService;
    private ParentController parentController;
    private final String surveyId;
    private Survey survey;

    @FunctionalInterface
    public interface SurveyCallback {
        void open(String surveyId);
    }

    private SurveyCallback openSurveyDetailCallback;

    public CreateOrEditSurveyController(String surveyId, SurveyService surveyService, UserService userService) {
        this.surveyService = surveyService;
        this.userService = userService;
        this.surveyId = surveyId;
    }

    public void setOpenSurveyDetailCallback(SurveyCallback openSurveyDetailCallback) {
        this.openSurveyDetailCallback = openSurveyDetailCallback;
    }

    @FXML
    private void initialize() {
        statusChoiceBox.setValue("offen");
        participantListView.setItems(participants);
        dateOptionListView.setItems(dateOptions);

        dateOptionListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(DateOption item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });

        if (surveyId == null) {
            idLabel.setText(generateSurveyId());
            return;
        }
        deleteSurveyButton.setVisible(true);
        deleteSurveyButton.setManaged(true);
        viewTitle.setText("Umfrage bearbeiten");
        createSurveyButton.setText("Speichern");

        Task<Survey> loadSurveyTask = new Task<>() {
            @Override
            protected Survey call() throws Exception {
                return surveyService.getSurveyById(surveyId);
            }
        };
        loadSurveyTask.setOnRunning(event -> {
            showLoadingOverlay(true);
        });
        loadSurveyTask.setOnSucceeded(event -> {
            survey = loadSurveyTask.getValue();
            idLabel.setText(surveyId);
            titleField.setText(survey.getTitle());
            descriptionArea.setText(survey.getDescription());
            locationField.setText(survey.getLocation());
            dateOptions.setAll(survey.getDateOptions());

            Task<Void> loadEmailsTask = getEmailsTask();
            ThreadPool.run(loadEmailsTask);

            statusChoiceBox.setValue(survey.getStatus().toString().equals("OPEN") ? "offen" : "geschlossen");
        });

        loadSurveyTask.setOnFailed(event -> {
            showLoadingOverlay(false);
            showError("Fehler beim Laden der Umfrage: " + loadSurveyTask.getException().getMessage());
        });

        ThreadPool.run(loadSurveyTask);
    }

    private Task<Void> getEmailsTask() {
        Task<Void> loadEmailsTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                for (Membership participant : survey.getParticipants()) {
                    if (!survey.isSurveyOwner(participant.getUsername())) {
                        String email = userService.getEmail(participant.getUsername());
                        javafx.application.Platform.runLater(() -> participants.add(email));
                    }
                }
                return null;
            }
        };
        loadEmailsTask.setOnRunning(e -> showLoadingOverlay(true));
        loadEmailsTask.setOnSucceeded(e -> {
            showLoadingOverlay(false);
            participantListView.setItems(participants);
        });
        loadEmailsTask.setOnFailed(e -> {
            showLoadingOverlay(false);
            showError("Fehler beim Laden der Teilnehmer: " + loadEmailsTask.getException().getMessage());
        });
        return loadEmailsTask;
    }

    @FXML
    private void handleAddParticipant() {
        String email = participantEmailField.getText().trim();

        if (email.isEmpty() || !Tester.isValidEmail(email)) {
            showError("Ungültige E-Mail Adresse.");
            return;
        }
        if (email.equals(Session.getCurrentUser().getEmail())) {
            showError("Eigene Adresse nicht erlaubt.");
            return;
        }

        Task<Boolean> checkUserTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                return userService.isValidUserByMail(email);
            }
        };
        checkUserTask.setOnRunning(e -> showLoadingOverlay(true));
        checkUserTask.setOnSucceeded(e -> {
            showLoadingOverlay(false);
            if (checkUserTask.getValue()) {
                if (!participants.contains(email)) {
                    participants.add(email);
                    participantEmailField.clear();
                }
            } else {
                showError("Benutzer existiert nicht!");
            }
        });

        checkUserTask.setOnFailed(e -> {
            showLoadingOverlay(false);
            showError("Fehler beim Überprüfen des Benutzers: " + checkUserTask.getException().getMessage());
        });
        ThreadPool.run(checkUserTask);
    }

    @FXML
    private void handleRemoveParticipant() {
        String selected = participantListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            participants.remove(selected);
        } else {
            showAlert("Bitte einen Teilnehmer auswählen, um ihn zu entfernen.");
        }
    }

    @FXML
    private void handleDateOnly() {
        startTimeField.setDisable(allDayCheckBox.isSelected());
        endTimeField.setDisable(allDayCheckBox.isSelected());
    }

    @FXML
    private void handleAddDateOption() {
        LocalDate date = datePicker.getValue();
        boolean isAllDay = allDayCheckBox.isSelected();

        if (date == null) {
            showAlert("Bitte ein Datum auswählen.");
            return;
        }

        DateOption option;
        try {
            if (isAllDay) {
                option = new DateOption(date);
            } else if (endTimeField.getText().trim().isEmpty()) {
                LocalTime time = LocalTime.parse(startTimeField.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
                option = new DateOption(date, time);
            } else {
                LocalTime startTime = LocalTime.parse(startTimeField.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
                LocalTime endTime = LocalTime.parse(endTimeField.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
                option = new DateOption(date, startTime, endTime);
            }
        } catch (Exception e) {
            showAlert("Ungültige Uhrzeit. Bitte im Format HH:mm angeben.");
            return;
        }

        if (!dateOptions.contains(option)) {
            dateOptions.add(option);
            dateOptionDisplayList.add(option.toString());
        }
    }

    @FXML
    private void handleRemoveDateOption() {
        DateOption selected = dateOptionListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            dateOptions.remove(selected);
        }
    }

    @FXML
    private void handleCreateSurvey() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();
        if (title.isEmpty() || participants.isEmpty() || dateOptions.isEmpty()) {
            showAlert("Bitte füllen Sie alle Pflichtfelder aus.");
            return;
        }

        Task<Survey> createSurveyTask = new Task<>() {
            @Override
            protected Survey call() throws Exception {
                List<String> participantsUsernames = new ArrayList<>();
                for (String email : participants) {
                    participantsUsernames.add(userService.getUserNameByEmail(email));
                }

                Survey newSurvey = new Survey(
                        idLabel.getText(),
                        Session.getCurrentUser().getUsername(),
                        title,
                        description,
                        location,
                        new ArrayList<>(dateOptions),
                        participantsUsernames,
                        LocalDateTime.now().plusDays(7)
                );
                newSurvey.setStatus(statusChoiceBox.getValue().equals("offen") ? Survey.SurveyStatus.OPEN : Survey.SurveyStatus.CLOSED_BY_CREATOR);

                if (surveyId != null) {
                    surveyService.updateSurvey(newSurvey);
                } else {
                    surveyService.createSurvey(newSurvey);
                }

                return newSurvey;
            }
        };
        createSurveyTask.setOnRunning(e -> showLoadingOverlay(true));
        createSurveyTask.setOnSucceeded(e -> {
            showLoadingOverlay(false);
            openSurveyDetailCallback.open(createSurveyTask.getValue().getSurveyId());
        });
        createSurveyTask.setOnFailed(e -> {
            showLoadingOverlay(false);
            showError("Fehler beim Erstellen der Umfrage: " + createSurveyTask.getException().getMessage());
        });

        ThreadPool.run(createSurveyTask);
    }

    @FXML
    private void handleCheckDate() {
        ChronoLocalDate date = datePicker.getValue();
        if (date != null && date.isBefore(ChronoLocalDate.from(LocalDateTime.now()))) {
            showError("Datum muss in der Zukunft liegen!");
            datePicker.setValue(null);
        }
    }

    @FXML
    private void handleBack() {
        if (parentController != null) {
            parentController.reloadContent();
        } else {
            System.err.println("Parent controller is not of type ParentController");
        }
    }
    @FXML
    private void handleDeleteSurvey() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Umfrage löschen");
        confirm.setHeaderText("Möchten Sie diese Umfrage wirklich löschen?");
        confirm.setContentText("Diese Aktion kann nicht rückgängig gemacht werden.");

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                Task<Void> deleteTask = new Task<>() {
                    @Override
                    protected Void call() throws Exception {
                        surveyService.deleteSurvey(surveyId);
                        return null;
                    }
                };
                deleteTask.setOnSucceeded(e -> {
                    if (parentController != null) {
                        parentController.reloadContent();
                    }
                });
                deleteTask.setOnFailed(e -> showError("Fehler beim Löschen: " + deleteTask.getException().getMessage()));
                ThreadPool.run(deleteTask);
            }
        });
    }
    public void setParentController(ParentController parentController) {
        this.parentController = parentController;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Hinweis");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String generateSurveyId() {
        return "s" + System.currentTimeMillis();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showLoadingOverlay(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
    }
}