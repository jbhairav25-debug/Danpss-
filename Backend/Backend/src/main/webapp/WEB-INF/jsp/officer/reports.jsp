<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<% request.setAttribute("pageTitle", "Placement Reports – DANPSS"); %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"/>
<main><div class="container-fluid px-4 py-4">

  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h4 class="fw-bold mb-0"><i class="fas fa-chart-bar text-primary me-2"></i>Placement Reports</h4>
      <p class="text-muted mb-0">Comprehensive analytics for this placement season</p>
    </div>
    <button onclick="window.print()" class="btn btn-outline-secondary btn-sm">
      <i class="fas fa-print me-1"></i>Print Report
    </button>
  </div>

  <div class="row g-4">

    <!-- Placed by Department -->
    <div class="col-lg-6">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-building text-primary me-2"></i>Placement by Department</h6>
        </div>
        <div class="card-body">
          <c:choose>
            <c:when test="${empty placedByDept}">
              <p class="text-muted text-center py-3">No data available yet.</p>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table class="table table-sm table-hover mb-0">
                  <thead class="table-light">
                    <tr>
                      <th>Department</th>
                      <th class="text-center">Total</th>
                      <th class="text-center">Placed</th>
                      <th>Placement %</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="row" items="${placedByDept}">
                      <tr>
                        <td class="fw-semibold small"><c:out value="${row.department}"/></td>
                        <td class="text-center"><c:out value="${row.total_students}"/></td>
                        <td class="text-center text-success fw-bold"><c:out value="${row.placed_students}"/></td>
                        <td>
                          <div class="d-flex align-items-center gap-2">
                            <div class="progress flex-grow-1" style="height:6px">
                              <div class="progress-bar bg-success"
                                   style="width:<c:out value="${row.placement_pct}"/>%"></div>
                            </div>
                            <span class="small fw-semibold"><c:out value="${row.placement_pct}"/>%</span>
                          </div>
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

    <!-- Average Package by Department -->
    <div class="col-lg-6">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-rupee-sign text-warning me-2"></i>Package Statistics by Department</h6>
        </div>
        <div class="card-body">
          <c:choose>
            <c:when test="${empty avgPackageByDept}">
              <p class="text-muted text-center py-3">No placement records yet.</p>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table class="table table-sm table-hover mb-0">
                  <thead class="table-light">
                    <tr>
                      <th>Department</th>
                      <th class="text-end">Avg (LPA)</th>
                      <th class="text-end">Max (LPA)</th>
                      <th class="text-end">Min (LPA)</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="row" items="${avgPackageByDept}">
                      <tr>
                        <td class="fw-semibold small"><c:out value="${row.department}"/></td>
                        <td class="text-end">
                          <span class="badge bg-primary-subtle text-primary border">
                            ₹<c:out value="${row.avg_package}"/> L
                          </span>
                        </td>
                        <td class="text-end text-success fw-bold">₹<c:out value="${row.max_package}"/> L</td>
                        <td class="text-end text-muted">₹<c:out value="${row.min_package}"/> L</td>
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

    <!-- Top Recruiting Companies -->
    <div class="col-lg-6">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-building text-success me-2"></i>Top Recruiting Companies</h6>
        </div>
        <div class="card-body">
          <c:choose>
            <c:when test="${empty topCompanies}">
              <p class="text-muted text-center py-3">No placement records yet.</p>
            </c:when>
            <c:otherwise>
              <c:forEach var="row" items="${topCompanies}" varStatus="loop">
                <div class="d-flex align-items-center gap-3 mb-3">
                  <div class="fw-bold text-muted" style="width:24px;text-align:center">
                    <c:out value="${loop.index + 1}"/>
                  </div>
                  <div class="company-logo-sm bg-primary-subtle text-primary rounded-3
                               d-flex align-items-center justify-content-center fw-bold">
                    <c:out value="${row.company.charAt(0)}"/>
                  </div>
                  <div class="flex-grow-1">
                    <div class="fw-semibold small"><c:out value="${row.company}"/></div>
                    <div class="d-flex align-items-center gap-2 mt-1">
                      <div class="progress flex-grow-1" style="height:5px">
                        <div class="progress-bar bg-success" style="width:100%"></div>
                      </div>
                    </div>
                  </div>
                  <div class="text-end">
                    <div class="badge bg-success-subtle text-success border fw-bold">
                      <c:out value="${row.hires}"/> hires
                    </div>
                    <div class="small text-muted mt-1">
                      Avg ₹<c:out value="${row.avg_package}"/> L
                    </div>
                  </div>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>

    <!-- Application Funnel -->
    <div class="col-lg-6">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-header bg-transparent border-bottom py-3">
          <h6 class="fw-bold mb-0"><i class="fas fa-filter text-info me-2"></i>Application Funnel</h6>
        </div>
        <div class="card-body">
          <c:choose>
            <c:when test="${empty appFunnel}">
              <p class="text-muted text-center py-3">No application data yet.</p>
            </c:when>
            <c:otherwise>
              <c:forEach var="row" items="${appFunnel}">
                <div class="mb-4">
                  <h6 class="fw-semibold text-muted small mb-2 text-uppercase">
                    <c:out value="${row.opportunity_type}"/> Applications
                  </h6>
                  <div class="d-flex gap-3 flex-wrap">
                    <div class="text-center">
                      <div class="fs-4 fw-bold text-primary"><c:out value="${row.total_applications}"/></div>
                      <small class="text-muted">Applied</small>
                    </div>
                    <div class="text-center">
                      <div class="fs-4 fw-bold text-info"><c:out value="${row.shortlisted}"/></div>
                      <small class="text-muted">Shortlisted</small>
                    </div>
                    <div class="text-center">
                      <div class="fs-4 fw-bold text-warning"><c:out value="${row.interviews}"/></div>
                      <small class="text-muted">Interviews</small>
                    </div>
                    <div class="text-center">
                      <div class="fs-4 fw-bold text-success"><c:out value="${row.offers}"/></div>
                      <small class="text-muted">Offers</small>
                    </div>
                    <div class="text-center">
                      <div class="fs-4 fw-bold text-danger"><c:out value="${row.rejected}"/></div>
                      <small class="text-muted">Rejected</small>
                    </div>
                  </div>
                  <!-- Visual funnel bars -->
                  <c:if test="${row.total_applications > 0}">
                    <div class="mt-2">
                      <div class="d-flex gap-1">
                        <div class="bg-primary rounded" style="height:8px;flex:<c:out value="${row.total_applications}"/>"></div>
                        <div class="bg-info rounded" style="height:8px;flex:<c:out value="${row.shortlisted}"/>"></div>
                        <div class="bg-warning rounded" style="height:8px;flex:<c:out value="${row.interviews}"/>"></div>
                        <div class="bg-success rounded" style="height:8px;flex:<c:out value="${row.offers}"/>"></div>
                      </div>
                    </div>
                  </c:if>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>

  </div>
</div></main>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
