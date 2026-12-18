<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.contactmanagement.model.User" %>
<%@ page import="com.contactmanagement.model.Contact" %>
<%@ page import="com.contactmanagement.util.ValidationUtil" %>
<%
    // Session validation
    User currentUser = (User) session.getAttribute("currentUser");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login.html?error=Please+log+in+first");
        return;
    }

    String error = (String) request.getAttribute("error");
    Contact contact = (Contact) request.getAttribute("contact");

    String fullNameVal = contact != null && contact.getFullName() != null ? contact.getFullName() : "";
    String phoneVal = contact != null && contact.getPhone() != null ? contact.getPhone() : "";
    String emailVal = contact != null && contact.getEmail() != null ? contact.getEmail() : "";
    String categoryVal = contact != null && contact.getCategory() != null ? contact.getCategory() : "Friends";
    String addressVal = contact != null && contact.getAddress() != null ? contact.getAddress() : "";
    String notesVal = contact != null && contact.getNotes() != null ? contact.getNotes() : "";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add New Contact | Contact Management System</title>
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
                <li><a href="contacts">Contacts</a></li>
                <li><a href="add-contact" class="active">+ Add Contact</a></li>
                <li class="user-badge">
                    <span>&#128100; <%= ValidationUtil.escapeHtml(currentUser.getFullName()) %></span>
                </li>
                <li><a href="logout" class="btn btn-secondary btn-sm">Logout</a></li>
            </ul>
        </div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
        <div class="form-container">
            <div class="page-header">
                <div class="page-title">
                    <h1>Add New Contact</h1>
                    <p>Enter contact details below to save into your address book.</p>
                </div>
                <a href="contacts" class="btn btn-secondary btn-sm">&larr; Back to Contacts</a>
            </div>

            <!-- Error Banner -->
            <% if (error != null && !error.isEmpty()) { %>
                <div class="alert alert-danger">
                    <span>&#9888;</span> <%= ValidationUtil.escapeHtml(error) %>
                </div>
            <% } %>

            <div class="card">
                <form action="add-contact" method="POST" onsubmit="return validateContactForm()" novalidate>
                    <div class="form-group">
                        <label class="form-label" for="fullName">Full Name <span class="required">*</span></label>
                        <input type="text" id="fullName" name="fullName" class="form-control" 
                               placeholder="e.g. Anand Kumar" 
                               value="<%= ValidationUtil.escapeHtml(fullNameVal) %>" required autofocus>
                        <span id="fullNameError" class="field-error"></span>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="phone">Phone Number <span class="required">*</span></label>
                            <input type="tel" id="phone" name="phone" class="form-control" 
                                   placeholder="e.g. +91 9876543210" 
                                   value="<%= ValidationUtil.escapeHtml(phoneVal) %>" required>
                            <span id="phoneError" class="field-error"></span>
                            <span class="form-hint">10 to 15 digits with optional country code</span>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="email">Email Address <span class="required">*</span></label>
                            <input type="email" id="email" name="email" class="form-control" 
                                   placeholder="e.g. anand@example.com" 
                                   value="<%= ValidationUtil.escapeHtml(emailVal) %>" required>
                            <span id="emailError" class="field-error"></span>
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="category">Category <span class="required">*</span></label>
                        <select id="category" name="category" class="form-control" required>
                            <option value="Family" <%= "Family".equalsIgnoreCase(categoryVal) ? "selected" : "" %>>Family</option>
                            <option value="Friends" <%= "Friends".equalsIgnoreCase(categoryVal) ? "selected" : "" %>>Friends</option>
                            <option value="College" <%= "College".equalsIgnoreCase(categoryVal) ? "selected" : "" %>>College</option>
                            <option value="Work" <%= "Work".equalsIgnoreCase(categoryVal) ? "selected" : "" %>>Work</option>
                            <option value="Other" <%= "Other".equalsIgnoreCase(categoryVal) ? "selected" : "" %>>Other</option>
                        </select>
                        <span id="categoryError" class="field-error"></span>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="address">Address</label>
                        <input type="text" id="address" name="address" class="form-control" 
                               placeholder="Street, City, Postal Code" 
                               value="<%= ValidationUtil.escapeHtml(addressVal) %>">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="notes">Notes / Remarks</label>
                        <textarea id="notes" name="notes" class="form-control" 
                                  placeholder="Optional notes, relationship info, or reminders..."><%= ValidationUtil.escapeHtml(notesVal) %></textarea>
                    </div>

                    <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
                        <button type="submit" class="btn btn-primary" style="flex: 1;">Save Contact</button>
                        <a href="contacts" class="btn btn-secondary">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>

    <!-- Footer -->
    <footer class="footer">
        <p>&copy; 2026 Contact Management System. Built with Java Servlets & JSP.</p>
    </footer>

    <script src="js/validation.js"></script>
</body>
</html>
