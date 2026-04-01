<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<% request.setAttribute("pageTitle", "Alumni Dashboard – DANPSS");
   com.danpss.model.Alumni alumni = (com.danpss.model.Alumni) request.getAttribute("alumni"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <!-- Header -->
  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0">
        Welcome back, <%= alumni != null ? alumni.getFullName().split(" ")[0] : "Alumni" %> 👋
      </h4>
      <p class="text-muted mb-0">Help students from your alma mater succeed</p>
    </div>
    <div class="d-flex gap-2">
      <a href="<%= request.getContextPath() %>/job/new" class="btn btn-outline-primary btn-sm">
        <i class="fas fa-plus me-1"></i>Post Job
      </a>
      <a href="<%= request.getContextPath() %>/internship/new" class="btn btn-primary btn-sm">
        <i class="fas fa-plus me-1"></i>Post Internship
      </a>
    </div>
  </div>

  <!-- KPI Cards -->
  <div class="row g-3 mb-4">
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 text-center p-4">
        <div class="kpi-icon bg-primary-subtle text-primary rounded-3 mx-auto mb-2 p-3">
          <i class="fas fa-briefcase fa-lg"></i>
        </div>
        <div class="fs-2 fw-bold"><c:out value="${totalJobsPosted}"/></div>
        <div class="text-muted small">Jobs Posted</div>
      </div>
    </div>
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 text-center p-4">
        <div class="kpi-icon bg-success-subtle text-success rounded-3 mx-auto mb-2 p-3">
          <i class="fas fa-user-graduate fa-lg"></i>
        </div>
        <div class="fs-2 fw-bold"><c:out value="${totalInternshipsPosted}"/></div>
        <div class="text-muted small">Internships Posted</div>
      </div>
    </div>
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 text-center p-4">
        <div class="kpi-icon bg-warning-subtle text-warning rounded-3 mx-auto mb-2 p-3">
          <i class="fas fa-inbox fa-lg"></i>
        </div>
        <div class="fs-2 fw-bold text-warning">
          <c:out value="${pendingRequests.size()}"/>
        </div>
        <div class="text-muted small">Pending Requests</div>
      </div>
    </div>
    <div class="col-md-3">
      <div class="card border-0 shadow-sm rounded-4 text-center p-4">
        <div class="kpi-icon bg-info-subtle text-info rounded-3 mx-auto mb-2 p-3">
          <i class="fas fa-handshake fa-lg"></i>
        </div>
        <div class="fs-2 fw-bold"><c:out value="${activeMentees}"/></div>
        <div class="text-muted small">Active Mentees</div>
      </div>
    </div>
  </div>

  <div class="row g-4">
    <!-- Left: Pending Requests -->
    <div class="col-lg-7">
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-transparent border-bottom d-flex justify-content-between align-items-center py-3">
          <h6 class="fw-bold mb-0">
            <i class="fas fa-inbox text-warning me-2"></i>Pending Mentorship Requests
          </h6>
          <a href="<%= request.getContextPath() %>/alumni/mentorships" class="btn btn-outline-primary btn-sm">
            View All
          </a>
        </div>
        <div class="card-body p-0">
          <c:choose>
            <c:when test="${empty pendingRequests}">
              <div class="text-center py-4 text-muted">
                <i class="fas fa-check-circle text-success fa-2x mb-2"></i>
                <p class="mb-0">No pending requests right now.</p>
              </div>
            </c:when>
            <c:otherwise>
              <c:forEach var="m" items="${pendingRequests}">
                <div class="d-flex align-items-start gap-3 p-3 border-bottom">
                  <div class="user-avatar-sm bg-secondary text-white rounded-circle
                               d-flex align-items-center justify-content-center fw-bold">
                    <c:out value="${m.studentName.charAt(0)}"/>
                  </div>
                  <div class="flex-grow-1">
                    <div class="fw-semibold small"><c:out value="${m.studentName}"/></div>
                    <small class="text-muted">
                      <c:out value="${m.studentDept}"/> ·
                      <c:out value="${m.studentEmail}"/>
                    </small>
                    <c:if test="${not empty m.focusAreas}">
                      <div class="mt-1">
                        <span class="badge bg-primary-subtle text-primary border-0 small">
                          <c:out value="${m.focusAreas}"/>
                        </span>
                      </div>
                    </c:if>
                    <c:if test="${not empty m.message}">
                      <p class="small text-muted mt-1 mb-0 fst-italic">
                        "<c:out value="${m.message.length() > 80 ? m.message.substring(0,80).concat('...') : m.message}"/>"
                      </p>
                    </c:if>
                  </div>
                  <div class="d-flex flex-column gap-1">
                    <form action="<%= request.getContextPath() %>/alumni/mentorships" method="POST">
                      <input type="hidden" name="mentorshipId" value="<c:out value="${m.mentorshipId}"/>"/>
                      <input type="hidden" name="action" value="accept"/>
                      <button type="submit" class="btn btn-success btn-sm">
                        <i class="fas fa-check"></i>
                      </button>
                    </form>
                    <form action="<%= request.getContextPath() %>/alumni/mentorships" method="POST">
                      <input type="hidden" name="mentorshipId" value="<c:out value="${m.mentorshipId}"/>"/>
                      <input type="hidden" name="action" value="reject"/>
                      <button type="submit" class="btn btn-outline-danger btn-sm">
                        <i class="fas fa-times"></i>
                      </button>
                    </form>
                  </div>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <!-- My Job Posts -->
      <div class="card border-0 shadow-sm rounded-4">
        <div class="card-header bg-transparent border-bottom d-flex justify-content-between align-items-center py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-briefcase text-primary me-2"></i>My Job Posts</h6>
          <a href="<%= request.getContextPath() %>/alumni/jobs" class="btn btn-outline-primary btn-sm">View All</a>
        </div>
        <div class="card-body p-0">
          <c:choose>
            <c:when test="${empty myJobs}">
              <div class="text-center py-4 text-muted">
                <p class="mb-1">No jobs posted yet.</p>
                <a href="<%= request.getContextPath() %>/job/new" class="btn btn-primary btn-sm">Post a Job</a>
              </div>
            </c:when>
            <c:otherwise>
              <c:forEach var="job" items="${myJobs}" end="4">
                <div class="d-flex align-items-center gap-3 p-3 border-bottom">
                  <div class="flex-grow-1">
                    <div class="fw-semibold small"><c:out value="${job.title}"/></div>
                    <small class="text-muted">
                      <c:out value="${job.company}"/> ·
                      <span class="text-info"><c:out value="${job.applicationCount}"/> applicants</span>
                    </small>
                  </div>
                  <span class="badge ${job.status == 'ACTIVE' ? 'bg-success' : 'bg-secondary'}">
                    <c:out value="${job.status}"/>
                  </span>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>

    <!-- Right: Profile Card -->
    <div class="col-lg-5">
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-body text-center p-4">
          <div class="user-avatar-lg bg-primary text-white rounded-circle
                       d-inline-flex align-items-center justify-content-center fs-2 fw-bold mb-3">
            <%= alumni != null ? String.valueOf(alumni.getFullName().charAt(0)).toUpperCase() : "A" %>
          </div>
          <h6 class="fw-bold mb-0"><%= alumni != null ? alumni.getFullName() : "" %></h6>
          <small class="text-muted d-block">
            <%= alumni != null ? alumni.getCurrentDesignation() : "" %> @
            <%= alumni != null ? alumni.getCurrentCompany() : "" %>
          </small>
          <c:if test="${alumni.verified}">
            <span class="badge bg-success mt-2"><i class="fas fa-check-circle me-1"></i>Verified Alumni</span>
          </c:if>
          <div class="d-flex justify-content-center gap-4 my-3 py-3 border-top border-bottom">
            <div>
              <div class="fw-bold text-primary"><c:out value="${totalJobsPosted}"/></div>
              <small class="text-muted">Jobs</small>
            </div>
            <div>
              <div class="fw-bold text-success"><c:out value="${totalInternshipsPosted}"/></div>
              <small class="text-muted">Internships</small>
            </div>
            <div>
              <div class="fw-bold text-warning"><c:out value="${activeMentees}"/></div>
              <small class="text-muted">Mentees</small>
            </div>
          </div>
          <a href="<%= request.getContextPath() %>/alumni/profile" class="btn btn-outline-primary btn-sm w-100">
            <i class="fas fa-edit me-1"></i>Edit Profile
          </a>
        </div>
      </div>

      <!-- Quick Links -->
      <div class="card border-0 shadow-sm rounded-4">
        <div class="card-body">
          <h6 class="fw-bold mb-3">Quick Actions</h6>
          <div class="d-grid gap-2">
            <a href="<%= request.getContextPath() %>/job/new" class="btn btn-outline-primary d-flex align-items-center gap-2">
              <i class="fas fa-plus-circle"></i> Post a New Job
            </a>
            <a href="<%= request.getContextPath() %>/internship/new" class="btn btn-outline-success d-flex align-items-center gap-2">
              <i class="fas fa-plus-circle"></i> Post an Internship
            </a>
            <a href="<%= request.getContextPath() %>/alumni/mentorships" class="btn btn-outline-warning d-flex align-items-center gap-2">
              <i class="fas fa-handshake"></i> Manage Mentorships
            </a>
          </div>
        </div>
      </div>
    </div>
  </div>

</div></main>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
