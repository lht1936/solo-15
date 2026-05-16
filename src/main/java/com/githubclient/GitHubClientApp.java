package com.githubclient;

import com.githubclient.controller.MainController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;

public class GitHubClientApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        System.out.println("Starting GitHub Client GUI...");
        
        try {
            URL fxmlUrl = getClass().getResource("/fxml/main.fxml");
            System.out.println("FXML URL: " + fxmlUrl);
            
            if (fxmlUrl == null) {
                showError(primaryStage, "Cannot load FXML file: /fxml/main.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("FXML loaded successfully");

            MainController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            
            URL cssUrl = getClass().getResource("/styles/style.css");
            System.out.println("CSS URL: " + cssUrl);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setTitle("GitHub Client");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            
            primaryStage.centerOnScreen();
            primaryStage.toFront();
            
            System.out.println("Showing main window...");
            primaryStage.show();
            
            Platform.runLater(() -> {
                primaryStage.requestFocus();
                System.out.println("Window should be visible now");
            });

        } catch (Exception e) {
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
            showError(primaryStage, "Failed to start application: " + e.getMessage());
        }
    }

    private void showError(Stage stage, String message) {
        try {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Application Startup Failed");
            alert.setContentText(message);
            alert.showAndWait();
        } catch (Exception e) {
            VBox root = new VBox(10);
            root.getChildren().add(new Label("Error: " + message));
            Scene scene = new Scene(root, 400, 200);
            stage.setScene(scene);
            stage.setTitle("Error");
            stage.show();
        }
    }

    public static void main(String[] args) {
        System.out.println("JavaFX Application starting...");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        
        launch(args);
    }
}
