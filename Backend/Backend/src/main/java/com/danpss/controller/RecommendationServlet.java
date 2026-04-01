package com.danpss.controller;

import com.danpss.dao.StudentDAO;
import com.danpss.model.Student;
import com.danpss.util.RecommendationService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * RecommendationServlet — fetches AI-matched jobs and internships for a student.
 *
 * GET /student/recommendations → recommendations.jsp
 */
@WebServlet("/recommendation/list")
public class RecommendationServlet extends HttpServlet {

    private final StudentDAO           studentDAO  = new StudentDAO();
    private final RecommendationService recService = new RecommendationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("userRole"))) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        Student student = studentDAO.findById(studentId);

        if (student == null) {
            resp.sendRedirect(req.getContextPath() + "/logout");
            return;
        }

        req.setAttribute("student",                  student);
        req.setAttribute("recommendedJobs",          recService.getRecommendedJobs(student));
        req.setAttribute("recommendedInternships",   recService.getRecommendedInternships(student));

        req.getRequestDispatcher("/WEB-INF/jsp/student/recommendations.jsp").forward(req, resp);
    }
}
