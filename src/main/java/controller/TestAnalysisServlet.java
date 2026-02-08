package controller;

import service.ResumeService;
import model.ResumeAnalysis;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Test servlet for resume analysis
 */
@WebServlet("/test-analysis")
public class TestAnalysisServlet extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // Handle file upload
            Part filePart = request.getPart("resumeFile");
            if (filePart == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                PrintWriter out = response.getWriter();
                out.print("{\"error\": \"No file uploaded\"}");
                out.flush();
                return;
            }
            
            // Create temporary file
            String fileName = getFileName(filePart);
            File tempFile = File.createTempFile("resume_", "_" + fileName);
            filePart.write(tempFile.getAbsolutePath());
            
            // Analyze the resume
            ResumeService resumeService = new ResumeService();
            ResumeAnalysis analysis = resumeService.analyzeResume(1, tempFile, fileName);
            
            if (analysis != null) {
                response.setStatus(HttpServletResponse.SC_OK);
                PrintWriter out = response.getWriter();
                
                StringBuilder json = new StringBuilder();
                json.append("{\"id\":").append(analysis.getId())
                    .append(",\"userId\":").append(analysis.getUserId())
                    .append(",\"resumeName\":\"").append(analysis.getResumeName()).append("\"")
                    .append(",\"extractedSkills\":\"").append(analysis.getExtractedSkills()).append("\"")
                    .append(",\"matchPercentage\":").append(analysis.getMatchPercentage())
                    .append(",\"analyzedAt\":\"").append(analysis.getAnalyzedAt() != null ? analysis.getAnalyzedAt().toString() : "").append("\"");
                
                // Add domain matches
                if (analysis.getDomainMatches() != null && !analysis.getDomainMatches().isEmpty()) {
                    json.append(",\"domainMatches\":{");
                    boolean first = true;
                    for (Map.Entry<String, Integer> entry : analysis.getDomainMatches().entrySet()) {
                        if (!first) json.append(",");
                        json.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
                        first = false;
                    }
                    json.append("}");
                }
                
                // Add AI-enhanced features
                if (analysis.getResumeStrength() != null) {
                    json.append(",\"resumeStrength\":\"").append(analysis.getResumeStrength()).append("\"");
                }
                if (analysis.getRecommendedCareer() != null) {
                    json.append(",\"recommendedCareer\":\"").append(analysis.getRecommendedCareer()).append("\"");
                }
                
                json.append("}");
                out.print(json.toString());
                out.flush();
                
                // Delete temporary file
                tempFile.delete();
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                PrintWriter out = response.getWriter();
                out.print("{\"error\": \"Failed to analyze resume\"}");
                out.flush();
                
                // Delete temporary file
                tempFile.delete();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            PrintWriter out = response.getWriter();
            out.print("{\"error\": \"Exception occurred: " + e.getMessage() + "\"}");
            out.flush();
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        // For testing purposes, use a default user ID
        int userId = 1;
        
        try {
            // Create a test resume file
            File testFile = new File("sample_resume.txt");
            if (!testFile.exists()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                PrintWriter out = response.getWriter();
                out.print("{\"error\": \"Test file not found\"}");
                out.flush();
                return;
            }
            
            // Analyze the resume
            ResumeService resumeService = new ResumeService();
            ResumeAnalysis analysis = resumeService.analyzeResume(userId, testFile, "sample_resume.txt");
            
            if (analysis != null) {
                response.setStatus(HttpServletResponse.SC_OK);
                PrintWriter out = response.getWriter();
                
                StringBuilder json = new StringBuilder();
                json.append("{\"id\":").append(analysis.getId())
                    .append(",\"userId\":").append(analysis.getUserId())
                    .append(",\"resumeName\":\"").append(analysis.getResumeName()).append("\"")
                    .append(",\"extractedSkills\":\"").append(analysis.getExtractedSkills()).append("\"")
                    .append(",\"matchPercentage\":").append(analysis.getMatchPercentage())
                    .append(",\"analyzedAt\":\"").append(analysis.getAnalyzedAt() != null ? analysis.getAnalyzedAt().toString() : "").append("\"");
                
                // Add domain matches
                if (analysis.getDomainMatches() != null && !analysis.getDomainMatches().isEmpty()) {
                    json.append(",\"domainMatches\":{");
                    boolean first = true;
                    for (Map.Entry<String, Integer> entry : analysis.getDomainMatches().entrySet()) {
                        if (!first) json.append(",");
                        json.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
                        first = false;
                    }
                    json.append("}");
                }
                
                // Add AI-enhanced features
                if (analysis.getResumeStrength() != null) {
                    json.append(",\"resumeStrength\":\"").append(analysis.getResumeStrength()).append("\"");
                }
                if (analysis.getRecommendedCareer() != null) {
                    json.append(",\"recommendedCareer\":\"").append(analysis.getRecommendedCareer()).append("\"");
                }
                
                json.append("}");
                out.print(json.toString());
                out.flush();
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                PrintWriter out = response.getWriter();
                out.print("{\"error\": \"Failed to analyze resume\"}");
                out.flush();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            PrintWriter out = response.getWriter();
            out.print("{\"error\": \"Exception occurred: " + e.getMessage() + "\"}");
            out.flush();
        }
    }
    
    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition != null) {
            for (String content : contentDisposition.split(";")) {
                if (content.trim().startsWith("filename")) {
                    return content.substring(content.indexOf('=') + 1).trim().replace("\"", "");
                }
            }
        }
        return "resume.txt";
    }
}