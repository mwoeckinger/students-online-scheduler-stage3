package util;


import controller.EmbeddedController;
import controller.ParentController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
//pane
import javafx.scene.layout.Pane;

import java.io.IOException;

public class ViewLoader {

    private static Stage primaryStage;

    public static <T> void load(Stage stage, String fxmlPath, String title, T controller) throws Exception {
        FXMLLoader loader = new FXMLLoader(ViewLoader.class.getResource(fxmlPath));
        if (controller != null) {
            loader.setController(controller);
        }
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
        stage.widthProperty().addListener((observable, oldValue, newValue) ->
                System.out.println("Stage width changed from " + oldValue + " to " + newValue));
    }

    public static <T> void openModal(Stage owner, Stage stage, String fxmlPath, String title, T controller) throws Exception {
        FXMLLoader loader = new FXMLLoader(ViewLoader.class.getResource(fxmlPath));
        if (controller != null) {
            loader.setController(controller);
        }
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.showAndWait();
    }

    public static void changeRoot(Scene scene, String fxmlPath, Object controller) {
        try {
            FXMLLoader loader = new FXMLLoader(ViewLoader.class.getResource(fxmlPath));
            if (controller != null) {
                loader.setController(controller);
            }
            Parent newRoot = loader.load();
            scene.setRoot(newRoot);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void changeContent(Pane pane, String fxmlPath, Object controller, ParentController parentController) {
        try {
            FXMLLoader loader = new FXMLLoader(ViewLoader.class.getResource(fxmlPath));
            if (controller != null) {
                loader.setController(controller);
                if (controller instanceof EmbeddedController) {
                    ((EmbeddedController) controller).setParentController(parentController);
                }
            }
            Parent newContent = loader.load();
            pane.getChildren().setAll(newContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void setPrimaryStage(Stage primaryStage) {
        if (primaryStage != null) {
            ViewLoader.primaryStage = primaryStage;
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }
}