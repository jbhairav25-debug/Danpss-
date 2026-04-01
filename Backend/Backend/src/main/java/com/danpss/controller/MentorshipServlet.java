package com.danpss.controller;

import com.danpss.dao.AlumniDAO;
import com.danpss.dao.MentorshipDAO;
import com.danpss.model.Alumni;
import com.danpss.model.Mentorship;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * MentorshipServlet — student sends / manages mentorship requests.
 *
 * POST /mentorship/request   → student requests a mentor
 * POST /mentorship/review    → student submits review after completion
 */
@WebServlet(urlPatterns = { "/mentorship/request", "/mentorship/review" })
public class MentorshipServlet extends HttpServlet {

    private final MentorshipDAO mentorshipDAO = new MentorshipDAO();
    private final AlumniDAO     alumniDAO     = new AlumniDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        HttpSession session = req.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("userRole"))) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");

        if ("/mentorship/request".equals(path)) {
            handleRequest(req, resp, studentId);
        } else if ("/mentorship/review".equals(path)) {
            handleReview(req, resp, studentId);
        }
    }

    // ── SEND REQUEST ──────────────────────────────────────────────────────

    private void handleRequest(HttpServletRequest req, HttpServletResponse resp, int studentId)
            throws IOException {

        int    alumniId   = ValidationUtil.parseIntSafe(req.getParameter("alumniId"), 0);
        String message    = req.getParameter("message");
        String focusAreas = req.getParameter("focusAreas");

        if (alumniId <= 0) {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?error=invalid");
            return;
        }

        // Check alumni exists and is available
        Alumni alumni = alumniDAO.findById(alumniId);
        if (alumni == null || !alumni.isMentor()) {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?error=unavailable");
            return;
        }

        // Check for duplicate request
        if (mentorshipDAO.hasMentorship(studentId, alumniId)) {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?error=alreadyRequested");
            return;
        }

        Mentorship m = new Mentorship();
        m.setStudentId(studentId);
        m.setAlumniId(alumniId);
        m.setMessage(message);
        m.setFocusAreas(focusAreas);

        int id = mentorshipDAO.insertMentorship(m);
        if (id > 0) {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?requested=true");
        } else {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?error=failed");
        }
    }

    // ── SUBMIT REVIEW ─────────────────────────────────────────────────────

    private void handleReview(HttpServletRequest req, HttpServletResponse resp, int studentId)
            throws IOException {

        int    mentorshipId = ValidationUtil.parseIntSafe(req.getParameter("mentorshipId"), 0);
        int    rating       = ValidationUtil.parseIntSafe(req.getParameter("rating"), 0);
        String review       = req.getParameter("review");

        if (mentorshipId <= 0 || rating < 1 || rating > 5) {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?error=invalidReview");
            return;
        }

        Mentorship m = mentorshipDAO.findById(mentorshipId);
        if (m == null || m.getStudentId() != studentId) {
            resp.sendRedirect(req.getContextPath() + "/student/mentors?error=unauthorized");
            return;
        }

        mentorshipDAO.submitReview(mentorshipId, rating, review);
        resp.sendRedirect(req.getContextPath() + "/student/mentors?reviewed=true");
    }
}
