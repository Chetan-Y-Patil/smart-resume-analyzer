package dao;

import model.ResumeAnalysis;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for ResumeAnalysis operations
 * Handles all database interactions for ResumeAnalysis entity
 */
public class ResumeDAO {
    
    /**
     * Save a new resume analysis to the database
     * @param analysis ResumeAnalysis object to save
     * @return true if successful, false otherwise
     */
    public boolean saveAnalysis(ResumeAnalysis analysis) {
        String query = "INSERT INTO resume_analysis (user_id, resume_name, extracted_skills, match_percentage, resume_strength, recommended_career) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, analysis.getUserId());
            stmt.setString(2, analysis.getResumeName());
            stmt.setString(3, analysis.getExtractedSkills());
            stmt.setInt(4, analysis.getMatchPercentage());
            stmt.setString(5, analysis.getResumeStrength());
            stmt.setString(6, analysis.getRecommendedCareer());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated ID
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    analysis.setId(rs.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving resume analysis: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get all analyses for a specific user
     * @param userId User's ID
     * @return List of ResumeAnalysis objects
     */
    public List<ResumeAnalysis> getAnalysesByUserId(int userId) {
        List<ResumeAnalysis> analyses = new ArrayList<>();
        String query = "SELECT * FROM resume_analysis WHERE user_id = ? ORDER BY analyzed_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ResumeAnalysis analysis = new ResumeAnalysis();
                analysis.setId(rs.getInt("id"));
                analysis.setUserId(rs.getInt("user_id"));
                analysis.setResumeName(rs.getString("resume_name"));
                analysis.setExtractedSkills(rs.getString("extracted_skills"));
                analysis.setMatchPercentage(rs.getInt("match_percentage"));
                analysis.setResumeStrength(rs.getString("resume_strength"));
                analysis.setRecommendedCareer(rs.getString("recommended_career"));
                analysis.setAnalyzedAt(rs.getTimestamp("analyzed_at").toLocalDateTime());
                analyses.add(analysis);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting analyses by user ID: " + e.getMessage());
        }
        
        return analyses;
    }
    
    /**
     * Get analysis by ID
     * @param id Analysis ID
     * @return ResumeAnalysis object if found, null otherwise
     */
    public ResumeAnalysis getAnalysisById(int id) {
        String query = "SELECT * FROM resume_analysis WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                ResumeAnalysis analysis = new ResumeAnalysis();
                analysis.setId(rs.getInt("id"));
                analysis.setUserId(rs.getInt("user_id"));
                analysis.setResumeName(rs.getString("resume_name"));
                analysis.setExtractedSkills(rs.getString("extracted_skills"));
                analysis.setMatchPercentage(rs.getInt("match_percentage"));
                analysis.setResumeStrength(rs.getString("resume_strength"));
                analysis.setRecommendedCareer(rs.getString("recommended_career"));
                analysis.setAnalyzedAt(rs.getTimestamp("analyzed_at").toLocalDateTime());
                return analysis;
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting analysis by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Delete analysis by ID
     * @param id Analysis ID
     * @return true if successful, false otherwise
     */
    public boolean deleteAnalysis(int id) {
        String query = "DELETE FROM resume_analysis WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting analysis: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get analysis count for a user
     * @param userId User's ID
     * @return Number of analyses
     */
    public int getAnalysisCountByUserId(int userId) {
        String query = "SELECT COUNT(*) FROM resume_analysis WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting analysis count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Get average match percentage for a user
     * @param userId User's ID
     * @return Average match percentage
     */
    public double getAverageMatchPercentage(int userId) {
        String query = "SELECT AVG(match_percentage) FROM resume_analysis WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting average match percentage: " + e.getMessage());
        }
        
        return 0.0;
    }
}