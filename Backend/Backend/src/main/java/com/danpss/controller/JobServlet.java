package com.danpss.controller;

import com.danpss.dao.ApplicationDAO;
import com.danpss.dao.InternshipDAO;
import com.danpss.dao.JobDAO;
import com.danpss.model.Application;
import com.danpss.model.Internship;
import com.danpss.model.Job;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JobServlet — CRUD for Jobs and Internships.
 *
 * URL patterns:
 *   GET  /job/list          → all active jobs  (student view)
 *   GET  /job/detail?id=    → job detail page
 *   GET  /job/new           → post-job form (alumni / officer)
 *   POST /job/new           → create job
 *   GET  /job/edit?id=      → edit form
 *   POST /job/edit          → update job
 *   POST /job/close         → close job
 *
 *   GET  /internship/list   → all active internships
 *   GET  /internship/detail?id=
 *   GET  /internship/new
 *   POST /internship/new
 *   POST /internship/close
 */
@WebServlet(urlPatterns = {
    "/job/list", "/job/detail", "/job/new", "/job/edit", "/job/close",
    "/internship/list", "/internship/detail", "/internship/new",
    "/internship/edit", "/internship/close"
})
public class JobServlet extends HttpServlet {

    private final JobDAO        jobDAO        = new JobDAO();
    private final InternshipDAO internshipDAO = new InternshipDAO();
    private final ApplicationDAO appDAO       = new ApplicationDAO();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();

        switch (path) {

            // ── Jobs ──────────────────────────────────────────────────────
            case "/job/list":
                req.setAttribute("jobs", jobDAO.findAllActive());
                req.getRequestDispatcher("/WEB-INF/jsp/student/jobs.jsp").forward(req, resp);
                break;

            case "/job/detail": {
                int jobId = ValidationUtil.parseIntSafe(req.getParameter("id"), 0);
                Job job = jobDAO.findById(jobId);
                if (job == null) { resp.sendError(404, "Job not found"); return; }
                req.setAttribute("job", job);
                // Check if student already applied
                HttpSession session = req.getSession(false);
                if (session != null && "STUDENT".equals(session.getAttribute("userRole"))) {
                    int studentId = (int) session.getAttribute("studentId");
                    req.setAttribute("alreadyApplied",
                        appDAO.hasApplied(studentId, jobId, Application.OpportunityType.JOB));
                }
                req.getRequestDispatcher("/WEB-INF/jsp/common/job-detail.jsp").forward(req, resp);
                break;
            }

            case "/job/new":
                req.getRequestDispatcher("/WEB-INF/jsp/common/post-job.jsp").forward(req, resp);
                break;

            case "/job/edit": {
                int jobId = ValidationUtil.parseIntSafe(req.getParameter("id"), 0);
                Job job = jobDAO.findById(jobId);
                if (job == null) { resp.sendError(404); return; }
                req.setAttribute("job", job);
                req.setAttribute("editMode", true);
                req.getRequestDispatcher("/WEB-INF/jsp/common/post-job.jsp").forward(req, resp);
                break;
            }

            // ── Internships ───────────────────────────────────────────────
            case "/internship/list":
                req.setAttribute("internships", internshipDAO.findAllActive());
                req.getRequestDispatcher("/WEB-INF/jsp/student/internships.jsp").forward(req, resp);
                break;

            case "/internship/detail": {
                int id = ValidationUtil.parseIntSafe(req.getParameter("id"), 0);
                Internship intern = internshipDAO.findById(id);
                if (intern == null) { resp.sendError(404); return; }
                req.setAttribute("internship", intern);
                HttpSession session = req.getSession(false);
                if (session != null && "STUDENT".equals(session.getAttribute("userRole"))) {
                    int studentId = (int) session.getAttribute("studentId");
                    req.setAttribute("alreadyApplied",
                        appDAO.hasApplied(studentId, id, Application.OpportunityType.INTERNSHIP));
                }
                req.getRequestDispatcher("/WEB-INF/jsp/common/internship-detail.jsp").forward(req, resp);
                break;
            }

            case "/internship/new":
                req.getRequestDispatcher("/WEB-INF/jsp/common/post-internship.jsp").forward(req, resp);
                break;

            case "/internship/edit": {
                int id = ValidationUtil.parseIntSafe(req.getParameter("id"), 0);
                Internship intern = internshipDAO.findById(id);
                if (intern == null) { resp.sendError(404); return; }
                req.setAttribute("internship", intern);
                req.setAttribute("editMode", true);
                req.getRequestDispatcher("/WEB-INF/jsp/common/post-internship.jsp").forward(req, resp);
                break;
            }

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
            case "/job/new":    createJob(req, resp);       break;
            case "/job/edit":   updateJob(req, resp);       break;
            case "/job/close":  closeJob(req, resp);        break;
            case "/internship/new":   createInternship(req, resp);  break;
            case "/internship/edit":  updateInternship(req, resp);  break;
            case "/internship/close": closeInternship(req, resp);   break;
            default:
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    // ── CREATE JOB ────────────────────────────────────────────────────────

    private void createJob(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        int userId           = (int) session.getAttribute("userId");
        String role          = (String) session.getAttribute("userRole");

        StringBuilder errors = new StringBuilder();
        String title    = req.getParameter("title");
        String company  = req.getParameter("company");
        String location = req.getParameter("location");

        if (ValidationUtil.isBlank(title))   errors.append("Job title is required. ");
        if (ValidationUtil.isBlank(company)) errors.append("Company is required. ");

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString());
            req.getRequestDispatcher("/WEB-INF/jsp/common/post-job.jsp").forward(req, resp);
            return;
        }

