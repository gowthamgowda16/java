package com.contactmanagement.servlet;

import com.contactmanagement.model.User;
import com.contactmanagement.service.AuthServiceInterface;
import com.contactmanagement.service.UserService;
import com.contactmanagement.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Servlet handling new user registration.
 * Validates input, prevents duplicate accounts, hashes password, and persists user.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AuthServiceInterface authService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward GET request to the registration page
        response.sendRedirect(request.getContextPath() + "/register.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");

        // Server-side password matching check
        if (!ValidationUtil.isNotEmpty(password) || !password.equals(confirmPassword)) {
            String errorMsg = URLEncoder.encode("Passwords do not match.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/register.html?error=" + errorMsg);
            return;
        }

        try {
            User newUser = authService.register(username, email, password, fullName);
            System.out.println("[AUTH] Successfully registered new user: " + newUser.getUsername());

            String successMsg = URLEncoder.encode("Registration successful! You may now log in.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?success=" + successMsg);
        } catch (IllegalArgumentException | IllegalStateException e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/register.html?error=" + errorMsg);
        } catch (Exception e) {
            System.err.println("[REGISTER ERROR] " + e.getMessage());
            String errorMsg = URLEncoder.encode("An unexpected error occurred during registration. Please try again.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/register.html?error=" + errorMsg);
        }
    }
}
