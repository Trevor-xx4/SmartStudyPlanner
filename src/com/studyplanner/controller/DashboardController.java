// ============================================================
// File: src/com/studyplanner/controller/DashboardController.java
// PURPOSE: Controls the main Dashboard.
//   - Loads stat cards (total/completed/pending/overdue tasks)
//   - Shows overall ProgressBar
//   - Handles sidebar navigation (swaps center content)
//   - Starts the ReminderService
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.ProgressDAO;
import com.studyplanner.database.TaskDAO;
import com.studyplanner.model.Task;
import com.studyplanner.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    // ── FXML element references ───────────────────────────────────────────────
    @FXML private Label        welcomeLabel;
    @FXML private Label        dateLabel;
    @FXML private Label        totalTasksLabel;
    @FXML private Label        completedTasksLabel;
    @FXML private Label        pendingTasksLabel;
    @FXML private Label        overdueTasksLabel;
    @FXML private ProgressBar  overallProgressBar;
    @FXML private Label        overallProgressLabel;
    @FXML private ListView<String> todayTasksList;
    @FXML private StackPane    contentArea;

    // Sidebar buttons (to toggle active style)
    @FXML private Button btnDashboard;
    @FXML private Button btnTasks;
    @FXML private Button btnProgress;
    @FXML private Button btnDeadlines;
    @FXML private Button btnSubjects;
    // ──────────────────────────────────────────────────────────────────────────

    private User    currentUser;
    private TaskDAO taskDAO     = new TaskDAO();
    private ProgressDAO progressDAO = new ProgressDAO();
    private ReminderService reminderService = new ReminderService();

    // ════════════════════════════════════════════════════════════════
    // initialize() is called automatically by JavaFX after FXML loads
    // Set today's date label here
    // ════════════════════════════════════════════════════════════════
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set today's date in the header
        String today = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
        dateLabel.setText("Today, " + today);
    }

    // ════════════════════════════════════════════════════════════════
    // Called by LoginController after successful login
    // Sets the user and loads all dashboard data
    // ════════════════════════════════════════════════════════════════
    public void setCurrentUser(User user) {
        this.currentUser = user;

        // Show welcome message
        welcomeLabel.setText("Hi, " + user.getFullName().split(" ")[0] + "!");

        // Load data into the dashboard
        loadDashboardData();

        // Start background reminder service
        reminderService.start(user.getUserId());
    }

    // ════════════════════════════════════════════════════════════════
    // Loads all statistics into the dashboard cards
    // ════════════════════════════════════════════════════════════════
    private void loadDashboardData() {
        int uid = currentUser.getUserId();

        // ── Get task counts from database ─────────────────────────
        int total     = taskDAO.getAllTasksByUser(uid).size();
        int completed = taskDAO.countTasksByStatus(uid, "COMPLETED");
        int pending   = taskDAO.countTasksByStatus(uid, "PENDING")
                      + taskDAO.countTasksByStatus(uid, "IN_PROGRESS");
        int overdue   = taskDAO.getOverdueTasks(uid).size();

        // ── Update stat card labels ───────────────────────────────
        totalTasksLabel.setText(String.valueOf(total));
        completedTasksLabel.setText(String.valueOf(completed));
        pendingTasksLabel.setText(String.valueOf(pending));
        overdueTasksLabel.setText(String.valueOf(overdue));

        // ── Overall progress bar ──────────────────────────────────
        double progress = progressDAO.getOverallCompletionPercentage(uid);
        overallProgressBar.setProgress(progress);
        overallProgressLabel.setText(String.format("%.0f%%", progress * 100));

        // ── Today's tasks list ────────────────────────────────────
        List<Task> todaysTasks = taskDAO.getTodaysTasks(uid);
        todayTasksList.getItems().clear();
        if (todaysTasks.isEmpty()) {
            todayTasksList.getItems().add("🎉 No tasks due today!");
        } else {
            for (Task t : todaysTasks) {
                String icon = t.getStatus().equals("COMPLETED") ? "✅" : "📌";
                todayTasksList.getItems().add(
                    icon + "  " + t.getTitle() + "  |  " + t.getPriority() + " priority"
                );
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // NAVIGATION METHODS — each loads a different FXML into contentArea
    // ════════════════════════════════════════════════════════════════

    @FXML
    private void showDashboard() {
        setActiveButton(btnDashboard);
        loadDashboardData(); // Refresh data
        // Re-load the default dashboard content
        try {
            Parent content = FXMLLoader.load(
                getClass().getResource("/com/studyplanner/view/Dashboard.fxml")
            );
            // We stay on the same scene, just refresh
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void showTasks() {
        setActiveButton(btnTasks);
        loadContentPane("/com/studyplanner/view/TaskManager.fxml", "TaskManagerController");
    }

    @FXML
    private void showProgress() {
        setActiveButton(btnProgress);
        loadContentPane("/com/studyplanner/view/ProgressTracker.fxml", "ProgressController");
    }

    @FXML
    private void showDeadlines() {
        setActiveButton(btnDeadlines);
        loadContentPane("/com/studyplanner/view/Deadlines.fxml", "DeadlineController");
    }

    @FXML
    private void showSubjects() {
        setActiveButton(btnSubjects);
        loadContentPane("/com/studyplanner/view/Subjects.fxml", "SubjectController");
    }

    // ════════════════════════════════════════════════════════════════
    // Generic method to load any FXML pane into the center content area
    // Also passes currentUser to the loaded controller
    // ════════════════════════════════════════════════════════════════
    private void loadContentPane(String fxmlPath, String controllerType) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node content = loader.load();

            // Pass the logged-in user to the sub-controller
            Object controller = loader.getController();
            if (controller instanceof TaskManagerController) {
                ((TaskManagerController) controller).setCurrentUser(currentUser);
            } else if (controller instanceof ProgressController) {
                ((ProgressController) controller).setCurrentUser(currentUser);
            } else if (controller instanceof DeadlineController) {
                ((DeadlineController) controller).setCurrentUser(currentUser);
            } else if (controller instanceof SubjectController) {
                ((SubjectController) controller).setCurrentUser(currentUser);
            }

            // Replace center content
            contentArea.getChildren().setAll(content);

        } catch (IOException e) {
            System.out.println("❌ Failed to load: " + fxmlPath);
            e.printStackTrace();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Highlights the active sidebar button
    // ════════════════════════════════════════════════════════════════
    private void setActiveButton(Button activeBtn) {
        Button[] allButtons = {btnDashboard, btnTasks, btnProgress, btnDeadlines, btnSubjects};
        for (Button btn : allButtons) {
            btn.getStyleClass().remove("sidebar-btn-active");
        }
        activeBtn.getStyleClass().add("sidebar-btn-active");
    }

    // ════════════════════════════════════════════════════════════════
    // Logout — stops reminder service and returns to Login screen
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void handleLogout() {
        // Confirm before logging out
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                reminderService.stop(); // Stop background thread!
                try {
                    Parent loginRoot = FXMLLoader.load(
                        getClass().getResource("/com/studyplanner/view/Login.fxml")
                    );
                    Stage stage = (Stage) welcomeLabel.getScene().getWindow();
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
        });
    }
}