        Job job = new Job();
        job.setPostedBy(userId);
        job.setPostedByRole(role);
        job.setTitle(title.trim());
        job.setCompany(company.trim());
        job.setIndustry(req.getParameter("industry"));
        job.setLocation(location);
        job.setDescription(req.getParameter("description"));
        job.setRequirements(req.getParameter("requirements"));
        job.setRequiredSkills(req.getParameter("requiredSkills"));
        job.setOpenings(ValidationUtil.parseIntSafe(req.getParameter("openings"), 1));
        job.setMinCgpa(ValidationUtil.parseDoubleSafe(req.getParameter("minCgpa"), 0));
        job.setMinGradYear(ValidationUtil.parseIntSafe(req.getParameter("minGradYear"), 0));
        job.setMaxGradYear(ValidationUtil.parseIntSafe(req.getParameter("maxGradYear"), 0));
        job.setEligibleDepts(req.getParameter("eligibleDepts"));

        String salMinStr = req.getParameter("salaryMin");
        String salMaxStr = req.getParameter("salaryMax");
        if (!ValidationUtil.isBlank(salMinStr))
            job.setSalaryMin(new BigDecimal(salMinStr.trim()));
        if (!ValidationUtil.isBlank(salMaxStr))
            job.setSalaryMax(new BigDecimal(salMaxStr.trim()));

        String deadlineStr = req.getParameter("deadline");
        if (!ValidationUtil.isBlank(deadlineStr))
            job.setDeadline(LocalDate.parse(deadlineStr.trim()));

        String wm = req.getParameter("workMode");
        if (!ValidationUtil.isBlank(wm)) job.setWorkMode(Job.WorkMode.valueOf(wm));

        String jt = req.getParameter("jobType");
        if (!ValidationUtil.isBlank(jt)) job.setJobType(Job.JobType.valueOf(jt));

        int jobId = jobDAO.insertJob(job);
        if (jobId < 0) {
            req.setAttribute("error", "Failed to post job. Please try again.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/post-job.jsp").forward(req, resp);
            return;
        }

