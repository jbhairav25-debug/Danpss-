<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
    boolean editMode = Boolean.TRUE.equals(request.getAttribute("editMode"));
    com.danpss.model.Job job = (com.danpss.model.Job) request.getAttribute("job");
    request.setAttribute("pageTitle", (editMode ? "Edit Job" : "Post a Job") + " – DANPSS");
%>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <div class="row justify-content-center">
    <div class="col-lg-9">
      <div class="d-flex align-items-center gap-2 mb-4">
        <a href="javascript:history.back()" class="btn btn-outline-secondary btn-sm">
          <i class="fas fa-arrow-left"></i>
        </a>
        <div>
          <h4 class="fw-bold mb-0"><%= editMode ? "Edit Job Post" : "Post a New Job" %></h4>
          <p class="text-muted mb-0 small">Reach eligible students at your alma mater</p>
        </div>
      </div>

      <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
      <% } %>

      <div class="card border-0 shadow-sm rounded-4">
        <div class="card-body p-4 p-md-5">
          <form action="<%= request.getContextPath() %><%= editMode ? "/job/edit" : "/job/new" %>"
                method="POST" novalidate>

            <% if (editMode && job != null) { %>
              <input type="hidden" name="jobId" value="<c:out value="${job.jobId}"/>"/>
            <% } %>

            <!-- Basic Info -->
            <h6 class="fw-bold text-primary border-bottom pb-2 mb-3">
              <i class="fas fa-briefcase me-2"></i>Basic Information
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Job Title <span class="text-danger">*</span></label>
                <input type="text" name="title" class="form-control" required
                       placeholder="e.g. Software Engineer II"
                       value="<c:out value="${job.title}"/>"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Company <span class="text-danger">*</span></label>
                <input type="text" name="company" class="form-control" required
                       placeholder="e.g. Google"
                       value="<c:out value="${job.company}"/>"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Industry</label>
                <select name="industry" class="form-select">
                  <option value="">Select</option>
                  <option value="Technology">Technology</option>
                  <option value="FinTech">FinTech</option>
                  <option value="E-commerce">E-commerce</option>
                  <option value="HealthTech">HealthTech</option>
                  <option value="Consulting">Consulting</option>
                  <option value="Banking">Banking</option>
                  <option value="Manufacturing">Manufacturing</option>
                  <option value="Other">Other</option>
                </select>
              </div>
              <div class="col-md-4">
                <label class="form-label">Work Mode</label>
                <select name="workMode" class="form-select">
                  <option value="ON_SITE">On-site</option>
                  <option value="REMOTE">Remote</option>
                  <option value="HYBRID">Hybrid</option>
                </select>
              </div>
              <div class="col-md-4">
                <label class="form-label">Job Type</label>
                <select name="jobType" class="form-select">
                  <option value="FULL_TIME">Full-time</option>
                  <option value="PART_TIME">Part-time</option>
                  <option value="CONTRACT">Contract</option>
                </select>
              </div>
              <div class="col-md-6">
                <label class="form-label">Location</label>
                <input type="text" name="location" class="form-control"
                       placeholder="e.g. Bengaluru, Karnataka"
                       value="<c:out value="${job.location}"/>"/>
              </div>
              <div class="col-md-3">
                <label class="form-label">Openings</label>
                <input type="number" name="openings" class="form-control"
                       min="1" value="<c:out value="${job.openings > 0 ? job.openings : 1}"/>"/>
              </div>
              <div class="col-md-3">
                <label class="form-label">Application Deadline</label>
                <input type="date" name="deadline" class="form-control"
                       value="<c:out value="${job.deadline}"/>"/>
              </div>
            </div>

            <!-- Compensation -->
            <h6 class="fw-bold text-primary border-bottom pb-2 mb-3">
              <i class="fas fa-rupee-sign me-2"></i>Compensation
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-6">
                <label class="form-label">Min Salary (LPA)</label>
                <input type="number" name="salaryMin" class="form-control"
                       step="0.5" placeholder="e.g. 10"
                       value="<c:out value="${job.salaryMin}"/>"/>
              </div>
              <div class="col-md-6">
                <label class="form-label">Max Salary (LPA)</label>
                <input type="number" name="salaryMax" class="form-control"
                       step="0.5" placeholder="e.g. 20"
                       value="<c:out value="${job.salaryMax}"/>"/>
              </div>
            </div>

            <!-- Eligibility -->
            <h6 class="fw-bold text-primary border-bottom pb-2 mb-3">
              <i class="fas fa-filter me-2"></i>Eligibility Criteria
            </h6>
            <div class="row g-3 mb-4">
              <div class="col-md-4">
                <label class="form-label">Minimum CGPA</label>
                <input type="number" name="minCgpa" class="form-control"
                       step="0.1" min="0" max="10" placeholder="e.g. 7.0"
                       value="<c:out value="${job.minCgpa > 0 ? job.minCgpa : ''}"/>"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Min Grad Year</label>
                <input type="number" name="minGradYear" class="form-control"
                       placeholder="e.g. 2024"
                       value="<c:out value="${job.minGradYear > 0 ? job.minGradYear : ''}"/>"/>
              </div>
              <div class="col-md-4">
                <label class="form-label">Max Grad Year</label>
                <input type="number" name="maxGradYear" class="form-control"
                       placeholder="e.g. 2025"
                       value="<c:out value="${job.maxGradYear > 0 ? job.maxGradYear : ''}"/>"/>
              </div>
              <div class="col-12">
                <label class="form-label">Eligible Departments
                  <small class="text-muted">(comma-separated, blank = all)</small>
                </label>
                <input type="text" name="eligibleDepts" class="form-control"
                       placeholder="e.g. Computer Science, Information Technology"
                       value="<c:out value="${job.eligibleDepts}"/>"/>
              </div>
              <div class="col-12">
                <label class="form-label">Required Skills
                  <small class="text-muted">(comma-separated — used for AI matching)</small>
                </label>
                <input type="text" name="requiredSkills" class="form-control"
                       placeholder="e.g. Java, Spring Boot, MySQL, REST API"
                       value="<c:out value="${job.requiredSkills}"/>"/>
              </div>
            </div>

            <!-- Description -->
            <h6 class="fw-bold text-primary border-bottom pb-2 mb-3">
              <i class="fas fa-align-left me-2"></i>Job Description
            </h6>
            <div class="mb-3">
              <label class="form-label">Job Description <span class="text-danger">*</span></label>
              <textarea name="description" class="form-control" rows="5" required
                        placeholder="Describe the role, responsibilities, team culture…"><c:out value="${job.description}"/></textarea>
            </div>
            <div class="mb-4">
              <label class="form-label">Requirements / Qualifications</label>
              <textarea name="requirements" class="form-control" rows="4"
                        placeholder="List out specific requirements or qualifications…"><c:out value="${job.requirements}"/></textarea>
            </div>

            <div class="d-flex gap-3">
              <button type="submit" class="btn btn-primary flex-grow-1 py-2 fw-semibold">
                <i class="fas fa-<%= editMode ? "save" : "rocket" %> me-2"></i>
                <%= editMode ? "Save Changes" : "Publish Job" %>
              </button>
              <a href="javascript:history.back()" class="btn btn-outline-secondary">Cancel</a>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</div></main>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
