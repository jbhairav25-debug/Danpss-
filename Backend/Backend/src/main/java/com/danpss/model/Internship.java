package com.danpss.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Internship — maps to the `internships` table.
 */
public class Internship {

    public enum WorkMode { ON_SITE, REMOTE, HYBRID }
    public enum Status   { ACTIVE, CLOSED, DRAFT }

    private int           internshipId;
    private int           postedBy;
    private String        postedByRole;
    private String        title;
    private String        company;
    private String        industry;
    private String        location;
    private WorkMode      workMode;
    private BigDecimal    stipend;
    private int           durationMonths;
    private String        description;
    private String        requirements;
    private String        requiredSkills;
    private double        minCgpa;
    private String        eligibleYears;    // comma-separated grad years
    private String        eligibleDepts;
    private int           openings;
    private LocalDate     deadline;
    private boolean       ppoAvailable;
    private Status        status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient
    private String postedByName;
    private int    applicationCount;
    private int    matchScore;

    public Internship() {
        this.workMode      = WorkMode.ON_SITE;
        this.status        = Status.ACTIVE;
        this.openings      = 1;
        this.durationMonths = 2;
    }

    // ── Getters & Setters ────────────────────────────────────────────────

    public int          getInternshipId()              { return internshipId; }
    public void         setInternshipId(int v)         { this.internshipId = v; }

    public int          getPostedBy()                  { return postedBy; }
    public void         setPostedBy(int v)             { this.postedBy = v; }

    public String       getPostedByRole()              { return postedByRole; }
    public void         setPostedByRole(String v)      { this.postedByRole = v; }

    public String       getTitle()                     { return title; }
    public void         setTitle(String v)             { this.title = v; }

    public String       getCompany()                   { return company; }
    public void         setCompany(String v)           { this.company = v; }

    public String       getIndustry()                  { return industry; }
    public void         setIndustry(String v)          { this.industry = v; }

    public String       getLocation()                  { return location; }
    public void         setLocation(String v)          { this.location = v; }

    public WorkMode     getWorkMode()                  { return workMode; }
    public void         setWorkMode(WorkMode v)        { this.workMode = v; }

    public BigDecimal   getStipend()                   { return stipend; }
    public void         setStipend(BigDecimal v)       { this.stipend = v; }

    public int          getDurationMonths()            { return durationMonths; }
    public void         setDurationMonths(int v)       { this.durationMonths = v; }

    public String       getDescription()               { return description; }
    public void         setDescription(String v)       { this.description = v; }

    public String       getRequirements()              { return requirements; }
    public void         setRequirements(String v)      { this.requirements = v; }

    public String       getRequiredSkills()            { return requiredSkills; }
    public void         setRequiredSkills(String v)    { this.requiredSkills = v; }

    public double       getMinCgpa()                   { return minCgpa; }
    public void         setMinCgpa(double v)           { this.minCgpa = v; }

    public String       getEligibleYears()             { return eligibleYears; }
    public void         setEligibleYears(String v)     { this.eligibleYears = v; }

    public String       getEligibleDepts()             { return eligibleDepts; }
    public void         setEligibleDepts(String v)     { this.eligibleDepts = v; }

    public int          getOpenings()                  { return openings; }
    public void         setOpenings(int v)             { this.openings = v; }

    public LocalDate    getDeadline()                  { return deadline; }
    public void         setDeadline(LocalDate v)       { this.deadline = v; }

    public boolean      isPpoAvailable()               { return ppoAvailable; }
    public void         setPpoAvailable(boolean v)     { this.ppoAvailable = v; }

    public Status       getStatus()                    { return status; }
    public void         setStatus(Status v)            { this.status = v; }

    public LocalDateTime getCreatedAt()                        { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)         { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()                        { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v)         { this.updatedAt = v; }

    public String       getPostedByName()              { return postedByName; }
    public void         setPostedByName(String v)      { this.postedByName = v; }

    public int          getApplicationCount()          { return applicationCount; }
    public void         setApplicationCount(int v)     { this.applicationCount = v; }

    public int          getMatchScore()                { return matchScore; }
    public void         setMatchScore(int v)           { this.matchScore = v; }

    public String[] getRequiredSkillsArray() {
        if (requiredSkills == null || requiredSkills.isBlank()) return new String[0];
        String[] arr = requiredSkills.split(",");
        for (int i = 0; i < arr.length; i++) arr[i] = arr[i].trim().toLowerCase();
        return arr;
    }

    @Override
    public String toString() {
        return "Internship{id=" + internshipId + ", title='" + title + "', company='" + company + "'}";
    }
}