        String dashboard = "ALUMNI".equals(role)
            ? req.getContextPath() + "/alumni/jobs"
            : req.getContextPath() + "/officer/dashboard";
        resp.sendRedirect(dashboard + "?posted=true");
    }

    // ── UPDATE JOB ────────────────────────────────────────────────────────

    private void updateJob(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int jobId = ValidationUtil.parseIntSafe(req.getParameter("jobId"), 0);
        Job job = jobDAO.findById(jobId);
        if (job == null) { resp.sendError(404); return; }

        job.setTitle(req.getParameter("title"));
        job.setCompany(req.getParameter("company"));
        job.setLocation(req.getParameter("location"));
        job.setDescription(req.getParameter("description"));
        job.setRequirements(req.getParameter("requirements"));
        job.setRequiredSkills(req.getParameter("requiredSkills"));
        job.setOpenings(ValidationUtil.parseIntSafe(req.getParameter("openings"), 1));
        job.setMinCgpa(ValidationUtil.parseDoubleSafe(req.getParameter("minCgpa"), 0));

        String deadlineStr = req.getParameter("deadline");
        if (!ValidationUtil.isBlank(deadlineStr))
            job.setDeadline(LocalDate.parse(deadlineStr.trim()));

        jobDAO.updateJob(job);
        resp.sendRedirect(req.getContextPath() + "/job/detail?id=" + jobId + "&updated=true");
    }

    // ── CLOSE JOB ─────────────────────────────────────────────────────────

    private void closeJob(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        int jobId = ValidationUtil.parseIntSafe(req.getParameter("jobId"), 0);
        jobDAO.updateStatus(jobId, Job.Status.CLOSED);
        resp.sendRedirect(req.getContextPath() + "/alumni/jobs?closed=true");
    }

    // ── CREATE INTERNSHIP ─────────────────────────────────────────────────

    private void createInternship(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        int userId  = (int) session.getAttribute("userId");
        String role = (String) session.getAttribute("userRole");

        String title   = req.getParameter("title");
        String company = req.getParameter("company");

        if (ValidationUtil.isBlank(title) || ValidationUtil.isBlank(company)) {
            req.setAttribute("error", "Title and company are required.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/post-internship.jsp").forward(req, resp);
            return;
        }

        Internship intern = new Internship();
        intern.setPostedBy(userId);
        intern.setPostedByRole(role);
        intern.setTitle(title.trim());
        intern.setCompany(company.trim());
        intern.setIndustry(req.getParameter("industry"));
        intern.setLocation(req.getParameter("location"));
        intern.setDescription(req.getParameter("description"));
        intern.setRequirements(req.getParameter("requirements"));
        intern.setRequiredSkills(req.getParameter("requiredSkills"));
        intern.setDurationMonths(ValidationUtil.parseIntSafe(req.getParameter("durationMonths"), 2));
        intern.setOpenings(ValidationUtil.parseIntSafe(req.getParameter("openings"), 1));
        intern.setMinCgpa(ValidationUtil.parseDoubleSafe(req.getParameter("minCgpa"), 0));
        intern.setEligibleYears(req.getParameter("eligibleYears"));
        intern.setEligibleDepts(req.getParameter("eligibleDepts"));
        intern.setPpoAvailable("on".equals(req.getParameter("ppoAvailable")));

        String stipendStr = req.getParameter("stipend");
        if (!ValidationUtil.isBlank(stipendStr))
            intern.setStipend(new BigDecimal(stipendStr.trim()));

        String deadlineStr = req.getParameter("deadline");
        if (!ValidationUtil.isBlank(deadlineStr))
            intern.setDeadline(LocalDate.parse(deadlineStr.trim()));

        String wm = req.getParameter("workMode");
        if (!ValidationUtil.isBlank(wm)) intern.setWorkMode(Internship.WorkMode.valueOf(wm));

        int id = internshipDAO.insertInternship(intern);
        if (id < 0) {
            req.setAttribute("error", "Failed to post internship.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/post-internship.jsp").forward(req, resp);
            return;
        }

        String dashboard = "ALUMNI".equals(role)
            ? req.getContextPath() + "/alumni/internships"
            : req.getContextPath() + "/officer/dashboard";
        resp.sendRedirect(dashboard + "?posted=true");
    }

    // ── UPDATE / CLOSE INTERNSHIP ─────────────────────────────────────────

    private void updateInternship(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        int id = ValidationUtil.parseIntSafe(req.getParameter("internshipId"), 0);
        Internship intern = internshipDAO.findById(id);
        if (intern == null) { resp.sendError(404); return; }
        intern.setTitle(req.getParameter("title"));
        intern.setDescription(req.getParameter("description"));
        intern.setRequiredSkills(req.getParameter("requiredSkills"));
        internshipDAO.updateInternship(intern);
        resp.sendRedirect(req.getContextPath() + "/internship/detail?id=" + id + "&updated=true");
    }

    private void closeInternship(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        int id = ValidationUtil.parseIntSafe(req.getParameter("internshipId"), 0);
        internshipDAO.updateStatus(id, Internship.Status.CLOSED);
        resp.sendRedirect(req.getContextPath() + "/alumni/internships?closed=true");
    }
}
