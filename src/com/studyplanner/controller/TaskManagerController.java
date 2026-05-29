// ============================================================
// File: src/com/studyplanner/controller/TaskManagerController.java
// PURPOSE: Controller for Task Manager screen.
//   - Loads all tasks into TableView
//   - Handles Add, Edit, Delete task operations
//   - Validates form inputs
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.SubjectDAO;
import com.studyplanner.database.TaskDAO;
import com.studyplanner.model.Subject;
import com.studyplanner.model.Task;
import com.studyplanner.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskManagerController {

    // ── FXML field references ─────────────────────────────────────────────────
    @FXML private VBox          taskFormPane;
    @FXML private TextField     taskTitleField;
    @FXML private ComboBox<Subject> subjectComboBox;
    @FXML private TextArea      taskDescField;
    @FXML private DatePicker    deadlineDatePicker;
    @FXML private TextField     deadlineTimeField;
    @FXML private ComboBox<String> priorityComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private Label         formMessageLabel;
    @FXML private Button        saveTaskBtn;
    @FXML private TableView<Task> tasksTable;
    @FXML private ComboBox<String> filterComboBox;

    // Table columns
    @FXML private TableColumn<Task, String> colTitle;
    @FXML private TableColumn<Task, String> colSubject;
    @FXML private TableColumn<Task, String> colDeadline;
    @FXML private TableColumn<Task, String> colPriority;
    @FXML private TableColumn<Task, String> colStatus;
    @FXML private TableColumn<Task, Void>   colActions;
    // ──────────────────────────────────────────────────────────────────────────

    private User       currentUser;
    private TaskDAO    taskDAO    = new TaskDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();

    // Tracks which task is being edited (null = adding new)
    private Task editingTask = null;

    // Format for showing deadlines in the table
    private static final DateTimeFormatter TABLE_FORMAT =
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    // ════════════════════════════════════════════════════════════════
    // Called by DashboardController to inject the logged-in user
    // ════════════════════════════════════════════════════════════════
    public void setCurrentUser(User user) {
        this.currentUser = user;
        initializeForm();
        loadTasksTable();
    }

    // ════════════════════════════════════════════════════════════════
    // Set up ComboBoxes and table columns
    // ════════════════════════════════════════════════════════════════
    private void initializeForm() {
        // Populate Priority dropdown
        priorityComboBox.setItems(FXCollections.observableArrayList("LOW", "MEDIUM", "HIGH"));
        priorityComboBox.setValue("MEDIUM"); // Default

        // Populate Status dropdown
        statusComboBox.setItems(FXCollections.observableArrayList("PENDING", "IN_PROGRESS", "COMPLETED"));
        statusComboBox.setValue("PENDING"); // Default

        // Populate Subject dropdown from database
        List<Subject> subjects = subjectDAO.getAllSubjectsByUser(currentUser.getUserId());
        subjectComboBox.setItems(FXCollections.observableArrayList(subjects));

        // Filter dropdown
        filterComboBox.setItems(FXCollections.observableArrayList(
            "All", "PENDING", "IN_PROGRESS", "COMPLETED"
        ));
        filterComboBox.setValue("All");

        // ── Set up table columns ──────────────────────────────────
        // PropertyValueFactory maps column to Task getter methods
        // "title" maps to getTitle(), "priority" to getPriority(), etc.
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colPriority.setCellValueFactory(new PropertyValueFactory<>("priority"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Custom cell for deadline (format LocalDateTime nicely)
        colDeadline.setCellValueFactory(data -> {
            LocalDateTime dl = data.getValue().getDeadline();
            String text = (dl != null) ? dl.format(TABLE_FORMAT) : "No deadline";
            return new javafx.beans.property.SimpleStringProperty(text);
        });

        // Custom cell for subject name (need to look it up)
        colSubject.setCellValueFactory(data -> {
            int sid = data.getValue().getSubjectId();
            String name = subjects.stream()
                .filter(s -> s.getSubjectId() == sid)
                .map(Subject::getSubjectName)
                .findFirst().orElse("—");
            return new javafx.beans.property.SimpleStringProperty(name);
        });

        // Color-code status cells
        colStatus.setCellFactory(col -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setText(null); setStyle(""); return; }
                setText(status);
                switch (status) {
                    case "COMPLETED":  setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;"); break;
                    case "IN_PROGRESS":setStyle("-fx-text-fill: #1565c0; -fx-font-weight: bold;"); break;
                    case "PENDING":    setStyle("-fx-text-fill: #e65100; -fx-font-weight: bold;"); break;
                    default:           setStyle("");
                }
            }
        });

        // Color-code priority cells
        colPriority.setCellFactory(col -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String priority, boolean empty) {
                super.updateItem(priority, empty);
                if (empty || priority == null) { setText(null); setStyle(""); return; }
                setText(priority);
                switch (priority) {
                    case "HIGH":   setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;"); break;
                    case "MEDIUM": setStyle("-fx-text-fill: #e65100;"); break;
                    case "LOW":    setStyle("-fx-text-fill: #388e3c;"); break;
                    default:       setStyle("");
                }
            }
        });

        // Actions column: Edit + Delete buttons for each row
        colActions.setCellFactory(col -> new TableCell<Task, Void>() {
            private final Button editBtn   = new Button("✏️ Edit");
            private final Button deleteBtn = new Button("🗑️");
            private final HBox box = new HBox(6, editBtn, deleteBtn);

            {
                // Style the buttons
                editBtn.setStyle("-fx-background-color: #e3f2fd; -fx-text-fill: #1565c0; " +
                                 "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 11px;");
                deleteBtn.setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828; " +
                                   "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 11px;");

                // Edit button: populate form with this task's data
                editBtn.setOnAction(e -> {
                    Task task = getTableView().getItems().get(getIndex());
                    populateFormForEdit(task);
                });

                // Delete button: confirm then delete
                deleteBtn.setOnAction(e -> {
                    Task task = getTableView().getItems().get(getIndex());
                    confirmAndDeleteTask(task);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    // ════════════════════════════════════════════════════════════════
    // Load all tasks into the TableView
    // ════════════════════════════════════════════════════════════════
    private void loadTasksTable() {
        List<Task> tasks = taskDAO.getAllTasksByUser(currentUser.getUserId());
        ObservableList<Task> data = FXCollections.observableArrayList(tasks);
        tasksTable.setItems(data);
    }

    // ════════════════════════════════════════════════════════════════
    // Show the Add Task form panel
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void showAddTaskForm() {
        editingTask = null;           // Reset — we're adding, not editing
        clearForm();
        saveTaskBtn.setText("💾  Save Task");
        taskFormPane.setVisible(true);
        taskFormPane.setManaged(true);
    }

    // ════════════════════════════════════════════════════════════════
    // Hide the form panel
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void hideTaskForm() {
        taskFormPane.setVisible(false);
        taskFormPane.setManaged(false);
        clearForm();
    }

    // ════════════════════════════════════════════════════════════════
    // Save (Add or Update) a task
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void saveTask() {
        // ── Validation ────────────────────────────────────────────
        String title = taskTitleField.getText().trim();
        if (title.isEmpty()) {
            formMessageLabel.setText("❌ Task title is required.");
            return;
        }
        if (deadlineDatePicker.getValue() == null) {
            formMessageLabel.setText("❌ Please select a deadline date.");
            return;
        }

        // ── Parse deadline date + time ────────────────────────────
        LocalDate date = deadlineDatePicker.getValue();
        LocalTime time = LocalTime.of(23, 59); // Default time = end of day
        String timeText = deadlineTimeField.getText().trim();
        if (!timeText.isEmpty()) {
            try {
                time = LocalTime.parse(timeText, DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception e) {
                formMessageLabel.setText("❌ Time format must be HH:MM (e.g. 18:00).");
                return;
            }
        }
        LocalDateTime deadline = LocalDateTime.of(date, time);

        // ── Get selected subject ID ───────────────────────────────
        Subject selectedSubject = subjectComboBox.getValue();
        int subjectId = (selectedSubject != null) ? selectedSubject.getSubjectId() : 0;

        // ── Build Task object ─────────────────────────────────────
        String description = taskDescField.getText().trim();
        String priority    = priorityComboBox.getValue();
        String status      = statusComboBox.getValue();

        boolean success;
        if (editingTask == null) {
            // ── ADD new task ──────────────────────────────────────
            Task newTask = new Task(currentUser.getUserId(), subjectId,
                                    title, description, deadline, priority, status);
            success = taskDAO.addTask(newTask);
            if (success) showSuccess("✅ Task added successfully!");
        } else {
            // ── UPDATE existing task ──────────────────────────────
            editingTask.setTitle(title);
            editingTask.setDescription(description);
            editingTask.setDeadline(deadline);
            editingTask.setPriority(priority);
            editingTask.setStatus(status);
            editingTask.setSubjectId(subjectId);
            success = taskDAO.updateTask(editingTask);
            if (success) showSuccess("✅ Task updated successfully!");
        }

        if (success) {
            loadTasksTable(); // Refresh table
            hideTaskForm();
        } else {
            formMessageLabel.setText("❌ Failed to save task. Try again.");
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Populate form with existing task data for editing
    // ════════════════════════════════════════════════════════════════
    private void populateFormForEdit(Task task) {
        editingTask = task;
        taskTitleField.setText(task.getTitle());
        taskDescField.setText(task.getDescription());
        priorityComboBox.setValue(task.getPriority());
        statusComboBox.setValue(task.getStatus());

        if (task.getDeadline() != null) {
            deadlineDatePicker.setValue(task.getDeadline().toLocalDate());
            deadlineTimeField.setText(task.getDeadline().toLocalTime()
                .format(DateTimeFormatter.ofPattern("HH:mm")));
        }

        // Select matching subject in combo
        subjectComboBox.getItems().stream()
            .filter(s -> s.getSubjectId() == task.getSubjectId())
            .findFirst()
            .ifPresent(subjectComboBox::setValue);

        saveTaskBtn.setText("💾  Update Task");
        taskFormPane.setVisible(true);
        taskFormPane.setManaged(true);
    }

    // ════════════════════════════════════════════════════════════════
    // Confirm deletion and delete a task
    // ════════════════════════════════════════════════════════════════
    private void confirmAndDeleteTask(Task task) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Task");
        confirm.setHeaderText("Delete \"" + task.getTitle() + "\"?");
        confirm.setContentText("This action cannot be undone.");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean ok = taskDAO.deleteTask(task.getTaskId(), currentUser.getUserId());
                if (ok) {
                    loadTasksTable();
                    showSuccess("✅ Task deleted.");
                }
            }
        });
    }

    // ════════════════════════════════════════════════════════════════
    // Filter tasks by status
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void filterTasks() {
        String filter = filterComboBox.getValue();
        List<Task> all = taskDAO.getAllTasksByUser(currentUser.getUserId());

        if (filter == null || filter.equals("All")) {
            tasksTable.setItems(FXCollections.observableArrayList(all));
        } else {
            ObservableList<Task> filtered = FXCollections.observableArrayList();
            for (Task t : all) {
                if (t.getStatus().equals(filter)) filtered.add(t);
            }
            tasksTable.setItems(filtered);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void clearForm() {
        taskTitleField.clear();
        taskDescField.clear();
        deadlineTimeField.clear();
        deadlineDatePicker.setValue(null);
        subjectComboBox.setValue(null);
        priorityComboBox.setValue("MEDIUM");
        statusComboBox.setValue("PENDING");
        formMessageLabel.setText("");
    }

    private void showSuccess(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Success");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }
}
