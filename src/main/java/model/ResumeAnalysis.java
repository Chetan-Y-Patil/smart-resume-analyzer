package model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * ResumeAnalysis model class representing a resume analysis record
 */
public class ResumeAnalysis {
    private int id;
    private int userId;
    private String resumeName;
    private String extractedSkills;
    private int matchPercentage;
    private LocalDateTime analyzedAt;
    private Map<String, Integer> domainMatches;
    private String resumeStrength;
    private String recommendedCareer;
    
    // Default constructor
    public ResumeAnalysis() {
    }
    
    // Constructor without id and analyzedAt
    public ResumeAnalysis(int userId, String resumeName, String extractedSkills, int matchPercentage) {
        this.userId = userId;
        this.resumeName = resumeName;
        this.extractedSkills = extractedSkills;
        this.matchPercentage = matchPercentage;
        this.domainMatches = new HashMap<>();
    }
    
    // Constructor with all fields
    public ResumeAnalysis(int id, int userId, String resumeName, String extractedSkills, int matchPercentage, LocalDateTime analyzedAt) {
        this.id = id;
        this.userId = userId;
        this.resumeName = resumeName;
        this.extractedSkills = extractedSkills;
        this.matchPercentage = matchPercentage;
        this.analyzedAt = analyzedAt;
        this.domainMatches = new HashMap<>();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getResumeName() {
        return resumeName;
    }
    
    public void setResumeName(String resumeName) {
        this.resumeName = resumeName;
    }
    
    public String getExtractedSkills() {
        return extractedSkills;
    }
    
    public void setExtractedSkills(String extractedSkills) {
        this.extractedSkills = extractedSkills;
    }
    
    public int getMatchPercentage() {
        return matchPercentage;
    }
    
    public void setMatchPercentage(int matchPercentage) {
        this.matchPercentage = matchPercentage;
    }
    
    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }
    
    // For JSON serialization
    public String getAnalyzedAtString() {
        return analyzedAt != null ? analyzedAt.toString() : null;
    }
    
    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
    
    public Map<String, Integer> getDomainMatches() {
        return domainMatches;
    }
    
    public void setDomainMatches(Map<String, Integer> domainMatches) {
        this.domainMatches = domainMatches;
    }
    
    public String getResumeStrength() {
        return resumeStrength;
    }
    
    public void setResumeStrength(String resumeStrength) {
        this.resumeStrength = resumeStrength;
    }
    
    public String getRecommendedCareer() {
        return recommendedCareer;
    }
    
    public void setRecommendedCareer(String recommendedCareer) {
        this.recommendedCareer = recommendedCareer;
    }
    
    @Override
    public String toString() {
        return "ResumeAnalysis{" +
                "id=" + id +
                ", userId=" + userId +
                ", resumeName='" + resumeName + '\'' +
                ", matchPercentage=" + matchPercentage +
                ", analyzedAt=" + analyzedAt +
                '}';
    }
}