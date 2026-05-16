package com.githubclient.cli;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.Status;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

import java.io.File;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class CliMain {
    private static Git currentGit;
    private static Repository currentRepo;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== GitHub Client (CLI Mode) ===");
        System.out.println("No JavaFX required - Pure Java CLI");
        System.out.println();

        while (true) {
            printMenu();
            int choice = getChoice();
            handleChoice(choice);
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Menu ===");
        System.out.println("1. Open Git Repository");
        System.out.println("2. List Branches");
        System.out.println("3. Checkout Branch");
        System.out.println("4. View Changed Files");
        System.out.println("5. View Commit History");
        System.out.println("6. Close Repository");
        System.out.println("7. Exit");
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
                openRepository();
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
                closeRepository();
                break;
            case 7:
                closeRepository();
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void openRepository() {
        System.out.print("Enter path to Git repository: ");
        String path = scanner.nextLine();
        try {
            File repoDir = new File(path);
            if (!repoDir.exists()) {
                System.out.println("Error: Directory does not exist");
                return;
            }

            File gitDir = new File(repoDir, ".git");
            if (!gitDir.exists()) {
                System.out.println("Error: Not a Git repository");
                return;
            }

            closeRepository();

            currentRepo = new FileRepositoryBuilder()
                    .setGitDir(gitDir)
                    .build();
            currentGit = new Git(currentRepo);

            String currentBranch = currentRepo.getBranch();
            System.out.println("Repository opened: " + repoDir.getName());
            System.out.println("Current branch: " + currentBranch);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void closeRepository() {
        if (currentGit != null) {
            currentGit.close();
            currentGit = null;
        }
        if (currentRepo != null) {
            currentRepo.close();
            currentRepo = null;
        }
    }

    private static void listBranches() {
        if (currentGit == null) {
            System.out.println("No repository opened!");
            return;
        }
        try {
            List<Ref> branches = currentGit.branchList().call();
            String currentBranch = currentRepo.getBranch();
            System.out.println("\nBranches:");
            for (Ref ref : branches) {
                String branchName = ref.getName().replace("refs/heads/", "");
                String marker = branchName.equals(currentBranch) ? " * " : "   ";
                System.out.println(marker + branchName);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void checkoutBranch() {
        if (currentGit == null) {
            System.out.println("No repository opened!");
            return;
        }
        System.out.print("Enter branch name: ");
        String branch = scanner.nextLine();
        try {
            currentGit.checkout().setName(branch).call();
            System.out.println("Switched to branch: " + branch);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewChangedFiles() {
        if (currentGit == null) {
            System.out.println("No repository opened!");
            return;
        }
        try {
            Status status = currentGit.status().call();
            Set<String> changed = status.getUncommittedChanges();
            System.out.println("\nChanged files:");
            if (changed.isEmpty()) {
                System.out.println("  (No changes)");
            } else {
                for (String file : changed) {
                    System.out.println("  " + file);
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewCommitHistory() {
        if (currentGit == null) {
            System.out.println("No repository opened!");
            return;
        }
        try {
            System.out.println("\nRecent commits:");
            currentGit.log().setMaxCount(10).call().forEach(commit -> {
                System.out.println("  " + commit.getShortMessage() + 
                    " - " + commit.getAuthorIdent().getName());
            });
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
