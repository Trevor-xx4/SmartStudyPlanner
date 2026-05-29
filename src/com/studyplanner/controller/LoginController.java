// ============================================================
// File: src/com/studyplanner/controller/LoginController.java
// PURPOSE: This is the CONTROLLER for the Login screen.
// In MVC: Controller connects the View (FXML) to the Model (User/UserDAO).
// It handles button clicks and validates user input.
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.UserDAO;
import com.studyplanner.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    // ── @FXML links Java variables to the fx:id in Login.fxml ────────────────
    @FXML private TextField     usernameField;       // Username input box
    @FXML private PasswordField passwordField;       // Password input box (hides text)
    @FXML private Label         errorLabel;          // Shows error messages
    @FXML private Button        loginButton;         // Login button
    // ──────────────────────────────────────────────────────────────────────────

    // UserDAO handles all database operations for users
    private UserDAO userDAO = new UserDAO();

    // ════════════════════════════════════════════════════════════════
    // Called when user clicks the LOGIN button
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void handleLogin(ActionEvent event) {
        // Step 1: Read what the user typed
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // Step 2: Basic validation — don't even hit the DB if fields are empty
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return; // Stop here
        }

        // Step 3: Ask the database if this username+password is valid
        User loggedInUser = userDAO.loginUser(username, password);

        if (loggedInUser != null) {
            // ✅ Login successful!
            clearError();
            System.out.println("Login success: " + loggedInUser.getFullName());

            // Step 4: Open the Dashboard screen and pass the logged-in user
            openDashboard(loggedInUser);

        } else {
            // ❌ Login failed — wrong credentials
            showError("Invalid username or password. Please try again.");
            passwordField.clear(); // Clear password for security
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Opens the Dashboard after successful login
    // ════════════════════════════════════════════════════════════════
    private void openDashboard(User user) {
        try {
            // Load the Dashboard FXML file
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/studyplanner/view/Dashboard.fxml")
            );
            Parent dashboardRoot = loader.load();

            // Get the DashboardController and pass the logged-in user to it
            DashboardController dashboardController = loader.getController();
            dashboardController.setCurrentUser(user);

            // Get current window (Stage) and replace its content
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene  = new Scene(dashboardRoot, 1100, 680);
            scene.getStylesheets().add(
                getClass().getResource("/resources/styles.css").toExternalForm()
            );
            stage.setScene(scene);
            stage.setTitle("Smart Study Planner — Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            showError("Error opening dashboard. Please restart the app.");
            e.printStackTrace();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Called when user clicks "Register here"
    // Switches to the Registration screen
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void goToRegister(ActionEvent event) {
        try {
            Parent registerRoot = FXMLLoader.load(
                getClass().getResource("/com/studyplanner/view/Register.fxml")
            );
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(registerRoot, 900, 640);
            scene.getStylesheets().add(
                getClass().getResource("/resources/styles.css").toExternalForm()
            );
            stage.setScene(scene);
            stage.setTitle("Smart Study Planner — Register");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ── Helper methods ────────────────────────────────────────────────────────

    // Shows a red error message below the form
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    // Hides the error message
    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }
}
