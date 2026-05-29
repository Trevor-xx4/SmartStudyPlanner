// ============================================================
// File: src/com/studyplanner/controller/ProgressController.java
// PURPOSE: Controls the Progress Tracker screen.
//   - Shows per-subject ProgressBars
//   - Shows overall completion percentage
//   - Allows updating topic counts
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.ProgressDAO;
import com.studyplanner.model.Progress;
import com.studyplanner.model.User;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Optional;

public class ProgressController {

    @FXML private ProgressBar overallBar;
    @FXML private Label       overallPctLabel;
    @FXML private Label       totalTopicsLabel;
    @FXML private Label       completedLabel;
    @FXML private Label       remainingLabel;
    @FXML private VBox        progressListContainer; // Rows inserted here

    private User        currentUser;
    private ProgressDAO progressDAO = new ProgressDAO();

    // Called by DashboardController
    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadProgressData();
    }

    // ════════════════════════════════════════════════════════════════
    // Load and display all progress data
    // ════════════════════════════════════════════════════════════════
    private void loadProgressData() {
        int uid = currentUser.getUserId();
        List<Progress> progressList = progressDAO.getProgressByUser(uid);

        // ── Overall stats ─────────────────────────────────────────
        double overall = progressDAO.getOverallCompletionPercentage(uid);
        overallBar.setProgress(overall);
        overallPctLabel.setText(String.format("%.0f%%", overall * 100));

        int totalTopics = 0, totalCompleted = 0;
        for (Progress p : progressList) {
            totalTopics    += p.getTotalTopics();
            totalCompleted += p.getCompletedTopics();
        }
        totalTopicsLabel.setText("Total Topics: " + totalTopics);
        completedLabel.setText("Completed: " + totalCompleted);
        remainingLabel.setText("Remaining: " + (totalTopics - totalCompleted));

        // ── Per-subject rows ──────────────────────────────────────
        progressListContainer.getChildren().clear();
        if (progressList.isEmpty()) {
            progressListContainer.getChildren().add(
                new Label("No subjects added yet. Go to Subjects to add some!")
            );
            return;
        }

        for (Progress p : progressList) {
            progressListContainer.getChildren().add(buildProgressRow(p));
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Builds a single subject progress row (label + bar + percentage)
    // ════════════════════════════════════════════════════════════════
    private HBox buildProgressRow(Progress p) {
        HBox row = new HBox(16);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 16, 10, 16));
        row.setStyle("-fx-background-color: #f8f9ff; -fx-background-radius: 10; " +
                     "-fx-border-color: #e8ecf8; -fx-border-radius: 10;");

        // Subject name label (fixed width)
        Label nameLabel = new Label(p.getSubjectName());
        nameLabel.setPrefWidth(160);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #333;");

        // Topic count label
        Label countLabel = new Label(p.getCompletedTopics() + " / " + p.getTotalTopics() + " topics");
        countLabel.setPrefWidth(110);
        countLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");

        // Progress bar — value is 0.0 to 1.0
        ProgressBar bar = new ProgressBar(p.getCompletionPercentage());
        bar.setPrefWidth(260);
        bar.setPrefHeight(16);
        bar.getStyleClass().add("progress-bar");

        // Percentage label
        Label pctLabel = new Label(p.getPercentageString());
        pctLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d5be3; -fx-font-size: 13px;");
        pctLabel.setPrefWidth(50);

        row.getChildren().addAll(nameLabel, countLabel, bar, pctLabel);
        return row;
    }

    // ════════════════════════════════════════════════════════════════
    // Show dialog to update topic counts for a subject
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void showUpdateDialog() {
        List<Progress> list = progressDAO.getProgressByUser(currentUser.getUserId());
        if (list.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "No subjects found. Add subjects first.").show();
            return;
        }

        // Build a choice dialog to select which subject to update
        ChoiceDialog<Progress> choiceDialog = new ChoiceDialog<>(list.get(0), list);
        choiceDialog.setTitle("Update Progress");
        choiceDialog.setHeaderText("Select subject to update:");
        choiceDialog.setContentText("Subject:");

        // Make subject name display nicely in dialog
        choiceDialog.getItems().forEach(p -> {}); // already uses toString

        Optional<Progress> result = choiceDialog.showAndWait();
        result.ifPresent(selected -> {
            // Ask for completed topic count
            TextInputDialog input = new TextInputDialog(
                String.valueOf(selected.getCompletedTopics())
            );
            input.setTitle("Update: " + selected.getSubjectName());
            input.setHeaderText("Total topics: " + selected.getTotalTopics());
            input.setContentText("Completed topics:");

            Optional<String> val = input.showAndWait();
            val.ifPresent(text -> {
                try {
                    int completed = Integer.parseInt(text.trim());
                    if (completed < 0 || completed > selected.getTotalTopics()) {
                        new Alert(Alert.AlertType.WARNING,
                            "Value must be 0–" + selected.getTotalTopics()).show();
                        return;
                    }
                    progressDAO.updateProgress(
                        selected.getProgressId(),
                        selected.getTotalTopics(),
                        completed
                    );
                    loadProgressData(); // Refresh
                } catch (NumberFormatException e) {
                    new Alert(Alert.AlertType.ERROR, "Please enter a valid number.").show();
                }
            });
        });
    }
}


