package com.danpss.model;

import java.time.LocalDateTime;

/**
 * Mentorship — maps to the `mentorships` table.
 */
public class Mentorship {

    public enum Status { PENDING, ACTIVE, COMPLETED, REJECTED }

    private int           mentorshipId;
    private int           studentId;
    private int           alumniId;
    private Status        status;
    private String        message;
    private String        focusAreas;
    private int           sessionsDone;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Integer       studentRating;
    private String        studentReview;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient — loaded via JOIN
    private String studentName;
    private String studentDept;
    private String studentEmail;
    private String alumniName;
    private String alumniCompany;
    private String alumniDesignation;

    public Mentorship() {
        this.status = Status.PENDING;
    }

    // ── Getters & Setters ────────────────────────────────────────────────

    public int           getMentorshipId()               { return mentorshipId; }
    public void          setMentorshipId(int v)          { this.mentorshipId = v; }

    public int           getStudentId()                  { return studentId; }
    public void          setStudentId(int v)             { this.studentId = v; }

    public int           getAlumniId()                   { return alumniId; }
    public void          setAlumniId(int v)              { this.alumniId = v; }

    public Status        getStatus()                     { return status; }
    public void          setStatus(Status v)             { this.status = v; }

    public String        getMessage()                    { return message; }
    public void          setMessage(String v)            { this.message = v; }

    public String        getFocusAreas()                 { return focusAreas; }
    public void          setFocusAreas(String v)         { this.focusAreas = v; }

    public int           getSessionsDone()               { return sessionsDone; }
    public void          setSessionsDone(int v)          { this.sessionsDone = v; }

    public LocalDateTime getStartedAt()                  { return startedAt; }
    public void          setStartedAt(LocalDateTime v)   { this.startedAt = v; }

    public LocalDateTime getEndedAt()                    { return endedAt; }
    public void          setEndedAt(LocalDateTime v)     { this.endedAt = v; }

    public Integer       getStudentRating()              { return studentRating; }
    public void          setStudentRating(Integer v)     { this.studentRating = v; }

    public String        getStudentReview()              { return studentReview; }
    public void          setStudentReview(String v)      { this.studentReview = v; }

    public LocalDateTime getCreatedAt()                  { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)   { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()                  { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    public String        getStudentName()                { return studentName; }
    public void          setStudentName(String v)        { this.studentName = v; }

    public String        getStudentDept()                { return studentDept; }
    public void          setStudentDept(String v)        { this.studentDept = v; }

    public String        getStudentEmail()               { return studentEmail; }
    public void          setStudentEmail(String v)       { this.studentEmail = v; }

    public String        getAlumniName()                 { return alumniName; }
    public void          setAlumniName(String v)         { this.alumniName = v; }

    public String        getAlumniCompany()              { return alumniCompany; }
    public void          setAlumniCompany(String v)      { this.alumniCompany = v; }

    public String        getAlumniDesignation()          { return alumniDesignation; }
    public void          setAlumniDesignation(String v)  { this.alumniDesignation = v; }

    @Override
    public String toString() {
        return "Mentorship{id=" + mentorshipId + ", studentId=" + studentId
             + ", alumniId=" + alumniId + ", status=" + status + "}";
    }
}
