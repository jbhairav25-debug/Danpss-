package com.danpss.model;

import java.time.LocalDateTime;

/**
 * Alumni — maps to the `alumni` table.
 */
public class Alumni {

    private int           alumniId;
    private int           userId;
    private String        fullName;
    private String        rollNumber;
    private String        department;
    private int           graduationYear;
    private String        currentCompany;
    private String        currentDesignation;
    private String        industry;
    private int           experienceYears;
    private String        city;
    private String        phone;
    private String        linkedinUrl;
    private String        skills;          // comma-separated
    private String        bio;
    private String        profilePhoto;
    private boolean       mentor;
    private int           mentorCapacity;
    private boolean       verified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient
    private String email;
    private int    activeMenteeCount;  // loaded separately

    public Alumni() {}

    // ── Getters & Setters ────────────────────────────────────────────────

    public int    getAlumniId()                  { return alumniId; }
    public void   setAlumniId(int v)             { this.alumniId = v; }

    public int    getUserId()                    { return userId; }
    public void   setUserId(int v)               { this.userId = v; }

    public String getFullName()                  { return fullName; }
    public void   setFullName(String v)          { this.fullName = v; }

    public String getRollNumber()                { return rollNumber; }
    public void   setRollNumber(String v)        { this.rollNumber = v; }

    public String getDepartment()                { return department; }
    public void   setDepartment(String v)        { this.department = v; }

    public int    getGraduationYear()            { return graduationYear; }
    public void   setGraduationYear(int v)       { this.graduationYear = v; }

    public String getCurrentCompany()            { return currentCompany; }
    public void   setCurrentCompany(String v)    { this.currentCompany = v; }

    public String getCurrentDesignation()        { return currentDesignation; }
    public void   setCurrentDesignation(String v){ this.currentDesignation = v; }

    public String getIndustry()                  { return industry; }
    public void   setIndustry(String v)          { this.industry = v; }

    public int    getExperienceYears()           { return experienceYears; }
    public void   setExperienceYears(int v)      { this.experienceYears = v; }

    public String getCity()                      { return city; }
    public void   setCity(String v)              { this.city = v; }

    public String getPhone()                     { return phone; }
    public void   setPhone(String v)             { this.phone = v; }

    public String getLinkedinUrl()               { return linkedinUrl; }
    public void   setLinkedinUrl(String v)       { this.linkedinUrl = v; }

    public String getSkills()                    { return skills; }
    public void   setSkills(String v)            { this.skills = v; }

    public String getBio()                       { return bio; }
    public void   setBio(String v)               { this.bio = v; }

    public String getProfilePhoto()              { return profilePhoto; }
    public void   setProfilePhoto(String v)      { this.profilePhoto = v; }

    public boolean isMentor()                    { return mentor; }
    public void    setMentor(boolean v)          { this.mentor = v; }

    public int    getMentorCapacity()            { return mentorCapacity; }
    public void   setMentorCapacity(int v)       { this.mentorCapacity = v; }

    public boolean isVerified()                  { return verified; }
    public void    setVerified(boolean v)        { this.verified = v; }

    public LocalDateTime getCreatedAt()                  { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)   { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()                  { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    public String getEmail()                     { return email; }
    public void   setEmail(String v)             { this.email = v; }

    public int    getActiveMenteeCount()         { return activeMenteeCount; }
    public void   setActiveMenteeCount(int v)    { this.activeMenteeCount = v; }

    /** Returns true if this alumni can accept more mentees. */
    public boolean canAcceptMentee() {
        return mentor && activeMenteeCount < mentorCapacity;
    }

    public String[] getSkillsArray() {
        if (skills == null || skills.isBlank()) return new String[0];
        String[] arr = skills.split(",");
        for (int i = 0; i < arr.length; i++) arr[i] = arr[i].trim().toLowerCase();
        return arr;
    }

    @Override
    public String toString() {
        return "Alumni{alumniId=" + alumniId + ", name='" + fullName
             + "', company='" + currentCompany + "'}";
    }
}
