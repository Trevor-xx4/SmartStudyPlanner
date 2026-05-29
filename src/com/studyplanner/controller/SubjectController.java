// ============================================================
// File: src/com/studyplanner/controller/SubjectController.java
// PURPOSE: Controller for the Subjects screen.
//   - Add new subjects
//   - View all subjects in a table
//   - Delete subjects
// ============================================================

package com.studyplanner.controller;

import com.studyplanner.database.ProgressDAO;
import com.studyplanner.database.SubjectDAO;
import com.studyplanner.model.Subject;
import com.studyplanner.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SubjectController {

    @FXML private TextField  subjectNameField;
    @FXML private TextField  totalTopicsField;
    @FXML private TextField  subjectDescField;
    @FXML private Label      subjectMsgLabel;
    @FXML private TableView<Subject> subjectsTable;

    @FXML private TableColumn<Subject, String> colSubjectName;
    @FXML private TableColumn<Subject, String> colDescription;
    @FXML private TableColumn<Subject, String> colCreatedAt;
    @FXML private TableColumn<Subject, Void>   colSubjectAction;

    private User        currentUser;
    private SubjectDAO  subjectDAO  = new SubjectDAO();
    private ProgressDAO progressDAO = new ProgressDAO();

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy");

    // Called by DashboardController
    public void setCurrentUser(User user) {
        this.currentUser = user;
        setupColumns();
        loadSubjects();
    }

    // ════════════════════════════════════════════════════════════════
    // Set up table column bindings
    // ════════════════════════════════════════════════════════════════
    private void setupColumns() {
        colSubjectName.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getSubjectName()));
        colDescription.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getDescription() != null
                ? d.getValue().getDescription() : "—"));
        colCreatedAt.setCellValueFactory(d -> {
            if (d.getValue().getCreatedAt() == null)
                return new SimpleStringProperty("—");
            return new SimpleStringProperty(d.getValue().getCreatedAt().format(FMT));
        });

        // Delete button in each row
        colSubjectAction.setCellFactory(col -> new TableCell<Subject, Void>() {
            private final Button delBtn = new Button("🗑️ Delete");

            {
                delBtn.setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828; " +
                                "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 11px;");
                delBtn.setOnAction(e -> {
                    Subject s = getTableView().getItems().get(getIndex());
                    confirmDelete(s);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : delBtn);
            }
        });
    }

    // ════════════════════════════════════════════════════════════════
    // Load all subjects from DB into the table
    // ════════════════════════════════════════════════════════════════
    private void loadSubjects() {
        List<Subject> subjects = subjectDAO.getAllSubjectsByUser(currentUser.getUserId());
        subjectsTable.setItems(FXCollections.observableArrayList(subjects));
    }

    // ════════════════════════════════════════════════════════════════
    // Handle Add Subject button click
    // ════════════════════════════════════════════════════════════════
    @FXML
    private void addSubject() {
        String name  = subjectNameField.getText().trim();
        String desc  = subjectDescField.getText().trim();
        String topicsStr = totalTopicsField.getText().trim();

        // Validation
        if (name.isEmpty()) {
            subjectMsgLabel.setText("❌ Subject name is required.");
            return;
        }
        if (topicsStr.isEmpty()) {
            subjectMsgLabel.setText("❌ Total topics count is required.");
            return;
        }

        int totalTopics;
        try {
            totalTopics = Integer.parseInt(topicsStr);
            if (totalTopics <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            subjectMsgLabel.setText("❌ Total topics must be a positive number.");
            return;
        }

        // Save subject to DB
        Subject newSubject = new Subject(currentUser.getUserId(), name, desc);
        boolean saved = subjectDAO.addSubject(newSubject);

        if (saved) {
            // Now get the new subject's ID to create a progress entry
            List<Subject> updated = subjectDAO.getAllSubjectsByUser(currentUser.getUserId());
            // Find the newly inserted subject (last one with this name)
            updated.stream()
                .filter(s -> s.getSubjectName().equals(name))
                .findFirst()
                .ifPresent(s -> progressDAO.addProgress(
                    currentUser.getUserId(), s.getSubjectId(), totalTopics
                ));

            subjectMsgLabel.setStyle("-fx-text-fill: #2e7d32;");
            subjectMsgLabel.setText("✅ Subject added successfully!");
            subjectNameField.clear();
            subjectDescField.clear();
            totalTopicsField.clear();
            loadSubjects();
        } else {
            subjectMsgLabel.setText("❌ Failed to add subject. Try again.");
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Confirm and delete a subject
    // ════════════════════════════════════════════════════════════════
    private void confirmDelete(Subject subject) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Subject");
        confirm.setHeaderText("Delete \"" + subject.getSubjectName() + "\"?");
        confirm.setContentText(
            "⚠️ This will also delete all tasks and progress linked to this subject!\n" +
            "This action cannot be undone."
        );
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                subjectDAO.deleteSubject(subject.getSubjectId(), currentUser.getUserId());
                loadSubjects();
                subjectMsgLabel.setStyle("-fx-text-fill: #2e7d32;");
                subjectMsgLabel.setText("✅ Subject deleted.");
            }
        });
    }
}
