package com.danpss.dao;

import com.danpss.model.Internship;
import com.danpss.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * InternshipDAO — CRUD operations for the `internships` table.
 */
public class InternshipDAO {

    private static final Logger LOG = Logger.getLogger(InternshipDAO.class.getName());

    // ── INSERT ────────────────────────────────────────────────────────────

    public int insertInternship(Internship i) {
        final String sql =
            "INSERT INTO internships (posted_by, posted_by_role, title, company, industry, " +
            "location, work_mode, stipend, duration_months, description, requirements, " +
            "required_skills, min_cgpa, eligible_years, eligible_depts, openings, " +
            "deadline, ppo_available, status) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt    (1,  i.getPostedBy());
            ps.setString (2,  i.getPostedByRole());
            ps.setString (3,  i.getTitle());
            ps.setString (4,  i.getCompany());
            ps.setString (5,  i.getIndustry());
            ps.setString (6,  i.getLocation());
            ps.setString (7,  i.getWorkMode().name());
            ps.setBigDecimal(8, i.getStipend());
            ps.setInt    (9,  i.getDurationMonths());
            ps.setString (10, i.getDescription());
            ps.setString (11, i.getRequirements());
            ps.setString (12, i.getRequiredSkills());
            ps.setDouble (13, i.getMinCgpa());
            ps.setString (14, i.getEligibleYears());
            ps.setString (15, i.getEligibleDepts());
            ps.setInt    (16, i.getOpenings());
            if (i.getDeadline() != null) ps.setDate(17, Date.valueOf(i.getDeadline()));
            else ps.setNull(17, Types.DATE);
            ps.setBoolean(18, i.isPpoAvailable());
            ps.setString (19, i.getStatus().name());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insertInternship failed", e);
        }
        return -1;
    }

    // ── SELECT ────────────────────────────────────────────────────────────

    public Internship findById(int id) {
        final String sql =
            "SELECT i.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = i.internship_id AND ap.opportunity_type='INTERNSHIP') AS app_count " +
            "FROM internships i " +
            "LEFT JOIN alumni a ON a.user_id = i.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = i.posted_by " +
            "WHERE i.internship_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById internship failed id=" + id, e);
        }
        return null;
    }

    public List<Internship> findAllActive() {
        final String sql =
            "SELECT i.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = i.internship_id AND ap.opportunity_type='INTERNSHIP') AS app_count " +
            "FROM internships i " +
            "LEFT JOIN alumni a ON a.user_id = i.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = i.posted_by " +
            "WHERE i.status = 'ACTIVE' AND (i.deadline IS NULL OR i.deadline >= CURDATE()) " +
            "ORDER BY i.created_at DESC";
        return queryList(sql);
    }

    public List<Internship> findByPostedBy(int userId) {
        final String sql =
            "SELECT i.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = i.internship_id AND ap.opportunity_type='INTERNSHIP') AS app_count " +
            "FROM internships i " +
            "LEFT JOIN alumni a ON a.user_id = i.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = i.posted_by " +
            "WHERE i.posted_by = ? ORDER BY i.created_at DESC";
        List<Internship> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByPostedBy internship failed userId=" + userId, e);
        }
        return list;
    }

    public List<Internship> findAll() {
        final String sql =
            "SELECT i.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = i.internship_id AND ap.opportunity_type='INTERNSHIP') AS app_count " +
            "FROM internships i " +
            "LEFT JOIN alumni a ON a.user_id = i.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = i.posted_by " +
            "ORDER BY i.created_at DESC";
        return queryList(sql);
    }

    public int countActive() {
        final String sql = "SELECT COUNT(*) FROM internships WHERE status='ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "countActive internships failed", e);
        }
        return 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    public boolean updateInternship(Internship i) {
        final String sql =
            "UPDATE internships SET title=?, company=?, industry=?, location=?, work_mode=?, " +
            "stipend=?, duration_months=?, description=?, requirements=?, required_skills=?, " +
            "min_cgpa=?, eligible_years=?, eligible_depts=?, openings=?, deadline=?, " +
            "ppo_available=?, status=? WHERE internship_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString (1,  i.getTitle());
            ps.setString (2,  i.getCompany());
            ps.setString (3,  i.getIndustry());
            ps.setString (4,  i.getLocation());
            ps.setString (5,  i.getWorkMode().name());
            ps.setBigDecimal(6, i.getStipend());
            ps.setInt    (7,  i.getDurationMonths());
            ps.setString (8,  i.getDescription());
            ps.setString (9,  i.getRequirements());
            ps.setString (10, i.getRequiredSkills());
            ps.setDouble (11, i.getMinCgpa());
            ps.setString (12, i.getEligibleYears());
            ps.setString (13, i.getEligibleDepts());
            ps.setInt    (14, i.getOpenings());
            if (i.getDeadline() != null) ps.setDate(15, Date.valueOf(i.getDeadline()));
            else ps.setNull(15, Types.DATE);
            ps.setBoolean(16, i.isPpoAvailable());
            ps.setString (17, i.getStatus().name());
            ps.setInt    (18, i.getInternshipId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateInternship failed id=" + i.getInternshipId(), e);
        }
        return false;
    }

    public boolean updateStatus(int id, Internship.Status status) {
        final String sql = "UPDATE internships SET status=? WHERE internship_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateStatus internship failed id=" + id, e);
        }
        return false;
    }

    // ── HELPERS ────────────────────────────────────────────────────────────

    private List<Internship> queryList(String sql) {
        List<Internship> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "queryList internships failed", e);
        }
        return list;
    }

    public static Internship mapRow(ResultSet rs) throws SQLException {
        Internship i = new Internship();
        i.setInternshipId(rs.getInt("internship_id"));
        i.setPostedBy(rs.getInt("posted_by"));
        i.setPostedByRole(rs.getString("posted_by_role"));
        i.setTitle(rs.getString("title"));
        i.setCompany(rs.getString("company"));
        i.setIndustry(rs.getString("industry"));
        i.setLocation(rs.getString("location"));

        String wm = rs.getString("work_mode");
        if (wm != null) i.setWorkMode(Internship.WorkMode.valueOf(wm));

        BigDecimal stipend = rs.getBigDecimal("stipend");
        if (stipend != null) i.setStipend(stipend);

        i.setDurationMonths(rs.getInt("duration_months"));
        i.setDescription(rs.getString("description"));
        i.setRequirements(rs.getString("requirements"));
        i.setRequiredSkills(rs.getString("required_skills"));
        i.setMinCgpa(rs.getDouble("min_cgpa"));
        i.setEligibleYears(rs.getString("eligible_years"));
        i.setEligibleDepts(rs.getString("eligible_depts"));
        i.setOpenings(rs.getInt("openings"));

        Date deadline = rs.getDate("deadline");
        if (deadline != null) i.setDeadline(deadline.toLocalDate());

        i.setPpoAvailable(rs.getBoolean("ppo_available"));

        String st = rs.getString("status");
        if (st != null) i.setStatus(Internship.Status.valueOf(st));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) i.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) i.setUpdatedAt(updated.toLocalDateTime());

        try { i.setPostedByName(rs.getString("poster_name")); } catch (SQLException ignored) {}
        try { i.setApplicationCount(rs.getInt("app_count")); } catch (SQLException ignored) {}
        return i;
    }
}
