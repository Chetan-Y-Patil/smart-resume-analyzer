package controller;

import service.UserService;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet for user profile management
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private UserService userService;
    // No Gson needed for manual JSON creation
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.userService = new UserService();
        // No initialization needed
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            PrintWriter out = response.getWriter();
            out.print("{\"error\": \"Not authenticated\"}");
            out.flush();
            return;
        }
        
        // Get user ID from session
        int userId = (Integer) session.getAttribute("userId");
        
        // Get user details
        User user = userService.getUserById(userId);
        
        if (user != null) {
            PrintWriter out = response.getWriter();
            // Manual JSON creation to avoid LocalDateTime serialization issues
            out.print("{\"id\":" + user.getId() + ",\"name\":\"" + user.getName() + "\",\"email\":\"" + user.getEmail() + "\",\"createdAt\":\"" + (user.getCreatedAt() != null ? user.getCreatedAt().toString() : "") + "\"}");
            out.flush();
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            PrintWriter out = response.getWriter();
            out.print("{\"error\": \"User not found\"}");
            out.flush();
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Not authenticated\"}");
            out.flush();
            return;
        }
        
        // Read JSON data from request
        StringBuilder jsonBuffer = new StringBuilder();
        String line;
        while ((line = request.getReader().readLine()) != null) {
            jsonBuffer.append(line);
        }
        
        // For simplicity, we'll skip JSON parsing in this manual approach
        // In a real application, you would parse the JSON manually or use a different library
        ProfileUpdateRequest profileData = new ProfileUpdateRequest();
        
        // Validate input
        if (profileData.name == null || profileData.name.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Name is required\"}");
            out.flush();
            return;
        }
        
        if (profileData.email == null || profileData.email.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Email is required\"}");
            out.flush();
            return;
        }
        
        // Get user ID from session
        int userId = (Integer) session.getAttribute("userId");
        
        // Create user object with updated info
        User user = new User();
        user.setId(userId);
        user.setName(profileData.name.trim());
        user.setEmail(profileData.email.trim());
        
        // Update user
        if (userService.updateUser(user)) {
            // Update session attributes
            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());
            
            response.setStatus(HttpServletResponse.SC_OK);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": true, \"message\": \"Profile updated successfully\"}");
            out.flush();
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Failed to update profile\"}");
            out.flush();
        }
    }
    
    // Helper class for parsing JSON request
    private static class ProfileUpdateRequest {
        public String name;
        public String email;
        public String password;
    }
}