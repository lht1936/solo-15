package com.githubclient;

import com.githubclient.model.GitProject;
import com.githubclient.model.GitUser;
import com.githubclient.service.GitHubAuthService;
import com.githubclient.service.GitService;
import com.githubclient.service.ProjectManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Set;

public class GitHubClientSwing extends JFrame {

    private GitService gitService;
    private ProjectManager projectManager;
    private GitHubAuthService authService;

    private JLabel userStatusLabel;
    private JComboBox<GitProject> projectComboBox;
    private JList<String> branchList;
    private DefaultListModel<String> branchListModel;
    private JTextArea commitMessageTextArea;
    private JList<String> changedFilesList;
    private DefaultListModel<String> changedFilesListModel;
    private JList<String> commitHistoryList;
    private DefaultListModel<String> commitHistoryListModel;
    private JTextField tokenField;
    private JButton loginButton;

    public GitHubClientSwing() {
        gitService = new GitService();
        projectManager = new ProjectManager();
        authService = new GitHubAuthService();

        initUI();
        loadSavedProjects();
        updateUIForUserStatus();
    }

    private void initUI() {
        setTitle("GitHub Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        header.setBackground(new Color(36, 41, 46));

        JLabel tokenLabel = new JLabel("GitHub Token:");
        tokenLabel.setForeground(Color.WHITE);

        tokenField = new JTextField(25);
        tokenField.putClientProperty("JTextField.placeholderText", "ghp_xxxxxxxxxxxx");

        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(46, 164, 79));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> handleLogin());

        userStatusLabel = new JLabel("Not logged in");
        userStatusLabel.setForeground(new Color(149, 157, 165));
        userStatusLabel.setFont(userStatusLabel.getFont().deriveFont(Font.ITALIC));

        header.add(tokenLabel);
        header.add(tokenField);
        header.add(loginButton);
        header.add(userStatusLabel);

