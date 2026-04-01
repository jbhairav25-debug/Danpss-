package com.danpss.controller;

import com.danpss.dao.AlumniDAO;
import com.danpss.dao.ApplicationDAO;
import com.danpss.dao.InternshipDAO;
import com.danpss.dao.JobDAO;
import com.danpss.dao.MentorshipDAO;
import com.danpss.model.Alumni;
import com.danpss.model.Mentorship;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * AlumniServlet — handles all alumni-facing actions.
 *
 * URL patterns:
 *   /alumni/dashboard    → overview
 *   /alumni/profile      → view / edit profile
 *   /alumni/jobs         → my posted jobs
 *   /alumni/internships  → my posted internships
 *   /alumni/mentorships  → mentorship requests + active mentees
 */
@WebServlet(urlPatterns = {
    "/alumni/dashboard",
    "/alumni/profile",
    "/alumni/jobs",
    "/alumni/internships",
    "/alumni/mentorships"
})
public class AlumniServlet extends HttpServlet {

    private final AlumniDAO      alumniDAO      = new AlumniDAO();
    private final JobDAO         jobDAO         = new JobDAO();
    private final InternshipDAO  internshipDAO  = new InternshipDAO();
    private final ApplicationDAO appDAO         = new ApplicationDAO();
    private final MentorshipDAO  mentorshipDAO  = new MentorshipDAO();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = (int) req.getSession().getAttribute("userId");
        Alumni alumni = alumniDAO.findByUserId(userId);
        if (alumni == null) {
            resp.sendRedirect(req.getContextPath() + "/logout");
            return;
        }
        req.setAttribute("alumni", alumni);

