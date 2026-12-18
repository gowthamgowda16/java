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

/**
 * Servlet handling contact addition with server-side validation and ownership assignment.
 */
@WebServlet(name = "AddContactServlet", urlPatterns = {"/add-contact"})
public class AddContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContactServiceInterface contactService = new ContactService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            String errorMsg = URLEncoder.encode("Please log in to add contacts.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
            return;
        }

        request.getRequestDispatcher("/add-contact.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            String errorMsg = URLEncoder.encode("Unauthorized access attempt.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String userId = currentUser.getUserId();

        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String category = request.getParameter("category");
        String address = request.getParameter("address");
        String notes = request.getParameter("notes");

        Contact contact = new Contact();
        contact.setFullName(fullName);
        contact.setPhone(phone);
        contact.setEmail(email);
        contact.setCategory(category);
        contact.setAddress(address);
        contact.setNotes(notes);

        try {
            contactService.addContact(userId, contact);
            String successMsg = URLEncoder.encode("Contact '" + fullName + "' added successfully!", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/contacts?msg=" + successMsg);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("contact", contact);
            request.getRequestDispatcher("/add-contact.jsp").forward(request, response);
        } catch (Exception e) {
            System.err.println("[ADD CONTACT ERROR] " + e.getMessage());
            request.setAttribute("error", "Failed to add contact. Please check your input and try again.");
            request.setAttribute("contact", contact);
            request.getRequestDispatcher("/add-contact.jsp").forward(request, response);
        }
    }
}
