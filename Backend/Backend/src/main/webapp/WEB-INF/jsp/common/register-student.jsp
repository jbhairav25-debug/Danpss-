<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Student Registration – DANPSS</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" rel="stylesheet"/>
  <link href="<%= request.getContextPath() %>/css/danpss.css" rel="stylesheet"/>
</head>
<body class="bg-light">
<div class="container py-5">
  <div class="row justify-content-center">
    <div class="col-lg-8">

      <!-- Header -->
      <div class="text-center mb-4">
        <i class="fas fa-graduation-cap text-primary fa-2x mb-2"></i>
        <h3 class="fw-bold">Student Registration</h3>
        <p class="text-muted">Create your DANPSS account to access jobs, mentors, and more</p>
      </div>

      <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-danger">
          <i class="fas fa-exclamation-circle me-2"></i><%= request.getAttribute("error") %>
        </div>
      <% } %>

      <div class="card shadow border-0 rounded-4">
        <div class="card-body p-4 p-md-5">
          <form action="<%= request.getContextPath() %>/register" method="POST" novalidate>
            <input type="hidden" name="role" value="student"/>

            <!-- ── Personal Info ── -->
            <h6 class="text-primary fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-user me-2"></i>Personal Information
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Full Name <span class="text-danger">*</span></label>
                <input type="text" name="fullName" class="form-control"
                       placeholder="e.g. Kartik Patel" required/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Email Address <span class="text-danger">*</span></label>
                <input type="email" name="email" class="form-control"
                       placeholder="you@college.edu" required/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Phone Number</label>
                <input type="tel" name="phone" class="form-control" placeholder="10-digit mobile"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">City</label>
                <input type="text" name="city" class="form-control" placeholder="e.g. Hyderabad"/>
              </div>
            </div>

            <!-- ── Academic Details ── -->
            <h6 class="text-primary fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-book me-2"></i>Academic Details
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Roll Number</label>
                <input type="text" name="rollNumber" class="form-control" placeholder="e.g. CS2021001"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Department <span class="text-danger">*</span></label>
                <select name="department" class="form-select" required>
                  <option value="">Select Department</option>
                  <option>Computer Science</option>
                  <option>Information Technology</option>
                  <option>Electronics & Communication</option>
                  <option>Electrical Engineering</option>
                  <option>Mechanical Engineering</option>
                  <option>Civil Engineering</option>
                  <option>Chemical Engineering</option>
                  <option>MBA</option>
                  <option>MCA</option>
                </select>
              </div>
              <div class="col-md-4">
                <label class="form-label">Degree</label>
                <select name="degree" class="form-select">
                  <option>B.Tech</option><option>B.E.</option>
                  <option>M.Tech</option><option>MBA</option><option>MCA</option>
                </select>
              </div>
              <div class="col-md-4">
                <label class="form-label">Graduation Year <span class="text-danger">*</span></label>
                <input type="number" name="graduationYear" class="form-control"
                       placeholder="e.g. 2025" min="2020" max="2030" required/>
              </div>
              <div class="col-md-4">
                <label class="form-label">CGPA <span class="text-danger">*</span></label>
                <input type="number" name="cgpa" class="form-control"
                       placeholder="e.g. 8.5" min="0" max="10" step="0.01" required/>
              </div>
            </div>

            <!-- ── Skills & Profile ── -->
            <h6 class="text-primary fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-tools me-2"></i>Skills & Profile
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-12">
                <label class="form-label">Skills <small class="text-muted">(comma-separated)</small></label>
                <input type="text" name="skills" class="form-control"
                       placeholder="e.g. Java, Python, SQL, React"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">LinkedIn URL</label>
                <input type="url" name="linkedinUrl" class="form-control"
                       placeholder="https://linkedin.com/in/yourname"/>
              </div>
              <div class="col-12">
                <label class="form-label">Bio</label>
                <textarea name="bio" class="form-control" rows="2"
                          placeholder="Brief introduction about yourself..."></textarea>
              </div>
            </div>

            <!-- ── Account Setup ── -->
            <h6 class="text-primary fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-lock me-2"></i>Account Credentials
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Password <span class="text-danger">*</span></label>
                <div class="input-group">
                  <input type="password" name="password" id="pwd" class="form-control"
                         placeholder="Min 8 chars, 1 uppercase, 1 digit, 1 special" required
                         oninput="checkStrength(this.value)"/>
                  <button type="button" class="btn btn-outline-secondary"
                          onclick="togglePassword('pwd', this)"><i class="fas fa-eye"></i></button>
                </div>
                <div class="progress mt-2" style="height:4px">
                  <div id="strengthBar" class="progress-bar" style="width:0%"></div>
                </div>
                <small id="strengthText" class="text-muted"></small>
              </div>
              <div class="col-md-6">
                <label class="form-label">Confirm Password <span class="text-danger">*</span></label>
                <input type="password" name="confirmPassword" class="form-control"
                       placeholder="Re-enter password" required/>
              </div>
            </div>

            <div class="form-check mb-4">
              <input type="checkbox" class="form-check-input" id="agree" required/>
              <label class="form-check-label small" for="agree">
                I agree to the <a href="#" class="text-primary">Terms of Service</a> and
                <a href="#" class="text-primary">Privacy Policy</a>
              </label>
            </div>

            <div class="d-flex gap-3">
              <button type="submit" class="btn btn-primary flex-grow-1 py-2 fw-semibold">
                <i class="fas fa-user-plus me-2"></i>Create Account
              </button>
              <a href="<%= request.getContextPath() %>/login" class="btn btn-outline-secondary">
                Already have an account?
              </a>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
  function togglePassword(id, btn) {
    const input = document.getElementById(id);
    const icon  = btn.querySelector('i');
    input.type  = input.type === 'password' ? 'text' : 'password';
    icon.classList.toggle('fa-eye'); icon.classList.toggle('fa-eye-slash');
  }
  function checkStrength(pwd) {
    const bar  = document.getElementById('strengthBar');
    const text = document.getElementById('strengthText');
    let score  = 0;
    if (pwd.length >= 8) score++;
    if (/[A-Z]/.test(pwd)) score++;
    if (/[0-9]/.test(pwd)) score++;
    if (/[^A-Za-z0-9]/.test(pwd)) score++;
    const levels = ['', 'bg-danger', 'bg-warning', 'bg-info', 'bg-success'];
    const labels = ['', 'Weak', 'Fair', 'Good', 'Strong'];
    bar.className = 'progress-bar ' + (levels[score] || '');
    bar.style.width = (score * 25) + '%';
    text.textContent = labels[score] || '';
    text.className = 'small ' + (score >= 3 ? 'text-success' : 'text-muted');
  }
</script>
</body>
</html>