        String path = req.getServletPath();
        switch (path) {
            case "/alumni/dashboard":
                serveDashboard(req, resp, alumni);
                break;
            case "/alumni/profile":
                req.getRequestDispatcher("/WEB-INF/jsp/alumni/profile.jsp").forward(req, resp);
                break;
            case "/alumni/jobs":
                req.setAttribute("myJobs", jobDAO.findByPostedBy(userId));
                req.getRequestDispatcher("/WEB-INF/jsp/alumni/my-jobs.jsp").forward(req, resp);
                break;
            case "/alumni/internships":
                req.setAttribute("myInternships", internshipDAO.findByPostedBy(userId));
                req.getRequestDispatcher("/WEB-INF/jsp/alumni/my-internships.jsp").forward(req, resp);
                break;
            case "/alumni/mentorships":
                req.setAttribute("pendingRequests",  mentorshipDAO.findPendingByAlumni(alumni.getAlumniId()));
                req.setAttribute("allMentorships",   mentorshipDAO.findByAlumniId(alumni.getAlumniId()));
                req.getRequestDispatcher("/WEB-INF/jsp/alumni/mentorships.jsp").forward(req, resp);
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

        if ("/alumni/profile".equals(path)) {
            updateProfile(req, resp);
        } else if ("/alumni/mentorships".equals(path)) {
            handleMentorshipAction(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────

    private void serveDashboard(HttpServletRequest req, HttpServletResponse resp,
                                Alumni alumni) throws ServletException, IOException {

        int userId   = alumni.getUserId();
        int alumniId = alumni.getAlumniId();

        req.setAttribute("myJobs",          jobDAO.findByPostedBy(userId));
        req.setAttribute("myInternships",   internshipDAO.findByPostedBy(userId));
        req.setAttribute("pendingRequests", mentorshipDAO.findPendingByAlumni(alumniId));
        req.setAttribute("allMentorships",  mentorshipDAO.findByAlumniId(alumniId));
        req.setAttribute("totalJobsPosted", jobDAO.findByPostedBy(userId).size());
        req.setAttribute("totalInternshipsPosted", internshipDAO.findByPostedBy(userId).size());
        req.setAttribute("activeMentees",
            mentorshipDAO.findByAlumniId(alumniId).stream()
                .filter(m -> m.getStatus() == Mentorship.Status.ACTIVE)
                .count());

        req.getRequestDispatcher("/WEB-INF/jsp/alumni/dashboard.jsp").forward(req, resp);
    }

    // ── PROFILE UPDATE ────────────────────────────────────────────────────

    private void updateProfile(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = (int) req.getSession().getAttribute("userId");
        Alumni alumni = alumniDAO.findByUserId(userId);
        if (alumni == null) { resp.sendRedirect(req.getContextPath() + "/logout"); return; }

        String fullName    = req.getParameter("fullName");
        String department  = req.getParameter("department");
        String gradYearStr = req.getParameter("graduationYear");
        String company     = req.getParameter("currentCompany");
        String designation = req.getParameter("currentDesignation");
        String industry    = req.getParameter("industry");
        String expStr      = req.getParameter("experienceYears");
        String city        = req.getParameter("city");
        String phone       = req.getParameter("phone");
        String linkedin    = req.getParameter("linkedinUrl");
        String skills      = req.getParameter("skills");
        String bio         = req.getParameter("bio");
        String isMentorStr = req.getParameter("isMentor");
        String mentorCapStr = req.getParameter("mentorCapacity");

        StringBuilder errors = new StringBuilder();
        if (ValidationUtil.isBlank(fullName))    errors.append("Full name is required. ");
        if (ValidationUtil.isBlank(company))     errors.append("Current company is required. ");
        if (!ValidationUtil.isBlank(phone) && !ValidationUtil.isValidPhone(phone))
            errors.append("Invalid phone. ");

        int gradYear = ValidationUtil.parseIntSafe(gradYearStr, 0);
        if (gradYear < 1990 || gradYear > 2024)  errors.append("Invalid graduation year. ");

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString());
            req.setAttribute("alumni", alumni);
            req.getRequestDispatcher("/WEB-INF/jsp/alumni/profile.jsp").forward(req, resp);
            return;
        }

        alumni.setFullName(fullName.trim());
        alumni.setDepartment(department);
        alumni.setGraduationYear(gradYear);
        alumni.setCurrentCompany(company.trim());
        alumni.setCurrentDesignation(designation);
        alumni.setIndustry(industry);
        alumni.setExperienceYears(ValidationUtil.parseIntSafe(expStr, 0));
        alumni.setCity(city);
        alumni.setPhone(phone);
        alumni.setLinkedinUrl(linkedin);
        alumni.setSkills(skills);
        alumni.setBio(bio);
        alumni.setMentor("on".equals(isMentorStr) || "true".equals(isMentorStr));
        alumni.setMentorCapacity(ValidationUtil.parseIntSafe(mentorCapStr, 0));

        boolean updated = alumniDAO.updateProfile(alumni);
        if (updated) req.getSession().setAttribute("userName", fullName.trim());

        req.setAttribute("alumni", alumni);
        req.setAttribute(updated ? "successMsg" : "error",
                         updated ? "Profile updated!" : "Update failed.");
        req.getRequestDispatcher("/WEB-INF/jsp/alumni/profile.jsp").forward(req, resp);
    }

    // ── MENTORSHIP ACTIONS ────────────────────────────────────────────────

    private void handleMentorshipAction(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action        = req.getParameter("action");
        String mentorshipStr = req.getParameter("mentorshipId");
        int mentorshipId     = ValidationUtil.parseIntSafe(mentorshipStr, 0);

        if (mentorshipId <= 0) {
            resp.sendRedirect(req.getContextPath() + "/alumni/mentorships?error=invalid");
            return;
        }

        switch (action == null ? "" : action) {
            case "accept":
                mentorshipDAO.updateStatus(mentorshipId, Mentorship.Status.ACTIVE);
                break;
            case "reject":
                mentorshipDAO.updateStatus(mentorshipId, Mentorship.Status.REJECTED);
                break;
            case "complete":
                mentorshipDAO.updateStatus(mentorshipId, Mentorship.Status.COMPLETED);
                break;
            case "session":
                mentorshipDAO.incrementSessions(mentorshipId);
                break;
            default:
                // Unknown action — ignore
        }

        resp.sendRedirect(req.getContextPath() + "/alumni/mentorships");
    }
}
