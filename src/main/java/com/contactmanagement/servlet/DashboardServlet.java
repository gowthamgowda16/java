package com.contactmanagement.servlet;

import com.contactmanagement.model.Contact;
import com.contactmanagement.model.User;
import com.contactmanagement.service.ContactService;
import com.contactmanagement.service.ContactServiceInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Servlet serving the user's dashboard with aggregate metrics and recent contacts.
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContactServiceInterface contactService = new ContactService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            String errorMsg = URLEncoder.encode("Please log in to access your dashboard.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String userId = currentUser.getUserId();

        // Retrieve statistics and recent contacts for the authenticated user
        int totalContacts = contactService.getTotalContactsCount(userId);
        Map<String, Integer> categoryCounts = contactService.getCategoryCounts(userId);
        List<Contact> recentContacts = contactService.getRecentContacts(userId, 5);

        request.setAttribute("user", currentUser);
        request.setAttribute("totalContacts", totalContacts);
        request.setAttribute("categoryCounts", categoryCounts);
        request.setAttribute("recentContacts", recentContacts);

        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
