// ============================================================
// File: src/com/studyplanner/model/Subject.java
// PURPOSE: Model class representing a subject/course.
// Mirrors the 'subjects' table in MySQL.
// ============================================================

package com.studyplanner.model;

import java.time.LocalDateTime;

public class Subject {

    private int           subjectId;
    private int           userId;
    private String        subjectName;
    private String        description;
    private LocalDateTime createdAt;

    // ── Constructor for NEW subject ───────────────────────────────────────────
    public Subject(int userId, String subjectName, String description) {
        this.userId      = userId;
        this.subjectName = subjectName;
        this.description = description;
    }

    // ── Constructor for loading FROM database ─────────────────────────────────
    public Subject(int subjectId, int userId, String subjectName,
                   String description, LocalDateTime createdAt) {
        this.subjectId   = subjectId;
        this.userId      = userId;
        this.subjectName = subjectName;
        this.description = description;
        this.createdAt   = createdAt;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int           getSubjectId()   { return subjectId;   }
    public int           getUserId()      { return userId;      }
    public String        getSubjectName() { return subjectName; }
    public String        getDescription() { return description; }
    public LocalDateTime getCreatedAt()   { return createdAt;   }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setSubjectId(int id)           { this.subjectId   = id;          }
    public void setSubjectName(String name)    { this.subjectName = name;        }
    public void setDescription(String desc)    { this.description = desc;        }

    // toString used by ComboBox to display subject name automatically
    @Override
    public String toString() {
        return subjectName;
    }
}
