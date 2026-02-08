package service;

import dao.UserDAO;
import model.User;
import java.util.regex.Pattern;

/**
 * Service class for user-related operations
 * Contains business logic for user management
 */
public class UserService {
    private UserDAO userDAO;
    
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    /**
     * Register a new user
     * @param name User's name
     * @param email User's email
     * @param password User's password
     * @return User object if successful, null otherwise
     */
    public User registerUser(String name, String email, String password) {
        // Validate input
        if (!validateInput(name, email, password)) {
            return null;
        }
        
        // Check if email already exists
        if (userDAO.emailExists(email)) {
            System.err.println("Email already exists: " + email);
            return null;
        }
        
        // Hash password
        String hashedPassword = hashPassword(password);
        
        // Create user object
        User user = new User(name, email, hashedPassword);
        
        // Save to database
        if (userDAO.saveUser(user)) {
            // Retrieve the saved user to get the ID
            return userDAO.findByEmail(email);
        }
        
        return null;
    }
    
    /**
     * Authenticate user login
     * @param email User's email
     * @param password User's password
     * @return User object if authentication successful, null otherwise
     */
    public User loginUser(String email, String password) {
        // Find user by email
        User user = userDAO.findByEmail(email);
        
        if (user != null) {
            // Verify password
            if (verifyPassword(password, user.getPassword())) {
                return user;
            }
        }
        
        return null;
    }
    
    /**
     * Get user by ID
     * @param userId User's ID
     * @return User object if found, null otherwise
     */
    public User getUserById(int userId) {
        return userDAO.findById(userId);
    }
    
    /**
     * Update user profile
     * @param user User object with updated information
     * @return true if successful, false otherwise
     */
    public boolean updateUser(User user) {
        // Validate input
        if (user.getName() == null || user.getName().trim().isEmpty() ||
            user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return false;
        }
        
        return userDAO.updateUser(user);
    }
    
    /**
     * Delete user account
     * @param userId User's ID
     * @return true if successful, false otherwise
     */
    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }
    
    /**
     * Validate user input
     * @param name User's name
     * @param email User's email
     * @param password User's password
     * @return true if valid, false otherwise
     */
    private boolean validateInput(String name, String email, String password) {
        // Validate name
        if (name == null || name.trim().isEmpty() || name.trim().length() < 2) {
            System.err.println("Invalid name: " + name);
            return false;
        }
        
        // Validate email
        if (email == null || email.trim().isEmpty() || !isValidEmail(email)) {
            System.err.println("Invalid email: " + email);
            return false;
        }
        
        // Validate password
        if (password == null || password.length() < 6) {
            System.err.println("Password too short: " + password);
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate email format
     * @param email Email to validate
     * @return true if valid email format, false otherwise
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    /**
     * Hash password (simple implementation - in production use BCrypt)
     * @param password Plain text password
     * @return Hashed password
     */
    private String hashPassword(String password) {
        // Simple hashing - in production use proper library like BCrypt
        return "HASH_" + password + "_HASH";
    }
    
    /**
     * Verify password
     * @param password Plain text password
     * @param hashedPassword Hashed password from database
     * @return true if password matches, false otherwise
     */
    private boolean verifyPassword(String password, String hashedPassword) {
        return hashedPassword.equals(hashPassword(password));
    }
}