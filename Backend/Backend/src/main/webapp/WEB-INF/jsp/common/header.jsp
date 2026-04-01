<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    String role     = (String)  session.getAttribute("userRole");
    String userName = (String)  session.getAttribute("userName");
    String ctx      = request.getContextPath();
    String uri      = request.getRequestURI();
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>DANPSS – <%= pageContext.getRequest().getAttribute("pageTitle") != null
      ? pageContext.getRequest().getAttribute("pageTitle") : "Digital Alumni Networking" %></title>

  <!-- Bootstrap 5 -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <!-- Font Awesome -->
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css" rel="stylesheet"/>
  <!-- Custom CSS -->
  <link href="<%= ctx %>/css/danpss.css" rel="stylesheet"/>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm sticky-top">
  <div class="container-fluid px-4">

    <!-- Brand -->
    <a class="navbar-brand fw-bold" href="<%= ctx %>/">
      <i class="fas fa-graduation-cap me-2"></i>DAN<span class="text-warning">PSS</span>
    </a>

    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu">
      <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="navMenu">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0">

        <% if ("STUDENT".equals(role)) { %>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/student/dashboard") ? "active" : "" %>"
               href="<%= ctx %>/student/dashboard"><i class="fas fa-home me-1"></i>Dashboard</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/student/jobs") || uri.contains("/job/") ? "active" : "" %>"
               href="<%= ctx %>/student/jobs"><i class="fas fa-briefcase me-1"></i>Jobs</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/student/internships") ? "active" : "" %>"
               href="<%= ctx %>/student/internships"><i class="fas fa-user-graduate me-1"></i>Internships</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/student/recommendations") || uri.contains("/recommendation/") ? "active" : "" %>"
               href="<%= ctx %>/student/recommendations"><i class="fas fa-robot me-1"></i>Recommendations</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/student/mentors") ? "active" : "" %>"
               href="<%= ctx %>/student/mentors"><i class="fas fa-users me-1"></i>Mentors</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/student/applications") ? "active" : "" %>"
               href="<%= ctx %>/student/applications"><i class="fas fa-file-alt me-1"></i>My Applications</a>
          </li>

        <% } else if ("ALUMNI".equals(role)) { %>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/alumni/dashboard") ? "active" : "" %>"
               href="<%= ctx %>/alumni/dashboard"><i class="fas fa-home me-1"></i>Dashboard</a>
          </li>
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle <%= uri.contains("/job/") || uri.contains("/internship/") ? "active" : "" %>"
               href="#" data-bs-toggle="dropdown">
              <i class="fas fa-plus-circle me-1"></i>Post Opportunity
            </a>
            <ul class="dropdown-menu">
              <li><a class="dropdown-item" href="<%= ctx %>/job/new"><i class="fas fa-briefcase me-2"></i>Post Job</a></li>
              <li><a class="dropdown-item" href="<%= ctx %>/internship/new"><i class="fas fa-user-graduate me-2"></i>Post Internship</a></li>
            </ul>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/alumni/jobs") ? "active" : "" %>"
               href="<%= ctx %>/alumni/jobs"><i class="fas fa-list me-1"></i>My Posts</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/alumni/mentorships") ? "active" : "" %>"
               href="<%= ctx %>/alumni/mentorships"><i class="fas fa-handshake me-1"></i>Mentorships</a>
          </li>

        <% } else if ("OFFICER".equals(role) || "ADMIN".equals(role)) { %>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/officer/dashboard") ? "active" : "" %>"
               href="<%= ctx %>/officer/dashboard"><i class="fas fa-chart-line me-1"></i>Dashboard</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/officer/students") ? "active" : "" %>"
               href="<%= ctx %>/officer/students"><i class="fas fa-users me-1"></i>Students</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/officer/alumni") ? "active" : "" %>"
               href="<%= ctx %>/officer/alumni"><i class="fas fa-user-tie me-1"></i>Alumni</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/officer/jobs") ? "active" : "" %>"
               href="<%= ctx %>/officer/jobs"><i class="fas fa-briefcase me-1"></i>Jobs</a>
          </li>
          <li class="nav-item">
            <a class="nav-link <%= uri.contains("/officer/reports") ? "active" : "" %>"
               href="<%= ctx %>/officer/reports"><i class="fas fa-chart-bar me-1"></i>Reports</a>
          </li>
        <% } %>
      </ul>

      <!-- Right side: user info + logout -->
      <ul class="navbar-nav">
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle d-flex align-items-center gap-2" href="#" data-bs-toggle="dropdown">
            <div class="user-avatar-sm">
              <%= userName != null && !userName.isEmpty()
                  ? String.valueOf(userName.charAt(0)).toUpperCase() : "U" %>
            </div>
            <span class="d-none d-md-inline"><%= userName != null ? userName : "User" %></span>
            <span class="badge bg-warning text-dark ms-1" style="font-size:.65rem">
              <%= role != null ? role : "" %>
            </span>
          </a>
          <ul class="dropdown-menu dropdown-menu-end">
            <% if ("STUDENT".equals(role)) { %>
              <li><a class="dropdown-item" href="<%= ctx %>/student/profile"><i class="fas fa-user me-2"></i>My Profile</a></li>
            <% } else if ("ALUMNI".equals(role)) { %>
              <li><a class="dropdown-item" href="<%= ctx %>/alumni/profile"><i class="fas fa-user me-2"></i>My Profile</a></li>
            <% } %>
            <li><hr class="dropdown-divider"/></li>
            <li>
              <a class="dropdown-item text-danger" href="<%= ctx %>/logout">
                <i class="fas fa-sign-out-alt me-2"></i>Logout
              </a>
            </li>
          </ul>
        </li>
      </ul>
    </div>
  </div>
</nav>

<!-- Flash Messages -->
<div class="container-fluid px-4 mt-2">
  <% if (request.getAttribute("successMsg") != null) { %>
    <div class="alert alert-success alert-dismissible fade show" role="alert">
      <i class="fas fa-check-circle me-2"></i><%= request.getAttribute("successMsg") %>
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>
  <% if (request.getAttribute("error") != null) { %>
    <div class="alert alert-danger alert-dismissible fade show" role="alert">
      <i class="fas fa-exclamation-circle me-2"></i><%= request.getAttribute("error") %>
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>
  <!-- URL param flash messages -->
  <% if ("true".equals(request.getParameter("posted"))) { %>
    <div class="alert alert-success alert-dismissible fade show">
      <i class="fas fa-check-circle me-2"></i>Opportunity posted successfully!
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>
  <% if ("true".equals(request.getParameter("placed"))) { %>
    <div class="alert alert-success alert-dismissible fade show">
      <i class="fas fa-trophy me-2"></i>Placement recorded successfully!
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>
</div>
