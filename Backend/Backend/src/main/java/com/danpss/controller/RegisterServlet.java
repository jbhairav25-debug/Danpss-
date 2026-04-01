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
 * RegisterServlet — handles GET (show form) and POST (process registration)
 * for both STUDENT and ALUMNI roles.
 *
 * URL mapping:
 *   GET  /register?role=student   → register-student.jsp
 *   GET  /register?role=alumni    → register-alumni.jsp
 *   POST /register                → validate + persist + redirect to login
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO    userDAO    = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final AlumniDAO  alumniDAO  = new AlumniDAO();

    // ── GET ───────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String role = req.getParameter("role");
        if ("alumni".equalsIgnoreCase(role)) {
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-alumni.jsp")
               .forward(req, resp);
        } else {
            // Default: student registration
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-student.jsp")
               .forward(req, resp);
        }
    }

    // ── POST ──────────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String role = req.getParameter("role");   // "student" or "alumni"

        if ("alumni".equalsIgnoreCase(role)) {
            handleAlumniRegistration(req, resp);
        } else {
            handleStudentRegistration(req, resp);
        }
    }

    // ── STUDENT REGISTRATION ──────────────────────────────────────────────

    private void handleStudentRegistration(HttpServletRequest req,
                                           HttpServletResponse resp)
            throws ServletException, IOException {

        // -- collect fields --
        String email       = req.getParameter("email");
        String password    = req.getParameter("password");
        String confirm     = req.getParameter("confirmPassword");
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

        // -- validate --
        StringBuilder errors = new StringBuilder();

        if (!ValidationUtil.isValidEmail(email))
            errors.append("Invalid email address. ");
        if (userDAO.emailExists(email))
            errors.append("Email already registered. ");
        if (!ValidationUtil.isValidPassword(password))
            errors.append("Password must be 8+ chars with uppercase, digit and special char. ");
        if (!password.equals(confirm))
            errors.append("Passwords do not match. ");
        if (ValidationUtil.isBlank(fullName))
            errors.append("Full name is required. ");
        if (!ValidationUtil.isBlank(phone) && !ValidationUtil.isValidPhone(phone))
            errors.append("Invalid phone number. ");

        int gradYear = ValidationUtil.parseIntSafe(gradYearStr, 0);
        if (gradYear < 2000 || gradYear > 2030)
            errors.append("Invalid graduation year. ");

        double cgpa = ValidationUtil.parseDoubleSafe(cgpaStr, -1);
        if (cgpa < 0 || cgpa > 10)
            errors.append("CGPA must be between 0 and 10. ");

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString());
            req.setAttribute("formData", req.getParameterMap());
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-student.jsp")
               .forward(req, resp);
            return;
        }

        // -- persist user --
        User user = new User(email.toLowerCase(), PasswordUtil.hash(password), User.Role.STUDENT);
        int userId = userDAO.insertUser(user);
        if (userId < 0) {
            req.setAttribute("error", "Registration failed. Please try again.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-student.jsp")
               .forward(req, resp);
            return;
        }

        // -- persist student profile --
        Student student = new Student();
        student.setUserId(userId);
        student.setFullName(fullName.trim());
        student.setRollNumber(rollNumber == null ? null : rollNumber.trim());
        student.setDepartment(department);
        student.setDegree(degree);
        student.setGraduationYear(gradYear);
        student.setCgpa(cgpa);
        student.setPhone(phone);
        student.setCity(city);
        student.setLinkedinUrl(linkedin);
        student.setSkills(skills);
        student.setBio(bio);

        int studentId = studentDAO.insertStudent(student);
        if (studentId < 0) {
            req.setAttribute("error", "Profile creation failed. Please contact administrator.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-student.jsp")
               .forward(req, resp);
            return;
        }

        // -- success: redirect to login with message --
        resp.sendRedirect(req.getContextPath() + "/login?registered=true");
    }

    // ── ALUMNI REGISTRATION ───────────────────────────────────────────────

    private void handleAlumniRegistration(HttpServletRequest req,
                                          HttpServletResponse resp)
            throws ServletException, IOException {

        String email          = req.getParameter("email");
        String password       = req.getParameter("password");
        String confirm        = req.getParameter("confirmPassword");
        String fullName       = req.getParameter("fullName");
        String rollNumber     = req.getParameter("rollNumber");
        String department     = req.getParameter("department");
        String gradYearStr    = req.getParameter("graduationYear");
        String currentCompany = req.getParameter("currentCompany");
        String designation    = req.getParameter("currentDesignation");
        String industry       = req.getParameter("industry");
        String expStr         = req.getParameter("experienceYears");
        String city           = req.getParameter("city");
        String phone          = req.getParameter("phone");
        String linkedin       = req.getParameter("linkedinUrl");
        String skills         = req.getParameter("skills");
        String bio            = req.getParameter("bio");
        String isMentorStr    = req.getParameter("isMentor");
        String mentorCapStr   = req.getParameter("mentorCapacity");

        // -- validate --
        StringBuilder errors = new StringBuilder();
        if (!ValidationUtil.isValidEmail(email))
            errors.append("Invalid email. ");
        if (userDAO.emailExists(email))
            errors.append("Email already registered. ");
        if (!ValidationUtil.isValidPassword(password))
            errors.append("Password must be 8+ chars with uppercase, digit and special char. ");
        if (!password.equals(confirm))
            errors.append("Passwords do not match. ");
        if (ValidationUtil.isBlank(fullName))
            errors.append("Full name is required. ");
        if (ValidationUtil.isBlank(currentCompany))
            errors.append("Current company is required. ");
        if (!ValidationUtil.isBlank(phone) && !ValidationUtil.isValidPhone(phone))
            errors.append("Invalid phone number. ");

        int gradYear = ValidationUtil.parseIntSafe(gradYearStr, 0);
        if (gradYear < 1990 || gradYear > 2024)
            errors.append("Invalid graduation year. ");

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString());
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-alumni.jsp")
               .forward(req, resp);
            return;
        }

        // -- persist user --
        User user = new User(email.toLowerCase(), PasswordUtil.hash(password), User.Role.ALUMNI);
        int userId = userDAO.insertUser(user);
        if (userId < 0) {
            req.setAttribute("error", "Registration failed. Please try again.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-alumni.jsp")
               .forward(req, resp);
            return;
        }

        // -- persist alumni profile --
        Alumni alumni = new Alumni();
        alumni.setUserId(userId);
        alumni.setFullName(fullName.trim());
        alumni.setRollNumber(rollNumber == null ? null : rollNumber.trim());
        alumni.setDepartment(department);
        alumni.setGraduationYear(gradYear);
        alumni.setCurrentCompany(currentCompany.trim());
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

        int alumniId = alumniDAO.insertAlumni(alumni);
        if (alumniId < 0) {
            req.setAttribute("error", "Profile creation failed.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/register-alumni.jsp")
               .forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/login?registered=true");
    }
}
