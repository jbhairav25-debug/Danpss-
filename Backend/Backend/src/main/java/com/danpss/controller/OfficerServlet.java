package com.danpss.controller;

import com.danpss.dao.*;
import com.danpss.model.Application;
import com.danpss.model.Student;
import com.danpss.util.DBConnection;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * OfficerServlet — placement officer + admin dashboard and reports.
 *
 * URL patterns:
 *   /officer/dashboard      → main dashboard with KPIs
 *   /officer/students       → all students list
 *   /officer/alumni         → all alumni list
 *   /officer/jobs           → all jobs
 *   /officer/applications   → all applications
 *   /officer/reports        → analytics / placement report
 *   /officer/user-status    → activate / deactivate user (POST)
 *   /officer/record-placement → record placement (POST)
 */
@WebServlet(urlPatterns = {
    "/officer/dashboard",
    "/officer/students",
    "/officer/alumni",
    "/officer/jobs",
    "/officer/applications",
    "/officer/reports",
    "/officer/user-status",
    "/officer/record-placement"
})
public class OfficerServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(OfficerServlet.class.getName());

    private final StudentDAO     studentDAO    = new StudentDAO();
    private final AlumniDAO      alumniDAO     = new AlumniDAO();
    private final JobDAO         jobDAO        = new JobDAO();
    private final InternshipDAO  internDAO     = new InternshipDAO();
    private final ApplicationDAO appDAO        = new ApplicationDAO();
    private final UserDAO        userDAO       = new UserDAO();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();

        switch (path) {
            case "/officer/dashboard":
                serveDashboard(req, resp);
                break;
            case "/officer/students":
                req.setAttribute("students", studentDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/jsp/officer/students.jsp").forward(req, resp);
                break;
            case "/officer/alumni":
                req.setAttribute("alumniList", alumniDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/jsp/officer/alumni-list.jsp").forward(req, resp);
                break;
            case "/officer/jobs":
                req.setAttribute("jobs",         jobDAO.findAll());
                req.setAttribute("internships",  internDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/jsp/officer/jobs.jsp").forward(req, resp);
                break;
            case "/officer/applications":
                req.setAttribute("applications", appDAO.findByOpportunity(
                    ValidationUtil.parseIntSafe(req.getParameter("oppId"), 0),
                    Application.OpportunityType.JOB));
                req.getRequestDispatcher("/WEB-INF/jsp/officer/applications.jsp").forward(req, resp);
                break;
            case "/officer/reports":
                serveReports(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ── POST ──────────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        switch (path) {
            case "/officer/user-status":
                handleUserStatusToggle(req, resp);
                break;
            case "/officer/record-placement":
                handleRecordPlacement(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────

    private void serveDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // KPI counts
        req.setAttribute("totalStudents",      studentDAO.countTotal());
        req.setAttribute("totalPlaced",        studentDAO.countPlaced());
        req.setAttribute("totalAlumni",        alumniDAO.countTotal());
        req.setAttribute("totalActiveJobs",    jobDAO.countActive());
        req.setAttribute("totalInternships",   internDAO.countActive());
        req.setAttribute("totalApplications",  appDAO.countTotal());

        // Placement percentage
        int total  = studentDAO.countTotal();
        int placed = studentDAO.countPlaced();
        double pct = total > 0 ? Math.round((double) placed / total * 1000) / 10.0 : 0;
        req.setAttribute("placementPct", pct);

        // Recent unplaced students (top 10)
        List<Student> unplaced = studentDAO.findUnplaced();
        req.setAttribute("unplacedStudents",
            unplaced.subList(0, Math.min(10, unplaced.size())));

        // Recent jobs
        req.setAttribute("recentJobs",
            jobDAO.findAll().stream().limit(5).collect(java.util.stream.Collectors.toList()));

        req.getRequestDispatcher("/WEB-INF/jsp/officer/dashboard.jsp").forward(req, resp);
    }

    // ── REPORTS ───────────────────────────────────────────────────────────

    private void serveReports(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Placed by department
        req.setAttribute("placedByDept",   queryView("SELECT * FROM vw_placed_by_dept"));

        // Avg package by dept
        req.setAttribute("avgPackageByDept", queryView("SELECT * FROM vw_avg_package_by_dept"));

        // Top companies
        req.setAttribute("topCompanies",   queryView("SELECT * FROM vw_top_companies LIMIT 10"));

        // Application funnel
        req.setAttribute("appFunnel",      queryView("SELECT * FROM vw_application_funnel"));

        req.getRequestDispatcher("/WEB-INF/jsp/officer/reports.jsp").forward(req, resp);
    }

    /**
     * Execute a SQL query (against a view or simple SELECT) and return rows as
     * a List of LinkedHashMap<columnName, value> — safe for JSP iteration.
     */
    private List<Map<String, Object>> queryView(String sql) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int c = 1; c <= cols; c++) {
                    row.put(meta.getColumnLabel(c), rs.getObject(c));
                }
                rows.add(row);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "queryView failed sql=" + sql, e);
        }
        return rows;
    }

    // ── TOGGLE USER STATUS ────────────────────────────────────────────────

    private void handleUserStatusToggle(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        int     userId = ValidationUtil.parseIntSafe(req.getParameter("userId"), 0);
        boolean active = "true".equals(req.getParameter("active"));

        if (userId > 0) userDAO.setActive(userId, active);

        String referer = req.getHeader("Referer");
        resp.sendRedirect(referer != null ? referer : req.getContextPath() + "/officer/students");
    }

    // ── RECORD PLACEMENT ─────────────────────────────────────────────────

    private void handleRecordPlacement(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        int    studentId    = ValidationUtil.parseIntSafe(req.getParameter("studentId"), 0);
        String company      = req.getParameter("company");
        String designation  = req.getParameter("designation");
        String packageStr   = req.getParameter("packageLpa");
        String offerDate    = req.getParameter("offerDate");
        String placementType = req.getParameter("placementType");
        int    officerUserId = (int) req.getSession().getAttribute("userId");

        if (studentId <= 0 || ValidationUtil.isBlank(company)) {
            resp.sendRedirect(req.getContextPath() + "/officer/students?error=invalid");
            return;
        }

        double packageLpa = ValidationUtil.parseDoubleSafe(packageStr, 0);

        final String sql =
            "INSERT INTO placement_records (student_id, company, designation, package_lpa, " +
            "offer_date, placement_type, recorded_by) " +
            "VALUES (?,?,?,?,?,?,?) " +
            "ON DUPLICATE KEY UPDATE company=VALUES(company), designation=VALUES(designation), " +
            "package_lpa=VALUES(package_lpa), offer_date=VALUES(offer_date)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt   (1, studentId);
            ps.setString(2, company);
            ps.setString(3, designation);
            ps.setDouble(4, packageLpa);
            if (!ValidationUtil.isBlank(offerDate)) ps.setDate(5, java.sql.Date.valueOf(offerDate));
            else ps.setNull(5, Types.DATE);
            ps.setString(6, placementType == null ? "CAMPUS" : placementType);
            ps.setInt   (7, officerUserId);
            ps.executeUpdate();

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "handleRecordPlacement failed studentId=" + studentId, e);
            resp.sendRedirect(req.getContextPath() + "/officer/students?error=dbfail");
            return;
        }

        // Mark student as placed
        studentDAO.markPlaced(studentId, true);
        resp.sendRedirect(req.getContextPath() + "/officer/students?placed=true");
    }
}
