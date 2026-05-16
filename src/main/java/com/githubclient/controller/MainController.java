package com.githubclient.controller;

import com.githubclient.model.GitProject;
import com.githubclient.model.GitUser;
import com.githubclient.service.GitHubAuthService;
import com.githubclient.service.GitService;
import com.githubclient.service.ProjectManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import org.eclipse.jgit.api.errors.GitAPIException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public class MainController {

    @FXML
    private Label userStatusLabel;

    @FXML
    private ComboBox<GitProject> projectComboBox;

    @FXML
    private ListView<String> branchListView;

    @FXML
    private Label currentBranchLabel;

    @FXML
    private TextArea commitMessageTextArea;

    @FXML
    private ListView<String> changedFilesListView;

    @FXML
    private ListView<String> commitHistoryListView;

    @FXML
    private TextField tokenTextField;

    @FXML
    private Button loginButton;

    @FXML
    private VBox projectPanel;

    private Stage primaryStage;
    private GitService gitService;
    private ProjectManager projectManager;
    private GitHubAuthService authService;

    @FXML
    public void initialize() {
        gitService = new GitService();
        projectManager = new ProjectManager();
        authService = new GitHubAuthService();

        loadSavedProjects();
        updateUIForUserStatus();

        projectComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                projectManager.setActiveProject(newVal);
                gitService.setCurrentProject(newVal);
                loadProjectData(newVal);
            }
        });
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void loadSavedProjects() {
        List<GitProject> projects = projectManager.getProjects();
        projectComboBox.setItems(FXCollections.observableArrayList(projects));
    }

    private void updateUIForUserStatus() {
        GitUser user = gitService.getCurrentUser();
        if (user != null) {
            userStatusLabel.setText("Logged in as: " + user.getUsername());
            loginButton.setText("Logout");
            tokenTextField.setDisable(true);
            projectPanel.setDisable(false);
        } else {
            userStatusLabel.setText("Not logged in");
            loginButton.setText("Login");
            tokenTextField.setDisable(false);
            projectPanel.setDisable(true);
        }
    }

    @FXML
    private void handleLogin() {
        if (gitService.getCurrentUser() != null) {
            gitService.setUser(null);
            tokenTextField.clear();
            updateUIForUserStatus();
            return;
        }

        String token = tokenTextField.getText().trim();
        if (token.isEmpty()) {
            showAlert("Error", "Please enter a GitHub personal access token");
            return;
        }

        new Thread(() -> {
            try {
                GitUser user = authService.authenticate(token);
                Platform.runLater(() -> {
                    gitService.setUser(user);
                    updateUIForUserStatus();
                    showAlert("Success", "Successfully logged in as: " + user.getUsername());
                });
            } catch (IOException e) {
                Platform.runLater(() -> showAlert("Error", "Authentication failed: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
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
            } catch (IOException e) {
                showAlert("Error", "Failed to load project: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRemoveProject() {
        GitProject selected = projectComboBox.getValue();
        if (selected != null) {
            projectManager.removeProject(selected);
            loadSavedProjects();
            clearProjectData();
        }
    }

    private void loadProjectData(GitProject project) {
        new Thread(() -> {
            try {
                List<String> branches = gitService.getBranches(project);
                String currentBranch = gitService.getCurrentBranch(project);
                Set<String> changedFiles = gitService.getChangedFiles(project);
                List<String> history = gitService.getCommitHistory(project, 20);

                Platform.runLater(() -> {
                    branchListView.setItems(FXCollections.observableArrayList(branches));
                    currentBranchLabel.setText("Current: " + currentBranch);
                    changedFilesListView.setItems(FXCollections.observableArrayList(changedFiles));
                    commitHistoryListView.setItems(FXCollections.observableArrayList(history));
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Failed to load project data: " + e.getMessage()));
            }
        }).start();
    }

    private void clearProjectData() {
        branchListView.getItems().clear();
        currentBranchLabel.setText("Current: -");
        changedFilesListView.getItems().clear();
        commitHistoryListView.getItems().clear();
    }

    @FXML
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
                    currentBranchLabel.setText("Current: " + selectedBranch);
                    showAlert("Success", "Switched to branch: " + selectedBranch);
                    loadProjectData(project);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showAlert("Error", "Failed to checkout branch: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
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

    @FXML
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

    @FXML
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

    @FXML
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
}
