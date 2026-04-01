<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<% request.setAttribute("pageTitle", "Find Mentors – DANPSS"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0"><i class="fas fa-users text-primary me-2"></i>Find a Mentor</h4>
      <p class="text-muted mb-0">Connect with verified alumni mentors for career guidance</p>
    </div>
    <input type="text" id="mentorSearch" class="form-control form-control-sm"
           placeholder="Search by name, company, skills…" style="width:240px"
           onkeyup="filterMentors()"/>
  </div>

  <!-- URL param flash messages -->
  <c:if test="${param.requested == 'true'}">
    <div class="alert alert-success alert-dismissible fade show">
      <i class="fas fa-check-circle me-2"></i>Mentorship request sent! The alumni will respond shortly.
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  </c:if>
  <c:if test="${param.error == 'alreadyRequested'}">
    <div class="alert alert-warning alert-dismissible fade show">
      <i class="fas fa-info-circle me-2"></i>You already have an active request with this mentor.
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  </c:if>

  <!-- ── My Active Mentorships ── -->
  <c:if test="${not empty myMentorships}">
    <h5 class="fw-bold mb-3">My Mentorships</h5>
    <div class="row g-3 mb-4">
      <c:forEach var="m" items="${myMentorships}">
        <div class="col-md-6 col-lg-4">
          <div class="card border-0 shadow-sm rounded-4">
            <div class="card-body p-4">
              <div class="d-flex align-items-center gap-3 mb-3">
                <div class="user-avatar-md bg-success text-white rounded-circle
                             d-flex align-items-center justify-content-center fw-bold">
                  <c:out value="${m.alumniName.charAt(0)}"/>
                </div>
                <div>
                  <div class="fw-bold"><c:out value="${m.alumniName}"/></div>
                  <small class="text-muted"><c:out value="${m.alumniDesignation}"/> @ <c:out value="${m.alumniCompany}"/></small>
                </div>
              </div>
              <div class="d-flex gap-2 flex-wrap mb-3">
                <span class="badge
                  <c:choose>
                    <c:when test="${m.status == 'ACTIVE'}">bg-success</c:when>
                    <c:when test="${m.status == 'PENDING'}">bg-warning text-dark</c:when>
                    <c:when test="${m.status == 'COMPLETED'}">bg-secondary</c:when>
                    <c:otherwise>bg-danger</c:otherwise>
                  </c:choose>">
                  <c:out value="${m.status}"/>
                </span>
                <span class="badge bg-light text-dark border">
                  <i class="fas fa-calendar-check me-1"></i><c:out value="${m.sessionsDone}"/> sessions
                </span>
              </div>
              <c:if test="${not empty m.focusAreas}">
                <small class="text-muted">Focus: <c:out value="${m.focusAreas}"/></small>
              </c:if>
              <!-- Review for completed mentorship -->
              <c:if test="${m.status == 'COMPLETED' && m.studentRating == null}">
                <button class="btn btn-outline-primary btn-sm mt-2 w-100"
                        data-bs-toggle="modal" data-bs-target="#reviewModal"
                        data-mentorship-id="<c:out value="${m.mentorshipId}"/>"
                        data-alumni-name="<c:out value="${m.alumniName}"/>">
                  <i class="fas fa-star me-1"></i>Leave Review
                </button>
              </c:if>
              <c:if test="${m.studentRating != null}">
                <div class="mt-2">
                  <c:forEach begin="1" end="5" var="i">
                    <i class="fas fa-star ${i <= m.studentRating ? 'text-warning' : 'text-muted'}"></i>
                  </c:forEach>
                </div>
              </c:if>
            </div>
          </div>
        </div>
      </c:forEach>
    </div>
  </c:if>

  <!-- ── Available Mentors ── -->
  <h5 class="fw-bold mb-3">Available Mentors</h5>

  <c:choose>
    <c:when test="${empty availableMentors}">
      <div class="card border-0 shadow-sm rounded-4 text-center py-5">
        <i class="fas fa-user-slash fa-3x text-muted mb-3"></i>
        <h6 class="text-muted">No mentors available at the moment</h6>
        <p class="text-muted small">Check back later or ask your placement officer.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="row g-3" id="mentorGrid">
        <c:forEach var="alumni" items="${availableMentors}">
          <div class="col-md-6 col-lg-4 mentor-card">
            <div class="card border-0 shadow-sm rounded-4 h-100">
              <div class="card-body p-4">
                <!-- Alumni Header -->
                <div class="d-flex align-items-start gap-3 mb-3">
                  <div class="user-avatar-md bg-primary text-white rounded-circle
                               d-flex align-items-center justify-content-center fw-bold fs-5">
                    <c:out value="${alumni.fullName.charAt(0)}"/>
                  </div>
                  <div class="flex-grow-1">
                    <div class="fw-bold"><c:out value="${alumni.fullName}"/></div>
                    <small class="text-muted d-block">
                      <c:out value="${alumni.currentDesignation}"/>
                    </small>
                    <small class="text-muted">
                      <i class="fas fa-building me-1"></i><c:out value="${alumni.currentCompany}"/>
                    </small>
                  </div>
                  <span class="badge bg-success-subtle text-success border">
                    <i class="fas fa-check-circle me-1"></i>Verified
                  </span>
                </div>

                <!-- Details -->
                <div class="d-flex flex-wrap gap-2 mb-3">
                  <span class="badge bg-light text-dark border">
                    <i class="fas fa-graduation-cap me-1"></i>Batch <c:out value="${alumni.graduationYear}"/>
                  </span>
                  <span class="badge bg-light text-dark border">
                    <i class="fas fa-clock me-1"></i><c:out value="${alumni.experienceYears}"/> yrs exp
                  </span>
                  <span class="badge bg-light text-dark border">
                    <i class="fas fa-users me-1"></i><c:out value="${alumni.mentorCapacity}"/> capacity
                  </span>
                </div>

                <!-- Skills -->
                <c:if test="${not empty alumni.skills}">
                  <div class="mb-3 d-flex flex-wrap gap-1">
                    <c:forEach var="skill" items="${alumni.skillsArray}" end="3">
                      <span class="badge bg-primary-subtle text-primary border-0 small">
                        <c:out value="${skill}"/>
                      </span>
                    </c:forEach>
                  </div>
                </c:if>

                <!-- Bio -->
                <c:if test="${not empty alumni.bio}">
                  <p class="small text-muted mb-3" style="line-height:1.4">
                    <c:out value="${alumni.bio.length() > 80 ? alumni.bio.substring(0,80).concat('...') : alumni.bio}"/>
                  </p>
                </c:if>

                <!-- Request Button -->
                <button class="btn btn-primary w-100 btn-sm fw-semibold"
                        data-bs-toggle="modal" data-bs-target="#requestModal"
                        data-alumni-id="<c:out value="${alumni.alumniId}"/>"
                        data-alumni-name="<c:out value="${alumni.fullName}"/>">
                  <i class="fas fa-handshake me-1"></i>Request Mentorship
                </button>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>

</div></main>

<!-- Request Mentorship Modal -->
<div class="modal fade" id="requestModal" tabindex="-1">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content rounded-4 border-0 shadow">
      <div class="modal-header">
        <h5 class="modal-title fw-bold"><i class="fas fa-handshake text-primary me-2"></i>Request Mentorship</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <form action="<%= request.getContextPath() %>/mentorship/request" method="POST">
        <div class="modal-body">
          <input type="hidden" name="alumniId" id="reqAlumniId"/>
          <div class="alert alert-primary py-2 mb-3 small" id="reqAlumniName"></div>

          <div class="mb-3">
            <label class="form-label fw-semibold">Focus Areas</label>
            <input type="text" name="focusAreas" class="form-control"
                   placeholder="e.g. DSA, System Design, Interview Prep"/>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold">Your Message <span class="text-danger">*</span></label>
            <textarea name="message" class="form-control" rows="4" required
                      placeholder="Introduce yourself and explain what you're looking for..."></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary fw-semibold">
            <i class="fas fa-paper-plane me-1"></i>Send Request
          </button>
        </div>
      </form>
    </div>
  </div>
</div>

<!-- Leave Review Modal -->
<div class="modal fade" id="reviewModal" tabindex="-1">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content rounded-4 border-0 shadow">
      <div class="modal-header">
        <h5 class="modal-title fw-bold"><i class="fas fa-star text-warning me-2"></i>Leave a Review</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <form action="<%= request.getContextPath() %>/mentorship/review" method="POST">
        <div class="modal-body">
          <input type="hidden" name="mentorshipId" id="reviewMentorshipId"/>
          <div class="alert alert-info py-2 mb-3 small" id="reviewAlumniName"></div>

          <div class="mb-3 text-center">
            <label class="form-label fw-semibold d-block">Rating</label>
            <div class="d-flex gap-2 justify-content-center" id="starRating">
              <c:forEach begin="1" end="5" var="i">
                <i class="fas fa-star fa-2x text-muted star-btn" data-value="${i}"
                   style="cursor:pointer"
                   onclick="setRating(${i})"></i>
              </c:forEach>
            </div>
            <input type="hidden" name="rating" id="ratingInput" required/>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold">Review</label>
            <textarea name="review" class="form-control" rows="3"
                      placeholder="Share your experience with this mentor..."></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-warning fw-semibold">
            <i class="fas fa-check me-1"></i>Submit Review
          </button>
        </div>
      </form>
    </div>
  </div>
</div>

<script>
  // Populate request modal
  document.getElementById('requestModal').addEventListener('show.bs.modal', function(e) {
    const btn = e.relatedTarget;
    document.getElementById('reqAlumniId').value  = btn.dataset.alumniId;
    document.getElementById('reqAlumniName').textContent = 'Requesting mentorship from: ' + btn.dataset.alumniName;
  });

  // Populate review modal
  document.getElementById('reviewModal').addEventListener('show.bs.modal', function(e) {
    const btn = e.relatedTarget;
    document.getElementById('reviewMentorshipId').value = btn.dataset.mentorshipId;
    document.getElementById('reviewAlumniName').textContent = 'Reviewing mentorship with: ' + btn.dataset.alumniName;
  });

  // Star rating
  function setRating(val) {
    document.getElementById('ratingInput').value = val;
    document.querySelectorAll('.star-btn').forEach(function(star, idx) {
      star.classList.toggle('text-warning', idx < val);
      star.classList.toggle('text-muted', idx >= val);
    });
  }

  // Filter mentors
  function filterMentors() {
    const q = document.getElementById('mentorSearch').value.toLowerCase();
    document.querySelectorAll('.mentor-card').forEach(function(card) {
      card.style.display = card.textContent.toLowerCase().includes(q) ? '' : 'none';
    });
  }
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
