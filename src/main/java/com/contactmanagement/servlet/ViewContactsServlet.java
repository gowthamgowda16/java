package com.contactmanagement.servlet;

import com.contactmanagement.model.Contact;
import com.contactmanagement.model.User;
import com.contactmanagement.service.ContactService;
import com.contactmanagement.service.ContactServiceInterface;
import com.contactmanagement.util.ValidationUtil;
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
import java.util.stream.Collectors;

/**
 * Servlet handling the contacts listing page with category filtering and sorting.
 */
@WebServlet(name = "ViewContactsServlet", urlPatterns = {"/contacts"})
public class ViewContactsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContactServiceInterface contactService = new ContactService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            String errorMsg = URLEncoder.encode("Session expired. Please log in to view contacts.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String userId = currentUser.getUserId();

        List<Contact> userContacts = contactService.getContactsByUser(userId);
        Map<String, Integer> categoryCounts = contactService.getCategoryCounts(userId);

        String categoryParam = request.getParameter("category");
        String selectedCategory = "All";

        List<Contact> filteredContacts = userContacts;
        if (ValidationUtil.isNotEmpty(categoryParam) && !"All".equalsIgnoreCase(categoryParam)) {
            final String filterCategory = categoryParam.trim();
            selectedCategory = filterCategory;
            filteredContacts = userContacts.stream()
                    .filter(c -> filterCategory.equalsIgnoreCase(c.getCategory()))
                    .collect(Collectors.toList());
        }

        request.setAttribute("contacts", filteredContacts);
        request.setAttribute("totalCount", userContacts.size());
        request.setAttribute("filteredCount", filteredContacts.size());
        request.setAttribute("selectedCategory", selectedCategory);
        request.setAttribute("categoryCounts", categoryCounts);

        // Flash message or error from redirects
        String msg = request.getParameter("msg");
        String error = request.getParameter("error");
        if (ValidationUtil.isNotEmpty(msg)) {
            request.setAttribute("flashMessage", msg);
        }
        if (ValidationUtil.isNotEmpty(error)) {
            request.setAttribute("flashError", error);
        }

        request.getRequestDispatcher("/contacts.jsp").forward(request, response);
    }
}
