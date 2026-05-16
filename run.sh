#!/bin/bash

echo "=== GitHub Client Launcher ==="
echo ""

echo "Available options:"
echo "1. GUI Mode (mvn javafx:run)"
echo "2. GUI Mode (with exec:java)"
echo "3. Command Line Mode (no JavaFX)"
echo ""
read -p "Choose an option (1-3): " choice

case $choice in
    1)
        echo "Starting GUI mode with javafx:run..."
        mvn javafx:run -Dprism.order=sw
        ;;
    2)
        echo "Starting GUI mode with exec:java..."
        mvn exec:java -Dexec.mainClass="com.githubclient.Launcher" -Dprism.order=sw
        ;;
    3)
        echo "Starting Command Line mode (no JavaFX)..."
        mvn -Pcli exec:java
        ;;
    *)
        echo "Invalid choice"
        exit 1
        ;;
esac
