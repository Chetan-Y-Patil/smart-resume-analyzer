import service.ResumeService;

public class TestResumeService {
    public static void main(String[] args) {
        try {
            System.out.println("Testing ResumeService initialization...");
            
            ResumeService service = new ResumeService();
            
            System.out.println("ResumeService created successfully!");
            System.out.println("Skill keywords size: " + service.getSkillKeywords().size());
            System.out.println("Domain skills initialized: " + (service.getDomainNames() != null));
            
            System.out.println("Test completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error during test:");
            e.printStackTrace();
        }
    }
}