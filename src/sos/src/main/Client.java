

import controller.LoginController;
import controller.OverviewController;
import javafx.application.Application;
import javafx.stage.Stage;
import services.UserService;
import util.ServiceFactory;
import util.Session;
import util.ViewLoader;

public class Client extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {

        // Initialize services
        ServiceFactory.initCLient("rmi://127.0.0.1:1099"); // Use local mode with mocks
        System.out.println("Test-Login...");

        UserService userService = ServiceFactory.getUserService();
        OverviewController overviewController = new OverviewController(ServiceFactory.getSurveyService(), userService);

        primaryStage.setMinHeight(800);
        primaryStage.setMinWidth(380);
        primaryStage.setWidth(800);
        ViewLoader.load(primaryStage, "/view/overviewpage_view.fxml", "SOS – Übersicht", overviewController);
        ViewLoader.setPrimaryStage(primaryStage);

        LoginController loginCtrl = new LoginController(userService);
        Stage loginStage = new Stage();
        loginStage.setMinHeight(450);
        loginStage.setMinWidth(300);
        loginStage.setMaxHeight(1000);
        loginStage.setMaxWidth(1000);
        loginStage.setOnCloseRequest(event -> {
            // Prevent closing the login window if the user is not logged in
            primaryStage.close();

        });
        ViewLoader.openModal(primaryStage, loginStage,"/view/login_view.fxml", "SOS – Login",  loginCtrl);

        //if the user is logged in, initialize the overview controller
        if (Session.getCurrentUser() != null) {
            overviewController.initView();
        } else {
            primaryStage.close(); // login closed, close the app
        }
    }

    public static void main(String[] args) {
        launch();
    }
}