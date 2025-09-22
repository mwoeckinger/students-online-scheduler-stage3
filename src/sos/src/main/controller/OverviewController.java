package controller;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Survey;
import services.SurveyService;
import services.UserService;
import util.Session;
import util.ThreadPool;
import util.ViewLoader;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Callable;


public class OverviewController implements ParentController{
    @FXML private StackPane rootPane;
    @FXML private BorderPane contentPane;
    @FXML private StackPane surveyContentPane;
    @FXML private VBox surveyContent;
    @FXML private VBox surveyList;
    @FXML private Button btnErstellen;
    @FXML private ToggleButton btnAll;
    @FXML private ToggleButton btnOwn;
    @FXML private ToggleButton btnOpen;
    @FXML private ToggleButton btnFinished;
    @FXML private TextField surveyIdField;
    @FXML private Label errorLabel;
    @FXML private ToggleButton btnMenu;
    @FXML private ToggleGroup categoryGroup;
    @FXML private  ToggleGroup sortGroup;
    @FXML private Button logoutButton;
    @FXML private Label usernameLabel;
    @FXML private VBox overviewSidebar;
    @FXML private HBox infoBox;
    @FXML private VBox loadingOverlay;

    private String selectedCategory = ""; // Standardmäßig offene Umfragen
    private Task<List<Survey>> currentCategoryTask;
    private String currentCategoryRequested;
    private ProgressIndicator progressIndicator; // Fortschrittsanzeige
    private final SurveyService surveyService;
    private final UserService userService;
    private boolean mobileView = false; // Flag für mobile Ansicht
    public OverviewController(SurveyService surveyService, UserService userService) {
        this.surveyService = surveyService; // SurveyService wird über Dependency Injection bereitgestellt
        this.userService = userService; // AuthenticationService wird über Dependency Injection bereitgestellt
    }

