package com.danpss.dao;

import com.danpss.model.Alumni;
import com.danpss.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AlumniDAO — CRUD operations for the `alumni` table.
 */
public class AlumniDAO {

    private static final Logger LOG = Logger.getLogger(AlumniDAO.class.getName());

    // ── INSERT ────────────────────────────────────────────────────────────

    public int insertAlumni(Alumni a) {
        final String sql =
            "INSERT INTO alumni (user_id, full_name, roll_number, department, graduation_year, " +
            "current_company, current_designation, industry, experience_years, " +
            "city, phone, linkedin_url, skills, bio, is_mentor, mentor_capacity) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt    (1,  a.getUserId());
            ps.setString (2,  a.getFullName());
            ps.setString (3,  a.getRollNumber());
            ps.setString (4,  a.getDepartment());
            ps.setInt    (5,  a.getGraduationYear());
            ps.setString (6,  a.getCurrentCompany());
            ps.setString (7,  a.getCurrentDesignation());
            ps.setString (8,  a.getIndustry());
            ps.setInt    (9,  a.getExperienceYears());
            ps.setString (10, a.getCity());
            ps.setString (11, a.getPhone());
            ps.setString (12, a.getLinkedinUrl());
            ps.setString (13, a.getSkills());
            ps.setString (14, a.getBio());
            ps.setBoolean(15, a.isMentor());
            ps.setInt    (16, a.getMentorCapacity());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insertAlumni failed userId=" + a.getUserId(), e);
        }
        return -1;
    }

    // ── SELECT ────────────────────────────────────────────────────────────

    public Alumni findById(int alumniId) {
        final String sql =
            "SELECT a.*, u.email FROM alumni a JOIN users u ON a.user_id = u.user_id " +
            "WHERE a.alumni_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alumniId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById failed alumniId=" + alumniId, e);
        }
        return null;
    }

    public Alumni findByUserId(int userId) {
        final String sql =
            "SELECT a.*, u.email FROM alumni a JOIN users u ON a.user_id = u.user_id " +
            "WHERE a.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByUserId failed userId=" + userId, e);
        }
        return null;
    }

    public List<Alumni> findAll() {
        final String sql =
            "SELECT a.*, u.email FROM alumni a JOIN users u ON a.user_id = u.user_id " +
            "WHERE u.is_active = 1 ORDER BY a.full_name";
        List<Alumni> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findAll alumni failed", e);
        }
        return list;
    }

    /** Return alumni who are available as mentors. */
    public List<Alumni> findAvailableMentors() {
        final String sql =
            "SELECT a.*, u.email, " +
            "(SELECT COUNT(*) FROM mentorships m WHERE m.alumni_id = a.alumni_id AND m.status = 'ACTIVE') AS active_mentees " +
            "FROM alumni a JOIN users u ON a.user_id = u.user_id " +
            "WHERE a.is_mentor = 1 AND a.is_verified = 1 AND u.is_active = 1 " +
            "HAVING active_mentees < a.mentor_capacity " +
            "ORDER BY a.full_name";
        List<Alumni> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Alumni a = mapRow(rs);
                a.setActiveMenteeCount(rs.getInt("active_mentees"));
                list.add(a);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findAvailableMentors failed", e);
        }
        return list;
    }

    public int countTotal() {
        final String sql = "SELECT COUNT(*) FROM alumni";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "countTotal alumni failed", e);
        }
        return 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    public boolean updateProfile(Alumni a) {
        final String sql =
            "UPDATE alumni SET full_name=?, roll_number=?, department=?, graduation_year=?, " +
            "current_company=?, current_designation=?, industry=?, experience_years=?, " +
            "city=?, phone=?, linkedin_url=?, skills=?, bio=?, is_mentor=?, mentor_capacity=? " +
            "WHERE alumni_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString (1,  a.getFullName());
            ps.setString (2,  a.getRollNumber());
            ps.setString (3,  a.getDepartment());
            ps.setInt    (4,  a.getGraduationYear());
            ps.setString (5,  a.getCurrentCompany());
            ps.setString (6,  a.getCurrentDesignation());
            ps.setString (7,  a.getIndustry());
            ps.setInt    (8,  a.getExperienceYears());
            ps.setString (9,  a.getCity());
            ps.setString (10, a.getPhone());
            ps.setString (11, a.getLinkedinUrl());
            ps.setString (12, a.getSkills());
            ps.setString (13, a.getBio());
            ps.setBoolean(14, a.isMentor());
            ps.setInt    (15, a.getMentorCapacity());
            ps.setInt    (16, a.getAlumniId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateProfile failed alumniId=" + a.getAlumniId(), e);
        }
        return false;
    }

    public boolean setVerified(int alumniId, boolean verified) {
        final String sql = "UPDATE alumni SET is_verified = ? WHERE alumni_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, verified);
            ps.setInt(2, alumniId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "setVerified failed alumniId=" + alumniId, e);
        }
        return false;
    }

    // ── MAPPING ────────────────────────────────────────────────────────────

    public static Alumni mapRow(ResultSet rs) throws SQLException {
        Alumni a = new Alumni();
        a.setAlumniId(rs.getInt("alumni_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setFullName(rs.getString("full_name"));
        a.setRollNumber(rs.getString("roll_number"));
        a.setDepartment(rs.getString("department"));
        a.setGraduationYear(rs.getInt("graduation_year"));
        a.setCurrentCompany(rs.getString("current_company"));
        a.setCurrentDesignation(rs.getString("current_designation"));
        a.setIndustry(rs.getString("industry"));
        a.setExperienceYears(rs.getInt("experience_years"));
        a.setCity(rs.getString("city"));
        a.setPhone(rs.getString("phone"));
        a.setLinkedinUrl(rs.getString("linkedin_url"));
        a.setSkills(rs.getString("skills"));
        a.setBio(rs.getString("bio"));
        a.setProfilePhoto(rs.getString("profile_photo"));
        a.setMentor(rs.getBoolean("is_mentor"));
        a.setMentorCapacity(rs.getInt("mentor_capacity"));
        a.setVerified(rs.getBoolean("is_verified"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) a.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) a.setUpdatedAt(updated.toLocalDateTime());

        try { a.setEmail(rs.getString("email")); } catch (SQLException ignored) {}
        return a;
    }
}
