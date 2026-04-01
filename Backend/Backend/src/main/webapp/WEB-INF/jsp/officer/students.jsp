<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<% request.setAttribute("pageTitle", "Manage Students – DANPSS"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0">All Students</h4>
      <p class="text-muted mb-0">Manage and track all registered students</p>
    </div>
    <div class="d-flex gap-2">
      <input type="text" id="searchInput" class="form-control form-control-sm"
             placeholder="Search name, dept, email…" style="width:220px"
             onkeyup="filterTable()"/>
      <select id="filterPlaced" class="form-select form-select-sm" style="width:130px"
              onchange="filterTable()">
        <option value="">All Status</option>
        <option value="Placed">Placed</option>
        <option value="Seeking">Seeking</option>
      </select>
    </div>
  </div>

  <div class="card border-0 shadow-sm rounded-4">
    <div class="card-body p-0">
      <div class="table-responsive">
        <table class="table table-hover mb-0" id="studentsTable">
          <thead class="table-light">
            <tr>
              <th>#</th>
              <th>Student</th>
              <th>Department</th>
              <th>CGPA</th>
              <th>Year</th>
              <th>Skills</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty students}">
                <tr><td colspan="8" class="text-center py-5 text-muted">No students registered yet.</td></tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="s" items="${students}" varStatus="loop">
                  <tr>
                    <td class="text-muted small"><c:out value="${loop.index + 1}"/></td>
                    <td>
                      <div class="d-flex align-items-center gap-2">
                        <div class="user-avatar-xs bg-primary text-white rounded-circle
                                    d-flex align-items-center justify-content-center fw-bold">
                          <c:out value="${s.fullName.charAt(0)}"/>
                        </div>
                        <div>
                          <div class="fw-semibold small"><c:out value="${s.fullName}"/></div>
                          <small class="text-muted"><c:out value="${s.email}"/></small>
                        </div>
                      </div>
                    </td>
                    <td><small><c:out value="${s.department}"/></small></td>
                    <td>
                      <span class="badge bg-primary-subtle text-primary border">
                        <c:out value="${s.cgpa}"/>
                      </span>
                    </td>
                    <td><small><c:out value="${s.graduationYear}"/></small></td>
                    <td>
                      <small class="text-muted text-truncate" style="max-width:120px;display:block"
                             title="<c:out value="${s.skills}"/>">
                        <c:out value="${s.skills}"/>
                      </small>
                    </td>
                    <td>
                      <c:choose>
                        <c:when test="${s.placed}">
                          <span class="badge bg-success">Placed</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge bg-warning text-dark">Seeking</span>
                        </c:otherwise>
                      </c:choose>
                    </td>
                    <td>
                      <div class="d-flex gap-1 flex-wrap">
                        <c:if test="${!s.placed}">
                          <button class="btn btn-success btn-sm"
                                  data-bs-toggle="modal"
                                  data-bs-target="#placementModal"
                                  data-student-id="<c:out value="${s.studentId}"/>"
                                  data-student-name="<c:out value="${s.fullName}"/>">
                            <i class="fas fa-trophy"></i>
                          </button>
                        </c:if>
                        <!-- Deactivate User -->
                        <form action="<%= request.getContextPath() %>/officer/user-status"
                              method="POST" class="d-inline">
                          <input type="hidden" name="userId" value="<c:out value="${s.userId}"/>"/>
                          <input type="hidden" name="active" value="false"/>
                          <button type="submit" class="btn btn-outline-danger btn-sm"
                                  title="Deactivate"
                                  onclick="return confirm('Deactivate this student?')">
                            <i class="fas fa-ban"></i>
                          </button>
                        </form>
                      </div>
                    </td>
                  </tr>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </tbody>
        </table>
      </div>
    </div>
    <div class="card-footer bg-transparent border-top py-2 px-4">
      <small class="text-muted">
        Total: <strong><c:out value="${students.size()}"/></strong> students registered
      </small>
    </div>
  </div>

</div></main>

<!-- Record Placement Modal (same as dashboard) -->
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
          <div class="alert alert-info py-2 small mb-3" id="modalStudentName"></div>
          <div class="mb-3">
            <label class="form-label fw-semibold">Company <span class="text-danger">*</span></label>
            <input type="text" name="company" class="form-control" required placeholder="e.g. Infosys"/>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold">Designation</label>
            <input type="text" name="designation" class="form-control" placeholder="e.g. Systems Engineer"/>
          </div>
          <div class="row g-3">
            <div class="col-6">
              <label class="form-label fw-semibold">Package (LPA)</label>
              <input type="number" name="packageLpa" class="form-control" step="0.5" placeholder="e.g. 6.5"/>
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
            <i class="fas fa-check me-1"></i>Save Record
          </button>
        </div>
      </form>
    </div>
  </div>
</div>

<script>
  document.getElementById('placementModal').addEventListener('show.bs.modal', function(e) {
    const btn = e.relatedTarget;
    document.getElementById('modalStudentId').value = btn.dataset.studentId;
    document.getElementById('modalStudentName').textContent =
        'Recording placement for: ' + btn.dataset.studentName;
  });

  function filterTable() {
    const q      = document.getElementById('searchInput').value.toLowerCase();
    const status = document.getElementById('filterPlaced').value.toLowerCase();
    document.querySelectorAll('#studentsTable tbody tr').forEach(function(row) {
      const text    = row.textContent.toLowerCase();
      const matchQ  = text.includes(q);
      const matchSt = !status || text.includes(status);
      row.style.display = (matchQ && matchSt) ? '' : 'none';
    });
  }
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
