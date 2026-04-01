<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
  </div><!-- /.container-fluid main-content -->
</main>

<footer class="bg-dark text-light py-4 mt-5">
  <div class="container-fluid px-4">
    <div class="row align-items-center">
      <div class="col-md-6">
        <div class="d-flex align-items-center gap-2 mb-1">
          <i class="fas fa-graduation-cap text-warning fs-5"></i>
          <span class="fw-bold fs-5">DAN<span class="text-warning">PSS</span></span>
        </div>
        <small class="text-muted">Digital Alumni Networking &amp; Placement Support System</small>
      </div>
      <div class="col-md-6 text-md-end mt-3 mt-md-0">
        <small class="text-muted">
          &copy; <%= java.time.Year.now().getValue() %> DANPSS |
          Version 1.0.0 |
          <a href="mailto:support@danpss.edu" class="text-warning text-decoration-none">support@danpss.edu</a>
        </small>
      </div>
    </div>
  </div>
</footer>

<!-- Bootstrap 5 JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<!-- Custom JS -->
<script src="<%= request.getContextPath() %>/js/danpss.js"></script>
</body>
</html>
