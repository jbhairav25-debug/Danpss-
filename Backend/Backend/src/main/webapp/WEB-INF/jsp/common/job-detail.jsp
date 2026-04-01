<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
    com.danpss.model.Job job = (com.danpss.model.Job) request.getAttribute("job");
    boolean alreadyApplied = Boolean.TRUE.equals(request.getAttribute("alreadyApplied"));
    String role = (String) session.getAttribute("userRole");
    request.setAttribute("pageTitle", job != null ? job.getTitle() + " – DANPSS" : "Job Detail");
%>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <c:if test="${job == null}">
    <div class="alert alert-danger">Job not found.</div>
  </c:if>

  <c:if test="${job != null}">
    <!-- Breadcrumb -->
    <nav aria-label="breadcrumb" class="mb-3">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="<%= request.getContextPath() %>/student/jobs">Jobs</a></li>
        <li class="breadcrumb-item active"><c:out value="${job.title}"/></li>
      </ol>
    </nav>

    <div class="row g-4">
      <!-- Main Content -->
      <div class="col-lg-8">
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-body p-4 p-md-5">
            <!-- Header -->
            <div class="d-flex align-items-start gap-4 mb-4">
              <div class="company-logo-lg bg-primary-subtle text-primary rounded-3
                           d-flex align-items-center justify-content-center fw-bold fs-2">
                <c:out value="${job.company.charAt(0)}"/>
              </div>
              <div class="flex-grow-1">
                <h3 class="fw-bold mb-1"><c:out value="${job.title}"/></h3>
                <h6 class="text-muted mb-2">
                  <i class="fas fa-building me-1"></i><c:out value="${job.company}"/>
                  <c:if test="${not empty job.industry}">
                    · <c:out value="${job.industry}"/>
                  </c:if>
                </h6>
                <div class="d-flex flex-wrap gap-2">
                  <span class="badge bg-primary-subtle text-primary border">
                    <i class="fas fa-map-marker-alt me-1"></i><c:out value="${job.location}"/>
                  </span>
                  <span class="badge bg-secondary-subtle text-secondary border">
                    <i class="fas fa-briefcase me-1"></i>
                    <c:out value="${job.jobType.toString().replace('_',' ')}"/>
                  </span>
                  <span class="badge bg-info-subtle text-info border">
                    <i class="fas fa-home me-1"></i>
                    <c:out value="${job.workMode.toString().replace('_',' ')}"/>
                  </span>
                  <span class="badge ${job.status == 'ACTIVE' ? 'bg-success' : 'bg-danger'}">
                    <c:out value="${job.status}"/>
                  </span>
                </div>
              </div>
            </div>

            <!-- Salary -->
            <c:if test="${job.salaryMin != null || job.salaryMax != null}">
              <div class="alert alert-warning py-2 d-inline-block mb-4">
                <i class="fas fa-rupee-sign me-1"></i>
                <strong>
                  <c:if test="${job.salaryMin != null}">₹<c:out value="${job.salaryMin}"/></c:if>
                  <c:if test="${job.salaryMax != null}"> – ₹<c:out value="${job.salaryMax}"/> LPA</c:if>
                </strong>
              </div>
            </c:if>

            <!-- Description -->
            <c:if test="${not empty job.description}">
              <h6 class="fw-bold border-bottom pb-2 mb-3">About the Role</h6>
              <p style="white-space:pre-wrap"><c:out value="${job.description}"/></p>
            </c:if>

            <!-- Requirements -->
            <c:if test="${not empty job.requirements}">
              <h6 class="fw-bold border-bottom pb-2 mb-3 mt-4">Requirements</h6>
              <p style="white-space:pre-wrap"><c:out value="${job.requirements}"/></p>
            </c:if>

            <!-- Required Skills -->
            <c:if test="${not empty job.requiredSkills}">
              <h6 class="fw-bold border-bottom pb-2 mb-3 mt-4">Required Skills</h6>
              <div class="d-flex flex-wrap gap-2">
                <c:forEach var="skill" items="${job.requiredSkillsArray}">
                  <span class="badge bg-primary-subtle text-primary border fs-6 px-3 py-2">
                    <c:out value="${skill}"/>
                  </span>
                </c:forEach>
              </div>
            </c:if>
          </div>
        </div>
      </div>

      <!-- Sidebar -->
      <div class="col-lg-4">
        <!-- Apply Card -->
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-body p-4">
            <h6 class="fw-bold mb-3">Job Details</h6>
            <div class="mb-2 d-flex justify-content-between">
              <small class="text-muted">Openings</small>
              <strong><c:out value="${job.openings}"/></strong>
            </div>
            <div class="mb-2 d-flex justify-content-between">
              <small class="text-muted">Min CGPA</small>
              <strong><c:out value="${job.minCgpa > 0 ? job.minCgpa : 'No minimum'}"/></strong>
            </div>
            <c:if test="${job.minGradYear > 0 || job.maxGradYear > 0}">
              <div class="mb-2 d-flex justify-content-between">
                <small class="text-muted">Grad Year</small>
                <strong>
                  <c:out value="${job.minGradYear > 0 ? job.minGradYear : ''}"/>
                  <c:if test="${job.maxGradYear > 0}">– <c:out value="${job.maxGradYear}"/></c:if>
                </strong>
              </div>
            </c:if>
            <c:if test="${job.deadline != null}">
              <div class="mb-3 d-flex justify-content-between">
                <small class="text-muted">Deadline</small>
                <strong class="text-danger"><c:out value="${job.deadline}"/></strong>
              </div>
            </c:if>
            <hr/>
            <div class="mb-3 d-flex justify-content-between">
              <small class="text-muted">Posted By</small>
              <small><c:out value="${job.postedByName}"/></small>
            </div>
            <div class="mb-4 d-flex justify-content-between">
              <small class="text-muted">Applications</small>
              <strong><c:out value="${job.applicationCount}"/></strong>
            </div>

            <!-- Apply Button (students only) -->
            <% if ("STUDENT".equals(role)) { %>
              <% if (alreadyApplied) { %>
                <button class="btn btn-secondary w-100" disabled>
                  <i class="fas fa-check me-1"></i>Already Applied
                </button>
              <% } else { %>
                <button class="btn btn-primary w-100 fw-semibold"
                        data-bs-toggle="modal" data-bs-target="#applyModal">
                  <i class="fas fa-paper-plane me-1"></i>Apply Now
                </button>
              <% } %>
            <% } %>

            <!-- Officer / Alumni: view applicants -->
            <% if ("OFFICER".equals(role) || "ADMIN".equals(role) || "ALUMNI".equals(role)) { %>
              <a href="<%= request.getContextPath() %>/application/manage?id=<c:out value="${job.jobId}"/>&type=JOB"
                 class="btn btn-outline-primary w-100">
                <i class="fas fa-users me-1"></i>View Applicants
              </a>
            <% } %>
          </div>
        </div>
      </div>
    </div>
  </c:if>

