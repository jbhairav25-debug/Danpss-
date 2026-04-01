<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%
    request.setAttribute("pageTitle", "Student Dashboard – DANPSS");
    com.danpss.model.Student student =
        (com.danpss.model.Student) request.getAttribute("student");
%>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <!-- ── Page Header ── -->
  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0">Good <%= new java.text.SimpleDateFormat("a").format(new java.util.Date()).equals("AM") ? "Morning" : "Evening" %>,
        <%= student != null ? student.getFullName().split(" ")[0] : "Student" %> 👋</h4>
      <p class="text-muted mb-0">Here's your placement overview for today</p>
    </div>
    <div class="d-flex gap-2">
      <a href="<%= request.getContextPath() %>/student/jobs" class="btn btn-outline-primary btn-sm">
        <i class="fas fa-search me-1"></i>Browse Jobs
      </a>
      <a href="<%= request.getContextPath() %>/student/recommendations" class="btn btn-primary btn-sm">
        <i class="fas fa-robot me-1"></i>View Recommendations
      </a>
    </div>
  </div>

  <!-- ── KPI Cards ── -->
  <div class="row g-3 mb-4">
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body d-flex align-items-center gap-3 p-4">
          <div class="kpi-icon bg-primary-subtle text-primary rounded-3 p-3">
            <i class="fas fa-paper-plane fa-lg"></i>
          </div>
          <div>
            <div class="fs-2 fw-bold"><%= request.getAttribute("totalApplications") %></div>
            <div class="text-muted small">Total Applications</div>
          </div>
        </div>
      </div>
    </div>
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body d-flex align-items-center gap-3 p-4">
          <div class="kpi-icon bg-warning-subtle text-warning rounded-3 p-3">
            <i class="fas fa-clock fa-lg"></i>
          </div>
          <div>
            <div class="fs-2 fw-bold"><%= request.getAttribute("activeApplications") %></div>
            <div class="text-muted small">Active / In Progress</div>
          </div>
        </div>
      </div>
    </div>
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body d-flex align-items-center gap-3 p-4">
          <div class="kpi-icon bg-success-subtle text-success rounded-3 p-3">
            <i class="fas fa-briefcase fa-lg"></i>
          </div>
          <div>
            <div class="fs-2 fw-bold">
              <c:choose>
                <c:when test="${not empty recommendedJobs}"><c:out value="${recommendedJobs.size()}"/></c:when>
                <c:otherwise>0</c:otherwise>
              </c:choose>
            </div>
            <div class="text-muted small">Recommended Jobs</div>
          </div>
        </div>
      </div>
    </div>
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body d-flex align-items-center gap-3 p-4">
          <div class="kpi-icon bg-info-subtle text-info rounded-3 p-3">
            <i class="fas fa-users fa-lg"></i>
          </div>
          <div>
            <div class="fs-2 fw-bold">
              <c:choose>
                <c:when test="${not empty myMentorships}"><c:out value="${myMentorships.size()}"/></c:when>
                <c:otherwise>0</c:otherwise>
              </c:choose>
            </div>
            <div class="text-muted small">Mentorships</div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div class="row g-4">
    <!-- ── Left Column ── -->
    <div class="col-lg-8">

      <!-- AI Recommended Jobs -->
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-transparent border-bottom d-flex justify-content-between align-items-center py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-robot text-primary me-2"></i>AI Recommended Jobs</h6>
          <a href="<%= request.getContextPath() %>/student/recommendations" class="btn btn-outline-primary btn-sm">View All</a>
        </div>
        <div class="card-body p-0">
          <c:choose>
            <c:when test="${empty recommendedJobs}">
              <div class="text-center py-5 text-muted">
                <i class="fas fa-search fa-2x mb-2"></i>
                <p>Complete your profile to get personalized recommendations.</p>
                <a href="<%= request.getContextPath() %>/student/profile" class="btn btn-primary btn-sm">Update Profile</a>
              </div>
            </c:when>
            <c:otherwise>
              <c:forEach var="job" items="${recommendedJobs}">
                <div class="d-flex align-items-start gap-3 p-3 border-bottom hover-bg">
                  <div class="company-logo-sm bg-primary-subtle text-primary rounded-3 d-flex align-items-center justify-content-center fw-bold">
                    <c:out value="${job.company.charAt(0)}"/>
                  </div>
                  <div class="flex-grow-1">
                    <div class="d-flex justify-content-between align-items-start">
                      <div>
                        <div class="fw-semibold">
                          <a href="<%= request.getContextPath() %>/job/detail?id=<c:out value="${job.jobId}"/>"
                             class="text-decoration-none text-dark">
                            <c:out value="${job.title}"/>
                          </a>
                        </div>
                        <small class="text-muted"><c:out value="${job.company}"/> · <c:out value="${job.location}"/></small>
                      </div>
                      <span class="badge bg-success-subtle text-success border border-success-subtle">
                        <c:out value="${job.matchScore}"/>% Match
                      </span>
                    </div>
                    <div class="mt-1">
                      <div class="progress" style="height:4px;width:120px">
                        <div class="progress-bar bg-success" style="width:<c:out value="${job.matchScore}"/>%"></div>
                      </div>
                    </div>
                  </div>
                  <a href="<%= request.getContextPath() %>/job/detail?id=<c:out value="${job.jobId}"/>"
                     class="btn btn-primary btn-sm">Apply</a>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <!-- My Applications -->
      <div class="card border-0 shadow-sm rounded-4">
        <div class="card-header bg-transparent border-bottom d-flex justify-content-between align-items-center py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-file-alt text-primary me-2"></i>Recent Applications</h6>
          <a href="<%= request.getContextPath() %>/student/applications" class="btn btn-outline-primary btn-sm">View All</a>
        </div>
        <div class="card-body p-0">
          <c:choose>
            <c:when test="${empty myApplications}">
              <div class="text-center py-4 text-muted">
                <i class="fas fa-inbox fa-2x mb-2"></i>
                <p class="mb-0">No applications yet. <a href="<%= request.getContextPath() %>/student/jobs">Browse jobs →</a></p>
              </div>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table class="table table-hover mb-0">
                  <thead class="table-light">
                    <tr>
                      <th>Role / Company</th>
                      <th>Type</th>
                      <th>Applied On</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="app" items="${myApplications}">
                      <tr>
                        <td>
                          <div class="fw-semibold"><c:out value="${app.opportunityTitle}"/></div>
                          <small class="text-muted"><c:out value="${app.companyName}"/></small>
                        </td>
                        <td>
                          <span class="badge bg-secondary-subtle text-secondary border">
                            <c:out value="${app.opportunityType}"/>
                          </span>
                        </td>
                        <td>
                          <small class="text-muted">
                            <fmt:formatDate value="${app.appliedAt}" pattern="dd MMM yyyy"/>
                          </small>
                        </td>
                        <td>
                          <span class="badge
                            <c:choose>
                              <c:when test="${app.status == 'OFFERED'}">bg-success</c:when>
                              <c:when test="${app.status == 'REJECTED'}">bg-danger</c:when>
                              <c:when test="${app.status == 'INTERVIEW'}">bg-warning text-dark</c:when>
                              <c:when test="${app.status == 'SHORTLISTED'}">bg-info</c:when>
                              <c:otherwise>bg-secondary</c:otherwise>
                            </c:choose>">
                            <c:out value="${app.status}"/>
                          </span>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

    </div>

    <!-- ── Right Column ── -->
    <div class="col-lg-4">

      <!-- Profile Card -->
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-body text-center p-4">
          <div class="user-avatar-lg bg-primary text-white rounded-circle d-inline-flex align-items-center justify-content-center fs-2 fw-bold mb-3">
            <%= student != null && student.getFullName() != null
                ? String.valueOf(student.getFullName().charAt(0)).toUpperCase() : "S" %>
          </div>
          <h6 class="fw-bold mb-0"><%= student != null ? student.getFullName() : "" %></h6>
          <small class="text-muted d-block mb-2">
            <%= student != null ? student.getDepartment() : "" %> · <%= student != null ? student.getGraduationYear() : "" %>
          </small>
          <div class="d-flex justify-content-center gap-3 mb-3">
            <div class="text-center">
              <div class="fw-bold text-primary"><%= student != null ? String.format("%.1f", student.getCgpa()) : "—" %></div>
              <small class="text-muted">CGPA</small>
            </div>
            <div class="text-center">
              <div class="fw-bold text-warning">
                <%= student != null && !student.isPlaced() ? "Active" : "Placed" %>
              </div>
              <small class="text-muted">Status</small>
            </div>
          </div>
          <a href="<%= request.getContextPath() %>/student/profile" class="btn btn-outline-primary btn-sm w-100">
            <i class="fas fa-edit me-1"></i>Edit Profile
          </a>
        </div>
      </div>

      <!-- Latest Jobs -->
      <div class="card border-0 shadow-sm rounded-4">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-clock text-primary me-2"></i>Latest Opportunities</h6>
        </div>
        <div class="card-body p-0">
          <c:forEach var="job" items="${latestJobs}">
            <a href="<%= request.getContextPath() %>/job/detail?id=<c:out value="${job.jobId}"/>"
               class="d-flex align-items-center gap-2 p-3 border-bottom text-decoration-none hover-bg">
              <div class="company-logo-xs bg-primary-subtle text-primary rounded d-flex align-items-center justify-content-center fw-bold">
                <c:out value="${job.company.charAt(0)}"/>
              </div>
              <div class="flex-grow-1 min-w-0">
                <div class="fw-semibold small text-dark text-truncate"><c:out value="${job.title}"/></div>
                <small class="text-muted"><c:out value="${job.company}"/></small>
              </div>
              <i class="fas fa-chevron-right text-muted small"></i>
            </a>
          </c:forEach>
        </div>
      </div>

    </div>
  </div>

</div></main>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
