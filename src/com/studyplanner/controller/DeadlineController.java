// ============================================================
// File: src/com/studyplanner/controller/DeadlineController.java
// PURPOSE: Shows all overdue + upcoming deadlines in two tables.
// ============================================================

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

    // Overdue table columns
    @FXML private TableColumn<Task, String> ov_colTitle;
    @FXML private TableColumn<Task, String> ov_colSubject;
    @FXML private TableColumn<Task, String> ov_colDeadline;
    @FXML private TableColumn<Task, String> ov_colPriority;
    @FXML private TableColumn<Task, String> ov_colStatus;

    // Upcoming table columns
    @FXML private TableColumn<Task, String> up_colTitle;
    @FXML private TableColumn<Task, String> up_colSubject;
    @FXML private TableColumn<Task, String> up_colDeadline;
    @FXML private TableColumn<Task, String> up_colPriority;
    @FXML private TableColumn<Task, String> up_colDaysLeft;
    @FXML private TableColumn<Task, String> up_colStatus;

    private User    currentUser;
    private TaskDAO taskDAO = new TaskDAO();

    // Date format for table display
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    // Called by DashboardController
    public void setCurrentUser(User user) {
        this.currentUser = user;
        setupColumns();
        loadDeadlines();
    }

    // ════════════════════════════════════════════════════════════════
    // Configure table column value factories
    // ════════════════════════════════════════════════════════════════
    private void setupColumns() {
        // ── Overdue table ─────────────────────────────────────────
        ov_colTitle.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getTitle()));
        ov_colDeadline.setCellValueFactory(d -> {
            LocalDateTime dl = d.getValue().getDeadline();
            return new SimpleStringProperty(dl != null ? dl.format(FMT) : "—");
        });
        ov_colPriority.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getPriority()));
        ov_colStatus.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));

        // Highlight entire overdue row in red
        overdueTable.setRowFactory(tv -> new TableRow<Task>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (!empty && task != null) {
                    setStyle("-fx-background-color: #fff5f5;");
                } else {
                    setStyle("");
                }
            }
        });

        // ── Upcoming table ────────────────────────────────────────
        up_colTitle.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getTitle()));
        up_colDeadline.setCellValueFactory(d -> {
            LocalDateTime dl = d.getValue().getDeadline();
            return new SimpleStringProperty(dl != null ? dl.format(FMT) : "—");
        });
        up_colPriority.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getPriority()));
        up_colStatus.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));

        // Days left column: compute from deadline
        up_colDaysLeft.setCellValueFactory(d -> {
            LocalDateTime dl = d.getValue().getDeadline();
            if (dl == null) return new SimpleStringProperty("—");
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), dl);
            if (days == 0) return new SimpleStringProperty("⚠️ Today!");
            if (days < 0)  return new SimpleStringProperty("Overdue");
            return new SimpleStringProperty(days + " day(s)");
        });

        // Color-code days left
        up_colDaysLeft.setCellFactory(col -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(val);
                if (val.contains("Today"))  setStyle("-fx-text-fill: #e65100; -fx-font-weight: bold;");
                else if (val.equals("Overdue")) setStyle("-fx-text-fill: #c62828;");
                else                        setStyle("-fx-text-fill: #2e7d32;");
            }
        });
    }

    // ════════════════════════════════════════════════════════════════
    // Load overdue and upcoming tasks from database
    // ════════════════════════════════════════════════════════════════
    private void loadDeadlines() {
        int uid = currentUser.getUserId();

        // Overdue: past deadline, not completed
        List<Task> overdue = taskDAO.getOverdueTasks(uid);
        overdueTable.setItems(FXCollections.observableArrayList(overdue));

        // Upcoming: future deadline, not completed
        List<Task> all = taskDAO.getAllTasksByUser(uid);
        List<Task> upcoming = all.stream()
            .filter(t -> t.getDeadline() != null)
            .filter(t -> t.getDeadline().isAfter(LocalDateTime.now()))
            .filter(t -> !t.getStatus().equals("COMPLETED"))
            .sorted((a, b) -> a.getDeadline().compareTo(b.getDeadline()))
            .collect(Collectors.toList());
        upcomingTable.setItems(FXCollections.observableArrayList(upcoming));
    }
}
