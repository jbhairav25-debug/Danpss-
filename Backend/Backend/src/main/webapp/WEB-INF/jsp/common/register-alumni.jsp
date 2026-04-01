<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Alumni Registration – DANPSS</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" rel="stylesheet"/>
  <link href="<%= request.getContextPath() %>/css/danpss.css" rel="stylesheet"/>
</head>
<body class="bg-light">
<div class="container py-5">
  <div class="row justify-content-center">
    <div class="col-lg-9">
      <div class="text-center mb-4">
        <i class="fas fa-user-tie text-success fa-2x mb-2"></i>
        <h3 class="fw-bold">Alumni Registration</h3>
        <p class="text-muted">Give back to your college — mentor students and post opportunities</p>
      </div>

      <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
      <% } %>

      <div class="card shadow border-0 rounded-4">
        <div class="card-body p-4 p-md-5">
          <form action="<%= request.getContextPath() %>/register" method="POST" novalidate>
            <input type="hidden" name="role" value="alumni"/>

            <!-- Personal Info -->
            <h6 class="text-success fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-user me-2"></i>Personal Information
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Full Name <span class="text-danger">*</span></label>
                <input type="text" name="fullName" class="form-control" required placeholder="e.g. Riya Sharma"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Email Address <span class="text-danger">*</span></label>
                <input type="email" name="email" class="form-control" required placeholder="you@company.com"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Phone</label>
                <input type="tel" name="phone" class="form-control" placeholder="10-digit mobile"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">City</label>
                <input type="text" name="city" class="form-control" placeholder="e.g. Bengaluru"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">LinkedIn URL</label>
                <input type="url" name="linkedinUrl" class="form-control" placeholder="https://linkedin.com/in/…"/>
              </div>
            </div>

            <!-- Academic Details -->
            <h6 class="text-success fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-graduation-cap me-2"></i>Academic Background
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-4">
                <label class="form-label">Roll Number</label>
                <input type="text" name="rollNumber" class="form-control" placeholder="Your batch roll no."/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Department</label>
                <select name="department" class="form-select">
                  <option value="">Select</option>
                  <option>Computer Science</option>
                  <option>Information Technology</option>
                  <option>Electronics & Communication</option>
                  <option>Electrical Engineering</option>
                  <option>Mechanical Engineering</option>
                  <option>Civil Engineering</option>
                  <option>MBA</option>
                  <option>MCA</option>
                </select>
              </div>
              <div class="col-md-4">
                <label class="form-label">Graduation Year <span class="text-danger">*</span></label>
                <input type="number" name="graduationYear" class="form-control" required
                       placeholder="e.g. 2019" min="1990" max="2024"/>
              </div>
            </div>

            <!-- Professional Details -->
            <h6 class="text-success fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-briefcase me-2"></i>Professional Details
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Current Company <span class="text-danger">*</span></label>
                <input type="text" name="currentCompany" class="form-control" required placeholder="e.g. Google"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Current Designation</label>
                <input type="text" name="currentDesignation" class="form-control" placeholder="e.g. Senior SDE"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Industry</label>
                <select name="industry" class="form-select">
                  <option value="">Select</option>
                  <option>Technology</option><option>FinTech</option>
                  <option>E-commerce</option><option>Banking</option>
                  <option>Consulting</option><option>Other</option>
                </select>
              </div>
              <div class="col-md-4">
                <label class="form-label">Years of Experience</label>
                <input type="number" name="experienceYears" class="form-control" min="0" placeholder="e.g. 4"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Skills</label>
                <input type="text" name="skills" class="form-control" placeholder="Java, Python, React…"/>
              </div>
              <div class="col-12">
                <label class="form-label">Bio</label>
                <textarea name="bio" class="form-control" rows="2" placeholder="Brief professional bio…"></textarea>
              </div>
            </div>

            <!-- Mentorship -->
            <h6 class="text-success fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-handshake me-2"></i>Mentorship Preferences
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-12">
                <div class="form-check form-switch">
                  <input type="checkbox" class="form-check-input" name="isMentor" id="isMentor"
                         onchange="toggleMentorCapacity(this)"/>
                  <label class="form-check-label fw-semibold" for="isMentor">
                    I am willing to mentor students
                  </label>
                </div>
              </div>
              <div class="col-md-4" id="mentorCapacityDiv" style="display:none">
                <label class="form-label">Max Students I can Mentor</label>
                <input type="number" name="mentorCapacity" class="form-control" min="1" max="20" placeholder="e.g. 3"/>
              </div>
            </div>

            <!-- Credentials -->
            <h6 class="text-success fw-bold mb-3 border-bottom pb-2">
              <i class="fas fa-lock me-2"></i>Account Credentials
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Password <span class="text-danger">*</span></label>
                <div class="input-group">
                  <input type="password" name="password" id="pwd" class="form-control"
                         placeholder="Min 8 chars, uppercase, digit, special" required/>
                  <button type="button" class="btn btn-outline-secondary"
                          onclick="togglePassword('pwd',this)"><i class="fas fa-eye"></i></button>
                </div>
              </div>
              <div class="col-md-6">
                <label class="form-label">Confirm Password <span class="text-danger">*</span></label>
                <input type="password" name="confirmPassword" class="form-control" required/>
              </div>
            </div>

            <div class="d-flex gap-3">
              <button type="submit" class="btn btn-success flex-grow-1 py-2 fw-semibold">
                <i class="fas fa-user-plus me-2"></i>Create Alumni Account
              </button>
              <a href="<%= request.getContextPath() %>/login" class="btn btn-outline-secondary">
                Already registered?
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
  function toggleMentorCapacity(cb) {
    document.getElementById('mentorCapacityDiv').style.display = cb.checked ? 'block' : 'none';
  }
  function togglePassword(id, btn) {
    const i = document.getElementById(id);
    const ic = btn.querySelector('i');
    i.type = i.type === 'password' ? 'text' : 'password';
    ic.classList.toggle('fa-eye'); ic.classList.toggle('fa-eye-slash');
  }
</script>
</body>
</html>
