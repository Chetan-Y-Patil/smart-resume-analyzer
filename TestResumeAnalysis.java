import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestResumeAnalysis {
    public static void main(String[] args) {
        try {
            // Read the test resume file
            String content = new String(Files.readAllBytes(Paths.get("test_resume.txt")));
            System.out.println("Test resume content:");
            System.out.println(content);
            System.out.println("\nLength: " + content.length());
            
            // Check if it contains expected skills
            String[] expectedSkills = {"Java", "Python", "JavaScript", "HTML", "CSS", "SQL", "React", "Node.js"};
            System.out.println("\nChecking for expected skills:");
            for (String skill : expectedSkills) {
                if (content.contains(skill)) {
                    System.out.println("✓ Found: " + skill);
                } else {
                    System.out.println("✗ Missing: " + skill);
                }
            }
            
        } catch (IOException e) {
            System.err.println("Error reading test file: " + e.getMessage());
        }
    }
}