import service.ResumeService;
import java.io.File;
import java.util.Map;

public class TestTFIDF {
    public static void main(String[] args) {
        try {
            System.out.println("Testing TF-IDF calculation...");
            
            ResumeService service = new ResumeService();
            
            // Test with our sample resume text
            String sampleText = "John Doe\nSoftware Engineer\n\nSkills:\n- Java\n- Python\n- JavaScript\n- HTML/CSS\n- SQL\n- React\n- Node.js\n- Git\n- Docker\n- AWS\n- Communication\n- Team Leadership\n- Problem Solving\n\nExperience:\nSenior Software Developer with 5+ years of experience\nWorking with Java and React technologies\nStrong background in web development and database design\n\nEducation:\nB.S. Computer Science\nUniversity of Technology";
            
            System.out.println("Sample text length: " + sampleText.length());
            
            // Test preprocessing
            String processedText = service.preprocessTextForTesting(sampleText);
            System.out.println("Processed text: " + processedText.substring(0, Math.min(100, processedText.length())) + "...");
            
            // Test skill extraction
            Map<String, Integer> skillCounts = service.extractSkillsWithFrequencyForTesting(processedText);
            System.out.println("Extracted skills with counts: " + skillCounts);
            
            // Test TF-IDF calculation
            Map<String, Double> weightedSkills = service.calculateTFIDFScoresForTesting(skillCounts);
            System.out.println("Weighted skills: " + weightedSkills);
            
            System.out.println("Test completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error during test:");
            e.printStackTrace();
        }
    }
}