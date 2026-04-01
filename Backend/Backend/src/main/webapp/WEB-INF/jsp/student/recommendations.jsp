<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<% request.setAttribute("pageTitle", "AI Recommendations – DANPSS"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0"><i class="fas fa-robot text-primary me-2"></i>Personalised Recommendations</h4>
      <p class="text-muted mb-0">Jobs and internships matched to your profile using rule-based scoring</p>
    </div>
    <a href="<%= request.getContextPath() %>/student/profile" class="btn btn-outline-primary btn-sm">
      <i class="fas fa-sliders-h me-1"></i>Update Skills
    </a>
  </div>

  <!-- Explanation banner -->
  <div class="alert alert-primary border-0 rounded-4 d-flex align-items-start gap-3 mb-4">
    <i class="fas fa-info-circle fa-lg mt-1"></i>
    <div>
      <strong>How scoring works:</strong>
      Skill overlap (40pts) + CGPA match (20pts) + Graduation year (20pts) + Department eligibility (20pts) = 100pts.
      Only opportunities scoring ≥ 30 are shown.
    </div>
  </div>

  <!-- ── Recommended Jobs ── -->
  <h5 class="fw-bold mb-3"><i class="fas fa-briefcase text-primary me-2"></i>Recommended Jobs</h5>

  <c:choose>
    <c:when test="${empty recommendedJobs}">
      <div class="card border-0 shadow-sm rounded-4 text-center py-5 mb-4">
        <i class="fas fa-search fa-3x text-muted mb-3"></i>
        <h6 class="text-muted">No job recommendations yet</h6>
        <p class="text-muted small">Add your skills and complete your profile to get matched.</p>
        <a href="<%= request.getContextPath() %>/student/profile" class="btn btn-primary btn-sm">
          Complete Profile
        </a>
      </div>
    </c:when>
    <c:otherwise>
      <div class="row g-3 mb-4">
        <c:forEach var="job" items="${recommendedJobs}">
          <div class="col-md-6 col-lg-4">
            <div class="card border-0 shadow-sm rounded-4 h-100 job-card">
              <div class="card-body p-4">
                <!-- Header -->
                <div class="d-flex align-items-start gap-3 mb-3">
                  <div class="company-logo-sm bg-primary-subtle text-primary rounded-3
                               d-flex align-items-center justify-content-center fw-bold fs-5">
                    <c:out value="${job.company.charAt(0)}"/>
                  </div>
                  <div class="flex-grow-1">
                    <h6 class="fw-bold mb-0">
                      <a href="<%= request.getContextPath() %>/job/detail?id=<c:out value="${job.jobId}"/>"
                         class="text-decoration-none text-dark">
                        <c:out value="${job.title}"/>
                      </a>
                    </h6>
                    <small class="text-muted"><c:out value="${job.company}"/></small>
                  </div>
                  <!-- Match Score Badge -->
                  <span class="badge rounded-pill
                    <c:choose>
                      <c:when test="${job.matchScore >= 80}">bg-success</c:when>
                      <c:when test="${job.matchScore >= 60}">bg-primary</c:when>
                      <c:when test="${job.matchScore >= 40}">bg-warning text-dark</c:when>
                      <c:otherwise>bg-secondary</c:otherwise>
                    </c:choose>
                    fs-6 px-2">
                    <c:out value="${job.matchScore}"/>%
                  </span>
                </div>

                <!-- Match Bar -->
                <div class="mb-3">
                  <div class="d-flex justify-content-between small text-muted mb-1">
                    <span>Profile Match</span>
                    <span class="fw-semibold"><c:out value="${job.matchScore}"/>%</span>
                  </div>
                  <div class="progress" style="height:6px">
                    <div class="progress-bar
                      <c:choose>
                        <c:when test="${job.matchScore >= 80}">bg-success</c:when>
                        <c:when test="${job.matchScore >= 60}">bg-primary</c:when>
                        <c:otherwise>bg-warning</c:otherwise>
                      </c:choose>"
                         style="width:<c:out value="${job.matchScore}"/>%">
                    </div>
                  </div>
                </div>

                <!-- Meta chips -->
                <div class="d-flex flex-wrap gap-1 mb-3">
                  <span class="badge bg-light text-dark border">
                    <i class="fas fa-map-marker-alt me-1"></i><c:out value="${job.location}"/>
                  </span>
                  <span class="badge bg-light text-dark border">
                    <i class="fas fa-briefcase me-1"></i>
                    <c:out value="${job.jobType.toString().replace('_',' ')}"/>
                  </span>
                  <c:if test="${job.salaryMin != null}">
                    <span class="badge bg-warning-subtle text-warning border">
                      ₹<c:out value="${job.salaryMin}"/>–<c:out value="${job.salaryMax}"/> LPA
                    </span>
                  </c:if>
                </div>

                <!-- Required skills (first 4) -->
                <c:if test="${not empty job.requiredSkills}">
                  <div class="mb-3 d-flex flex-wrap gap-1">
                    <c:forEach var="skill" items="${job.requiredSkillsArray}" end="3">
                      <span class="badge bg-primary-subtle text-primary border-0 small">
                        <c:out value="${skill}"/>
                      </span>
                    </c:forEach>
                  </div>
                </c:if>

                <!-- Deadline -->
                <c:if test="${job.deadline != null}">
                  <small class="text-muted d-block mb-3">
                    <i class="fas fa-hourglass-half me-1 text-warning"></i>
                    Deadline: <c:out value="${job.deadline}"/>
                  </small>
                </c:if>

                <!-- Action -->
                <a href="<%= request.getContextPath() %>/job/detail?id=<c:out value="${job.jobId}"/>"
                   class="btn btn-primary w-100 btn-sm fw-semibold">
                  <i class="fas fa-paper-plane me-1"></i>View & Apply
                </a>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>

  <!-- ── Recommended Internships ── -->
  <h5 class="fw-bold mb-3"><i class="fas fa-user-graduate text-success me-2"></i>Recommended Internships</h5>

  <c:choose>
    <c:when test="${empty recommendedInternships}">
      <div class="card border-0 shadow-sm rounded-4 text-center py-5">
        <i class="fas fa-inbox fa-3x text-muted mb-3"></i>
        <h6 class="text-muted">No internship recommendations yet</h6>
        <p class="text-muted small">Keep your skills and profile up to date.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="row g-3">
        <c:forEach var="intern" items="${recommendedInternships}">
          <div class="col-md-6 col-lg-4">
            <div class="card border-0 shadow-sm rounded-4 h-100 job-card">
              <div class="card-body p-4">
                <div class="d-flex align-items-start gap-3 mb-3">
                  <div class="company-logo-sm bg-success-subtle text-success rounded-3
                               d-flex align-items-center justify-content-center fw-bold fs-5">
                    <c:out value="${intern.company.charAt(0)}"/>
                  </div>
                  <div class="flex-grow-1">
                    <h6 class="fw-bold mb-0">
                      <a href="<%= request.getContextPath() %>/internship/detail?id=<c:out value="${intern.internshipId}"/>"
                         class="text-decoration-none text-dark">
                        <c:out value="${intern.title}"/>
                      </a>
                    </h6>
                    <small class="text-muted"><c:out value="${intern.company}"/></small>
                  </div>
                  <span class="badge rounded-pill bg-success fs-6 px-2">
                    <c:out value="${intern.matchScore}"/>%
                  </span>
                </div>

                <div class="mb-3">
                  <div class="progress" style="height:6px">
                    <div class="progress-bar bg-success" style="width:<c:out value="${intern.matchScore}"/>%"></div>
                  </div>
                </div>

                <div class="d-flex flex-wrap gap-1 mb-3">
                  <span class="badge bg-light text-dark border">
                    <c:out value="${intern.durationMonths}"/> months
                  </span>
                  <c:if test="${intern.stipend != null}">
                    <span class="badge bg-warning-subtle text-warning border">
                      ₹<c:out value="${intern.stipend}"/>/mo
                    </span>
                  </c:if>
                  <c:if test="${intern.ppoAvailable}">
                    <span class="badge bg-success-subtle text-success border">PPO Available</span>
                  </c:if>
                </div>

                <a href="<%= request.getContextPath() %>/internship/detail?id=<c:out value="${intern.internshipId}"/>"
                   class="btn btn-success w-100 btn-sm fw-semibold">
                  <i class="fas fa-paper-plane me-1"></i>View & Apply
                </a>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>

</div></main>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
