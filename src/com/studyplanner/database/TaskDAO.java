// ============================================================
// File: src/com/studyplanner/database/TaskDAO.java
// PURPOSE: Handles ALL database operations for tasks.
// CRUD = Create, Read, Update, Delete
// ============================================================

package com.studyplanner.database;

import com.studyplanner.model.Task;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    private Connection conn = DBConnection.getConnection();

    // ════════════════════════════════════════════════════════════════
    // CREATE: Add a new task to database
    // ════════════════════════════════════════════════════════════════
    public boolean addTask(Task task) {
        String sql = "INSERT INTO tasks (user_id, subject_id, title, description, deadline, priority, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, task.getUserId());
            // subject_id can be 0 if no subject selected — store as NULL
            if (task.getSubjectId() > 0)
                stmt.setInt(2, task.getSubjectId());
            else
                stmt.setNull(2, Types.INTEGER);
            stmt.setString(3, task.getTitle());
            stmt.setString(4, task.getDescription());
            // Convert LocalDateTime to SQL Timestamp
            if (task.getDeadline() != null)
                stmt.setTimestamp(5, Timestamp.valueOf(task.getDeadline()));
            else
                stmt.setNull(5, Types.TIMESTAMP);
            stmt.setString(6, task.getPriority());
            stmt.setString(7, task.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Add task failed: " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // READ: Get ALL tasks for a specific user
    // ════════════════════════════════════════════════════════════════
    public List<Task> getAllTasksByUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        // ORDER BY deadline so soonest tasks appear first
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY deadline ASC";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapRowToTask(rs)); // Convert each DB row to Task object
            }
        } catch (SQLException e) {
            System.out.println("❌ Get tasks failed: " + e.getMessage());
        }
        return tasks;
    }

    // ════════════════════════════════════════════════════════════════
    // READ: Get only TODAY's tasks for the dashboard
    // ════════════════════════════════════════════════════════════════
    public List<Task> getTodaysTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        // DATE(deadline) = CURDATE() matches only today's date
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND DATE(deadline) = CURDATE() "
                   + "ORDER BY deadline ASC";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapRowToTask(rs));
            }
        } catch (SQLException e) {
            System.out.println("❌ Get today's tasks failed: " + e.getMessage());
        }
        return tasks;
    }

    // ════════════════════════════════════════════════════════════════
    // READ: Get OVERDUE tasks (deadline passed, not completed)
    // ════════════════════════════════════════════════════════════════
    public List<Task> getOverdueTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? "
                   + "AND deadline < NOW() AND status != 'COMPLETED' "
                   + "ORDER BY deadline ASC";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapRowToTask(rs));
            }
        } catch (SQLException e) {
            System.out.println("❌ Get overdue tasks failed: " + e.getMessage());
        }
        return tasks;
    }

    // ════════════════════════════════════════════════════════════════
    // READ: Count tasks by status (for dashboard stats)
    // ════════════════════════════════════════════════════════════════
    public int countTasksByStatus(int userId, String status) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND status = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, status);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("❌ Count tasks failed: " + e.getMessage());
        }
        return 0;
    }

    // ════════════════════════════════════════════════════════════════
    // UPDATE: Edit an existing task
    // ════════════════════════════════════════════════════════════════
    public boolean updateTask(Task task) {
        String sql = "UPDATE tasks SET subject_id=?, title=?, description=?, "
                   + "deadline=?, priority=?, status=? WHERE task_id=? AND user_id=?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            if (task.getSubjectId() > 0)
                stmt.setInt(1, task.getSubjectId());
            else
                stmt.setNull(1, Types.INTEGER);
            stmt.setString(2, task.getTitle());
            stmt.setString(3, task.getDescription());
            if (task.getDeadline() != null)
                stmt.setTimestamp(4, Timestamp.valueOf(task.getDeadline()));
            else
                stmt.setNull(4, Types.TIMESTAMP);
            stmt.setString(5, task.getPriority());
            stmt.setString(6, task.getStatus());
            stmt.setInt(7, task.getTaskId());
            stmt.setInt(8, task.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Update task failed: " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // DELETE: Remove a task by its ID
    // ════════════════════════════════════════════════════════════════
    public boolean deleteTask(int taskId, int userId) {
        String sql = "DELETE FROM tasks WHERE task_id = ? AND user_id = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, taskId);
            stmt.setInt(2, userId); // Security: user can only delete their OWN tasks
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Delete task failed: " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // HELPER: Convert a ResultSet row into a Task object
    // Called by all READ methods above
    // ════════════════════════════════════════════════════════════════
    private Task mapRowToTask(ResultSet rs) throws SQLException {
        // Get deadline — could be NULL in database
        Timestamp deadlineTs = rs.getTimestamp("deadline");
        LocalDateTime deadline = (deadlineTs != null) ? deadlineTs.toLocalDateTime() : null;

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = (createdTs != null) ? createdTs.toLocalDateTime() : null;

        return new Task(
            rs.getInt("task_id"),
            rs.getInt("user_id"),
            rs.getInt("subject_id"),
            rs.getString("title"),
            rs.getString("description"),
            deadline,
            rs.getString("priority"),
            rs.getString("status"),
            createdAt
        );
    }
}
