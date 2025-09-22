package controller;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import model.DateOption;
import model.Membership;
import model.Participation;
import model.Survey;
import services.SurveyService;
import services.UserService;
import util.Session;
import util.ThreadPool;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SurveyDetailController implements EmbeddedController {

    @FXML private Label titleLabel;
    @FXML private TextArea descriptionArea;
    @FXML private ListView<HBox> participantsListView;
    @FXML private VBox dateOptionList;
    @FXML private Label errorLabel;
    @FXML private Label creatorLabel;
    @FXML private VBox loadingOverlay;
    @FXML private Label endDateLabel;
    @FXML private Button saveButton;

    private final ToggleGroup preferenceGroup = new ToggleGroup();
    private final List<CheckBox> checkBoxes = new ArrayList<>();
    private final List<DateOption> options = new ArrayList<>();
    private final List<RadioButton> radioButtons = new ArrayList<>();

    private final SurveyService surveyService;
    private final UserService userService;
    private ParentController parentController;

    private final String surveyId;
    private Survey survey;
    private int tasksRunning = 0;

    public SurveyDetailController(String surveyId, SurveyService surveyService, UserService authService) {
        this.surveyId = surveyId;
        this.surveyService = surveyService;
        this.userService = authService;
    }

    @FXML
    private void initialize() {
        loadSurveyDetailsAsync();
    }

    private void loadSurveyDetailsAsync() {
        Task<Survey> loadSurveyTask = new Task<>() {
            @Override
            protected Survey call() throws Exception {
                return surveyService.getSurveyById(surveyId);
            }
        };
        loadSurveyTask.setOnRunning(e -> {
            tasksRunning++;
            showLoadingOverlay(true);
        });
        loadSurveyTask.setOnSucceeded(e -> {
            tasksRunning--;
            this.survey = loadSurveyTask.getValue();
            titleLabel.setText(survey.getTitle());

            if (survey.getStatus() != Survey.SurveyStatus.OPEN) {
                endDateLabel.setText("ABGESCHLOSSEN");
            } else {
                endDateLabel.setText("Enddatum: " +
                        survey.getClosingDateTime().format(
                                java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                        ));
            }
            descriptionArea.setText(survey.getDescription());



            loadCreatorNameAsync(survey.getOwnerUsername());
            loadParticipantsAsync(survey);
            loadDateOptionsTableAsync(survey);
        });

        loadSurveyTask.setOnFailed(e ->{
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
            showError("Fehler beim Laden der Umfrage: " + loadSurveyTask.getException().getMessage());
        } );
        ThreadPool.run(loadSurveyTask);
    }

    private void loadCreatorNameAsync(String username) {
        Task<String> nameTask = new Task<>() {
            @Override
            protected String call() throws Exception {
                return userService.getFirstName(username) + " " + userService.getLastName(username);
            }
        };
        nameTask.setOnRunning(e -> {
            tasksRunning++;
            showLoadingOverlay(true);
        });
        nameTask.setOnSucceeded(e -> {
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
            creatorLabel.setText(nameTask.getValue());
        });
        nameTask.setOnFailed(e -> {
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
            showError("Fehler beim Laden des Erstellers: " + nameTask.getException().getMessage());
        });
        ThreadPool.run(nameTask);
    }

    private void loadParticipantsAsync(Survey survey) {
        Task<List<HBox>> loadTask = new Task<>() {
            @Override
            protected List<HBox> call() throws Exception {
                List<HBox> items = new ArrayList<>();
                for (Membership m : survey.getParticipants()) {
                    if (surveyService.isSurveyOwner(m.getUsername(), survey)) continue;
                    String name = userService.getFullName(m.getUsername());

                    Label nameLabel = new Label(name);

                    Label votedLabel = new Label("Abgestimmt: " +
                            (survey.getVotes() != null && survey.getVotes().stream().anyMatch(v -> v.getUsername().equals(m.getUsername())) ? "✅" : "❌"));

                    HBox box = new HBox(0, nameLabel);
                    box.alignmentProperty().set(Pos.CENTER_LEFT);
                    box.setPadding(new Insets(1));
                    HBox.setHgrow(nameLabel, Priority.ALWAYS);
                    HBox votedBox = new HBox(votedLabel);
                    votedBox.setAlignment(Pos.CENTER_RIGHT);
                    HBox spacer = new HBox();
                    spacer.setPrefWidth(10);
                    spacer.setMaxWidth(Double.MAX_VALUE);
                    HBox.setHgrow(spacer, Priority.ALWAYS);
                    HBox hbox = new HBox(box, spacer, votedBox);
                    items.add(hbox);
                }
                return items;
            }
        };
        loadTask.setOnRunning(e -> {
            tasksRunning++;
            showLoadingOverlay(true);
        });
        loadTask.setOnSucceeded(e -> {
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
                    participantsListView.getItems().addAll(loadTask.getValue());
                });
        loadTask.setOnFailed(e -> {
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
                    showError("Fehler beim Laden der Teilnehmer: " + loadTask.getException().getMessage());
                });
        ThreadPool.run(loadTask);
    }

    private void loadDateOptionsTableAsync(Survey survey) {
        Task<GridPane> tableTask = new Task<>() {
            @Override
            protected GridPane call() throws Exception {
                GridPane table = new GridPane();
                table.setHgap(10);
                table.setVgap(5);
                table.setPadding(new Insets(5));

                table.add(new Label(""), 0, 0);
                table.add(new Label(""), 1, 0);
                table.add(new Label("Terminoption"), 2, 0);
                table.add(new Label("Stimmen"), 3, 0);

                List<Participation> votes = survey.getVotes();
                Participation myVote = votes != null ? votes.stream()
                        .filter(p -> p.getUsername().equals(Session.getCurrentUser().getUsername()))
                        .findFirst().orElse(null) : null;

                int rowIndex = 1;
                for (DateOption opt : survey.getDateOptions()) {
                    CheckBox cb = new CheckBox();
                    RadioButton rb = new RadioButton();
                    rb.setToggleGroup(preferenceGroup);
                    table.add(cb, 0, rowIndex);
                    table.add(rb, 1, rowIndex);

                    if (survey.isSurveyOwner(Session.getCurrentUser().getUsername())) {
                        cb.setDisable(true); // Umfragebesitzer kann nicht auswählen
                        rb.setDisable(true);
                    } else {
                        if (myVote != null) {
                            if (myVote.hasSelected(opt)) {
                                cb.setSelected(true);
                            }
                            if (myVote.prefers(opt)) {
                                rb.setSelected(true);
                            }
                        }
                    }


                    Label dateLabel = new Label(opt.toString());
                    String voteLabel = survey.getRelativeVotes(opt) + "% (" +
                            survey.getVotesForOption(opt).size() + " von " +
                            (votes != null ? votes.size() : 0) + " Stimmen)";
                    Label votePercent = new Label(voteLabel);

                    table.add(dateLabel, 2, rowIndex);
                    table.add(votePercent, 3, rowIndex);

                    checkBoxes.add(cb);
                    radioButtons.add(rb);
                    options.add(opt);

                    rowIndex++;
                }

                return table;
            }
        };
        tableTask.setOnRunning(e -> {
            tasksRunning++;
            showLoadingOverlay(true);
        });
        tableTask.setOnSucceeded(e -> {
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
            dateOptionList.getChildren().add(tableTask.getValue());
                if (survey.getStatus() != Survey.SurveyStatus.OPEN) {
                // Wenn die Umfrage nicht offen ist, deaktivieren wir die Auswahlmöglichkeiten
                for (CheckBox cb : checkBoxes) {
                    cb.setDisable(true);
                }
                for (RadioButton rb : radioButtons) {
                    rb.setDisable(true);
                }
                dateOptionList.setDisable(true);
                saveButton.setDisable(true);
            }
        });
        tableTask.setOnFailed(e -> {
            tasksRunning--;
            showLoadingOverlay(tasksRunning > 0);
            showError("Fehler beim Laden der Terminoptionen: " + tableTask.getException().getMessage());
        });
        ThreadPool.run(tableTask);
    }

    @Override
    public void setParentController(ParentController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void handleBack() {
        if (parentController != null) {
            parentController.reloadContent();
        }
    }

    @FXML
    private void handleSaveParticipation() {
        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (!Session.isAuthenticated()) {
                    throw new Exception("Bitte melden Sie sich an, um abzustimmen.");
                }

                List<DateOption> selectedOptions = getSelectedOptions();
                DateOption preferred = getPreferredOption();

                if (selectedOptions.isEmpty()) {
                    throw new Exception("Bitte wählen Sie mindestens eine Option aus.");
                }

                Participation participation = new Participation(
                        Session.getCurrentUser().getUsername(),
                        selectedOptions,
                        preferred,
                        LocalDateTime.now()
                );

                surveyService.setParticipation(surveyId, participation);
                return null;
            }
        };
        saveTask.setOnRunning(e -> {
            showLoadingOverlay(true);
            errorLabel.setVisible(false);
        });
        saveTask.setOnSucceeded(e -> {
            showLoadingOverlay(false);
            if (parentController != null) {
                parentController.reloadContent();
            }
        });
        saveTask.setOnFailed(e -> {
            showLoadingOverlay(false);
            showError("Fehler beim Speichern der Teilnahme: " + saveTask.getException().getMessage());
        });
        ThreadPool.run(saveTask);
    }

    private List<DateOption> getSelectedOptions() {
        List<DateOption> selected = new ArrayList<>();
        for (int i = 0; i < checkBoxes.size(); i++) {
            if (checkBoxes.get(i).isSelected()) {
                selected.add(options.get(i));
            }
        }
        return selected;
    }

    private DateOption getPreferredOption() {
        Toggle selectedToggle = preferenceGroup.getSelectedToggle();
        if (selectedToggle == null) return null;

        for (int i = 0; i < radioButtons.size(); i++) {
            if (radioButtons.get(i) == selectedToggle) {
                return options.get(i);
            }
        }
        return null;
    }

    private void showError(String message) {
        System.out.println("Error: " + message);
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void showLoadingOverlay(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
    }
}