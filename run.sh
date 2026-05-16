#!/bin/bash

echo "=== GitHub Client Launcher ==="
echo ""

echo "Available options:"
echo "1. GUI Mode - Pure Code (recommended) - mvn javafx:run"
echo "2. GUI Mode - FXML version - mvn javafx:run with FXML"
echo "3. GUI Mode - exec:java with software rendering"
echo "4. GUI Mode - with hardware rendering"
echo "5. Command Line Mode (no JavaFX)"
echo ""
read -p "Choose an option (1-5): " choice

case $choice in
    1)
        echo "Starting GUI Mode - Pure Code..."
        mvn compile javafx:run -Djavafx.mainClass=com.githubclient.GitHubClientCode
        ;;
    2)
        echo "Starting GUI Mode - FXML..."
        mvn compile javafx:run -Djavafx.mainClass=com.githubclient.GitHubClientApp
        ;;
    3)
        echo "Starting GUI Mode - exec:java..."
        mvn compile exec:java -Dexec.mainClass="com.githubclient.GitHubClientCode" -Dprism.order=sw -Djava.awt.headless=false
        ;;
    4)
        echo "Starting GUI Mode - hardware rendering..."
        mvn compile javafx:run -Djavafx.mainClass=com.githubclient.GitHubClientCode -Dprism.order=es2,sw
        ;;
    5)
        echo "Starting Command Line mode (no JavaFX)..."
        mvn -Pcli exec:java
        ;;
    *)
        echo "Invalid choice"
        exit 1
        ;;
esac
