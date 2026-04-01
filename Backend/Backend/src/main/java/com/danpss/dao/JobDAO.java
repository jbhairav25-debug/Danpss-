package com.danpss.dao;

import com.danpss.model.Job;
import com.danpss.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JobDAO — CRUD operations for the `jobs` table.
 */
public class JobDAO {

    private static final Logger LOG = Logger.getLogger(JobDAO.class.getName());

    // ── INSERT ────────────────────────────────────────────────────────────

    public int insertJob(Job j) {
        final String sql =
            "INSERT INTO jobs (posted_by, posted_by_role, title, company, industry, location, " +
            "work_mode, job_type, salary_min, salary_max, description, requirements, " +
            "required_skills, min_cgpa, min_grad_year, max_grad_year, eligible_depts, " +
            "openings, deadline, status) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt   (1,  j.getPostedBy());
            ps.setString(2,  j.getPostedByRole());
            ps.setString(3,  j.getTitle());
            ps.setString(4,  j.getCompany());
            ps.setString(5,  j.getIndustry());
            ps.setString(6,  j.getLocation());
            ps.setString(7,  j.getWorkMode().name());
            ps.setString(8,  j.getJobType().name());
            ps.setBigDecimal(9,  j.getSalaryMin());
            ps.setBigDecimal(10, j.getSalaryMax());
            ps.setString(11, j.getDescription());
            ps.setString(12, j.getRequirements());
            ps.setString(13, j.getRequiredSkills());
            ps.setDouble(14, j.getMinCgpa());
            if (j.getMinGradYear() > 0) ps.setInt(15, j.getMinGradYear());
            else ps.setNull(15, Types.INTEGER);
            if (j.getMaxGradYear() > 0) ps.setInt(16, j.getMaxGradYear());
            else ps.setNull(16, Types.INTEGER);
            ps.setString(17, j.getEligibleDepts());
            ps.setInt   (18, j.getOpenings());
            if (j.getDeadline() != null) ps.setDate(19, Date.valueOf(j.getDeadline()));
            else ps.setNull(19, Types.DATE);
            ps.setString(20, j.getStatus().name());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insertJob failed", e);
        }
        return -1;
    }

    // ── SELECT ────────────────────────────────────────────────────────────

    public Job findById(int jobId) {
        final String sql =
            "SELECT j.*, u.email, " +
            "COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = j.job_id AND ap.opportunity_type='JOB') AS app_count " +
            "FROM jobs j " +
            "JOIN users u ON j.posted_by = u.user_id " +
            "LEFT JOIN alumni a ON a.user_id = j.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = j.posted_by " +
            "WHERE j.job_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById job failed jobId=" + jobId, e);
        }
        return null;
    }

    /** All active jobs (for student browse). */
    public List<Job> findAllActive() {
        final String sql =
            "SELECT j.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = j.job_id AND ap.opportunity_type='JOB') AS app_count " +
            "FROM jobs j " +
            "LEFT JOIN alumni a ON a.user_id = j.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = j.posted_by " +
            "WHERE j.status = 'ACTIVE' AND (j.deadline IS NULL OR j.deadline >= CURDATE()) " +
            "ORDER BY j.created_at DESC";
        return queryList(sql);
    }

    /** All jobs posted by a specific alumni. */
    public List<Job> findByPostedBy(int userId) {
        final String sql =
            "SELECT j.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = j.job_id AND ap.opportunity_type='JOB') AS app_count " +
            "FROM jobs j " +
            "LEFT JOIN alumni a ON a.user_id = j.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = j.posted_by " +
            "WHERE j.posted_by = ? ORDER BY j.created_at DESC";
        List<Job> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByPostedBy job failed userId=" + userId, e);
        }
        return list;
    }

    /** All jobs (officer view). */
    public List<Job> findAll() {
        final String sql =
            "SELECT j.*, COALESCE(a.full_name, po.full_name) AS poster_name, " +
            "(SELECT COUNT(*) FROM applications ap WHERE ap.opportunity_id = j.job_id AND ap.opportunity_type='JOB') AS app_count " +
            "FROM jobs j " +
            "LEFT JOIN alumni a ON a.user_id = j.posted_by " +
            "LEFT JOIN placement_officers po ON po.user_id = j.posted_by " +
            "ORDER BY j.created_at DESC";
        return queryList(sql);
    }

    public int countActive() {
        final String sql = "SELECT COUNT(*) FROM jobs WHERE status='ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "countActive jobs failed", e);
        }
        return 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    public boolean updateJob(Job j) {
        final String sql =
            "UPDATE jobs SET title=?, company=?, industry=?, location=?, work_mode=?, job_type=?, " +
            "salary_min=?, salary_max=?, description=?, requirements=?, required_skills=?, " +
            "min_cgpa=?, min_grad_year=?, max_grad_year=?, eligible_depts=?, openings=?, " +
            "deadline=?, status=? WHERE job_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,  j.getTitle());
            ps.setString(2,  j.getCompany());
            ps.setString(3,  j.getIndustry());
            ps.setString(4,  j.getLocation());
            ps.setString(5,  j.getWorkMode().name());
            ps.setString(6,  j.getJobType().name());
            ps.setBigDecimal(7,  j.getSalaryMin());
            ps.setBigDecimal(8,  j.getSalaryMax());
            ps.setString(9,  j.getDescription());
            ps.setString(10, j.getRequirements());
            ps.setString(11, j.getRequiredSkills());
            ps.setDouble(12, j.getMinCgpa());
            if (j.getMinGradYear() > 0) ps.setInt(13, j.getMinGradYear());
            else ps.setNull(13, Types.INTEGER);
            if (j.getMaxGradYear() > 0) ps.setInt(14, j.getMaxGradYear());
            else ps.setNull(14, Types.INTEGER);
            ps.setString(15, j.getEligibleDepts());
            ps.setInt   (16, j.getOpenings());
            if (j.getDeadline() != null) ps.setDate(17, Date.valueOf(j.getDeadline()));
            else ps.setNull(17, Types.DATE);
            ps.setString(18, j.getStatus().name());
            ps.setInt   (19, j.getJobId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateJob failed jobId=" + j.getJobId(), e);
        }
        return false;
    }

    public boolean updateStatus(int jobId, Job.Status status) {
        final String sql = "UPDATE jobs SET status=? WHERE job_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, jobId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateStatus job failed jobId=" + jobId, e);
        }
        return false;
    }

    // ── HELPERS ────────────────────────────────────────────────────────────

    private List<Job> queryList(String sql) {
        List<Job> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "queryList jobs failed sql=" + sql, e);
        }
        return list;
    }

    // ── MAPPING ────────────────────────────────────────────────────────────

    public static Job mapRow(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setJobId(rs.getInt("job_id"));
        j.setPostedBy(rs.getInt("posted_by"));
        j.setPostedByRole(rs.getString("posted_by_role"));
        j.setTitle(rs.getString("title"));
        j.setCompany(rs.getString("company"));
        j.setIndustry(rs.getString("industry"));
        j.setLocation(rs.getString("location"));

        String wm = rs.getString("work_mode");
        if (wm != null) j.setWorkMode(Job.WorkMode.valueOf(wm));

        String jt = rs.getString("job_type");
        if (jt != null) j.setJobType(Job.JobType.valueOf(jt));

        BigDecimal smin = rs.getBigDecimal("salary_min");
        if (smin != null) j.setSalaryMin(smin);
        BigDecimal smax = rs.getBigDecimal("salary_max");
        if (smax != null) j.setSalaryMax(smax);

        j.setDescription(rs.getString("description"));
        j.setRequirements(rs.getString("requirements"));
        j.setRequiredSkills(rs.getString("required_skills"));
        j.setMinCgpa(rs.getDouble("min_cgpa"));
        j.setMinGradYear(rs.getInt("min_grad_year"));
        j.setMaxGradYear(rs.getInt("max_grad_year"));
        j.setEligibleDepts(rs.getString("eligible_depts"));
        j.setOpenings(rs.getInt("openings"));

        Date deadline = rs.getDate("deadline");
        if (deadline != null) j.setDeadline(deadline.toLocalDate());

        String st = rs.getString("status");
        if (st != null) j.setStatus(Job.Status.valueOf(st));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) j.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) j.setUpdatedAt(updated.toLocalDateTime());

        try { j.setPostedByName(rs.getString("poster_name")); } catch (SQLException ignored) {}
        try { j.setApplicationCount(rs.getInt("app_count")); } catch (SQLException ignored) {}
        return j;
    }
}
