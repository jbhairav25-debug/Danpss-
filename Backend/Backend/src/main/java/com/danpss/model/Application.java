package com.danpss.model;

import java.time.LocalDateTime;

/**
 * Application — maps to the `applications` table.
 * Represents a student applying for a Job or Internship.
 */
public class Application {

    public enum OpportunityType { JOB, INTERNSHIP }
    public enum Status {
        APPLIED, SHORTLISTED, INTERVIEW, OFFERED, REJECTED, WITHDRAWN
    }

    private int              applicationId;
    private int              studentId;
    private int              opportunityId;
    private OpportunityType  opportunityType;
    private String           coverLetter;
    private String           resumePath;
    private Status           status;
    private LocalDateTime    appliedAt;
    private LocalDateTime    updatedAt;
    private String           officerNotes;

    // Transient — loaded via JOIN
    private String studentName;
    private String studentEmail;
    private String studentDept;
    private double studentCgpa;
    private String opportunityTitle;
    private String companyName;

    public Application() {
        this.status = Status.APPLIED;
    }

    // ── Getters & Setters ────────────────────────────────────────────────

    public int             getApplicationId()              { return applicationId; }
    public void            setApplicationId(int v)         { this.applicationId = v; }

    public int             getStudentId()                  { return studentId; }
    public void            setStudentId(int v)             { this.studentId = v; }

    public int             getOpportunityId()              { return opportunityId; }
    public void            setOpportunityId(int v)         { this.opportunityId = v; }

    public OpportunityType getOpportunityType()            { return opportunityType; }
    public void            setOpportunityType(OpportunityType v){ this.opportunityType = v; }

    public String          getCoverLetter()                { return coverLetter; }
    public void            setCoverLetter(String v)        { this.coverLetter = v; }

    public String          getResumePath()                 { return resumePath; }
    public void            setResumePath(String v)         { this.resumePath = v; }

    public Status          getStatus()                     { return status; }
    public void            setStatus(Status v)             { this.status = v; }

    public LocalDateTime   getAppliedAt()                  { return appliedAt; }
    public void            setAppliedAt(LocalDateTime v)   { this.appliedAt = v; }

    public LocalDateTime   getUpdatedAt()                  { return updatedAt; }
    public void            setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    public String          getOfficerNotes()               { return officerNotes; }
    public void            setOfficerNotes(String v)       { this.officerNotes = v; }

    public String          getStudentName()                { return studentName; }
    public void            setStudentName(String v)        { this.studentName = v; }

    public String          getStudentEmail()               { return studentEmail; }
    public void            setStudentEmail(String v)       { this.studentEmail = v; }

    public String          getStudentDept()                { return studentDept; }
    public void            setStudentDept(String v)        { this.studentDept = v; }

    public double          getStudentCgpa()                { return studentCgpa; }
    public void            setStudentCgpa(double v)        { this.studentCgpa = v; }

    public String          getOpportunityTitle()           { return opportunityTitle; }
    public void            setOpportunityTitle(String v)   { this.opportunityTitle = v; }

    public String          getCompanyName()                { return companyName; }
    public void            setCompanyName(String v)        { this.companyName = v; }

    @Override
    public String toString() {
        return "Application{id=" + applicationId + ", studentId=" + studentId
             + ", type=" + opportunityType + ", status=" + status + "}";
    }
}
