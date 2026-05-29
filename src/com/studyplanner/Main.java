// ============================================================
// File: src/com/studyplanner/Main.java
// PURPOSE: This is the APPLICATION ENTRY POINT.
// Every JavaFX app must extend Application and override start().
// This is the first file that runs when you launch the program.
// ============================================================

package com.studyplanner;

import com.studyplanner.database.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    // ════════════════════════════════════════════════════════════════
    // start() is called by JavaFX when the application launches
    // 'primaryStage' is the main window of the application
    // ════════════════════════════════════════════════════════════════
    @Override
    public void start(Stage primaryStage) throws Exception {

        // Step 1: Load the Login screen from FXML
        // FXMLLoader reads the XML file and builds the JavaFX UI from it
        Parent loginRoot = FXMLLoader.load(
            getClass().getResource("/com/studyplanner/view/Login.fxml")
        );

        // Step 2: Create a Scene (a scene holds all UI content)
        // 900 x 600 = initial window size
        Scene scene = new Scene(loginRoot, 900, 600);

        // Step 3: Add the global CSS stylesheet to the scene
        scene.getStylesheets().add(
            getClass().getResource("/resources/styles.css").toExternalForm()
        );

        // Step 4: Configure the main window (Stage)
        primaryStage.setTitle("Smart Study Planner");  // Window title bar
        primaryStage.setScene(scene);                   // Set the scene
        primaryStage.setResizable(false);               // Fixed size window
        primaryStage.centerOnScreen();                  // Center on screen
        primaryStage.show();                            // Make it visible!

        // Step 5: When the window is closed, close the DB connection too
        primaryStage.setOnCloseRequest(e -> {
            DBConnection.closeConnection();
            System.out.println("App closed. Goodbye!");
        });
    }

    // ════════════════════════════════════════════════════════════════
    // main() is the standard Java entry point
    // It calls launch() which triggers start() above
    // ════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        launch(args);
    }
}
