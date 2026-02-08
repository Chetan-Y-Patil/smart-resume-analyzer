package test;

import service.ResumeService;
import model.ResumeAnalysis;
import java.io.File;
import java.io.IOException;

/**
 * Simple test class to verify resume analysis functionality
 */
public class ResumeAnalysisTest {
    public static void main(String[] args) {
        try {
            // Create test file
            File testFile = new File("sample_resume.txt");
            if (!testFile.exists()) {
                System.out.println("Test file not found!");
                return;
            }
            
            System.out.println("Test file exists: " + testFile.getAbsolutePath());
            System.out.println("File size: " + testFile.length() + " bytes");
            
            // Test resume service
            ResumeService service = new ResumeService();
            System.out.println("ResumeService created successfully");
            
            // Test analysis
            ResumeAnalysis analysis = service.analyzeResume(1, testFile, "sample_resume.txt");
            
            if (analysis != null) {
                System.out.println("Analysis successful!");
                System.out.println("Resume Name: " + analysis.getResumeName());
                System.out.println("Extracted Skills: " + analysis.getExtractedSkills());
                System.out.println("Match Percentage: " + analysis.getMatchPercentage() + "%");
                System.out.println("Analysis ID: " + analysis.getId());
            } else {
                System.out.println("Analysis failed!");
            }
            
        } catch (Exception e) {
            System.err.println("Test failed with exception:");
            e.printStackTrace();
        }
    }
}