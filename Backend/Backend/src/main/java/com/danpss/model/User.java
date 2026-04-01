package com.danpss.model;

import java.time.LocalDateTime;

/**
 * User — represents a row in the `users` table.
 * Acts as the authentication entity for all roles.
 */
public class User {

    public enum Role { STUDENT, ALUMNI, OFFICER, ADMIN }

    private int           userId;
    private String        email;
    private String        passwordHash;
    private Role          role;
    private boolean       active;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public User() {}

    public User(String email, String passwordHash, Role role) {
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
        this.active       = true;
    }

    // ── Getters & Setters ────────────────────────────────────────────────

    public int           getUserId()       { return userId; }
    public void          setUserId(int v)  { this.userId = v; }

    public String        getEmail()        { return email; }
    public void          setEmail(String v){ this.email = v; }

    public String        getPasswordHash()       { return passwordHash; }
    public void          setPasswordHash(String v){ this.passwordHash = v; }

    public Role          getRole()         { return role; }
    public void          setRole(Role v)   { this.role = v; }

    public boolean       isActive()        { return active; }
    public void          setActive(boolean v){ this.active = v; }

    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void          setCreatedAt(LocalDateTime v){ this.createdAt = v; }

    public LocalDateTime getLastLogin()       { return lastLogin; }
    public void          setLastLogin(LocalDateTime v){ this.lastLogin = v; }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", email='" + email + "', role=" + role + "}";
    }
}
