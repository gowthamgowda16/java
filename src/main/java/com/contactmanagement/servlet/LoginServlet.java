package com.contactmanagement.servlet;

import com.contactmanagement.model.User;
import com.contactmanagement.service.AuthServiceInterface;
import com.contactmanagement.service.UserService;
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
 * Servlet handling user authentication and session creation.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AuthServiceInterface authService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // If already logged in, redirect directly to dashboard
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("currentUser") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String usernameOrEmail = request.getParameter("usernameOrEmail");
        String password = request.getParameter("password");

        try {
            User user = authService.login(usernameOrEmail, password);

            // Invalidate existing session to defend against session fixation
            HttpSession existingSession = request.getSession(false);
            if (existingSession != null) {
                existingSession.invalidate();
            }

            // Create fresh authenticated session
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("currentUser", user);
            newSession.setAttribute("userId", user.getUserId());
            newSession.setAttribute("username", user.getUsername());
            newSession.setAttribute("userFullName", user.getFullName());
            newSession.setMaxInactiveInterval(30 * 60); // 30 minutes timeout

            System.out.println("[AUTH] User logged in: " + user.getUsername() + " (" + user.getUserId() + ")");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (IllegalArgumentException e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
        } catch (Exception e) {
            System.err.println("[LOGIN ERROR] " + e.getMessage());
            String errorMsg = URLEncoder.encode("Authentication failed. Please verify your credentials.", StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
        }
    }
}
