<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.contactmanagement.model.User" %>
<%@ page import="com.contactmanagement.model.Contact" %>
<%@ page import="com.contactmanagement.util.ValidationUtil" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    // Session protection: ensure user is authenticated
    User currentUser = (User) session.getAttribute("currentUser");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login.html?error=Please+log+in+first");
        return;
    }

    // Direct access guard: ensure attributes were prepared by DashboardServlet
    Integer totalContacts = (Integer) request.getAttribute("totalContacts");
    if (totalContacts == null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }

    @SuppressWarnings("unchecked")
    Map<String, Integer> categoryCounts = (Map<String, Integer>) request.getAttribute("categoryCounts");
    @SuppressWarnings("unchecked")
    List<Contact> recentContacts = (List<Contact>) request.getAttribute("recentContacts");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard | Contact Management System</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <!-- Header Navigation -->
    <header class="navbar">
        <div class="nav-container">
            <a href="dashboard" class="brand">
                <div class="brand-icon">C</div>
                <span>Contact Management System</span>
            </a>
            <ul class="nav-links">
                <li><a href="dashboard" class="active">Dashboard</a></li>
                <li><a href="contacts">Contacts</a></li>
                <li><a href="add-contact">+ Add Contact</a></li>
                <li class="user-badge">
                    <span>&#128100; <%= ValidationUtil.escapeHtml(currentUser.getFullName()) %></span>
                </li>
                <li><a href="logout" class="btn btn-secondary btn-sm">Logout</a></li>
            </ul>
        </div>
    </header>

    <!-- Main Dashboard Content -->
    <main class="main-content">
        <div class="page-header">
            <div class="page-title">
                <h1>Welcome, <%= ValidationUtil.escapeHtml(currentUser.getFullName()) %>!</h1>
                <p>Manage, categorize, and keep track of your contacts from your personal dashboard.</p>
            </div>
            <div class="header-actions">
                <a href="add-contact" class="btn btn-primary">+ Add New Contact</a>
            </div>
        </div>

        <!-- Metrics & Stats Cards -->
        <div class="stats-grid">
            <div class="stat-card">
                <span class="stat-title">Total Contacts</span>
                <span class="stat-value"><%= totalContacts %></span>
                <span class="stat-badge">In your address book</span>
            </div>

            <div class="stat-card">
                <span class="stat-title">Family</span>
                <span class="stat-value" style="color: #6d28d9;">
                    <%= categoryCounts != null && categoryCounts.get("Family") != null ? categoryCounts.get("Family") : 0 %>
                </span>
                <span class="stat-badge">Family members</span>
            </div>

            <div class="stat-card">
                <span class="stat-title">Friends</span>
                <span class="stat-value" style="color: #047857;">
                    <%= categoryCounts != null && categoryCounts.get("Friends") != null ? categoryCounts.get("Friends") : 0 %>
                </span>
                <span class="stat-badge">Personal network</span>
            </div>

            <div class="stat-card">
                <span class="stat-title">College</span>
                <span class="stat-value" style="color: #0369a1;">
                    <%= categoryCounts != null && categoryCounts.get("College") != null ? categoryCounts.get("College") : 0 %>
                </span>
                <span class="stat-badge">Classmates & Faculty</span>
            </div>

            <div class="stat-card">
                <span class="stat-title">Work</span>
                <span class="stat-value" style="color: #b45309;">
                    <%= categoryCounts != null && categoryCounts.get("Work") != null ? categoryCounts.get("Work") : 0 %>
                </span>
                <span class="stat-badge">Professional colleagues</span>
            </div>
        </div>

        <!-- Recent Contacts Section -->
        <div class="card">
            <div class="page-header" style="margin-bottom: 1.25rem;">
                <div>
                    <h2>Recently Added Contacts</h2>
                    <p style="color: var(--text-muted); font-size: 0.9rem;">Your most recent address book entries</p>
                </div>
                <a href="contacts" class="btn btn-secondary btn-sm">View All Contacts &rarr;</a>
            </div>

            <% if (recentContacts == null || recentContacts.isEmpty()) { %>
                <div style="text-align: center; padding: 2.5rem 1rem;">
                    <p style="color: var(--text-muted); font-size: 1.05rem; margin-bottom: 1rem;">You don't have any contacts saved yet.</p>
                    <a href="add-contact" class="btn btn-primary">+ Create Your First Contact</a>
                </div>
            <% } else { %>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Category</th>
                                <th>Phone</th>
                                <th>Email</th>
                                <th>Address</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Contact contact : recentContacts) { 
                                String cat = contact.getCategory() != null ? contact.getCategory().toLowerCase() : "other";
                            %>
                            <tr>
                                <td><strong><%= ValidationUtil.escapeHtml(contact.getFullName()) %></strong></td>
                                <td>
                                    <span class="badge badge-<%= cat %>">
                                        <%= ValidationUtil.escapeHtml(contact.getCategory()) %>
                                    </span>
                                </td>
                                <td><%= ValidationUtil.escapeHtml(contact.getPhone()) %></td>
                                <td><%= ValidationUtil.escapeHtml(contact.getEmail()) %></td>
                                <td><%= ValidationUtil.escapeHtml(contact.getAddress() != null && !contact.getAddress().isEmpty() ? contact.getAddress() : "-") %></td>
                                <td>
                                    <a href="edit-contact?id=<%= ValidationUtil.escapeHtml(contact.getContactId()) %>" class="btn btn-secondary btn-sm">Edit</a>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>
    </main>

    <!-- Footer -->
    <footer class="footer">
        <p>&copy; 2026 Contact Management System. Built with Java 21 & Apache Tomcat 11.</p>
    </footer>

</body>
</html>
