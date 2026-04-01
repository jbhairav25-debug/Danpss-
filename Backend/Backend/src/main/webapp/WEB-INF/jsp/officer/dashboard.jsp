<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<% request.setAttribute("pageTitle", "Placement Officer Dashboard – DANPSS"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <!-- ── Page Header ── -->
  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0">Placement Officer Dashboard</h4>
      <p class="text-muted mb-0">Real-time placement analytics &amp; management</p>
    </div>
    <div class="d-flex gap-2">
      <a href="<%= request.getContextPath() %>/officer/reports" class="btn btn-outline-primary btn-sm">
        <i class="fas fa-chart-bar me-1"></i>Full Reports
      </a>
      <a href="<%= request.getContextPath() %>/job/new" class="btn btn-primary btn-sm">
        <i class="fas fa-plus me-1"></i>Post Job
      </a>
    </div>
  </div>

  <!-- ── KPI Cards ── -->
  <div class="row g-3 mb-4">
    <div class="col-6 col-md-2">
      <div class="card border-0 shadow-sm rounded-4 text-center p-3">
        <div class="kpi-icon bg-primary-subtle text-primary rounded-3 mx-auto mb-2 p-2">
          <i class="fas fa-users fa-lg"></i>
        </div>
        <div class="fs-3 fw-bold"><c:out value="${totalStudents}"/></div>
        <div class="text-muted small">Total Students</div>
      </div>
    </div>
    <div class="col-6 col-md-2">
      <div class="card border-0 shadow-sm rounded-4 text-center p-3">
        <div class="kpi-icon bg-success-subtle text-success rounded-3 mx-auto mb-2 p-2">
          <i class="fas fa-trophy fa-lg"></i>
        </div>
        <div class="fs-3 fw-bold text-success"><c:out value="${totalPlaced}"/></div>
        <div class="text-muted small">Placed</div>
      </div>
    </div>
    <div class="col-6 col-md-2">
      <div class="card border-0 shadow-sm rounded-4 text-center p-3">
        <div class="kpi-icon bg-info-subtle text-info rounded-3 mx-auto mb-2 p-2">
          <i class="fas fa-percentage fa-lg"></i>
        </div>
        <div class="fs-3 fw-bold text-info"><c:out value="${placementPct}"/>%</div>
        <div class="text-muted small">Placement %</div>
      </div>
    </div>
    <div class="col-6 col-md-2">
      <div class="card border-0 shadow-sm rounded-4 text-center p-3">
        <div class="kpi-icon bg-warning-subtle text-warning rounded-3 mx-auto mb-2 p-2">
          <i class="fas fa-briefcase fa-lg"></i>
        </div>
        <div class="fs-3 fw-bold"><c:out value="${totalActiveJobs}"/></div>
        <div class="text-muted small">Active Jobs</div>
      </div>
    </div>
    <div class="col-6 col-md-2">
      <div class="card border-0 shadow-sm rounded-4 text-center p-3">
        <div class="kpi-icon bg-secondary-subtle text-secondary rounded-3 mx-auto mb-2 p-2">
          <i class="fas fa-user-graduate fa-lg"></i>
        </div>
        <div class="fs-3 fw-bold"><c:out value="${totalInternships}"/></div>
        <div class="text-muted small">Internships</div>
      </div>
    </div>
    <div class="col-6 col-md-2">
      <div class="card border-0 shadow-sm rounded-4 text-center p-3">
        <div class="kpi-icon bg-danger-subtle text-danger rounded-3 mx-auto mb-2 p-2">
          <i class="fas fa-file-alt fa-lg"></i>
        </div>
        <div class="fs-3 fw-bold"><c:out value="${totalApplications}"/></div>
        <div class="text-muted small">Applications</div>
      </div>
    </div>
  </div>

  <div class="row g-4">

    <!-- Unplaced Students -->
    <div class="col-lg-7">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-header bg-transparent border-bottom d-flex justify-content-between align-items-center py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-user-clock text-warning me-2"></i>Unplaced Students (Top 10)</h6>
          <a href="<%= request.getContextPath() %>/officer/students" class="btn btn-outline-primary btn-sm">View All</a>
        </div>
        <div class="card-body p-0">
          <c:choose>
            <c:when test="${empty unplacedStudents}">
              <div class="text-center py-5 text-muted">
                <i class="fas fa-trophy fa-2x text-success mb-2"></i>
                <p class="fw-bold text-success">All students are placed! 🎉</p>
              </div>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table class="table table-hover mb-0">
                  <thead class="table-light">
                    <tr>
                      <th>Student</th>
                      <th>Department</th>
                      <th>CGPA</th>
                      <th>Year</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="s" items="${unplacedStudents}">
                      <tr>
                        <td>
                          <div class="d-flex align-items-center gap-2">
                            <div class="user-avatar-xs bg-secondary text-white rounded-circle d-flex align-items-center justify-content-center fw-bold">
                              <c:out value="${s.fullName.charAt(0)}"/>
                            </div>
                            <div>
                              <div class="fw-semibold small"><c:out value="${s.fullName}"/></div>
                              <small class="text-muted"><c:out value="${s.email}"/></small>
                            </div>
                          </div>
                        </td>
                        <td><small><c:out value="${s.department}"/></small></td>
                        <td><span class="badge bg-primary-subtle text-primary border"><c:out value="${s.cgpa}"/></span></td>
                        <td><small><c:out value="${s.graduationYear}"/></small></td>
                        <td>
                          <!-- Record Placement Modal Trigger -->
                          <button class="btn btn-success btn-sm"
                                  data-bs-toggle="modal"
                                  data-bs-target="#placementModal"
                                  data-student-id="<c:out value="${s.studentId}"/>"
                                  data-student-name="<c:out value="${s.fullName}"/>">
                            <i class="fas fa-check me-1"></i>Record
                          </button>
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

    <!-- Recent Jobs & Quick Actions -->
    <div class="col-lg-5">

      <!-- Quick Stats -->
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-bolt text-warning me-2"></i>Quick Actions</h6>
        </div>
        <div class="card-body">
          <div class="d-grid gap-2">
            <a href="<%= request.getContextPath() %>/officer/students" class="btn btn-outline-primary d-flex align-items-center gap-2">
              <i class="fas fa-users-cog"></i> Manage Students
            </a>
            <a href="<%= request.getContextPath() %>/officer/alumni" class="btn btn-outline-success d-flex align-items-center gap-2">
              <i class="fas fa-user-tie"></i> Manage Alumni
            </a>
            <a href="<%= request.getContextPath() %>/job/new" class="btn btn-outline-warning d-flex align-items-center gap-2">
              <i class="fas fa-plus-circle"></i> Post a New Job
            </a>
            <a href="<%= request.getContextPath() %>/officer/reports" class="btn btn-outline-info d-flex align-items-center gap-2">
              <i class="fas fa-chart-pie"></i> View Reports
            </a>
          </div>
        </div>
      </div>

      <!-- Recent Jobs -->
      <div class="card border-0 shadow-sm rounded-4">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-briefcase text-primary me-2"></i>Recent Jobs</h6>
        </div>
        <div class="card-body p-0">
          <c:forEach var="job" items="${recentJobs}">
            <div class="d-flex align-items-center gap-2 p-3 border-bottom">
              <div class="company-logo-xs bg-primary-subtle text-primary rounded d-flex align-items-center justify-content-center fw-bold">
                <c:out value="${job.company.charAt(0)}"/>
              </div>
              <div class="flex-grow-1">
                <div class="fw-semibold small"><c:out value="${job.title}"/></div>
                <small class="text-muted"><c:out value="${job.company}"/> · <c:out value="${job.applicationCount}"/> applicants</small>
              </div>
              <span class="badge ${job.status == 'ACTIVE' ? 'bg-success' : 'bg-secondary'}">
                <c:out value="${job.status}"/>
              </span>
            </div>
          </c:forEach>
        </div>
      </div>

    </div>
  </div>

</div></main>

<!-- Record Placement Modal -->
<div class="modal fade" id="placementModal" tabindex="-1">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content rounded-4 border-0 shadow">
      <div class="modal-header">
        <h5 class="modal-title fw-bold"><i class="fas fa-trophy text-success me-2"></i>Record Placement</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <form action="<%= request.getContextPath() %>/officer/record-placement" method="POST">
        <div class="modal-body">
          <input type="hidden" name="studentId" id="modalStudentId"/>
          <div class="alert alert-info py-2 small" id="modalStudentName"></div>

          <div class="mb-3">
            <label class="form-label fw-semibold">Company <span class="text-danger">*</span></label>
            <input type="text" name="company" class="form-control" placeholder="e.g. Google" required/>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold">Designation</label>
            <input type="text" name="designation" class="form-control" placeholder="e.g. Software Engineer"/>
          </div>
          <div class="row g-3">
            <div class="col-6">
              <label class="form-label fw-semibold">Package (LPA)</label>
              <input type="number" name="packageLpa" class="form-control" placeholder="e.g. 12.5" step="0.5"/>
            </div>
            <div class="col-6">
              <label class="form-label fw-semibold">Offer Date</label>
              <input type="date" name="offerDate" class="form-control"/>
            </div>
          </div>
          <div class="mt-3">
            <label class="form-label fw-semibold">Placement Type</label>
            <select name="placementType" class="form-select">
              <option value="CAMPUS">Campus Placement</option>
              <option value="OFF_CAMPUS">Off Campus</option>
              <option value="ALUMNI_REFERRAL">Alumni Referral</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-success fw-semibold">
            <i class="fas fa-check me-1"></i>Record Placement
          </button>
        </div>
      </form>
    </div>
  </div>
</div>

<script>
  // Populate modal with student data
  document.getElementById('placementModal').addEventListener('show.bs.modal', function (event) {
    const btn  = event.relatedTarget;
    document.getElementById('modalStudentId').value   = btn.dataset.studentId;
    document.getElementById('modalStudentName').textContent =
        'Recording placement for: ' + btn.dataset.studentName;
  });
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