</div></main>

<!-- Apply Modal -->
<div class="modal fade" id="applyModal" tabindex="-1">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content rounded-4 border-0 shadow">
      <div class="modal-header">
        <h5 class="modal-title fw-bold"><i class="fas fa-paper-plane text-primary me-2"></i>Apply for Job</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <form action="<%= request.getContextPath() %>/application/apply" method="POST">
        <input type="hidden" name="opportunityId" value="<c:out value="${job.jobId}"/>"/>
        <input type="hidden" name="opportunityType" value="JOB"/>
        <div class="modal-body">
          <div class="alert alert-primary py-2 small mb-3">
            Applying for: <strong><c:out value="${job.title}"/></strong> at <c:out value="${job.company}"/>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold">Cover Letter (optional)</label>
            <textarea name="coverLetter" class="form-control" rows="5"
                      placeholder="Write a brief note to the recruiter about why you're a great fit..."></textarea>
          </div>
          <div class="form-check">
            <input type="checkbox" class="form-check-input" id="confirmApply" required/>
            <label class="form-check-label small" for="confirmApply">
              I confirm that my profile and resume are up-to-date.
            </label>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary fw-semibold">
            <i class="fas fa-paper-plane me-1"></i>Submit Application
          </button>
        </div>
      </form>
    </div>
  </div>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