    @FXML
    public void initialize() {

        btnOwn.setToggleGroup(categoryGroup);
        btnAll.setToggleGroup(categoryGroup);
        btnOpen.setToggleGroup(categoryGroup);
        btnFinished.setToggleGroup(categoryGroup);
        btnOpen.setSelected(true);
        errorLabel.setVisible(false); // Fehlerlabel zunächst unsichtbar
        usernameLabel.setText(Session.getCurrentUser() != null ?
                Session.getCurrentUser().getFirstName() + " " + Session.getCurrentUser().getLastName(): "");
        // Initiale Umfragen laden

                contentPane.widthProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.doubleValue() < 600) {
                overviewSidebar.setVisible(false);
                overviewSidebar.setManaged(false);
                btnMenu.setVisible(true);
                btnMenu.setManaged(true);
                mobileView = true; // Mobile Ansicht aktiviert
            } else {
                overviewSidebar.setVisible(true);
                overviewSidebar.setManaged(true);
                btnMenu.setVisible(false);
                btnMenu.setManaged(false);
                mobileView = false; // Mobile Ansicht deaktiviert
            }
        });

                surveyContentPane.widthProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.doubleValue() < 540) {
                infoBox.setVisible(false);
                infoBox.setManaged(false);
            } else {
                infoBox.setVisible(true);
                infoBox.setManaged(true);
            }
                });
    }

    public void initView() {
        usernameLabel.setText(Session.getCurrentUser() != null ?
                Session.getCurrentUser().getFirstName() + " " + Session.getCurrentUser().getLastName(): "");
        reloadContent();
        showOpenSurveys(new ActionEvent()); // Standardmäßig offene Umfragen anzeigen
    }

    @FXML
    public void showOwnSurveys(ActionEvent event) {
        reloadContent();
        if (mobileView){ toggleSidebar();}
        if ("own".equals(currentCategoryRequested)) {
            btnOwn.setSelected(true);
            event.consume(); // Verhindert, dass der Button erneut ausgewählt wird
            return;
        }

        startCategoryTask("own", () ->
                surveyService.getOwnSurveys(Session.getCurrentUser().getUsername()));
    }

    @FXML
    public void showAllSurveys(ActionEvent event) {
        reloadContent();
        if (mobileView){ toggleSidebar();}
        if ("all".equals(currentCategoryRequested)) {
            btnAll.setSelected(true);
            event.consume(); // Verhindert, dass der Button erneut ausgewählt wird
            return;
        }
        startCategoryTask("all", () -> surveyService.getAllSurveys(Session.getCurrentUser().getUsername()));
    }

    @FXML
    public void showOpenSurveys(ActionEvent event) {
        reloadContent();
        if (mobileView){ toggleSidebar();}
        if ("open".equals(currentCategoryRequested)) {
            btnOpen.setSelected(true);
            event.consume(); // Verhindert, dass der Button erneut ausgewählt wird
            return;
        }
        startCategoryTask("open", () ->
                surveyService.getOpenSurveys(Session.getCurrentUser().getUsername()));
    }

    @FXML
    public void showFinishedSurveys(ActionEvent event) {
        reloadContent();
        if (mobileView){ toggleSidebar();}
        if ("finished".equals(currentCategoryRequested)) {
            btnFinished.setSelected(true);
            event.consume(); // Verhindert, dass der Button erneut ausgewählt wird
            return;
        }
        startCategoryTask("finished", () ->
                surveyService.getFinishedSurveys(Session.getCurrentUser().getUsername()));
    }

    private void showSurveys(List<Survey> surveys) {
        surveyList.getChildren().clear();
        for (Survey s : surveys) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/surveyItem_view.fxml"));
                Parent item = loader.load();
                SurveyItemController controller = loader.getController();
//                controller.setData(s);
                controller.setData(s, this::openSurveyDetail, this::handleEdit);
                surveyList.getChildren().add(item);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    public void openSurveyDetail(String surveyId) {
        SurveyDetailController controller = new SurveyDetailController(surveyId, surveyService, userService);
        ViewLoader.changeContent(surveyContentPane, "/view/surveyDetail_view.fxml", controller, this);
    }
    @FXML
    public void handleJoinSurvey()  {
        String id = surveyIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Fehler: Kein Umfrage-ID angegeben.");
            return;
        }
    Task<Void> joinSurveyTask = new Task<>() {
        @Override
        protected Void call() throws Exception {
            try {
                surveyService.joinSurveyById(id, Session.getCurrentUser().getUsername());
                return null; // Erfolgreich beigetreten
            } catch (Exception e) {
                throw new Exception("Fehler beim Beitreten zur Umfrage: " + e.getMessage(), e);
            }
        }
    };
        joinSurveyTask.setOnRunning(event -> {
            System.out.println("Beitreten zur Umfrage mit ID: " + id + " läuft...");
            showLoadingOverlay(true); // Lade-Overlay anzeigen
        });
        joinSurveyTask.setOnSucceeded(event -> {
            showLoadingOverlay(false); // Lade-Overlay ausblenden
            System.out.println("Erfolgreich der Umfrage beigetreten.");
            surveyContentPane.getChildren().clear();
            surveyContentPane.getChildren().addAll(surveyContent);
            currentCategoryRequested = "";
            switch (selectedCategory) {
                case "own" -> showOwnSurveys(new ActionEvent());
                case "open" -> showOpenSurveys(new ActionEvent());
                case "all" -> showAllSurveys(new ActionEvent());
                case "finished" -> showFinishedSurveys(new ActionEvent());
            }
            showInfo("Erfolgreich der Umfrage beigetreten.");
        });
        joinSurveyTask.setOnFailed(event -> {
            showLoadingOverlay(false); // Lade-Overlay ausblenden
            Throwable exception = joinSurveyTask.getException();
            showError("Fehler beim Beitreten zur Umfrage: " + exception.getMessage());
        });
        ThreadPool.run(joinSurveyTask); // Task im ThreadPool ausführen
    }

