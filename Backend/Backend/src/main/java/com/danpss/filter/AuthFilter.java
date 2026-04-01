package com.danpss.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * AuthFilter — session-based role access control (Session 7).
 *
 * Rules:
 *   /student/*  → STUDENT only
 *   /alumni/*   → ALUMNI only
 *   /officer/*  → OFFICER or ADMIN
 *   /job/new, /job/edit, /job/close,
 *   /internship/new, /internship/edit, /internship/close
 *               → ALUMNI or OFFICER or ADMIN
 *   /application/status, /application/manage
 *               → OFFICER, ADMIN, or ALUMNI
 *   Public paths → no authentication required
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    // Paths that are publicly accessible without login
    private static final Set<String> PUBLIC_PATHS = new HashSet<>(Arrays.asList(
        "/login", "/register", "/logout",
        "/job/list", "/job/detail",
        "/internship/list", "/internship/detail",
        "/index.jsp", "/"
    ));

    // URL prefix → required roles
    // Order matters — more specific first

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  httpReq  = (HttpServletRequest)  request;
        HttpServletResponse httpResp = (HttpServletResponse) response;

        // Disable caching for all protected pages
        httpResp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResp.setHeader("Pragma",        "no-cache");
        httpResp.setDateHeader("Expires",   0);

        String contextPath = httpReq.getContextPath();
        String uri         = httpReq.getRequestURI();
        String path        = uri.substring(contextPath.length());

        // ── 1. Always allow static resources ─────────────────────────────
        if (path.startsWith("/css/")    ||
            path.startsWith("/js/")     ||
            path.startsWith("/images/") ||
            path.startsWith("/fonts/")) {
            chain.doFilter(request, response);
            return;
        }

        // ── 2. Always allow public paths ──────────────────────────────────
        for (String pub : PUBLIC_PATHS) {
            if (path.equals(pub) || path.startsWith(pub + "?")) {
                chain.doFilter(request, response);
                return;
            }
        }

        // ── 3. Check session ──────────────────────────────────────────────
        HttpSession session = httpReq.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("userRole") : null;

        if (role == null) {
            // Not logged in — redirect to login, preserve intended URL
            httpResp.sendRedirect(contextPath + "/login?redirect=" +
                java.net.URLEncoder.encode(path, "UTF-8"));
            return;
        }

        // ── 4. Role-based access enforcement ─────────────────────────────

        if (path.startsWith("/student/")) {
            if (!"STUDENT".equals(role)) { forbidden(httpResp, contextPath, role); return; }
        }
        else if (path.startsWith("/alumni/")) {
            if (!"ALUMNI".equals(role)) { forbidden(httpResp, contextPath, role); return; }
        }
        else if (path.startsWith("/officer/")) {
            if (!"OFFICER".equals(role) && !"ADMIN".equals(role)) {
                forbidden(httpResp, contextPath, role); return;
            }
        }
        else if (path.equals("/job/new")  || path.equals("/job/edit")  || path.equals("/job/close") ||
                 path.equals("/internship/new") || path.equals("/internship/edit") ||
                 path.equals("/internship/close")) {
            if (!"ALUMNI".equals(role) && !"OFFICER".equals(role) && !"ADMIN".equals(role)) {
                forbidden(httpResp, contextPath, role); return;
            }
        }
        else if (path.equals("/application/status") || path.equals("/application/manage")) {
            if (!"OFFICER".equals(role) && !"ADMIN".equals(role) && !"ALUMNI".equals(role)) {
                forbidden(httpResp, contextPath, role); return;
            }
        }

        // ── 5. Allowed — continue the chain ──────────────────────────────
        chain.doFilter(request, response);
    }

    /** Redirect to the role's home dashboard with an access-denied flag. */
    private void forbidden(HttpServletResponse resp, String ctx, String role)
            throws IOException {
        switch (role) {
            case "STUDENT": resp.sendRedirect(ctx + "/student/dashboard?error=forbidden"); break;
            case "ALUMNI":  resp.sendRedirect(ctx + "/alumni/dashboard?error=forbidden");  break;
            default:        resp.sendRedirect(ctx + "/officer/dashboard?error=forbidden"); break;
        }
    }

    @Override public void init(FilterConfig config) {}
    @Override public void destroy() {}
}
