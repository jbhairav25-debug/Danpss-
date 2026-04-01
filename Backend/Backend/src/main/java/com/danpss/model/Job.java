package com.danpss.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Job — maps to the `jobs` table.
 */
public class Job {

    public enum WorkMode { ON_SITE, REMOTE, HYBRID }
    public enum JobType  { FULL_TIME, PART_TIME, CONTRACT }
    public enum Status   { ACTIVE, CLOSED, DRAFT }

    private int          jobId;
    private int          postedBy;
    private String       postedByRole;       // "ALUMNI" or "OFFICER"
    private String       title;
    private String       company;
    private String       industry;
    private String       location;
    private WorkMode     workMode;
    private JobType      jobType;
    private BigDecimal   salaryMin;
    private BigDecimal   salaryMax;
    private String       description;
    private String       requirements;
    private String       requiredSkills;     // comma-separated
    private double       minCgpa;
    private int          minGradYear;
    private int          maxGradYear;
    private String       eligibleDepts;      // comma-separated
    private int          openings;
    private LocalDate    deadline;
    private Status       status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient
    private String       postedByName;
    private int          applicationCount;
    private int          matchScore;         // computed by RecommendationService

    public Job() {
        this.workMode = WorkMode.ON_SITE;
        this.jobType  = JobType.FULL_TIME;
        this.status   = Status.ACTIVE;
        this.openings = 1;
    }

    // ── Getters & Setters ────────────────────────────────────────────────

    public int         getJobId()               { return jobId; }
    public void        setJobId(int v)           { this.jobId = v; }

    public int         getPostedBy()             { return postedBy; }
    public void        setPostedBy(int v)        { this.postedBy = v; }

    public String      getPostedByRole()         { return postedByRole; }
    public void        setPostedByRole(String v) { this.postedByRole = v; }

    public String      getTitle()                { return title; }
    public void        setTitle(String v)        { this.title = v; }

    public String      getCompany()              { return company; }
    public void        setCompany(String v)      { this.company = v; }

    public String      getIndustry()             { return industry; }
    public void        setIndustry(String v)     { this.industry = v; }

    public String      getLocation()             { return location; }
    public void        setLocation(String v)     { this.location = v; }

    public WorkMode    getWorkMode()             { return workMode; }
    public void        setWorkMode(WorkMode v)   { this.workMode = v; }

    public JobType     getJobType()              { return jobType; }
    public void        setJobType(JobType v)     { this.jobType = v; }

    public BigDecimal  getSalaryMin()            { return salaryMin; }
    public void        setSalaryMin(BigDecimal v){ this.salaryMin = v; }

    public BigDecimal  getSalaryMax()            { return salaryMax; }
    public void        setSalaryMax(BigDecimal v){ this.salaryMax = v; }

    public String      getDescription()          { return description; }
    public void        setDescription(String v)  { this.description = v; }

    public String      getRequirements()         { return requirements; }
    public void        setRequirements(String v) { this.requirements = v; }

    public String      getRequiredSkills()       { return requiredSkills; }
    public void        setRequiredSkills(String v){ this.requiredSkills = v; }

    public double      getMinCgpa()              { return minCgpa; }
    public void        setMinCgpa(double v)      { this.minCgpa = v; }

    public int         getMinGradYear()          { return minGradYear; }
    public void        setMinGradYear(int v)     { this.minGradYear = v; }

    public int         getMaxGradYear()          { return maxGradYear; }
    public void        setMaxGradYear(int v)     { this.maxGradYear = v; }

    public String      getEligibleDepts()        { return eligibleDepts; }
    public void        setEligibleDepts(String v){ this.eligibleDepts = v; }

    public int         getOpenings()             { return openings; }
    public void        setOpenings(int v)        { this.openings = v; }

    public LocalDate   getDeadline()             { return deadline; }
    public void        setDeadline(LocalDate v)  { this.deadline = v; }

    public Status      getStatus()               { return status; }
    public void        setStatus(Status v)       { this.status = v; }

    public LocalDateTime getCreatedAt()                  { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)   { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()                  { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    public String      getPostedByName()         { return postedByName; }
    public void        setPostedByName(String v) { this.postedByName = v; }

    public int         getApplicationCount()     { return applicationCount; }
    public void        setApplicationCount(int v){ this.applicationCount = v; }

    public int         getMatchScore()           { return matchScore; }
    public void        setMatchScore(int v)      { this.matchScore = v; }

    /** Returns required skills as lowercase trimmed array. */
    public String[] getRequiredSkillsArray() {
        if (requiredSkills == null || requiredSkills.isBlank()) return new String[0];
        String[] arr = requiredSkills.split(",");
        for (int i = 0; i < arr.length; i++) arr[i] = arr[i].trim().toLowerCase();
        return arr;
    }

    /** Returns eligible departments as trimmed array. */
    public String[] getEligibleDeptsArray() {
        if (eligibleDepts == null || eligibleDepts.isBlank()) return new String[0];
        String[] arr = eligibleDepts.split(",");
        for (int i = 0; i < arr.length; i++) arr[i] = arr[i].trim();
        return arr;
    }

    @Override
    public String toString() {
        return "Job{jobId=" + jobId + ", title='" + title + "', company='" + company + "'}";
    }
}
