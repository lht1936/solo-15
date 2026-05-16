package com.githubclient;

import com.githubclient.model.GitProject;
import com.githubclient.model.GitUser;
import com.githubclient.service.GitHubAuthService;
import com.githubclient.service.GitService;
import com.githubclient.service.ProjectManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;
import java.util.Set;

public class GitHubClientCode extends Application {

    private GitService gitService;
    private ProjectManager projectManager;
    private GitHubAuthService authService;

    private Label userStatusLabel;
    private ComboBox<GitProject> projectComboBox;
    private ListView<String> branchListView;
    private TextArea commitMessageTextArea;
    private ListView<String> changedFilesListView;
    private ListView<String> commitHistoryListView;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        System.out.println("Starting GitHub Client (Pure Code Version)...");
        
        this.primaryStage = stage;
        gitService = new GitService();
        projectManager = new ProjectManager();
        authService = new GitHubAuthService();

        BorderPane root = new BorderPane();
        root.setTop(createHeader());
        root.setCenter(createMainContent());

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

        stage.setTitle("GitHub Client");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.centerOnScreen();
        
        System.out.println("Showing window...");
        stage.show();
        stage.toFront();
        stage.requestFocus();
        
        System.out.println("Application started successfully!");
        
        loadSavedProjects();
        updateUIForUserStatus();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #24292e;");

        HBox content = new HBox(15);
        content.setAlignment(Pos.CENTER_LEFT);

        Label tokenLabel = new Label("GitHub Token:");
        tokenLabel.setStyle("-fx-text-fill: white;");

