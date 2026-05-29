// ============================================================
// File: src/com/studyplanner/controller/ReminderService.java
// PURPOSE: Checks for upcoming deadlines in the background
//          and shows alert dialogs using Java's Date/Time API.
//
// HOW IT WORKS:
//   - Uses a ScheduledExecutorService (background thread)
//   - Every 60 seconds, queries DB for tasks due within 24 hours
//   - Shows a JavaFX Alert dialog for each upcoming task
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.TaskDAO;
import com.studyplanner.model.Task;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReminderService {

    // Background thread pool — runs tasks on a schedule
    private ScheduledExecutorService scheduler;
    private TaskDAO taskDAO = new TaskDAO();
    private int userId;

    // Format for displaying deadline times in alerts
    private static final DateTimeFormatter DISPLAY_FORMAT =
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    // ════════════════════════════════════════════════════════════════
    // Start the reminder service for a logged-in user
    // ════════════════════════════════════════════════════════════════
    public void start(int userId) {
        this.userId = userId;

        // Create a single-threaded background scheduler
        scheduler = Executors.newSingleThreadScheduledExecutor();

        // Run checkReminders() immediately, then every 60 seconds
        scheduler.scheduleAtFixedRate(
            this::checkReminders,   // Method to run
            0,                       // Initial delay (0 = run immediately)
            60,                      // Repeat every 60 seconds
            TimeUnit.SECONDS
        );

        System.out.println("⏰ Reminder service started for user: " + userId);
    }

    // ════════════════════════════════════════════════════════════════
    // Stop the reminder service (call when user logs out or app closes)
    // ════════════════════════════════════════════════════════════════
    public void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            System.out.println("⏰ Reminder service stopped.");
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Main check: find tasks due within the next 24 hours
    // This runs every 60 seconds in the background
    // ════════════════════════════════════════════════════════════════
    private void checkReminders() {
        try {
            // Get all pending/in-progress tasks for this user
            List<Task> allTasks = taskDAO.getAllTasksByUser(userId);

            LocalDateTime now       = LocalDateTime.now();
            LocalDateTime next24hrs = now.plusHours(24);

            for (Task task : allTasks) {
                // Skip completed tasks and tasks without a deadline
                if (task.getDeadline() == null) continue;
                if (task.getStatus().equals("COMPLETED")) continue;

                LocalDateTime deadline = task.getDeadline();

                // Check: deadline is WITHIN the next 24 hours (and not already past)
                if (deadline.isAfter(now) && deadline.isBefore(next24hrs)) {
                    // Calculate hours remaining
                    long hoursLeft = java.time.Duration.between(now, deadline).toHours();

                    // Show alert — must use Platform.runLater() because
                    // JavaFX UI can only be updated from the main FX thread!
                    String taskTitle   = task.getTitle();
                    String deadlineStr = deadline.format(DISPLAY_FORMAT);
                    Platform.runLater(() ->
                        showReminderAlert(taskTitle, deadlineStr, hoursLeft)
                    );
                }

                // Also warn about OVERDUE tasks
                if (deadline.isBefore(now)) {
                    long hoursOverdue = java.time.Duration.between(deadline, now).toHours();
                    if (hoursOverdue <= 1) { // Just became overdue in the last hour
                        String taskTitle = task.getTitle();
                        Platform.runLater(() -> showOverdueAlert(taskTitle));
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Reminder check error: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Shows a WARNING alert for upcoming tasks
    // ════════════════════════════════════════════════════════════════
    private void showReminderAlert(String taskTitle, String deadlineStr, long hoursLeft) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("⏰ Task Reminder");
        alert.setHeaderText("Upcoming Deadline!");
        alert.setContentText(
            "📌 Task: " + taskTitle + "\n" +
            "🕐 Deadline: " + deadlineStr + "\n" +
            "⏳ Time left: ~" + hoursLeft + " hour(s)\n\n" +
            "Don't forget to complete this task!"
        );
        alert.show(); // show() is non-blocking (unlike showAndWait())
    }

    // ════════════════════════════════════════════════════════════════
    // Shows an ERROR alert for newly overdue tasks
    // ════════════════════════════════════════════════════════════════
    private void showOverdueAlert(String taskTitle) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("❌ Task Overdue");
        alert.setHeaderText("Deadline Missed!");
        alert.setContentText(
            "📌 Task: " + taskTitle + "\n\n" +
            "This task is now OVERDUE. Please update its status or contact your instructor."
        );
        alert.show();
    }
}
