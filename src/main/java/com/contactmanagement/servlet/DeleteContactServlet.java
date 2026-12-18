package com.contactmanagement.servlet;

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
 * Servlet handling secure contact deletion.
 * Enforces ownership before removing any record from storage.
 */
@WebServlet(name = "DeleteContactServlet", urlPatterns = {"/delete-contact"})
public class DeleteContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContactServiceInterface contactService = new ContactService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processDeletion(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Support GET as well to allow simple link confirmation workflows
        processDeletion(request, response);
    }

    private void processDeletion(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            String errorMsg = URLEncoder.encode("Please log in to perform this operation.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String contactId = request.getParameter("id");
        if (!ValidationUtil.isNotEmpty(contactId)) {
            contactId = request.getParameter("contactId");
        }

        if (!ValidationUtil.isNotEmpty(contactId)) {
            response.sendRedirect(request.getContextPath() + "/contacts?error=" 
                    + URLEncoder.encode("Contact ID is required for deletion.", StandardCharsets.UTF_8));
            return;
        }

        try {
            contactService.deleteContact(contactId, currentUser.getUserId());
            String successMsg = URLEncoder.encode("Contact was deleted successfully.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/contacts?msg=" + successMsg);
        } catch (SecurityException e) {
            response.sendRedirect(request.getContextPath() + "/contacts?error=" 
                    + URLEncoder.encode("Unauthorized: You cannot delete another user's contact.", StandardCharsets.UTF_8));
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/contacts?error=" 
                    + URLEncoder.encode("Failed to delete contact: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }
}