        TextField tokenField = new TextField();
        tokenField.setPromptText("ghp_xxxxxxxxxxxx");
        tokenField.setPrefWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #2ea44f; -fx-text-fill: white; " +
                           "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 16;");
        
        userStatusLabel = new Label("Not logged in");
        userStatusLabel.setStyle("-fx-text-fill: #959da5; -fx-font-style: italic;");

        loginButton.setOnAction(e -> handleLogin(tokenField, loginButton));

        content.getChildren().addAll(tokenLabel, tokenField, loginButton, userStatusLabel);
        header.getChildren().add(content);

        return header;
    }

    private VBox createMainContent() {
        VBox mainContent = new VBox(15);
        mainContent.setPadding(new Insets(10, 20, 20, 20));

        HBox projectBar = new HBox(15);
        projectBar.setAlignment(Pos.CENTER_LEFT);

        Label projectLabel = new Label("Project:");
        projectLabel.setStyle("-fx-font-weight: bold;");

        projectComboBox = new ComboBox<>();
        projectComboBox.setPrefWidth(250);

        Button addProjectBtn = new Button("Add Project");
        addProjectBtn.setStyle("-fx-background-color: #fafbfc; -fx-font-weight: bold; " +
                              "-fx-background-radius: 6; -fx-border-color: #d1d5da; -fx-border-radius: 6;");
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #fafbfc; -fx-font-weight: bold; " +
                           "-fx-background-radius: 6; -fx-border-color: #d1d5da; -fx-border-radius: 6;");

        addProjectBtn.setOnAction(e -> handleAddProject());
        refreshBtn.setOnAction(e -> handleRefresh());

        projectComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                projectManager.setActiveProject(newVal);
                gitService.setCurrentProject(newVal);
                loadProjectData(newVal);
            }
        });

        projectBar.getChildren().addAll(projectLabel, projectComboBox, addProjectBtn, refreshBtn);
        mainContent.getChildren().add(projectBar);

        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.33, 0.66);

        splitPane.getItems().addAll(
            createBranchesPanel(),
            createCommitPanel(),
            createHistoryPanel()
        );

        mainContent.getChildren().add(splitPane);

        return mainContent;
    }

    private VBox createBranchesPanel() {
        VBox panel = new VBox(10);
        
        Label title = new Label("Branches");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        branchListView = new ListView<>();
        VBox.setVgrow(branchListView, Priority.ALWAYS);

        Button checkoutBtn = new Button("Checkout Branch");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setStyle("-fx-background-color: #2ea44f; -fx-text-fill: white; " +
                            "-fx-font-weight: bold; -fx-background-radius: 6;");
        checkoutBtn.setOnAction(e -> handleCheckoutBranch());

        panel.getChildren().addAll(title, branchListView, checkoutBtn);
        return panel;
    }

    private VBox createCommitPanel() {
        VBox panel = new VBox(10);
        
        Label filesTitle = new Label("Changed Files");
        filesTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        changedFilesListView = new ListView<>();
        VBox.setVgrow(changedFilesListView, Priority.ALWAYS);

        Label msgLabel = new Label("Commit Message:");
        msgLabel.setStyle("-fx-font-weight: bold;");

        commitMessageTextArea = new TextArea();
        commitMessageTextArea.setPrefRowCount(3);
        commitMessageTextArea.setPromptText("Enter commit message...");

        HBox buttons = new HBox(10);
        
        Button commitBtn = new Button("Commit");
        commitBtn.setMaxWidth(Double.MAX_VALUE);
        commitBtn.setStyle("-fx-background-color: #2ea44f; -fx-text-fill: white; " +
                          "-fx-font-weight: bold; -fx-background-radius: 6;");
        HBox.setHgrow(commitBtn, Priority.ALWAYS);
        commitBtn.setOnAction(e -> handleCommit());

        Button pushBtn = new Button("Push");
        pushBtn.setMaxWidth(Double.MAX_VALUE);
        pushBtn.setStyle("-fx-background-color: #0366d6; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-background-radius: 6;");
        HBox.setHgrow(pushBtn, Priority.ALWAYS);
        pushBtn.setOnAction(e -> handlePush());

        Button pullBtn = new Button("Pull");
        pullBtn.setMaxWidth(Double.MAX_VALUE);
        pullBtn.setStyle("-fx-background-color: #fafbfc; -fx-font-weight: bold; " +
                        "-fx-background-radius: 6; -fx-border-color: #d1d5da; -fx-border-radius: 6;");
        HBox.setHgrow(pullBtn, Priority.ALWAYS);
        pullBtn.setOnAction(e -> handlePull());

        buttons.getChildren().addAll(commitBtn, pushBtn, pullBtn);

        panel.getChildren().addAll(filesTitle, changedFilesListView, msgLabel, commitMessageTextArea, buttons);
        return panel;
    }

    private VBox createHistoryPanel() {
        VBox panel = new VBox(10);
        
        Label title = new Label("Recent Commits");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        commitHistoryListView = new ListView<>();
        VBox.setVgrow(commitHistoryListView, Priority.ALWAYS);

        panel.getChildren().addAll(title, commitHistoryListView);
        return panel;
    }

    private void handleLogin(TextField tokenField, Button loginButton) {
        if (gitService.getCurrentUser() != null) {
            gitService.setUser(null);
            tokenField.clear();
            loginButton.setText("Login");
            updateUIForUserStatus();
            return;
        }

        String token = tokenField.getText().trim();
        if (token.isEmpty()) {
            showAlert("Error", "Please enter a GitHub personal access token");
            return;
        }

        new Thread(() -> {
            try {
                GitUser user = authService.authenticate(token);
                Platform.runLater(() -> {
                    gitService.setUser(user);
                    loginButton.setText("Logout");
                    updateUIForUserStatus();
                    showAlert("Success", "Successfully logged in as: " + user.getUsername());
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Authentication failed: " + e.getMessage()));
            }
        }).start();
    }

    private void updateUIForUserStatus() {
        GitUser user = gitService.getCurrentUser();
        if (user != null) {
            userStatusLabel.setText("Logged in as: " + user.getUsername());
        } else {
            userStatusLabel.setText("Not logged in");
        }
    }

    private void loadSavedProjects() {
        List<GitProject> projects = projectManager.getProjects();
        projectComboBox.setItems(FXCollections.observableArrayList(projects));
    }

    private void handleAddProject() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Git Repository");
        File selectedDir = directoryChooser.showDialog(primaryStage);

        if (selectedDir != null) {
            try {
                GitProject project = gitService.loadProjectFromPath(selectedDir.getAbsolutePath());
                projectManager.addProject(project);
                loadSavedProjects();
                projectComboBox.getSelectionModel().select(project);
                showAlert("Success", "Project added: " + project.getName());
            } catch (Exception e) {
                showAlert("Error", "Failed to load project: " + e.getMessage());
            }
        }
    }

    private void loadProjectData(GitProject project) {
        new Thread(() -> {
            try {
                List<String> branches = gitService.getBranches(project);
                Set<String> changedFiles = gitService.getChangedFiles(project);
                List<String> history = gitService.getCommitHistory(project, 20);

                Platform.runLater(() -> {
                    branchListView.setItems(FXCollections.observableArrayList(branches));
                    changedFilesListView.setItems(FXCollections.observableArrayList(changedFiles));
                    commitHistoryListView.setItems(FXCollections.observableArrayList(history));
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Failed to load project data: " + e.getMessage()));
            }
        }).start();
    }

    private void handleCheckoutBranch() {
        String selectedBranch = branchListView.getSelectionModel().getSelectedItem();
        GitProject project = projectManager.getActiveProject();

        if (selectedBranch == null || project == null) {
            showAlert("Warning", "Please select a project and branch");
            return;
        }

        new Thread(() -> {
            try {
                gitService.checkoutBranch(project, selectedBranch);
                Platform.runLater(() -> {
                    showAlert("Success", "Switched to branch: " + selectedBranch);
                    loadProjectData(project);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Failed to checkout branch: " + e.getMessage()));
            }
        }).start();
    }

    private void handleCommit() {
        String message = commitMessageTextArea.getText().trim();
        GitProject project = projectManager.getActiveProject();

        if (message.isEmpty()) {
            showAlert("Warning", "Please enter a commit message");
            return;
        }

        if (project == null) {
            showAlert("Warning", "Please select a project");
            return;
        }

        new Thread(() -> {
            try {
                gitService.commit(project, message);
                Platform.runLater(() -> {
                    commitMessageTextArea.clear();
                    showAlert("Success", "Commit successful");
                    loadProjectData(project);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Commit failed: " + e.getMessage()));
            }
        }).start();
    }

    private void handlePush() {
        GitProject project = projectManager.getActiveProject();
        if (project == null) {
            showAlert("Warning", "Please select a project");
            return;
        }

        new Thread(() -> {
            try {
                gitService.push(project);
                Platform.runLater(() -> showAlert("Success", "Push successful"));
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Push failed: " + e.getMessage()));
            }
        }).start();
    }

    private void handlePull() {
        GitProject project = projectManager.getActiveProject();
        if (project == null) {
            showAlert("Warning", "Please select a project");
            return;
        }

        new Thread(() -> {
            try {
                gitService.pull(project);
                Platform.runLater(() -> {
                    showAlert("Success", "Pull successful");
                    loadProjectData(project);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Pull failed: " + e.getMessage()));
            }
        }).start();
    }

    private void handleRefresh() {
        GitProject project = projectManager.getActiveProject();
        if (project != null) {
            loadProjectData(project);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        System.out.println("Starting Pure Code JavaFX Application...");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        launch(args);
    }
}
