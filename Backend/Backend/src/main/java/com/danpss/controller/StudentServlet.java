package com.danpss.controller;

import com.danpss.dao.ApplicationDAO;
import com.danpss.dao.InternshipDAO;
import com.danpss.dao.JobDAO;
import com.danpss.dao.MentorshipDAO;
import com.danpss.dao.StudentDAO;
import com.danpss.dao.AlumniDAO;
import com.danpss.model.Application;
import com.danpss.model.Student;
import com.danpss.util.RecommendationService;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * StudentServlet — handles all student-facing actions.
 *
 * URL patterns:
 *   /student/dashboard    → student dashboard
 *   /student/profile      → view / edit profile
 *   /student/jobs         → browse all active jobs
 *   /student/internships  → browse all active internships
 *   /student/applications → my applications
 *   /student/mentors      → find / request mentor
 *   /student/recommendations → AI-matched recommendations
 */
@WebServlet(urlPatterns = {
    "/student/dashboard",
    "/student/profile",
    "/student/jobs",
    "/student/internships",
    "/student/applications",
    "/student/mentors",
    "/student/recommendations"
})
public class StudentServlet extends HttpServlet {

    private final StudentDAO           studentDAO     = new StudentDAO();
    private final JobDAO               jobDAO         = new JobDAO();
    private final InternshipDAO        internshipDAO  = new InternshipDAO();
    private final ApplicationDAO       appDAO         = new ApplicationDAO();
    private final MentorshipDAO        mentorshipDAO  = new MentorshipDAO();
    private final AlumniDAO            alumniDAO      = new AlumniDAO();
    private final RecommendationService recService    = new RecommendationService();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int studentId = (int) req.getSession().getAttribute("studentId");
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            resp.sendRedirect(req.getContextPath() + "/logout");
            return;
        }
        req.setAttribute("student", student);

        String path = req.getServletPath();
        switch (path) {
            case "/student/dashboard":
                serveDashboard(req, resp, student);
                break;
            case "/student/profile":
                req.getRequestDispatcher("/WEB-INF/jsp/student/profile.jsp").forward(req, resp);
                break;
            case "/student/jobs":
                req.setAttribute("jobs", jobDAO.findAllActive());
                req.getRequestDispatcher("/WEB-INF/jsp/student/jobs.jsp").forward(req, resp);
                break;
            case "/student/internships":
                req.setAttribute("internships", internshipDAO.findAllActive());
                req.getRequestDispatcher("/WEB-INF/jsp/student/internships.jsp").forward(req, resp);
                break;
            case "/student/applications":
                req.setAttribute("applications", appDAO.findByStudentId(studentId));
                req.getRequestDispatcher("/WEB-INF/jsp/student/applications.jsp").forward(req, resp);
                break;
            case "/student/mentors":
                req.setAttribute("availableMentors", alumniDAO.findAvailableMentors());
                req.setAttribute("myMentorships",    mentorshipDAO.findByStudentId(studentId));
                req.getRequestDispatcher("/WEB-INF/jsp/student/mentors.jsp").forward(req, resp);
                break;
            case "/student/recommendations":
                req.setAttribute("recommendedJobs",         recService.getRecommendedJobs(student));
                req.setAttribute("recommendedInternships",  recService.getRecommendedInternships(student));
                req.getRequestDispatcher("/WEB-INF/jsp/student/recommendations.jsp").forward(req, resp);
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

        if ("/student/profile".equals(path)) {
            updateProfile(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────

    private void serveDashboard(HttpServletRequest req, HttpServletResponse resp,
                                Student student) throws ServletException, IOException {

        int studentId = student.getStudentId();

        // Stats
        req.setAttribute("totalApplications",
            appDAO.findByStudentId(studentId).size());
        req.setAttribute("activeApplications",
            appDAO.findByStudentId(studentId).stream()
                  .filter(a -> a.getStatus() == Application.Status.APPLIED
                            || a.getStatus() == Application.Status.SHORTLISTED
                            || a.getStatus() == Application.Status.INTERVIEW)
                  .count());
        req.setAttribute("myApplications",
            appDAO.findByStudentId(studentId).subList(
                0, Math.min(5, appDAO.findByStudentId(studentId).size())));
        req.setAttribute("myMentorships",
            mentorshipDAO.findByStudentId(studentId));
        req.setAttribute("recommendedJobs",
            recService.getRecommendedJobs(student).stream()
                      .limit(3).collect(java.util.stream.Collectors.toList()));
        req.setAttribute("latestJobs",
            jobDAO.findAllActive().stream()
                  .limit(5).collect(java.util.stream.Collectors.toList()));

        req.getRequestDispatcher("/WEB-INF/jsp/student/dashboard.jsp").forward(req, resp);
    }

    // ── PROFILE UPDATE ────────────────────────────────────────────────────

    private void updateProfile(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int studentId = (int) req.getSession().getAttribute("studentId");
        Student existing = studentDAO.findById(studentId);
        if (existing == null) {
            resp.sendRedirect(req.getContextPath() + "/logout");
            return;
        }

        // Collect and validate
        String fullName    = req.getParameter("fullName");
        String rollNumber  = req.getParameter("rollNumber");
        String department  = req.getParameter("department");
        String degree      = req.getParameter("degree");
        String gradYearStr = req.getParameter("graduationYear");
        String cgpaStr     = req.getParameter("cgpa");
        String phone       = req.getParameter("phone");
        String city        = req.getParameter("city");
        String linkedin    = req.getParameter("linkedinUrl");
        String skills      = req.getParameter("skills");
        String bio         = req.getParameter("bio");

        StringBuilder errors = new StringBuilder();
        if (ValidationUtil.isBlank(fullName))
            errors.append("Full name is required. ");
        if (!ValidationUtil.isBlank(phone) && !ValidationUtil.isValidPhone(phone))
            errors.append("Invalid phone number. ");

        int gradYear = ValidationUtil.parseIntSafe(gradYearStr, 0);
        double cgpa  = ValidationUtil.parseDoubleSafe(cgpaStr, -1);
        if (gradYear < 2000 || gradYear > 2030)
            errors.append("Invalid graduation year. ");
        if (cgpa < 0 || cgpa > 10)
            errors.append("CGPA must be between 0 and 10. ");

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString());
            req.setAttribute("student", existing);
            req.getRequestDispatcher("/WEB-INF/jsp/student/profile.jsp").forward(req, resp);
            return;
        }

        // Apply updates
        existing.setFullName(fullName.trim());
        existing.setRollNumber(rollNumber);
        existing.setDepartment(department);
        existing.setDegree(degree);
        existing.setGraduationYear(gradYear);
        existing.setCgpa(cgpa);
        existing.setPhone(phone);
        existing.setCity(city);
        existing.setLinkedinUrl(linkedin);
        existing.setSkills(skills);
        existing.setBio(bio);

        boolean updated = studentDAO.updateProfile(existing);

        // Refresh userName in session
        if (updated) {
            req.getSession().setAttribute("userName", fullName.trim());
        }

        req.setAttribute("student", existing);
        req.setAttribute(updated ? "successMsg" : "error",
                         updated ? "Profile updated successfully!" : "Update failed. Try again.");
        req.getRequestDispatcher("/WEB-INF/jsp/student/profile.jsp").forward(req, resp);
    }
}