        return header;
    }

    private JPanel createMainContent() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        mainPanel.add(createProjectBar(), BorderLayout.NORTH);
        mainPanel.add(createSplitPane(), BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createProjectBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));

        JLabel projectLabel = new JLabel("Project:");
        projectLabel.setFont(projectLabel.getFont().deriveFont(Font.BOLD));

        projectComboBox = new JComboBox<>();
        projectComboBox.setPreferredSize(new Dimension(250, 30));
        projectComboBox.addActionListener(e -> {
            GitProject selected = (GitProject) projectComboBox.getSelectedItem();
            if (selected != null) {
                projectManager.setActiveProject(selected);
                gitService.setCurrentProject(selected);
                loadProjectData(selected);
            }
        });

        JButton addProjectBtn = new JButton("Add Project");
        addProjectBtn.addActionListener(e -> handleAddProject());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> handleRefresh());

        bar.add(projectLabel);
        bar.add(projectComboBox);
        bar.add(addProjectBtn);
        bar.add(refreshBtn);

        return bar;
    }

    private JSplitPane createSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        JPanel leftPanel = createBranchesPanel();
        JPanel middlePanel = createCommitPanel();
        JPanel rightPanel = createHistoryPanel();

        JSplitPane innerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, middlePanel, rightPanel);
        innerSplit.setResizeWeight(0.5);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(innerSplit);
        splitPane.setResizeWeight(0.33);

        return splitPane;
    }

    private JPanel createBranchesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel title = new JLabel("Branches");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        branchListModel = new DefaultListModel<>();
        branchList = new JList<>(branchListModel);
        branchList.setVisibleRowCount(20);

        JButton checkoutBtn = new JButton("Checkout Branch");
        checkoutBtn.addActionListener(e -> handleCheckoutBranch());

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(branchList), BorderLayout.CENTER);
        panel.add(checkoutBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCommitPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel filesTitle = new JLabel("Changed Files");
        filesTitle.setFont(filesTitle.getFont().deriveFont(Font.BOLD, 14f));

        changedFilesListModel = new DefaultListModel<>();
        changedFilesList = new JList<>(changedFilesListModel);

        JLabel msgLabel = new JLabel("Commit Message:");
        msgLabel.setFont(msgLabel.getFont().deriveFont(Font.BOLD));

        commitMessageTextArea = new JTextArea(3, 30);
        commitMessageTextArea.setLineWrap(true);

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        JButton commitBtn = new JButton("Commit");
        commitBtn.addActionListener(e -> handleCommit());
        JButton pushBtn = new JButton("Push");
        pushBtn.addActionListener(e -> handlePush());
        JButton pullBtn = new JButton("Pull");
        pullBtn.addActionListener(e -> handlePull());
        buttonsPanel.add(commitBtn);
        buttonsPanel.add(pushBtn);
        buttonsPanel.add(pullBtn);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(new JScrollPane(changedFilesList), BorderLayout.CENTER);
        centerPanel.add(msgLabel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(commitMessageTextArea), BorderLayout.SOUTH);

        panel.add(filesTitle, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel title = new JLabel("Recent Commits");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        commitHistoryListModel = new DefaultListModel<>();
        commitHistoryList = new JList<>(commitHistoryListModel);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(commitHistoryList), BorderLayout.CENTER);

        return panel;
    }

    private void handleLogin() {
        if (gitService.getCurrentUser() != null) {
            gitService.setUser(null);
            tokenField.setText("");
            loginButton.setText("Login");
            updateUIForUserStatus();
            return;
        }

        String token = tokenField.getText().trim();
        if (token.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a GitHub personal access token", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        new SwingWorker<GitUser, Void>() {
            @Override
            protected GitUser doInBackground() throws Exception {
                return authService.authenticate(token);
            }

            @Override
            protected void done() {
                try {
                    GitUser user = get();
                    gitService.setUser(user);
                    loginButton.setText("Logout");
                    updateUIForUserStatus();
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Successfully logged in as: " + user.getUsername(), "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Authentication failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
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
        projectComboBox.removeAllItems();
        for (GitProject project : projects) {
            projectComboBox.addItem(project);
        }
    }

    private void handleAddProject() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setDialogTitle("Select Git Repository");

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = fileChooser.getSelectedFile();
            try {
                GitProject project = gitService.loadProjectFromPath(selectedDir.getAbsolutePath());
                projectManager.addProject(project);
                loadSavedProjects();
                projectComboBox.setSelectedItem(project);
                JOptionPane.showMessageDialog(this, "Project added: " + project.getName(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to load project: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadProjectData(GitProject project) {
        new SwingWorker<Void, Void>() {
            private List<String> branches;
            private Set<String> changedFiles;
            private List<String> history;

            @Override
            protected Void doInBackground() throws Exception {
                branches = gitService.getBranches(project);
                changedFiles = gitService.getChangedFiles(project);
                history = gitService.getCommitHistory(project, 20);
                return null;
            }

            @Override
            protected void done() {
                branchListModel.clear();
                branches.forEach(branchListModel::addElement);

                changedFilesListModel.clear();
                changedFiles.forEach(changedFilesListModel::addElement);

                commitHistoryListModel.clear();
                history.forEach(commitHistoryListModel::addElement);
            }
        }.execute();
    }

    private void handleCheckoutBranch() {
        String selectedBranch = branchList.getSelectedValue();
        GitProject project = projectManager.getActiveProject();

        if (selectedBranch == null || project == null) {
            JOptionPane.showMessageDialog(this, "Please select a project and branch", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                gitService.checkoutBranch(project, selectedBranch);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Switched to branch: " + selectedBranch, "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadProjectData(project);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Failed to checkout branch: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void handleCommit() {
        String message = commitMessageTextArea.getText().trim();
        GitProject project = projectManager.getActiveProject();

        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a commit message", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (project == null) {
            JOptionPane.showMessageDialog(this, "Please select a project", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                gitService.commit(project, message);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    commitMessageTextArea.setText("");
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Commit successful", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadProjectData(project);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Commit failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void handlePush() {
        GitProject project = projectManager.getActiveProject();
        if (project == null) {
            JOptionPane.showMessageDialog(this, "Please select a project", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                gitService.push(project);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Push successful", "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Push failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void handlePull() {
        GitProject project = projectManager.getActiveProject();
        if (project == null) {
            JOptionPane.showMessageDialog(this, "Please select a project", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                gitService.pull(project);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Pull successful", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadProjectData(project);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GitHubClientSwing.this, "Pull failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void handleRefresh() {
        GitProject project = projectManager.getActiveProject();
        if (project != null) {
            loadProjectData(project);
        }
    }

    public static void main(String[] args) {
        System.out.println("Starting GitHub Client (Swing)...");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        
        SwingUtilities.invokeLater(() -> {
            GitHubClientSwing client = new GitHubClientSwing();
            client.setVisible(true);
            System.out.println("GUI started successfully!");
        });
    }
}
