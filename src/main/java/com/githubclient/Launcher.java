package com.githubclient;

public class Launcher {
    public static void main(String[] args) {
        System.out.println("Starting GitHub Client...");
        System.out.println("If you see this message but no window appears,");
        System.out.println("please run the application outside the IDE environment.");
        System.out.println();
        System.out.println("Run with: mvn javafx:run");
        System.out.println();
        
        try {
            GitHubClientApp.main(args);
        } catch (Exception e) {
            System.err.println("Failed to start GUI: " + e.getMessage());
            System.err.println();
            System.err.println("Alternative: You can use the command-line mode:");
            System.err.println("  java -cp target/classes com.githubclient.CommandLineClient");
        }
    }
}
