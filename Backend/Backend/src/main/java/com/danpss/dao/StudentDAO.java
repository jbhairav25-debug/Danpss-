package com.danpss.dao;

import com.danpss.model.Student;
import com.danpss.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * StudentDAO — CRUD operations for the `students` table.
 */
public class StudentDAO {

    private static final Logger LOG = Logger.getLogger(StudentDAO.class.getName());

    // ── INSERT ────────────────────────────────────────────────────────────

    /** Insert a new student profile. Returns generated student_id or -1. */
    public int insertStudent(Student s) {
        final String sql =
            "INSERT INTO students (user_id, full_name, roll_number, department, degree, " +
            "graduation_year, cgpa, phone, city, linkedin_url, skills, bio) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt   (1,  s.getUserId());
            ps.setString(2,  s.getFullName());
            ps.setString(3,  s.getRollNumber());
            ps.setString(4,  s.getDepartment());
            ps.setString(5,  s.getDegree());
            ps.setInt   (6,  s.getGraduationYear());
            ps.setDouble(7,  s.getCgpa());
            ps.setString(8,  s.getPhone());
            ps.setString(9,  s.getCity());
            ps.setString(10, s.getLinkedinUrl());
            ps.setString(11, s.getSkills());
            ps.setString(12, s.getBio());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insertStudent failed userId=" + s.getUserId(), e);
        }
        return -1;
    }

    // ── SELECT ────────────────────────────────────────────────────────────

    /** Find student by primary key. */
    public Student findById(int studentId) {
        final String sql =
            "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.user_id " +
            "WHERE s.student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById failed studentId=" + studentId, e);
        }
        return null;
    }

    /** Find student by their user_id (from session). */
    public Student findByUserId(int userId) {
        final String sql =
            "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.user_id " +
            "WHERE s.user_id = ?";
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

    /** Return all students (for placement officer). */
    public List<Student> findAll() {
        final String sql =
            "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.user_id " +
            "ORDER BY s.full_name";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findAll students failed", e);
        }
        return list;
    }

    /** Return all unplaced students. */
    public List<Student> findUnplaced() {
        final String sql =
            "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.user_id " +
            "WHERE s.is_placed = 0 ORDER BY s.graduation_year, s.full_name";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findUnplaced failed", e);
        }
        return list;
    }

    /** Count total students. */
    public int countTotal() {
        return countWhere("1=1");
    }

    /** Count placed students. */
    public int countPlaced() {
        return countWhere("is_placed = 1");
    }

    private int countWhere(String where) {
        final String sql = "SELECT COUNT(*) FROM students WHERE " + where;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "countWhere failed where=" + where, e);
        }
        return 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    /** Update a student profile (all editable fields). Returns true on success. */
    public boolean updateProfile(Student s) {
        final String sql =
            "UPDATE students SET full_name=?, roll_number=?, department=?, degree=?, " +
            "graduation_year=?, cgpa=?, phone=?, city=?, linkedin_url=?, skills=?, bio=? " +
            "WHERE student_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,  s.getFullName());
            ps.setString(2,  s.getRollNumber());
            ps.setString(3,  s.getDepartment());
            ps.setString(4,  s.getDegree());
            ps.setInt   (5,  s.getGraduationYear());
            ps.setDouble(6,  s.getCgpa());
            ps.setString(7,  s.getPhone());
            ps.setString(8,  s.getCity());
            ps.setString(9,  s.getLinkedinUrl());
            ps.setString(10, s.getSkills());
            ps.setString(11, s.getBio());
            ps.setInt   (12, s.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateProfile failed studentId=" + s.getStudentId(), e);
        }
        return false;
    }

    /** Mark a student as placed. */
    public boolean markPlaced(int studentId, boolean placed) {
        final String sql = "UPDATE students SET is_placed = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, placed);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "markPlaced failed studentId=" + studentId, e);
        }
        return false;
    }

    /** Update resume path after file upload. */
    public boolean updateResumePath(int studentId, String path) {
        final String sql = "UPDATE students SET resume_path = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, path);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updateResumePath failed", e);
        }
        return false;
    }

    // ── MAPPING ────────────────────────────────────────────────────────────

    public static Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setUserId(rs.getInt("user_id"));
        s.setFullName(rs.getString("full_name"));
        s.setRollNumber(rs.getString("roll_number"));
        s.setDepartment(rs.getString("department"));
        s.setDegree(rs.getString("degree"));
        s.setGraduationYear(rs.getInt("graduation_year"));
        s.setCgpa(rs.getDouble("cgpa"));
        s.setPhone(rs.getString("phone"));
        s.setCity(rs.getString("city"));
        s.setLinkedinUrl(rs.getString("linkedin_url"));
        s.setResumePath(rs.getString("resume_path"));
        s.setSkills(rs.getString("skills"));
        s.setBio(rs.getString("bio"));
        s.setProfilePhoto(rs.getString("profile_photo"));
        s.setPlaced(rs.getBoolean("is_placed"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) s.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) s.setUpdatedAt(updated.toLocalDateTime());

        // email from JOIN (may not be present in all queries)
        try { s.setEmail(rs.getString("email")); } catch (SQLException ignored) {}
        return s;
    }
}
