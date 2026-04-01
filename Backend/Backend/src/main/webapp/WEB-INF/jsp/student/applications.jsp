<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<% request.setAttribute("pageTitle", "My Applications – DANPSS"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0">My Applications</h4>
      <p class="text-muted mb-0">Track all your job and internship applications</p>
    </div>
    <div class="d-flex gap-2">
      <select id="filterStatus" class="form-select form-select-sm" style="width:160px"
              onchange="filterApplications()">
        <option value="">All Statuses</option>
        <option value="APPLIED">Applied</option>
        <option value="SHORTLISTED">Shortlisted</option>
        <option value="INTERVIEW">Interview</option>
        <option value="OFFERED">Offered</option>
        <option value="REJECTED">Rejected</option>
        <option value="WITHDRAWN">Withdrawn</option>
      </select>
    </div>
  </div>

  <!-- Flash messages from URL params -->
  <c:if test="${param.withdrawn == 'true'}">
    <div class="alert alert-warning alert-dismissible fade show">
      <i class="fas fa-undo me-2"></i>Application withdrawn successfully.
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  </c:if>

  <c:choose>
    <c:when test="${empty applications}">
      <div class="card border-0 shadow-sm rounded-4 text-center py-5">
        <i class="fas fa-inbox fa-3x text-muted mb-3"></i>
        <h5 class="text-muted">No applications yet</h5>
        <p class="text-muted">Browse jobs and internships to get started.</p>
        <div class="d-flex gap-2 justify-content-center">
          <a href="<%= request.getContextPath() %>/student/jobs" class="btn btn-primary btn-sm">
            <i class="fas fa-briefcase me-1"></i>Browse Jobs
          </a>
          <a href="<%= request.getContextPath() %>/student/internships" class="btn btn-success btn-sm">
            <i class="fas fa-user-graduate me-1"></i>Browse Internships
          </a>
        </div>
      </div>
    </c:when>
    <c:otherwise>
      <div class="row g-3" id="applicationsList">
        <c:forEach var="app" items="${applications}">
          <div class="col-12 application-row" data-status="<c:out value="${app.status}"/>">
            <div class="card border-0 shadow-sm rounded-4">
              <div class="card-body p-4">
                <div class="d-flex align-items-start gap-3">

                  <!-- Company Logo -->
                  <div class="company-logo-sm bg-primary-subtle text-primary rounded-3
                               d-flex align-items-center justify-content-center fw-bold fs-5 flex-shrink-0">
                    <c:choose>
                      <c:when test="${not empty app.companyName}">
                        <c:out value="${app.companyName.charAt(0)}"/>
                      </c:when>
                      <c:otherwise>?</c:otherwise>
                    </c:choose>
                  </div>

                  <!-- Main Info -->
                  <div class="flex-grow-1">
                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                      <div>
                        <h6 class="fw-bold mb-0">
                          <c:out value="${app.opportunityTitle}"/>
                        </h6>
                        <small class="text-muted">
                          <c:out value="${app.companyName}"/> ·
                          <span class="badge bg-secondary-subtle text-secondary border ms-1">
                            <c:out value="${app.opportunityType}"/>
                          </span>
                        </small>
                      </div>
                      <!-- Status Badge -->
                      <span class="badge fs-6 px-3 py-2
                        <c:choose>
                          <c:when test="${app.status == 'OFFERED'}">bg-success</c:when>
                          <c:when test="${app.status == 'REJECTED'}">bg-danger</c:when>
                          <c:when test="${app.status == 'INTERVIEW'}">bg-warning text-dark</c:when>
                          <c:when test="${app.status == 'SHORTLISTED'}">bg-info</c:when>
                          <c:when test="${app.status == 'WITHDRAWN'}">bg-secondary</c:when>
                          <c:otherwise>bg-primary</c:otherwise>
                        </c:choose>
                        rounded-pill">
                        <i class="fas
                          <c:choose>
                            <c:when test="${app.status == 'OFFERED'}">fa-check-circle</c:when>
                            <c:when test="${app.status == 'REJECTED'}">fa-times-circle</c:when>
                            <c:when test="${app.status == 'INTERVIEW'}">fa-calendar-check</c:when>
                            <c:when test="${app.status == 'SHORTLISTED'}">fa-star</c:when>
                            <c:otherwise>fa-clock</c:otherwise>
                          </c:choose>
                          me-1"></i>
                        <c:out value="${app.status}"/>
                      </span>
                    </div>

                    <!-- Application details row -->
                    <div class="d-flex flex-wrap gap-3 mt-2">
                      <small class="text-muted">
                        <i class="fas fa-calendar me-1"></i>
                        Applied: <fmt:formatDate value="${app.appliedAt}" pattern="dd MMM yyyy"/>
                      </small>
                      <small class="text-muted">
                        <i class="fas fa-sync me-1"></i>
                        Updated: <fmt:formatDate value="${app.updatedAt}" pattern="dd MMM yyyy"/>
                      </small>
                    </div>

                    <!-- Officer Notes -->
                    <c:if test="${not empty app.officerNotes}">
                      <div class="mt-2 p-2 bg-light rounded small">
                        <i class="fas fa-comment-alt text-primary me-1"></i>
                        <strong>Feedback:</strong> <c:out value="${app.officerNotes}"/>
                      </div>
                    </c:if>
                  </div>

                  <!-- Action buttons -->
                  <div class="d-flex flex-column gap-2 flex-shrink-0">
                    <c:if test="${app.opportunityType == 'JOB'}">
                      <a href="<%= request.getContextPath() %>/job/detail?id=<c:out value="${app.opportunityId}"/>"
                         class="btn btn-outline-primary btn-sm">
                        <i class="fas fa-eye me-1"></i>View Job
                      </a>
                    </c:if>
                    <c:if test="${app.opportunityType == 'INTERNSHIP'}">
                      <a href="<%= request.getContextPath() %>/internship/detail?id=<c:out value="${app.opportunityId}"/>"
                         class="btn btn-outline-success btn-sm">
                        <i class="fas fa-eye me-1"></i>View Internship
                      </a>
                    </c:if>
                    <c:if test="${app.status == 'APPLIED' || app.status == 'SHORTLISTED'}">
                      <form action="<%= request.getContextPath() %>/application/withdraw"
                            method="POST">
                        <input type="hidden" name="applicationId"
                               value="<c:out value="${app.applicationId}"/>"/>
                        <button type="submit" class="btn btn-outline-warning btn-sm w-100"
                                onclick="return confirm('Withdraw this application?')">
                          <i class="fas fa-undo me-1"></i>Withdraw
                        </button>
                      </form>
                    </c:if>
                  </div>

                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>

</div></main>

<script>
  function filterApplications() {
    const status = document.getElementById('filterStatus').value;
    document.querySelectorAll('.application-row').forEach(function(row) {
      row.style.display = (!status || row.dataset.status === status) ? '' : 'none';
    });
  }
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
