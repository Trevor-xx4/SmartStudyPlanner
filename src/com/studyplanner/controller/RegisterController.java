// ============================================================
// File: src/com/studyplanner/controller/RegisterController.java
// PURPOSE: Controller for the Registration screen.
// Validates input and saves a new user to the database.
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.UserDAO;
import com.studyplanner.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    // ── Links to FXML elements via fx:id ─────────────────────────────────────
    @FXML private TextField     fullNameField;
    @FXML private TextField     usernameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label         messageLabel;          // Shows errors or success
    @FXML private Button        registerButton;
    // ──────────────────────────────────────────────────────────────────────────

    private UserDAO userDAO = new UserDAO();

    // ════════════════════════════════════════════════════════════════
    // Called when user clicks CREATE ACCOUNT button
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void handleRegister(ActionEvent event) {
        // Step 1: Read all fields
        String fullName        = fullNameField.getText().trim();
        String username        = usernameField.getText().trim();
        String email           = emailField.getText().trim();
        String password        = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();

        // Step 2: Validate all fields are filled
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() ||
            password.isEmpty() || confirmPassword.isEmpty()) {
            showError("❌ All fields are required.");
            return;
        }

        // Step 3: Validate name — only letters and spaces
        if (!fullName.matches("[a-zA-Z ]+")) {
            showError("❌ Full name should contain only letters.");
            return;
        }

        // Step 4: Username must be 3–20 characters, letters/numbers only
        if (!username.matches("[a-zA-Z0-9_]{3,20}")) {
            showError("❌ Username must be 3-20 characters (letters, numbers, underscore).");
            return;
        }

        // Step 5: Basic email format check
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showError("❌ Please enter a valid email address.");
            return;
        }

        // Step 6: Password must be at least 6 characters
        if (password.length() < 6) {
            showError("❌ Password must be at least 6 characters.");
            return;
        }

        // Step 7: Check passwords match
        if (!password.equals(confirmPassword)) {
            showError("❌ Passwords do not match.");
            return;
        }

        // Step 8: Check if username is already taken (ask database)
        if (userDAO.isUsernameTaken(username)) {
            showError("❌ Username '" + username + "' is already taken.");
            return;
        }

        // Step 9: Check if email is already registered
        if (userDAO.isEmailTaken(email)) {
            showError("❌ This email is already registered.");
            return;
        }

        // Step 10: All checks passed — create the user object and save it
        // NOTE: In a real application, NEVER store plain passwords!
        // You should hash passwords using BCrypt:
        //   String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        // For this beginner project, we store as plain text for simplicity.
        User newUser = new User(fullName, username, email, password);
        boolean success = userDAO.registerUser(newUser);

        if (success) {
            // ✅ Registration successful!
            showSuccess("✅ Account created! Redirecting to login...");
            registerButton.setDisable(true); // Prevent double-clicking

            // Auto-redirect to login after 1.5 seconds
            // Using JavaFX Timeline for a delay
            javafx.animation.PauseTransition pause =
                new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
            pause.setOnFinished(e -> goToLogin(null));
            pause.play();

        } else {
            showError("❌ Registration failed. Please try again.");
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Switches back to Login screen
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void goToLogin(ActionEvent event) {
        try {
            Parent loginRoot = FXMLLoader.load(
                getClass().getResource("/com/studyplanner/view/Login.fxml")
            );
            Stage stage = (Stage) registerButton.getScene().getWindow();
            Scene scene = new Scene(loginRoot, 900, 600);
            scene.getStylesheets().add(
                getClass().getResource("/resources/styles.css").toExternalForm()
            );
            stage.setScene(scene);
            stage.setTitle("Smart Study Planner — Login");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ── Helper: show red error ────────────────────────────────────────────────
    private void showError(String msg) {
        messageLabel.setText(msg);
        messageLabel.getStyleClass().removeAll("success-label");
        if (!messageLabel.getStyleClass().contains("error-label"))
            messageLabel.getStyleClass().add("error-label");
    }

    // ── Helper: show green success ────────────────────────────────────────────
    private void showSuccess(String msg) {
        messageLabel.setText(msg);
        messageLabel.getStyleClass().removeAll("error-label");
        if (!messageLabel.getStyleClass().contains("success-label"))
            messageLabel.getStyleClass().add("success-label");
    }
}
