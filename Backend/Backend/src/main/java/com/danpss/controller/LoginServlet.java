package com.danpss.controller;

import com.danpss.dao.AlumniDAO;
import com.danpss.dao.StudentDAO;
import com.danpss.dao.UserDAO;
import com.danpss.model.Alumni;
import com.danpss.model.Student;
import com.danpss.model.User;
import com.danpss.util.PasswordUtil;
import com.danpss.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * LoginServlet — session-based authentication for all roles.
 *
 * GET  /login  → login.jsp
 * POST /login  → authenticate → redirect to role dashboard
 *
 * Session attributes set on success:
 *   userId    (int)
 *   userEmail (String)
 *   userRole  (String)  — "STUDENT" | "ALUMNI" | "OFFICER" | "ADMIN"
 *   studentId / alumniId / officerId  (int, role-specific)
 *   userName  (String)
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO    userDAO    = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final AlumniDAO  alumniDAO  = new AlumniDAO();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // If already logged in, redirect to appropriate dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            redirectByRole((String) session.getAttribute("userRole"), req, resp);
            return;
        }

        // Check for success message from registration
        if ("true".equals(req.getParameter("registered"))) {
            req.setAttribute("successMsg",
                "Registration successful! Please login with your credentials.");
        }

        req.getRequestDispatcher("/WEB-INF/jsp/common/login.jsp").forward(req, resp);
    }

    // ── POST ──────────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        // -- basic validation --
        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Please enter a valid email and password.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/login.jsp").forward(req, resp);
            return;
        }

        // -- look up user --
        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            req.setAttribute("error", "Invalid email or password.");
            req.setAttribute("enteredEmail", ValidationUtil.sanitize(email));
            req.getRequestDispatcher("/WEB-INF/jsp/common/login.jsp").forward(req, resp);
            return;
        }

        if (!user.isActive()) {
            req.setAttribute("error", "Your account has been deactivated. Contact administration.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/login.jsp").forward(req, resp);
            return;
        }

        // -- update last login --
        userDAO.updateLastLogin(user.getUserId());

        // -- build session --
        HttpSession session = req.getSession(true);
        session.setMaxInactiveInterval(60 * 60); // 1 hour
        session.setAttribute("userId",    user.getUserId());
        session.setAttribute("userEmail", user.getEmail());
        session.setAttribute("userRole",  user.getRole().name());

        // -- load role-specific profile into session --
        switch (user.getRole()) {
            case STUDENT:
                Student student = studentDAO.findByUserId(user.getUserId());
                if (student != null) {
                    session.setAttribute("studentId", student.getStudentId());
                    session.setAttribute("userName",  student.getFullName());
                } else {
                    session.setAttribute("userName", email);
                }
                break;

            case ALUMNI:
                Alumni alumni = alumniDAO.findByUserId(user.getUserId());
                if (alumni != null) {
                    session.setAttribute("alumniId", alumni.getAlumniId());
                    session.setAttribute("userName", alumni.getFullName());
                } else {
                    session.setAttribute("userName", email);
                }
                break;

            case OFFICER:
            case ADMIN:
                session.setAttribute("userName", email);
                break;
        }

        // -- redirect to role dashboard --
        String redirectUrl = req.getParameter("redirect");
        if (redirectUrl != null && !redirectUrl.isBlank()
                && redirectUrl.startsWith("/") && !redirectUrl.startsWith("//")) {
            resp.sendRedirect(req.getContextPath() + redirectUrl);
        } else {
            redirectByRole(user.getRole().name(), req, resp);
        }
    }

    // ── HELPERS ────────────────────────────────────────────────────────────

    private void redirectByRole(String role, HttpServletRequest req,
                                HttpServletResponse resp) throws IOException {
        String ctx = req.getContextPath();
        switch (role) {
            case "STUDENT":  resp.sendRedirect(ctx + "/student/dashboard");  break;
            case "ALUMNI":   resp.sendRedirect(ctx + "/alumni/dashboard");   break;
            case "OFFICER":
            case "ADMIN":    resp.sendRedirect(ctx + "/officer/dashboard");  break;
            default:         resp.sendRedirect(ctx + "/login");
        }
    }
}
