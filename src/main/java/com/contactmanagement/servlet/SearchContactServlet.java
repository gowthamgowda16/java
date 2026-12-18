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
 * Servlet handling contact search across name, phone, email, category, and address.
 */
@WebServlet(name = "SearchContactServlet", urlPatterns = {"/search", "/search-contacts"})
public class SearchContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContactServiceInterface contactService = new ContactService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            String errorMsg = URLEncoder.encode("Please log in to search contacts.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String userId = currentUser.getUserId();

        String query = request.getParameter("q");
        List<Contact> searchResults = contactService.searchContacts(userId, query);
        int totalContacts = contactService.getTotalContactsCount(userId);
        Map<String, Integer> categoryCounts = contactService.getCategoryCounts(userId);

        request.setAttribute("contacts", searchResults);
        request.setAttribute("searchQuery", query != null ? query : "");
        request.setAttribute("totalCount", totalContacts);
        request.setAttribute("filteredCount", searchResults.size());
        request.setAttribute("selectedCategory", "Search");
        request.setAttribute("categoryCounts", categoryCounts);

        request.getRequestDispatcher("/contacts.jsp").forward(request, response);
    }
}
