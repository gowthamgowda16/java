<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.contactmanagement.model.User" %>
<%@ page import="com.contactmanagement.model.Contact" %>
<%@ page import="com.contactmanagement.util.ValidationUtil" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    // Session validation
    User currentUser = (User) session.getAttribute("currentUser");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login.html?error=Please+log+in+first");
        return;
    }

    // Direct access check
    @SuppressWarnings("unchecked")
    List<Contact> contacts = (List<Contact>) request.getAttribute("contacts");
    if (contacts == null) {
        response.sendRedirect(request.getContextPath() + "/contacts");
        return;
    }

    Integer totalCount = (Integer) request.getAttribute("totalCount");
    Integer filteredCount = (Integer) request.getAttribute("filteredCount");
    String selectedCategory = (String) request.getAttribute("selectedCategory");
    if (selectedCategory == null) selectedCategory = "All";

    String searchQuery = (String) request.getAttribute("searchQuery");
    @SuppressWarnings("unchecked")
    Map<String, Integer> categoryCounts = (Map<String, Integer>) request.getAttribute("categoryCounts");

    String flashMessage = (String) request.getAttribute("flashMessage");
    String flashError = (String) request.getAttribute("flashError");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Contacts | Contact Management System</title>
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
                <li><a href="dashboard">Dashboard</a></li>
                <li><a href="contacts" class="active">Contacts</a></li>
                <li><a href="add-contact">+ Add Contact</a></li>
                <li class="user-badge">
                    <span>&#128100; <%= ValidationUtil.escapeHtml(currentUser.getFullName()) %></span>
                </li>
                <li><a href="logout" class="btn btn-secondary btn-sm">Logout</a></li>
            </ul>
        </div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
        <!-- Notification Alerts -->
        <% if (flashMessage != null && !flashMessage.isEmpty()) { %>
            <div class="alert alert-success">
                <span>&#10004;</span> <%= ValidationUtil.escapeHtml(flashMessage) %>
            </div>
        <% } %>
        <% if (flashError != null && !flashError.isEmpty()) { %>
            <div class="alert alert-danger">
                <span>&#9888;</span> <%= ValidationUtil.escapeHtml(flashError) %>
            </div>
        <% } %>

        <div class="page-header">
            <div class="page-title">
                <h1>My Contacts</h1>
                <p>
                    Showing <%= filteredCount != null ? filteredCount : contacts.size() %> of <%= totalCount != null ? totalCount : contacts.size() %> contacts
                    <% if (ValidationUtil.isNotEmpty(searchQuery)) { %>
                        matching "<strong><%= ValidationUtil.escapeHtml(searchQuery) %></strong>"
                    <% } %>
                </p>
            </div>
            <div class="header-actions">
                <a href="add-contact" class="btn btn-primary">+ Add New Contact</a>
            </div>
        </div>

        <!-- Filter & Search Toolbar -->
        <div class="filter-toolbar">
            <form action="search" method="GET" class="search-form">
                <input type="text" name="q" class="form-control" placeholder="Search by name, phone, email, or address..." 
                       value="<%= ValidationUtil.escapeHtml(searchQuery != null ? searchQuery : "") %>">
                <button type="submit" class="btn btn-secondary">Search</button>
                <% if (ValidationUtil.isNotEmpty(searchQuery)) { %>
                    <a href="contacts" class="btn btn-secondary" title="Clear search">Reset</a>
                <% } %>
            </form>

            <div class="category-tabs">
                <a href="contacts" class="category-tab <%= "All".equalsIgnoreCase(selectedCategory) ? "active" : "" %>">
                    All (<%= totalCount != null ? totalCount : 0 %>)
                </a>
                <a href="contacts?category=Family" class="category-tab <%= "Family".equalsIgnoreCase(selectedCategory) ? "active" : "" %>">
                    Family (<%= categoryCounts != null && categoryCounts.get("Family") != null ? categoryCounts.get("Family") : 0 %>)
                </a>
                <a href="contacts?category=Friends" class="category-tab <%= "Friends".equalsIgnoreCase(selectedCategory) ? "active" : "" %>">
                    Friends (<%= categoryCounts != null && categoryCounts.get("Friends") != null ? categoryCounts.get("Friends") : 0 %>)
                </a>
                <a href="contacts?category=College" class="category-tab <%= "College".equalsIgnoreCase(selectedCategory) ? "active" : "" %>">
                    College (<%= categoryCounts != null && categoryCounts.get("College") != null ? categoryCounts.get("College") : 0 %>)
                </a>
                <a href="contacts?category=Work" class="category-tab <%= "Work".equalsIgnoreCase(selectedCategory) ? "active" : "" %>">
                    Work (<%= categoryCounts != null && categoryCounts.get("Work") != null ? categoryCounts.get("Work") : 0 %>)
                </a>
                <a href="contacts?category=Other" class="category-tab <%= "Other".equalsIgnoreCase(selectedCategory) ? "active" : "" %>">
                    Other (<%= categoryCounts != null && categoryCounts.get("Other") != null ? categoryCounts.get("Other") : 0 %>)
                </a>
            </div>
        </div>

        <!-- Contacts Table Card -->
        <div class="card">
            <% if (contacts.isEmpty()) { %>
                <div style="text-align: center; padding: 3rem 1rem;">
                    <h3>No contacts found</h3>
                    <p style="color: var(--text-muted); margin: 0.5rem 0 1.25rem 0;">
                        <% if (ValidationUtil.isNotEmpty(searchQuery)) { %>
                            No contacts matched your search query. Try searching with different keywords.
                        <% } else if (!"All".equalsIgnoreCase(selectedCategory)) { %>
                            No contacts found under the '<%= ValidationUtil.escapeHtml(selectedCategory) %>' category.
                        <% } else { %>
                            Your contact list is currently empty. Get started by adding a contact!
                        <% } %>
                    </p>
                    <% if (ValidationUtil.isNotEmpty(searchQuery) || !"All".equalsIgnoreCase(selectedCategory)) { %>
                        <a href="contacts" class="btn btn-secondary">Clear Filters</a>
                    <% } else { %>
                        <a href="add-contact" class="btn btn-primary">+ Add Contact</a>
                    <% } %>
                </div>
            <% } else { %>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Name</th>
                                <th>Category</th>
                                <th>Phone</th>
                                <th>Email</th>
                                <th>Address</th>
                                <th>Notes</th>
                                <th style="text-align: right;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% 
                            int index = 1;
                            for (Contact c : contacts) { 
                                String catClass = c.getCategory() != null ? c.getCategory().toLowerCase() : "other";
                            %>
                            <tr>
                                <td><%= index++ %></td>
                                <td><strong><%= ValidationUtil.escapeHtml(c.getFullName()) %></strong></td>
                                <td>
                                    <span class="badge badge-<%= catClass %>">
                                        <%= ValidationUtil.escapeHtml(c.getCategory()) %>
                                    </span>
                                </td>
                                <td><a href="tel:<%= ValidationUtil.escapeHtml(c.getPhone()) %>"><%= ValidationUtil.escapeHtml(c.getPhone()) %></a></td>
                                <td><a href="mailto:<%= ValidationUtil.escapeHtml(c.getEmail()) %>"><%= ValidationUtil.escapeHtml(c.getEmail()) %></a></td>
                                <td><%= ValidationUtil.escapeHtml(c.getAddress() != null && !c.getAddress().isEmpty() ? c.getAddress() : "-") %></td>
                                <td style="max-width: 180px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" title="<%= ValidationUtil.escapeHtml(c.getNotes()) %>">
                                    <%= ValidationUtil.escapeHtml(c.getNotes() != null && !c.getNotes().isEmpty() ? c.getNotes() : "-") %>
                                </td>
                                <td style="text-align: right; white-space: nowrap;">
                                    <a href="edit-contact?id=<%= ValidationUtil.escapeHtml(c.getContactId()) %>" class="btn btn-secondary btn-sm" title="Edit Contact">Edit</a>
                                    <button type="button" class="btn btn-outline-danger btn-sm" 
                                            onclick="openDeleteModal('<%= ValidationUtil.escapeHtml(c.getContactId()) %>', '<%= ValidationUtil.escapeHtml(c.getFullName()) %>')"
                                            title="Delete Contact">
                                        Delete
                                    </button>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>
    </main>

    <!-- Delete Confirmation Modal -->
    <div id="deleteModal" class="modal-backdrop">
        <div class="modal-box">
            <h3>Confirm Deletion</h3>
            <p>
                Are you sure you want to delete <strong id="modalTargetName">this contact</strong>? 
                This action cannot be undone.
            </p>
            <form action="delete-contact" method="POST">
                <input type="hidden" id="modalDeleteId" name="id" value="">
                <div class="modal-actions">
                    <button type="button" class="btn btn-secondary" onclick="closeDeleteModal()">Cancel</button>
                    <button type="submit" class="btn btn-danger">Yes, Delete Contact</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Footer -->
    <footer class="footer">
        <p>&copy; 2026 Contact Management System. Built with Java 21, Servlets & JSP.</p>
    </footer>

    <script src="js/validation.js"></script>
</body>
</html>
