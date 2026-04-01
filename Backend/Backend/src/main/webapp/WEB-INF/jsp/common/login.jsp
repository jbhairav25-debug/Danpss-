<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Login – DANPSS</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" rel="stylesheet"/>
  <link href="<%= request.getContextPath() %>/css/danpss.css" rel="stylesheet"/>
</head>
<body class="bg-light">

<div class="min-vh-100 d-flex align-items-center justify-content-center py-5">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-5 col-lg-4">

        <!-- Logo -->
        <div class="text-center mb-4">
          <i class="fas fa-graduation-cap text-primary fa-3x mb-2"></i>
          <h2 class="fw-bold text-primary">DAN<span class="text-warning">PSS</span></h2>
          <p class="text-muted small">Digital Alumni Networking &amp; Placement Support</p>
        </div>

        <!-- Login Card -->
        <div class="card shadow border-0 rounded-4">
          <div class="card-body p-4">
            <h5 class="card-title fw-bold mb-4 text-center">Sign In</h5>

            <!-- Success / Error Alerts -->
            <% if (request.getAttribute("successMsg") != null) { %>
              <div class="alert alert-success py-2">
                <i class="fas fa-check-circle me-2"></i><%= request.getAttribute("successMsg") %>
              </div>
            <% } %>
            <% if ("true".equals(request.getParameter("logout"))) { %>
              <div class="alert alert-info py-2">
                <i class="fas fa-info-circle me-2"></i>You have been logged out successfully.
              </div>
            <% } %>
            <% if (request.getAttribute("error") != null) { %>
              <div class="alert alert-danger py-2">
                <i class="fas fa-exclamation-circle me-2"></i><%= request.getAttribute("error") %>
              </div>
            <% } %>

            <!-- Login Form -->
            <form action="<%= request.getContextPath() %>/login" method="POST" novalidate>
              <% if (request.getParameter("redirect") != null) { %>
                <input type="hidden" name="redirect" value="<%= request.getParameter("redirect") %>"/>
              <% } %>

              <div class="mb-3">
                <label class="form-label fw-semibold">Email Address</label>
                <div class="input-group">
                  <span class="input-group-text bg-light"><i class="fas fa-envelope text-muted"></i></span>
                  <input type="email" name="email" class="form-control"
                         placeholder="you@college.edu"
                         value="<%= request.getAttribute("enteredEmail") != null ? request.getAttribute("enteredEmail") : "" %>"
                         required autofocus/>
                </div>
              </div>

              <div class="mb-4">
                <label class="form-label fw-semibold">Password</label>
                <div class="input-group">
                  <span class="input-group-text bg-light"><i class="fas fa-lock text-muted"></i></span>
                  <input type="password" name="password" id="passwordInput"
                         class="form-control" placeholder="Enter password" required/>
                  <button type="button" class="btn btn-outline-secondary"
                          onclick="togglePassword('passwordInput', this)">
                    <i class="fas fa-eye"></i>
                  </button>
                </div>
              </div>

              <div class="d-flex justify-content-between align-items-center mb-4">
                <div class="form-check">
                  <input type="checkbox" class="form-check-input" name="remember" id="remember"/>
                  <label class="form-check-label small" for="remember">Keep me signed in</label>
                </div>
              </div>

              <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                <i class="fas fa-sign-in-alt me-2"></i>Sign In
              </button>
            </form>

            <hr class="my-4"/>

            <div class="text-center">
              <p class="mb-2 small text-muted">Don't have an account?</p>
              <div class="d-flex gap-2 justify-content-center">
                <a href="<%= request.getContextPath() %>/register?role=student"
                   class="btn btn-outline-primary btn-sm">
                  <i class="fas fa-user-graduate me-1"></i>Student
                </a>
                <a href="<%= request.getContextPath() %>/register?role=alumni"
                   class="btn btn-outline-success btn-sm">
                  <i class="fas fa-briefcase me-1"></i>Alumni
                </a>
              </div>
            </div>

            <!-- Demo Hint (remove in production) -->
            <div class="mt-3 p-2 bg-light rounded small text-muted">
              <i class="fas fa-info-circle text-primary me-1"></i>
              <strong>Demo:</strong> officer@danpss.com / Officer@123
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
  function togglePassword(inputId, btn) {
    const input = document.getElementById(inputId);
    const icon  = btn.querySelector('i');
    if (input.type === 'password') {
      input.type = 'text';
      icon.classList.replace('fa-eye', 'fa-eye-slash');
    } else {
      input.type = 'password';
      icon.classList.replace('fa-eye-slash', 'fa-eye');
    }
  }
</script>
</body>
</html>