// ============================================================
// File: src/com/studyplanner/controller/DeadlineController.java
// PURPOSE: Shows overdue and upcoming deadlines.
// ============================================================

// PASTE INTO SEPARATE FILE: DeadlineController.java

/*
package com.studyplanner.controller;

import com.studyplanner.database.TaskDAO;
import com.studyplanner.model.Task;
import com.studyplanner.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class DeadlineController {

    @FXML private TableView<Task> overdueTable;
    @FXML private TableView<Task> upcomingTable;

    @FXML private TableColumn<Task, String> ov_colTitle, ov_colSubject,
                                             ov_colDeadline, ov_colPriority, ov_colStatus;
    @FXML private TableColumn<Task, String> up_colTitle, up_colSubject,
                                             up_colDeadline, up_colPriority, up_colDaysLeft, up_colStatus;

    private User    currentUser;
    private TaskDAO taskDAO = new TaskDAO();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public void setCurrentUser(User user) {
        this.currentUser = user;
        setupColumns();
        loadDeadlines();
    }

    private void setupColumns() {
        // Overdue table columns
        ov_colTitle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        ov_colDeadline.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getDeadline() != null ? d.getValue().getDeadline().format(FMT) : "—"));
        ov_colPriority.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPriority()));
        ov_colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        // Upcoming table columns
        up_colTitle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        up_colDeadline.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getDeadline() != null ? d.getValue().getDeadline().format(FMT) : "—"));
        up_colPriority.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPriority()));
        up_colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        up_colDaysLeft.setCellValueFactory(d -> {
            LocalDateTime dl = d.getValue().getDeadline();
            if (dl == null) return new SimpleStringProperty("—");
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), dl);
            return new SimpleStringProperty(days <= 0 ? "Today!" : days + " day(s)");
        });
    }

    private void loadDeadlines() {
        int uid = currentUser.getUserId();

        // Overdue tasks
        List<Task> overdue = taskDAO.getOverdueTasks(uid);
        overdueTable.setItems(FXCollections.observableArrayList(overdue));

        // Upcoming tasks (deadline in future, not completed)
        List<Task> all = taskDAO.getAllTasksByUser(uid);
        List<Task> upcoming = all.stream()
            .filter(t -> t.getDeadline() != null)
            .filter(t -> t.getDeadline().isAfter(LocalDateTime.now()))
            .filter(t -> !t.getStatus().equals("COMPLETED"))
            .collect(Collectors.toList());
        upcomingTable.setItems(FXCollections.observableArrayList(upcoming));
    }
}
*/
