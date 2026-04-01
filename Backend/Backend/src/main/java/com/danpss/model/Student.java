package com.danpss.model;

import java.time.LocalDateTime;

/**
 * Student — maps to the `students` table.
 */
public class Student {

    private int           studentId;
    private int           userId;
    private String        fullName;
    private String        rollNumber;
    private String        department;
    private String        degree;
    private int           graduationYear;
    private double        cgpa;
    private String        phone;
    private String        city;
    private String        linkedinUrl;
    private String        resumePath;
    private String        skills;          // comma-separated
    private String        bio;
    private String        profilePhoto;
    private boolean       placed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient — loaded via JOIN when needed
    private String email;

    public Student() {}

    // ── Getters & Setters ────────────────────────────────────────────────

    public int    getStudentId()              { return studentId; }
    public void   setStudentId(int v)         { this.studentId = v; }

    public int    getUserId()                 { return userId; }
    public void   setUserId(int v)            { this.userId = v; }

    public String getFullName()               { return fullName; }
    public void   setFullName(String v)       { this.fullName = v; }

    public String getRollNumber()             { return rollNumber; }
    public void   setRollNumber(String v)     { this.rollNumber = v; }

    public String getDepartment()             { return department; }
    public void   setDepartment(String v)     { this.department = v; }

    public String getDegree()                 { return degree; }
    public void   setDegree(String v)         { this.degree = v; }

    public int    getGraduationYear()         { return graduationYear; }
    public void   setGraduationYear(int v)    { this.graduationYear = v; }

    public double getCgpa()                   { return cgpa; }
    public void   setCgpa(double v)           { this.cgpa = v; }

    public String getPhone()                  { return phone; }
    public void   setPhone(String v)          { this.phone = v; }

    public String getCity()                   { return city; }
    public void   setCity(String v)           { this.city = v; }

    public String getLinkedinUrl()            { return linkedinUrl; }
    public void   setLinkedinUrl(String v)    { this.linkedinUrl = v; }

    public String getResumePath()             { return resumePath; }
    public void   setResumePath(String v)     { this.resumePath = v; }

    public String getSkills()                 { return skills; }
    public void   setSkills(String v)         { this.skills = v; }

    public String getBio()                    { return bio; }
    public void   setBio(String v)            { this.bio = v; }

    public String getProfilePhoto()           { return profilePhoto; }
    public void   setProfilePhoto(String v)   { this.profilePhoto = v; }

    public boolean isPlaced()                 { return placed; }
    public void    setPlaced(boolean v)       { this.placed = v; }

    public LocalDateTime getCreatedAt()               { return createdAt; }
    public void          setCreatedAt(LocalDateTime v){ this.createdAt = v; }

    public LocalDateTime getUpdatedAt()               { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v){ this.updatedAt = v; }

    public String getEmail()                  { return email; }
    public void   setEmail(String v)          { this.email = v; }

    /** Returns skills as a trimmed array; empty array if null/blank. */
    public String[] getSkillsArray() {
        if (skills == null || skills.isBlank()) return new String[0];
        String[] arr = skills.split(",");
        for (int i = 0; i < arr.length; i++) arr[i] = arr[i].trim().toLowerCase();
        return arr;
    }

    @Override
    public String toString() {
        return "Student{studentId=" + studentId + ", name='" + fullName + "', dept=" + department + "}";
    }
}
