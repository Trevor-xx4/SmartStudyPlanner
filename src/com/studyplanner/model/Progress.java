// ============================================================
// File: src/com/studyplanner/model/Progress.java
// PURPOSE: Model class representing syllabus progress per subject.
// Mirrors the 'progress' table in MySQL.
// ============================================================

package com.studyplanner.model;

public class Progress {

    private int    progressId;
    private int    userId;
    private int    subjectId;
    private String subjectName;   // joined from subjects table for display
    private int    totalTopics;
    private int    completedTopics;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Progress(int progressId, int userId, int subjectId,
                    String subjectName, int totalTopics, int completedTopics) {
        this.progressId      = progressId;
        this.userId          = userId;
        this.subjectId       = subjectId;
        this.subjectName     = subjectName;
        this.totalTopics     = totalTopics;
        this.completedTopics = completedTopics;
    }

    // ── Calculate completion percentage (0.0 to 1.0) for ProgressBar ─────────
    public double getCompletionPercentage() {
        if (totalTopics == 0) return 0.0;
        return (double) completedTopics / totalTopics;
    }

    // ── Get percentage as readable string e.g. "75%" ─────────────────────────
    public String getPercentageString() {
        return String.format("%.0f%%", getCompletionPercentage() * 100);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int    getProgressId()      { return progressId;      }
    public int    getUserId()          { return userId;          }
    public int    getSubjectId()       { return subjectId;       }
    public String getSubjectName()     { return subjectName;     }
    public int    getTotalTopics()     { return totalTopics;     }
    public int    getCompletedTopics() { return completedTopics; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setTotalTopics(int total)         { this.totalTopics     = total;     }
    public void setCompletedTopics(int completed) { this.completedTopics = completed; }
}
