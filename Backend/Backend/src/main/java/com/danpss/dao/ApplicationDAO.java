package com.danpss.dao;

import com.danpss.model.Application;
import com.danpss.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ApplicationDAO — CRUD for the `applications` table.
 */
public class ApplicationDAO {

    private static final Logger LOG = Logger.getLogger(ApplicationDAO.class.getName());

    // ── INSERT ────────────────────────────────────────────────────────────

    public int insertApplication(Application app) {
        final String sql =
            "INSERT INTO applications (student_id, opportunity_id, opportunity_type, cover_letter, resume_path) " +
            "VALUES (?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt   (1, app.getStudentId());
            ps.setInt   (2, app.getOpportunityId());
            ps.setString(3, app.getOpportunityType().name());
            ps.setString(4, app.getCoverLetter());
            ps.setString(5, app.getResumePath());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            LOG.warning("Duplicate application attempt studentId=" + app.getStudentId());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insertApplication failed", e);
        }
        return -1;
    }

    // ── SELECT ────────────────────────────────────────────────────────────

    /** All applications by a student (with opportunity details). */
    public List<Application> findByStudentId(int studentId) {
        final String sql =
            "SELECT a.*, s.full_name AS student_name, s.department AS student_dept, " +
            "s.cgpa AS student_cgpa, u.email AS student_email, " +
            "CASE a.opportunity_type " +
            "  WHEN 'JOB' THEN (SELECT j.title FROM jobs j WHERE j.job_id = a.opportunity_id) " +
            "  ELSE (SELECT i.title FROM internships i WHERE i.internship_id = a.opportunity_id) " +
            "END AS opp_title, " +
            "CASE a.opportunity_type " +
            "  WHEN 'JOB' THEN (SELECT j.company FROM jobs j WHERE j.job_id = a.opportunity_id) " +
            "  ELSE (SELECT i.company FROM internships i WHERE i.internship_id = a.opportunity_id) " +
            "END AS company_name " +
            "FROM applications a " +
            "JOIN students s ON a.student_id = s.student_id " +
            "JOIN users u ON s.user_id = u.user_id " +
            "WHERE a.student_id = ? ORDER BY a.applied_at DESC";
        List<Application> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByStudentId failed studentId=" + studentId, e);
        }
        return list;
    }

    /** All applications for a specific job or internship. */
    public List<Application> findByOpportunity(int oppId, Application.OpportunityType type) {
        final String sql =
            "SELECT a.*, s.full_name AS student_name, s.department AS student_dept, " +
            "s.cgpa AS student_cgpa, u.email AS student_email " +
            "FROM applications a " +
            "JOIN students s ON a.student_id = s.student_id " +
            "JOIN users u ON s.user_id = u.user_id " +
            "WHERE a.opportunity_id = ? AND a.opportunity_type = ? " +
            "ORDER BY a.applied_at";
        List<Application> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, oppId);
            ps.setString(2, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByOpportunity failed", e);
        }
        return list;
    }

    /** Check if student already applied. */
    public boolean hasApplied(int studentId, int oppId, Application.OpportunityType type) {
        final String sql =
            "SELECT 1 FROM applications WHERE student_id=? AND opportunity_id=? AND opportunity_type=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, oppId);
            ps.setString(3, type.name());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "hasApplied check failed", e);
        }
        return false;
    }

    public int countTotal() {
        final String sql = "SELECT COUNT(*) FROM applications";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.warning("countTotal applications failed"); }
        return 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    /** Update application status (shortlist, reject, offer etc). */
    public boolean updateStatus(int applicationId, Application.Status status, String notes) {
        final String sql =
            "UPDATE applications SET status=?, officer_notes=? WHERE application_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, notes);
            ps.setInt(3, applicationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateStatus application failed appId=" + applicationId, e);
        }
        return false;
    }

    // ── MAPPING ────────────────────────────────────────────────────────────

    private Application mapRow(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setApplicationId(rs.getInt("application_id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setOpportunityId(rs.getInt("opportunity_id"));
        a.setOpportunityType(Application.OpportunityType.valueOf(rs.getString("opportunity_type")));
        a.setCoverLetter(rs.getString("cover_letter"));
        a.setResumePath(rs.getString("resume_path"));
        a.setStatus(Application.Status.valueOf(rs.getString("status")));
        a.setOfficerNotes(rs.getString("officer_notes"));

        Timestamp applied = rs.getTimestamp("applied_at");
        if (applied != null) a.setAppliedAt(applied.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) a.setUpdatedAt(updated.toLocalDateTime());

        try { a.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        try { a.setStudentEmail(rs.getString("student_email")); } catch (SQLException ignored) {}
        try { a.setStudentDept(rs.getString("student_dept")); } catch (SQLException ignored) {}
        try { a.setStudentCgpa(rs.getDouble("student_cgpa")); } catch (SQLException ignored) {}
        try { a.setOpportunityTitle(rs.getString("opp_title")); } catch (SQLException ignored) {}
        try { a.setCompanyName(rs.getString("company_name")); } catch (SQLException ignored) {}
        return a;
    }
}
