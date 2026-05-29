// ============================================================
// File: src/com/studyplanner/model/Task.java
// PURPOSE: Model class representing a study task.
// Mirrors the 'tasks' table in MySQL database.
// ============================================================

package com.studyplanner.model;

import java.time.LocalDateTime;

public class Task {

    // ── Fields matching database columns ─────────────────────────────────────
    private int           taskId;
    private int           userId;
    private int           subjectId;
    private String        title;
    private String        description;
    private LocalDateTime deadline;
    private String        priority;   // "LOW", "MEDIUM", "HIGH"
    private String        status;     // "PENDING", "IN_PROGRESS", "COMPLETED"
    private LocalDateTime createdAt;
    // ──────────────────────────────────────────────────────────────────────────

    // ── Constructor for creating a NEW task (no id yet) ───────────────────────
    public Task(int userId, int subjectId, String title, String description,
                LocalDateTime deadline, String priority, String status) {
        this.userId      = userId;
        this.subjectId   = subjectId;
        this.title       = title;
        this.description = description;
        this.deadline    = deadline;
        this.priority    = priority;
        this.status      = status;
    }

    // ── Constructor for loading a task FROM the database ──────────────────────
    public Task(int taskId, int userId, int subjectId, String title, String description,
                LocalDateTime deadline, String priority, String status, LocalDateTime createdAt) {
        this.taskId      = taskId;
        this.userId      = userId;
        this.subjectId   = subjectId;
        this.title       = title;
        this.description = description;
        this.deadline    = deadline;
        this.priority    = priority;
        this.status      = status;
        this.createdAt   = createdAt;
    }

    // ── Helper: is this task overdue? ─────────────────────────────────────────
    public boolean isOverdue() {
        return deadline != null
            && LocalDateTime.now().isAfter(deadline)
            && !status.equals("COMPLETED");
    }

    // ── Helper: is deadline today? ────────────────────────────────────────────
    public boolean isDueToday() {
        if (deadline == null) return false;
        java.time.LocalDate today = java.time.LocalDate.now();
        return deadline.toLocalDate().equals(today);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int           getTaskId()     { return taskId;      }
    public int           getUserId()     { return userId;      }
    public int           getSubjectId()  { return subjectId;   }
    public String        getTitle()      { return title;        }
    public String        getDescription(){ return description;  }
    public LocalDateTime getDeadline()   { return deadline;     }
    public String        getPriority()   { return priority;     }
    public String        getStatus()     { return status;       }
    public LocalDateTime getCreatedAt()  { return createdAt;    }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setTaskId(int taskId)              { this.taskId      = taskId;      }
    public void setTitle(String title)             { this.title       = title;       }
    public void setDescription(String description) { this.description = description; }
    public void setDeadline(LocalDateTime deadline){ this.deadline    = deadline;    }
    public void setPriority(String priority)       { this.priority    = priority;    }
    public void setStatus(String status)           { this.status      = status;      }
    public void setSubjectId(int subjectId)        { this.subjectId   = subjectId;   }

    @Override
    public String toString() {
        return "Task{id=" + taskId + ", title='" + title + "', status=" + status + "}";
    }
}
