package com.githubclient;

import com.githubclient.model.GitProject;
import com.githubclient.service.GitService;

import java.io.File;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class CommandLineClient {
    private static GitService gitService = new GitService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== GitHub Client (Command Line Mode) ===");
        System.out.println();

        while (true) {
            printMenu();
            int choice = getChoice();
            handleChoice(choice);
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Menu ===");
        System.out.println("1. Load Git Project");
        System.out.println("2. List Branches");
        System.out.println("3. Checkout Branch");
        System.out.println("4. View Changed Files");
        System.out.println("5. View Commit History");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");
    }

    private static int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void handleChoice(int choice) {
        switch (choice) {
            case 1:
                loadProject();
                break;
            case 2:
                listBranches();
                break;
            case 3:
                checkoutBranch();
                break;
            case 4:
                viewChangedFiles();
                break;
            case 5:
                viewCommitHistory();
                break;
            case 6:
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void loadProject() {
        System.out.print("Enter path to Git repository: ");
        String path = scanner.nextLine();
        try {
            GitProject project = gitService.loadProjectFromPath(path);
            gitService.setCurrentProject(project);
            System.out.println("Project loaded: " + project.getName());
            System.out.println("Current branch: " + project.getCurrentBranch());
        } catch (Exception e) {
            System.out.println("Error loading project: " + e.getMessage());
        }
    }

    private static void listBranches() {
        GitProject project = gitService.getCurrentProject();
        if (project == null) {
            System.out.println("No project loaded!");
            return;
        }
        try {
            List<String> branches = gitService.getBranches(project);
            String currentBranch = gitService.getCurrentBranch(project);
            System.out.println("\nBranches:");
            for (String branch : branches) {
                String marker = branch.equals(currentBranch) ? " * " : "   ";
                System.out.println(marker + branch);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void checkoutBranch() {
        GitProject project = gitService.getCurrentProject();
        if (project == null) {
            System.out.println("No project loaded!");
            return;
        }
        System.out.print("Enter branch name: ");
        String branch = scanner.nextLine();
        try {
            gitService.checkoutBranch(project, branch);
            System.out.println("Switched to branch: " + branch);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewChangedFiles() {
        GitProject project = gitService.getCurrentProject();
        if (project == null) {
            System.out.println("No project loaded!");
            return;
        }
        try {
            Set<String> files = gitService.getChangedFiles(project);
            System.out.println("\nChanged files:");
            if (files.isEmpty()) {
                System.out.println("  (No changes)");
            } else {
                for (String file : files) {
                    System.out.println("  " + file);
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewCommitHistory() {
        GitProject project = gitService.getCurrentProject();
        if (project == null) {
            System.out.println("No project loaded!");
            return;
        }
        try {
            List<String> commits = gitService.getCommitHistory(project, 10);
            System.out.println("\nRecent commits:");
            for (String commit : commits) {
                System.out.println("  " + commit);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
