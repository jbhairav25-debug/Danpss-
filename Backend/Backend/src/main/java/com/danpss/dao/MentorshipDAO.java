package com.danpss.dao;

import com.danpss.model.Mentorship;
import com.danpss.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MentorshipDAO — CRUD for the `mentorships` table.
 */
public class MentorshipDAO {

    private static final Logger LOG = Logger.getLogger(MentorshipDAO.class.getName());

    private static final String BASE_SELECT =
        "SELECT m.*, " +
        "s.full_name AS student_name, s.department AS student_dept, " +
        "su.email AS student_email, " +
        "a.full_name AS alumni_name, a.current_company AS alumni_company, " +
        "a.current_designation AS alumni_designation " +
        "FROM mentorships m " +
        "JOIN students s ON m.student_id = s.student_id " +
        "JOIN users su ON s.user_id = su.user_id " +
        "JOIN alumni a ON m.alumni_id = a.alumni_id ";

    // ── INSERT ────────────────────────────────────────────────────────────

    public int insertMentorship(Mentorship m) {
        final String sql =
            "INSERT INTO mentorships (student_id, alumni_id, message, focus_areas) " +
            "VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt   (1, m.getStudentId());
            ps.setInt   (2, m.getAlumniId());
            ps.setString(3, m.getMessage());
            ps.setString(4, m.getFocusAreas());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            LOG.warning("Duplicate mentorship request studentId=" + m.getStudentId());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insertMentorship failed", e);
        }
        return -1;
    }

    // ── SELECT ────────────────────────────────────────────────────────────

    public Mentorship findById(int id) {
        final String sql = BASE_SELECT + "WHERE m.mentorship_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById mentorship failed id=" + id, e);
        }
        return null;
    }

    /** All mentorships for a student. */
    public List<Mentorship> findByStudentId(int studentId) {
        final String sql = BASE_SELECT + "WHERE m.student_id = ? ORDER BY m.created_at DESC";
        return queryList(sql, studentId);
    }

    /** All mentorship requests for an alumni (pending + active). */
    public List<Mentorship> findByAlumniId(int alumniId) {
        final String sql = BASE_SELECT + "WHERE m.alumni_id = ? ORDER BY m.created_at DESC";
        return queryList(sql, alumniId);
    }

    /** Pending requests for an alumni. */
    public List<Mentorship> findPendingByAlumni(int alumniId) {
        final String sql = BASE_SELECT + "WHERE m.alumni_id = ? AND m.status = 'PENDING'";
        return queryList(sql, alumniId);
    }

    /** Check if student already has an active/pending mentorship with alumni. */
    public boolean hasMentorship(int studentId, int alumniId) {
        final String sql =
            "SELECT 1 FROM mentorships WHERE student_id=? AND alumni_id=? " +
            "AND status IN ('PENDING','ACTIVE')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, alumniId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "hasMentorship check failed", e);
        }
        return false;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    /** Accept or reject a mentorship request. */
    public boolean updateStatus(int mentorshipId, Mentorship.Status status) {
        String sql;
        if (status == Mentorship.Status.ACTIVE) {
            sql = "UPDATE mentorships SET status=?, started_at=NOW() WHERE mentorship_id=?";
        } else if (status == Mentorship.Status.COMPLETED || status == Mentorship.Status.REJECTED) {
            sql = "UPDATE mentorships SET status=?, ended_at=NOW() WHERE mentorship_id=?";
        } else {
            sql = "UPDATE mentorships SET status=? WHERE mentorship_id=?";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, mentorshipId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateStatus mentorship failed id=" + mentorshipId, e);
        }
        return false;
    }

    /** Increment sessions done counter. */
    public boolean incrementSessions(int mentorshipId) {
        final String sql =
            "UPDATE mentorships SET sessions_done = sessions_done + 1 WHERE mentorship_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mentorshipId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "incrementSessions failed id=" + mentorshipId, e);
        }
        return false;
    }

    /** Student submits a review/rating after mentorship. */
    public boolean submitReview(int mentorshipId, int rating, String review) {
        final String sql =
            "UPDATE mentorships SET student_rating=?, student_review=? WHERE mentorship_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rating);
            ps.setString(2, review);
            ps.setInt(3, mentorshipId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "submitReview failed id=" + mentorshipId, e);
        }
        return false;
    }

    // ── HELPERS ────────────────────────────────────────────────────────────

    private List<Mentorship> queryList(String sql, int param) {
        List<Mentorship> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "queryList mentorships failed", e);
        }
        return list;
    }

    private Mentorship mapRow(ResultSet rs) throws SQLException {
        Mentorship m = new Mentorship();
        m.setMentorshipId(rs.getInt("mentorship_id"));
        m.setStudentId(rs.getInt("student_id"));
        m.setAlumniId(rs.getInt("alumni_id"));
        m.setStatus(Mentorship.Status.valueOf(rs.getString("status")));
        m.setMessage(rs.getString("message"));
        m.setFocusAreas(rs.getString("focus_areas"));
        m.setSessionsDone(rs.getInt("sessions_done"));
        m.setStudentReview(rs.getString("student_review"));

        Object rating = rs.getObject("student_rating");
        if (rating != null) m.setStudentRating(((Number) rating).intValue());

        Timestamp started = rs.getTimestamp("started_at");
        if (started != null) m.setStartedAt(started.toLocalDateTime());
        Timestamp ended = rs.getTimestamp("ended_at");
        if (ended != null) m.setEndedAt(ended.toLocalDateTime());
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) m.setCreatedAt(created.toLocalDateTime());

        try { m.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        try { m.setStudentDept(rs.getString("student_dept")); } catch (SQLException ignored) {}
        try { m.setStudentEmail(rs.getString("student_email")); } catch (SQLException ignored) {}
        try { m.setAlumniName(rs.getString("alumni_name")); } catch (SQLException ignored) {}
        try { m.setAlumniCompany(rs.getString("alumni_company")); } catch (SQLException ignored) {}
        try { m.setAlumniDesignation(rs.getString("alumni_designation")); } catch (SQLException ignored) {}
        return m;
    }
}