//    @FXML
//    private void sortByTitle() {
//        System.out.println("Sortieren nach Titel");
//        // TODO: Liste sortieren und reloaden
//    }
//
//    @FXML
//    private void sortByParticipation() {
//        System.out.println("Sortieren nach Abstimmungsrate");
//    }
//
//    @FXML
//    private void sortByEndDate() {
//        System.out.println("Sortieren nach Enddatum");
//    }
//
//    @FXML
//    private void sortByPreference() {
//        System.out.println("Sortieren nach aktueller Präferenz");
//    }

    @FXML
    private void handleCreateSurvey() {
        if (mobileView){ toggleSidebar();}
        CreateOrEditSurveyController createSurveyController = new CreateOrEditSurveyController(null, surveyService, userService);
        createSurveyController.setOpenSurveyDetailCallback(this::openSurveyDetail );
        ViewLoader.changeContent(surveyContentPane, "/view/createSurvey_view.fxml", createSurveyController, this);
    }

    private void handleEdit(String surveyId) {
        if (mobileView){ toggleSidebar();}
        CreateOrEditSurveyController createOrEditSurveyController = new CreateOrEditSurveyController(surveyId, surveyService, userService);
        createOrEditSurveyController.setOpenSurveyDetailCallback(this::openSurveyDetail );
        ViewLoader.changeContent(surveyContentPane, "/view/createSurvey_view.fxml", createOrEditSurveyController, this);
    }
    @FXML
    private void handleLogout() {
        System.out.println("Starte Logout-Prozess");
        Task<Void> logoutTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                Session.clear();
                return null;
            }
        };
        logoutTask.setOnRunning(event -> {
            System.out.println("Logout läuft...");
            showLoadingOverlay(true); // Lade-Overlay anzeigen
        });
        logoutTask.setOnSucceeded(event -> {
            showLoadingOverlay(false); // Lade-Overlay ausblenden
            try {
                usernameLabel.setText("");
                surveyContentPane.getChildren().clear();
                Stage loginStage = new Stage();
                loginStage.setMinHeight(400);
                loginStage.setMinWidth(300);
                loginStage.setMaxHeight(1000);
                loginStage.setMaxWidth(1000);
                loginStage.setOnCloseRequest(e -> {
                    ViewLoader.getPrimaryStage().close();
                });
                ViewLoader.openModal(ViewLoader.getPrimaryStage(), loginStage, "/view/login_view.fxml"
                        , "SOS - Login", new LoginController(userService));
                if (Session.getCurrentUser() != null) {
                    initView();
                } else {
                    ViewLoader.getPrimaryStage().close(); // Login abgebrochen → App schließen
                }
            } catch (IOException e) {
                showError("Fehler beim Laden der Login-Seite: " + e.getMessage());
            } catch (Exception e) {
                showError("Fehler beim Logout-Prozess: " + e.getMessage());

            }
        });
        logoutTask.setOnFailed(event -> {
            showLoadingOverlay(false); // Lade-Overlay ausblenden
            Throwable exception = logoutTask.getException();
            showError("Fehler beim Logout: " + exception.getMessage());
        });
        ThreadPool.run(logoutTask); // Task im ThreadPool ausführen

    }
    @Override
    public void reloadContent() {
        try {
            //surveyContent.maxWidth(200);

            surveyContentPane.getChildren().setAll( surveyContent);
        } catch (Exception e) {
            showError("Fehler beim Laden der Umfragen: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void showInfo(String message) {
        errorLabel.setStyle("-fx-text-fill: blue;");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
    private void startCategoryTask(String category, Callable<List<Survey>> loader) {
        if (currentCategoryTask != null){
        System.out.println("Starte Task für Kategorie: " + category + "isRunning:" + currentCategoryTask.isRunning());
            if(currentCategoryTask.isRunning()) {

            currentCategoryTask.cancel();
            }
        }
        currentCategoryRequested = category;

        Task<List<Survey>> task = new Task<>() {
            @Override
            protected List<Survey> call() throws Exception {
                if (isCancelled()) return List.of(); // Früher Abbruch
                return loader.call();
            }
        };

        currentCategoryTask = task;

        task.setOnRunning(e -> {
            System.out.println("Lade Umfragen für Kategorie: " + category);
            showLoadingOverlay(true);
        });
        task.setOnSucceeded(e -> {
            showLoadingOverlay(false);
            if (!task.isCancelled() && category.equals(currentCategoryRequested)) {
                selectedCategory = category;
                showSurveys(task.getValue());
            }
        });

        task.setOnFailed(e -> {
            showLoadingOverlay(false);
            if (!task.isCancelled() && category.equals(currentCategoryRequested)) {
                showError("Fehler beim Laden: " + task.getException().getMessage());
            }
        });

        ThreadPool.run(task);
    }

    @FXML
    public void toggleSidebar() {
        boolean isVisible = overviewSidebar.isVisible();
        overviewSidebar.setVisible(!isVisible);
        overviewSidebar.setManaged(!isVisible);

    }

    private void showLoadingOverlay(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
    }
}
