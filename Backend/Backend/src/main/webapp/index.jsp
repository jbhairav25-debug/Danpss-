<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // If already logged in, redirect to role dashboard
    String role = (String) (session != null ? session.getAttribute("userRole") : null);
    if (role != null) {
        switch (role) {
            case "STUDENT": response.sendRedirect(request.getContextPath() + "/student/dashboard"); return;
            case "ALUMNI":  response.sendRedirect(request.getContextPath() + "/alumni/dashboard");  return;
            case "OFFICER":
            case "ADMIN":   response.sendRedirect(request.getContextPath() + "/officer/dashboard"); return;
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>DANPSS – Digital Alumni Networking & Placement Support System</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" rel="stylesheet"/>
  <link href="<%= request.getContextPath() %>/css/danpss.css" rel="stylesheet"/>
</head>
<body>

<!-- Navbar -->
<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
  <div class="container">
    <a class="navbar-brand fw-bold" href="#">
      <i class="fas fa-graduation-cap me-2"></i>DAN<span class="text-warning">PSS</span>
    </a>
    <div class="ms-auto d-flex gap-2">
      <a href="<%= request.getContextPath() %>/login" class="btn btn-outline-light btn-sm">Login</a>
      <a href="<%= request.getContextPath() %>/register?role=student" class="btn btn-warning btn-sm fw-semibold">Register</a>
    </div>
  </div>
</nav>

<!-- Hero -->
<section class="bg-primary text-white py-5">
  <div class="container text-center py-4">
    <span class="badge bg-warning text-dark mb-3 px-3 py-2">🚀 Campus Placement Platform</span>
    <h1 class="display-5 fw-bold mb-3">
      Digital Alumni Networking &<br/>Placement Support System
    </h1>
    <p class="lead text-white-50 mb-4 mx-auto" style="max-width:600px">
      Connect students with alumni mentors, discover AI-matched jobs, and manage placement drives
      — all in one unified platform.
    </p>
    <div class="d-flex gap-3 justify-content-center flex-wrap">
      <a href="<%= request.getContextPath() %>/register?role=student"
         class="btn btn-warning btn-lg fw-semibold px-4">
        <i class="fas fa-user-graduate me-2"></i>Join as Student
      </a>
      <a href="<%= request.getContextPath() %>/register?role=alumni"
         class="btn btn-outline-light btn-lg px-4">
        <i class="fas fa-briefcase me-2"></i>Join as Alumni
      </a>
    </div>
    <!-- Stats -->
    <div class="row justify-content-center mt-5 g-3">
      <div class="col-auto">
        <div class="bg-white bg-opacity-10 rounded-3 px-4 py-2">
          <div class="fs-4 fw-bold">2,400+</div>
          <small class="text-white-50">Students Placed</small>
        </div>
      </div>
      <div class="col-auto">
        <div class="bg-white bg-opacity-10 rounded-3 px-4 py-2">
          <div class="fs-4 fw-bold">500+</div>
          <small class="text-white-50">Alumni Mentors</small>
        </div>
      </div>
      <div class="col-auto">
        <div class="bg-white bg-opacity-10 rounded-3 px-4 py-2">
          <div class="fs-4 fw-bold">200+</div>
          <small class="text-white-50">Companies</small>
        </div>
      </div>
    </div>
  </div>
</section>

<!-- Features -->
<section class="py-5 bg-light">
  <div class="container">
    <h2 class="text-center fw-bold mb-5">Everything You Need</h2>
    <div class="row g-4">
      <div class="col-md-4">
        <div class="card border-0 rounded-4 shadow-sm h-100 text-center p-4">
          <div class="fs-1 mb-3">🤖</div>
          <h5 class="fw-bold">AI Job Matching</h5>
          <p class="text-muted">Rule-based recommendation engine matches you to jobs based on skills, CGPA, and department.</p>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card border-0 rounded-4 shadow-sm h-100 text-center p-4">
          <div class="fs-1 mb-3">🤝</div>
          <h5 class="fw-bold">Alumni Mentorship</h5>
          <p class="text-muted">Connect with verified alumni at top companies for 1-on-1 career guidance and interview prep.</p>
        </div>
      </div>
      <div class="col-md-4">
        <div class="card border-0 rounded-4 shadow-sm h-100 text-center p-4">
          <div class="fs-1 mb-3">📊</div>
          <h5 class="fw-bold">Placement Analytics</h5>
          <p class="text-muted">Placement officers get real-time dashboards, reports, and funnel analytics.</p>
        </div>
      </div>
    </div>
  </div>
</section>

<!-- Roles -->
<section class="py-5">
  <div class="container">
    <h2 class="text-center fw-bold mb-5">Who is DANPSS for?</h2>
    <div class="row g-4 justify-content-center">
      <div class="col-md-3">
        <div class="card border-primary border-2 rounded-4 shadow-sm text-center p-4 h-100">
          <i class="fas fa-user-graduate text-primary fa-3x mb-3"></i>
          <h6 class="fw-bold">Students</h6>
          <small class="text-muted">Browse jobs, track applications, get recommendations, connect with mentors</small>
        </div>
      </div>
      <div class="col-md-3">
        <div class="card border-success border-2 rounded-4 shadow-sm text-center p-4 h-100">
          <i class="fas fa-user-tie text-success fa-3x mb-3"></i>
          <h6 class="fw-bold">Alumni</h6>
          <small class="text-muted">Post jobs, mentor juniors, give back to your alma mater</small>
        </div>
      </div>
      <div class="col-md-3">
        <div class="card border-warning border-2 rounded-4 shadow-sm text-center p-4 h-100">
          <i class="fas fa-chalkboard-teacher text-warning fa-3x mb-3"></i>
          <h6 class="fw-bold">Placement Officers</h6>
          <small class="text-muted">Manage students, track placements, generate reports</small>
        </div>
      </div>
    </div>
  </div>
</section>

<footer class="bg-dark text-light py-4 text-center">
  <p class="mb-0">&copy; <%= java.time.Year.now().getValue() %> DANPSS · Built with Java MVC + Servlets + JDBC + MySQL</p>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
