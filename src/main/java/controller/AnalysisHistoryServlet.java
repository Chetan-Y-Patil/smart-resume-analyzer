package controller;

import service.ResumeService;
import model.ResumeAnalysis;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

/**
 * Servlet for analysis history management
 */
@WebServlet("/history")
public class AnalysisHistoryServlet extends HttpServlet {
    private ResumeService resumeService;
    // No Gson needed for manual JSON creation
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.resumeService = new ResumeService();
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
        
        // Get user analyses
        List<ResumeAnalysis> analyses = resumeService.getUserAnalyses(userId);
        
        PrintWriter out = response.getWriter();
        // Manual JSON creation to avoid LocalDateTime serialization issues
        out.print("[");
        for (int i = 0; i < analyses.size(); i++) {
            ResumeAnalysis analysis = analyses.get(i);
            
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
            
            if (i < analyses.size() - 1) {
                out.print(",");
            }
        }
        out.print("]");
        out.flush();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // POST is not used for history, but we'll return an error for completeness
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        PrintWriter out = response.getWriter();
        out.print("{\"error\": \"Method not allowed\"}");
        out.flush();
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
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
        
        // Extract analysis ID from the URL path
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Analysis ID not provided\"}");
            out.flush();
            return;
        }
        
        try {
            int analysisId = Integer.parseInt(pathInfo.substring(1)); // Remove leading '/'
            
            // Verify user owns this analysis (security check)
            int userId = (Integer) session.getAttribute("userId");
            ResumeAnalysis analysis = resumeService.getAnalysisById(analysisId);
            
            if (analysis == null || analysis.getUserId() != userId) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                PrintWriter out = response.getWriter();
                out.print("{\"success\": false, \"message\": \"Access denied\"}");
                out.flush();
                return;
            }
            
            // Delete the analysis
            boolean deleted = resumeService.deleteAnalysis(analysisId);
            
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_OK);
                PrintWriter out = response.getWriter();
                out.print("{\"success\": true, \"message\": \"Analysis deleted successfully\"}");
                out.flush();
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                PrintWriter out = response.getWriter();
                out.print("{\"success\": false, \"message\": \"Failed to delete analysis\"}");
                out.flush();
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Invalid analysis ID\"}");
            out.flush();
        }
    }
}