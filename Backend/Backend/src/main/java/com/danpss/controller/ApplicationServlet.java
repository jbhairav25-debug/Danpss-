package com.danpss.controller;

import com.danpss.dao.ApplicationDAO;
import com.danpss.dao.InternshipDAO;
import com.danpss.dao.JobDAO;
import com.danpss.dao.StudentDAO;
import com.danpss.model.Application;
import com.danpss.model.Student;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * ApplicationServlet — handles job / internship applications.
 *
 * URL patterns:
 *   POST /application/apply        → student submits application
 *   POST /application/withdraw     → student withdraws application
 *   GET  /application/manage       → officer/alumni views all applicants for opportunity
 *   POST /application/status       → officer updates application status
 */
@WebServlet(urlPatterns = {
    "/application/apply",
    "/application/withdraw",
    "/application/manage",
    "/application/status"
})
public class ApplicationServlet extends HttpServlet {

    private final ApplicationDAO appDAO     = new ApplicationDAO();
    private final StudentDAO     studentDAO = new StudentDAO();
    private final JobDAO         jobDAO     = new JobDAO();
    private final InternshipDAO  internDAO  = new InternshipDAO();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();

        if ("/application/manage".equals(path)) {
            // Officer or Alumni views applicants for a specific opportunity
            int  oppId  = ValidationUtil.parseIntSafe(req.getParameter("id"), 0);
            String type = req.getParameter("type"); // "JOB" or "INTERNSHIP"

            if (oppId <= 0 || type == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
                return;
            }

            Application.OpportunityType oppType;
            try { oppType = Application.OpportunityType.valueOf(type.toUpperCase()); }
            catch (IllegalArgumentException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid type.");
                return;
            }

            req.setAttribute("applications", appDAO.findByOpportunity(oppId, oppType));
            req.setAttribute("opportunityId",   oppId);
            req.setAttribute("opportunityType", oppType);

            // Attach opportunity title
            if (oppType == Application.OpportunityType.JOB) {
                req.setAttribute("opportunity", jobDAO.findById(oppId));
            } else {
                req.setAttribute("opportunity", internDAO.findById(oppId));
            }

            req.getRequestDispatcher("/WEB-INF/jsp/officer/manage-applications.jsp")
               .forward(req, resp);
        } else {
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
            case "/application/apply":    handleApply(req, resp);          break;
            case "/application/withdraw": handleWithdraw(req, resp);       break;
            case "/application/status":   handleStatusUpdate(req, resp);   break;
            default:
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // ── APPLY ─────────────────────────────────────────────────────────────

    private void handleApply(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("userRole"))) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=/student/jobs");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        int oppId     = ValidationUtil.parseIntSafe(req.getParameter("opportunityId"), 0);
        String typeStr = req.getParameter("opportunityType");

        if (oppId <= 0 || typeStr == null) {
            resp.sendRedirect(req.getContextPath() + "/student/jobs?error=invalid");
            return;
        }

        Application.OpportunityType type;
        try { type = Application.OpportunityType.valueOf(typeStr.toUpperCase()); }
        catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath() + "/student/jobs?error=invalid");
            return;
        }

        // Check for duplicate
        if (appDAO.hasApplied(studentId, oppId, type)) {
            String redirect = type == Application.OpportunityType.JOB
                ? "/job/detail?id=" + oppId + "&error=alreadyApplied"
                : "/internship/detail?id=" + oppId + "&error=alreadyApplied";
            resp.sendRedirect(req.getContextPath() + redirect);
            return;
        }

        // Get student's resume path for application
        Student student = studentDAO.findById(studentId);

        Application app = new Application();
        app.setStudentId(studentId);
        app.setOpportunityId(oppId);
        app.setOpportunityType(type);
        app.setCoverLetter(req.getParameter("coverLetter"));
        app.setResumePath(student != null ? student.getResumePath() : null);

        int appId = appDAO.insertApplication(app);
        String successParam = appId > 0 ? "?applied=true" : "?error=applyFailed";

        String redirect = type == Application.OpportunityType.JOB
            ? "/job/detail?id=" + oppId + "&applied=" + (appId > 0)
            : "/internship/detail?id=" + oppId + "&applied=" + (appId > 0);

        resp.sendRedirect(req.getContextPath() + redirect);
    }

    // ── WITHDRAW ──────────────────────────────────────────────────────────

    private void handleWithdraw(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        int applicationId = ValidationUtil.parseIntSafe(req.getParameter("applicationId"), 0);
        if (applicationId <= 0) {
            resp.sendRedirect(req.getContextPath() + "/student/applications?error=invalid");
            return;
        }

        appDAO.updateStatus(applicationId, Application.Status.WITHDRAWN, null);
        resp.sendRedirect(req.getContextPath() + "/student/applications?withdrawn=true");
    }

    // ── OFFICER: UPDATE STATUS ────────────────────────────────────────────

    private void handleStatusUpdate(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute("userRole") : "";
        if (!"OFFICER".equals(role) && !"ADMIN".equals(role) && !"ALUMNI".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int    applicationId = ValidationUtil.parseIntSafe(req.getParameter("applicationId"), 0);
        String statusStr     = req.getParameter("status");
        String notes         = req.getParameter("notes");

        if (applicationId <= 0 || statusStr == null) {
            resp.sendRedirect(req.getContextPath() + "/officer/dashboard?error=invalid");
            return;
        }

        Application.Status status;
        try { status = Application.Status.valueOf(statusStr.toUpperCase()); }
        catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath() + "/officer/dashboard?error=invalid");
            return;
        }

        appDAO.updateStatus(applicationId, status, notes);

        // Redirect back to manage page
        String oppId   = req.getParameter("opportunityId");
        String oppType = req.getParameter("opportunityType");
        resp.sendRedirect(req.getContextPath()
            + "/application/manage?id=" + oppId + "&type=" + oppType + "&updated=true");
    }
}
