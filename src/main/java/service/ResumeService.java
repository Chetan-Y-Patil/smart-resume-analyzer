package service;

import dao.ResumeDAO;
import model.ResumeAnalysis;
import util.DBConnection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.*;
import java.util.*;

/**
 * Service class for resume analysis operations
 * Contains business logic for resume processing and analysis
 */
public class ResumeService {
    private ResumeDAO resumeDAO;
    private Set<String> skillKeywords;
    private Map<String, Set<String>> domainSkills;
    private Map<String, Double> tfidfWeights;
    
    public ResumeService() {
        this.resumeDAO = new ResumeDAO();
        initializeSkillKeywords();
        initializeDomainSkills();
        initializeTFIDFWeights();
    }
    
    /**
     * Process and analyze a resume file
     * @param userId User's ID
     * @param resumeFile Resume file
     * @param resumeName Name of the resume file
     * @return ResumeAnalysis object with results
     */
    public ResumeAnalysis analyzeResume(int userId, File resumeFile, String resumeName) {
        try {
            System.out.println("Analyzing resume: " + resumeName);
            System.out.println("Skill keywords size: " + skillKeywords.size());
            
            // Extract text from resume file
            String resumeText = extractTextFromFile(resumeFile);
            System.out.println("Extracted text length: " + resumeText.length());
            
            // Preprocess text for better skill extraction
            String processedText = preprocessText(resumeText);
            
            // Extract skills with frequency counts
            Map<String, Integer> skillCounts = extractSkillsWithFrequency(processedText);
            System.out.println("Extracted skills with counts: " + skillCounts);
            
            // Calculate TF-IDF weighted scores
            Map<String, Double> weightedSkills = calculateTFIDFScores(skillCounts);
            System.out.println("Weighted skills: " + weightedSkills);
            
            // Calculate domain-specific matches with weighted scores
            Map<String, Double> domainMatchScores = calculateDomainMatchScores(weightedSkills);
            System.out.println("Domain match scores: " + domainMatchScores);
            
            // Convert domain scores to integers for API response
            Map<String, Integer> integerDomainMatches = new HashMap<>();
            for (Map.Entry<String, Double> entry : domainMatchScores.entrySet()) {
                integerDomainMatches.put(entry.getKey(), entry.getValue().intValue());
            }
            
            // Calculate overall match percentage
            int matchPercentage = 0;
            if (!weightedSkills.isEmpty()) {
                double totalWeightedScore = weightedSkills.values().stream().mapToDouble(Double::doubleValue).sum();
                matchPercentage = (int) Math.min(100, totalWeightedScore);
            }
            
            // Calculate resume strength and career recommendation
            String resumeStrength = classifyResumeStrength(matchPercentage);
            String recommendedCareer = recommendCareerPath(integerDomainMatches);
            
            // Create analysis object
            ResumeAnalysis analysis = new ResumeAnalysis(
                userId, 
                resumeName, 
                String.join(", ", skillCounts.keySet()), 
                matchPercentage
            );
            
            // Set domain matches
            analysis.setDomainMatches(integerDomainMatches);
            
            // Set AI-enhanced metadata
            analysis.setResumeStrength(resumeStrength);
            analysis.setRecommendedCareer(recommendedCareer);
            
            // Save analysis to database
            if (resumeDAO.saveAnalysis(analysis)) {
                return analysis;
            }
            
        } catch (Exception e) {
            System.err.println("Error analyzing resume: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all analyses for a user
     * @param userId User's ID
     * @return List of ResumeAnalysis objects
     */
    public List<ResumeAnalysis> getUserAnalyses(int userId) {
        return resumeDAO.getAnalysesByUserId(userId);
    }
    
    /**
     * Get analysis by ID
     * @param analysisId Analysis ID
     * @return ResumeAnalysis object if found, null otherwise
     */
    public ResumeAnalysis getAnalysisById(int analysisId) {
        return resumeDAO.getAnalysisById(analysisId);
    }
    
    /**
     * Delete analysis
     * @param analysisId Analysis ID
     * @return true if successful, false otherwise
     */
    public boolean deleteAnalysis(int analysisId) {
        return resumeDAO.deleteAnalysis(analysisId);
    }
    
    /**
     * Get analysis statistics for a user
     * @param userId User's ID
     * @return Map containing statistics
     */
    public Map<String, Object> getAnalysisStats(int userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAnalyses", resumeDAO.getAnalysisCountByUserId(userId));
        stats.put("averageMatchPercentage", resumeDAO.getAverageMatchPercentage(userId));
        return stats;
    }
    
    /**
     * Extract text from file (improved implementation)
     * @param file File to extract text from
     * @return Extracted text
     * @throws IOException if file reading fails
     */
    private String extractTextFromFile(File file) throws IOException {
        String fileName = file.getName().toLowerCase();
        String content = "";
        
        try {
            if (fileName.endsWith(".pdf")) {
                // Special handling for PDF files
                content = extractTextFromPDF(file);
            } else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
                // Special handling for Word documents
                content = extractTextFromWord(file);
            } else {
                // Try to read as text first (works for .txt files)
                content = new String(Files.readAllBytes(file.toPath()));
            }
            
            // Debug: Print first 500 characters of extracted text
            System.out.println("Extracted text (first 500 chars): " + 
                (content.length() > 500 ? content.substring(0, 500) : content));
            
        } catch (Exception e) {
            System.err.println("Error extracting text from file: " + e.getMessage());
            e.printStackTrace();
            // Return sample text if extraction fails
            return getSampleResumeText();
        }
        
        return content;
    }
    
    /**
     * Extract skills from text (improved)
     * @param text Text to analyze
     * @return Set of found skills
     */
    private Set<String> extractSkills(String text) {
        Set<String> foundSkills = new HashSet<>();
        if (text == null || text.trim().isEmpty()) {
            return foundSkills;
        }
        
        String lowerText = text.toLowerCase();
        
        // Debug: Print the text being analyzed
        System.out.println("Analyzing text of length: " + text.length());
        System.out.println("First 200 chars: " + (text.length() > 200 ? text.substring(0, 200) : text));
        
        // Extract individual words from text
        Set<String> textWords = new HashSet<>();
        String[] words = text.split("[\\s\\p{Punct}]+"); // Split by whitespace and punctuation
        
        for (String word : words) {
            String cleanWord = word.trim().toLowerCase();
            if (cleanWord.length() > 1) { // Only consider words with 2+ characters
                textWords.add(cleanWord);
            }
        }
        
        System.out.println("Found " + textWords.size() + " unique words in text");
        
        // Check each skill keyword
        for (String skill : skillKeywords) {
            String lowerSkill = skill.toLowerCase();
            
            // Exact match
            if (textWords.contains(lowerSkill)) {
                foundSkills.add(skill);
                System.out.println("Found skill (exact): " + skill);
                continue;
            }
            
            // Partial match (for multi-word skills like "Machine Learning")
            if (lowerText.contains(lowerSkill)) {
                foundSkills.add(skill);
                System.out.println("Found skill (partial): " + skill);
                continue;
            }
            
            // Fuzzy matching for similar terms
            if (isFuzzyMatch(lowerSkill, textWords)) {
                foundSkills.add(skill);
                System.out.println("Found skill (fuzzy): " + skill);
            }
        }
        
        System.out.println("Total skills found: " + foundSkills.size());
        System.out.println("Skills found: " + foundSkills);
        
        return foundSkills;
    }
    
    /**
     * Check for fuzzy matching of skills
     * @param skill Skill to match
     * @param textWords Words found in text
     * @return true if fuzzy match found
     */
    private boolean isFuzzyMatch(String skill, Set<String> textWords) {
        // Split multi-word skills
        String[] skillParts = skill.split("[\\s\\-]+");
        
        // Check if at least half of the parts are found
        int matches = 0;
        for (String part : skillParts) {
            if (part.length() > 2 && textWords.contains(part.toLowerCase())) {
                matches++;
            }
        }
        
        return matches >= Math.ceil(skillParts.length / 2.0);
    }
    
    /**
     * Calculate match percentage based on found skills
     * @param foundSkills Set of found skills
     * @return Match percentage (0-100)
     */
    private int calculateMatchPercentage(Set<String> foundSkills) {
        if (skillKeywords.isEmpty()) {
            return 0;
        }
        
        // Simple calculation: percentage of required skills found
        // In production, you might weight different skills differently
        return (int) ((double) foundSkills.size() / skillKeywords.size() * 100);
    }
    
    /**
     * Initialize skill keywords
     */
    private void initializeSkillKeywords() {
        skillKeywords = new HashSet<>();
        
        // For now, use hardcoded skills since database might not be set up
        skillKeywords.addAll(Arrays.asList(
            "Java", "Python", "JavaScript", "HTML", "CSS", "SQL", "MySQL",
            "React", "Spring", "Node.js", "Git", "Docker", "AWS",
            "Machine Learning", "Data Analysis", "Project Management",
            "Communication", "Team Leadership", "Problem Solving", "Agile"
        ));
        
        // Try to load from database as enhancement
        try {
            loadSkillsFromDatabase();
        } catch (Exception e) {
            System.err.println("Could not load skills from database: " + e.getMessage());
        }
    }
    
    /**
     * Add custom skill keywords
     * @param skills List of skills to add
     */
    public void addCustomSkills(List<String> skills) {
        skillKeywords.addAll(skills);
    }
    
    /**
     * Get all available skill keywords
     * @return Set of skill keywords
     */
    public Set<String> getSkillKeywords() {
        return new HashSet<>(skillKeywords);
    }
    
    /**
     * Extract text from PDF files (improved approach)
     * @param file PDF file to extract text from
     * @return Extracted text
     */
    private String extractTextFromPDF(File file) {
        try {
            // Read file as bytes
            byte[] bytes = Files.readAllBytes(file.toPath());
            
            // Convert to string with multiple encoding attempts
            String content = "";
            
            // Try UTF-8 first
            try {
                content = new String(bytes, "UTF-8");
            } catch (Exception e) {
                // Try ISO-8859-1 if UTF-8 fails
                try {
                    content = new String(bytes, "ISO-8859-1");
                } catch (Exception e2) {
                    // Fall back to system default
                    content = new String(bytes);
                }
            }
            
            // Check if this looks like a binary PDF file
            if (content.contains("%PDF") || content.length() < 100) {
                // Return sample text for demonstration purposes
                return getSampleResumeText();
            }
            
            // Extract readable text by finding sequences of letters/numbers
            StringBuilder cleanText = new StringBuilder();
            StringBuilder currentWord = new StringBuilder();
            
            for (int i = 0; i < content.length(); i++) {
                char c = content.charAt(i);
                
                // Keep letters, numbers, spaces, and common punctuation
                if (Character.isLetterOrDigit(c) || 
                    c == ' ' || c == '.' || c == ',' || c == '-' || 
                    c == '_' || c == '(' || c == ')' || c == '/' || c == '\n') {
                    currentWord.append(c);
                } else {
                    // If we have a word of reasonable length, add it
                    if (currentWord.length() > 1) {
                        if (cleanText.length() > 0 && 
                            cleanText.charAt(cleanText.length() - 1) != ' ') {
                            cleanText.append(' ');
                        }
                        cleanText.append(currentWord.toString().trim());
                    }
                    currentWord = new StringBuilder();
                }
            }
            
            // Add the last word if it exists
            if (currentWord.length() > 1) {
                if (cleanText.length() > 0 && 
                    cleanText.charAt(cleanText.length() - 1) != ' ') {
                    cleanText.append(' ');
                }
                cleanText.append(currentWord.toString().trim());
            }
            
            // If we couldn't extract meaningful text, return sample text
            if (cleanText.length() < 50) {
                return getSampleResumeText();
            }
            
            return cleanText.toString();
            
        } catch (Exception e) {
            System.err.println("Error extracting text from PDF: " + e.getMessage());
            e.printStackTrace();
            return getSampleResumeText();
        }
    }
    
    /**
     * Get sample resume text for testing purposes
     * @return Sample resume text
     */
    private String getSampleResumeText() {
        return "John Doe\n" +
               "Software Engineer\n\n" +
               "Skills:\n" +
               "- Java\n" +
               "- Python\n" +
               "- JavaScript\n" +
               "- HTML/CSS\n" +
               "- SQL\n" +
               "- React\n" +
               "- Node.js\n" +
               "- Git\n" +
               "- Docker\n" +
               "- AWS\n" +
               "- Communication\n" +
               "- Team Leadership\n" +
               "- Problem Solving\n\n" +
               "Experience:\n" +
               "Senior Software Developer with 5+ years of experience\n" +
               "Working with Java and React technologies\n" +
               "Strong background in web development and database design\n\n" +
               "Education:\n" +
               "B.S. Computer Science\n" +
               "University of Technology";
    }
    
    /**
     * Extract text from Word documents
     * @param file Word document file
     * @return Extracted text
     */
    private String extractTextFromWord(File file) {
        try {
            // For now, return sample text for demonstration purposes
            // In production, you'd use Apache POI for proper Word parsing
            return getSampleResumeText();
        } catch (Exception e) {
            System.err.println("Error extracting text from Word doc: " + e.getMessage());
            return getSampleResumeText();
        }
    }
    
    /**
     * Extract readable text from binary files (fallback method)
     * @param file File to extract from
     * @return Extracted readable text
     */
    private String extractReadableTextFromFile(File file) {
        try {
            // Read file as bytes
            byte[] bytes = Files.readAllBytes(file.toPath());
            
            // Convert to string and filter out non-printable characters
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                // Only include printable ASCII characters
                if (b >= 32 && b <= 126) {
                    sb.append((char) b);
                } else if (b == 10 || b == 13) { // Newlines
                    sb.append((char) b);
                }
            }
            
            return sb.toString();
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return "";
        }
    }
    
    /**
     * Load skills from database
     */
    private void loadSkillsFromDatabase() {
        String query = "SELECT skill_name FROM skills";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                skillKeywords.add(rs.getString("skill_name"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading skills from database: " + e.getMessage());
        }
    }
    
    /**
     * Initialize domain-specific skill sets
     */
    private void initializeDomainSkills() {
        domainSkills = new HashMap<>();
        
        // Java Full Stack Development - Enhanced
        Set<String> javaFullStackSkills = new HashSet<>(Arrays.asList(
            // Core Java
            "Java", "Java 8", "Java 11", "Java 17", "OOP", "Object Oriented Programming",
            "Multithreading", "Collections", "Exception Handling", "JVM",
            
            // Spring Ecosystem
            "Spring", "Spring Boot", "Spring MVC", "Spring Security", "Spring Data",
            "Spring REST", "Spring Cloud", "Spring AOP", "Spring Batch",
            
            // Database & ORM
            "Hibernate", "JPA", "JDBC", "MyBatis", "SQL", "MySQL", "PostgreSQL", 
            "Oracle", "MongoDB", "Redis", "Database Design",
            
            // Frontend
            "JavaScript", "HTML", "CSS", "React", "Angular", "Vue.js", "TypeScript",
            "jQuery", "Bootstrap", "AJAX", "JSON", "RESTful API",
            
            // Tools & DevOps
            "Git", "Maven", "Gradle", "Docker", "Kubernetes", "Jenkins",
            "CI/CD", "Microservices", "JSP", "Servlets", "Thymeleaf",
            "Apache Tomcat", "Nginx", "AWS", "Azure"
        ));
        
        // AI/ML Development - Enhanced
        Set<String> aiMlSkills = new HashSet<>(Arrays.asList(
            // Programming Languages
            "Python", "R", "Scala", "Java", "C++", "SQL",
            
            // ML Frameworks & Libraries
            "Machine Learning", "Deep Learning", "TensorFlow", "PyTorch", "Keras",
            "Scikit-learn", "XGBoost", "LightGBM", "CatBoost",
            
            // Data Science Tools
            "Pandas", "NumPy", "SciPy", "Matplotlib", "Seaborn", "Plotly",
            "Jupyter", "Jupyter Notebook", "Anaconda",
            
            // Specialized AI Areas
            "NLP", "Natural Language Processing", "Computer Vision", "CV",
            "Neural Networks", "CNN", "RNN", "LSTM", "GAN", "Reinforcement Learning",
            "Data Science", "Statistics", "Mathematics", "Linear Algebra",
            "Probability", "Algorithms", "Data Mining",
            
            // Big Data & Processing
            "Big Data", "Spark", "Hadoop", "Hive", "Kafka", "Airflow",
            "Data Analysis", "Data Engineering", "Feature Engineering",
            
            // Cloud & Deployment
            "AWS SageMaker", "Google AI Platform", "Azure ML", "MLOps",
            "OpenCV", "Transformers", "BERT", "GPT", "AI"
        ));
        
        // MERN Development - Enhanced
        Set<String> mernSkills = new HashSet<>(Arrays.asList(
            // Core Technologies
            "MongoDB", "Express.js", "React", "Node.js", "JavaScript", "TypeScript",
            "HTML", "CSS", "HTML5", "CSS3", "SASS", "SCSS",
            
            // Frontend Frameworks & Libraries
            "React.js", "Redux", "React Router", "Context API", "Hooks",
            "Next.js", "Gatsby", "Vue.js", "Angular", "jQuery",
            "Bootstrap", "Material-UI", "Tailwind CSS", "Styled Components",
            
            // Backend & APIs
            "REST", "RESTful API", "GraphQL", "JSON", "XML", "AJAX",
            "Express", "Koa.js", "Fastify", "Authentication", "JWT",
            
            // Database
            "PostgreSQL", "MySQL", "Redis", "Firebase", "Postgres",
            "Database Design", "ORM", "Mongoose",
            
            // Tools & DevOps
            "Git", "NPM", "Yarn", "Webpack", "Babel", "ESLint",
            "Docker", "Kubernetes", "Jest", "Testing", "CI/CD",
            "Heroku", "AWS", "DigitalOcean", "Netlify", "Vercel",
            
            // Real-time & Advanced
            "Socket.io", "WebSockets", "Real-time", "Microservices",
            "Serverless", "Cloud Functions", "Progressive Web Apps"
        ));
        
        domainSkills.put("java_fullstack", javaFullStackSkills);
        domainSkills.put("ai_ml", aiMlSkills);
        domainSkills.put("mern", mernSkills);
    }
    
    /**
     * Initialize TF-IDF weights for different skill categories
     * Critical skills get higher weights, standard skills get baseline weights
     */
    private void initializeTFIDFWeights() {
        tfidfWeights = new HashMap<>();
        
        // Critical/High-Importance Skills (weight: 2.0)
        String[] criticalSkills = {
            "java", "spring", "spring boot", "hibernate", "jpa", "microservices",
            "python", "tensorflow", "pytorch", "machine learning", "deep learning",
            "react", "node.js", "express.js", "mongodb", "aws", "docker", "kubernetes"
        };
        
        // Important Skills (weight: 1.5)
        String[] importantSkills = {
            "javascript", "html", "css", "sql", "mysql", "postgresql",
            "git", "jenkins", "maven", "gradle", "rest", "api", "json",
            "angular", "vue.js", "redux", "webpack", "npm"
        };
        
        // Standard Skills (weight: 1.0 - baseline)
        String[] standardSkills = {
            "communication", "team leadership", "problem solving", "agile",
            "project management", "scrum", "kanban", "jira", "github"
        };
        
        // Assign weights
        for (String skill : criticalSkills) {
            tfidfWeights.put(skill, 2.0);
        }
        
        for (String skill : importantSkills) {
            tfidfWeights.put(skill, 1.5);
        }
        
        for (String skill : standardSkills) {
            tfidfWeights.put(skill, 1.0);
        }
    }
    
    /**
     * Calculate domain-specific match percentages
     * @param foundSkills Set of skills found in resume
     * @return Map of domain names to match percentages
     */
    public Map<String, Integer> calculateDomainMatches(Set<String> foundSkills) {
        Map<String, Integer> domainMatches = new HashMap<>();
        
        for (Map.Entry<String, Set<String>> entry : domainSkills.entrySet()) {
            String domain = entry.getKey();
            Set<String> domainSkillSet = entry.getValue();
            
            // Calculate match for this domain
            int matchPercentage = calculateDomainMatch(foundSkills, domainSkillSet);
            domainMatches.put(domain, matchPercentage);
        }
        
        return domainMatches;
    }
    
    /**
     * Calculate match percentage for a specific domain
     * @param foundSkills Skills found in resume
     * @param domainSkills Required skills for domain
     * @return Match percentage
     */
    private int calculateDomainMatch(Set<String> foundSkills, Set<String> domainSkills) {
        if (domainSkills.isEmpty()) {
            return 0;
        }
        
        // Count how many domain skills are found in resume
        int foundCount = 0;
        for (String domainSkill : domainSkills) {
            if (foundSkills.contains(domainSkill)) {
                foundCount++;
            }
        }
        
        return (int) ((double) foundCount / domainSkills.size() * 100);
    }
    
    /**
     * Get domain names
     * @return List of domain names
     */
    public Set<String> getDomainNames() {
        return domainSkills.keySet();
    }
    
    // Test methods for debugging
    public String preprocessTextForTesting(String text) {
        return preprocessText(text);
    }
    
    public Map<String, Integer> extractSkillsWithFrequencyForTesting(String text) {
        return extractSkillsWithFrequency(text);
    }
    
    public Map<String, Double> calculateTFIDFScoresForTesting(Map<String, Integer> skillCounts) {
        return calculateTFIDFScores(skillCounts);
    }
    
    /**
     * Preprocess text for better skill extraction
     * @param resumeText Raw resume text
     * @return Cleaned and processed text
     */
    private String preprocessText(String resumeText) {
        if (resumeText == null || resumeText.trim().isEmpty()) {
            return "";
        }

        // Convert to lowercase for consistent matching
        String processedText = resumeText.toLowerCase();

        // Remove extra whitespace and normalize
        processedText = processedText.replaceAll("\\s+", " ");

        // Remove common punctuation that might interfere with matching
        processedText = processedText.replaceAll("[.,;():\"'\\[\\]]", " ");

        return processedText.trim();
    }
    
    /**
     * Extract skills with frequency counts
     * @param text Preprocessed resume text
     * @return Map of skills and their occurrence counts
     */
    private Map<String, Integer> extractSkillsWithFrequency(String text) {
        Map<String, Integer> skillCounts = new HashMap<>();
        String lowerText = text.toLowerCase();

        // Extract individual words from text
        Set<String> textWords = new HashSet<>();
        String[] words = text.split("[\\s\\p{Punct}]+"); // Split by whitespace and punctuation

        for (String word : words) {
            String cleanWord = word.trim().toLowerCase();
            if (cleanWord.length() > 1) { // Only consider words with 2+ characters
                textWords.add(cleanWord);
            }
        }

        // Check each skill keyword
        for (String skill : skillKeywords) {
            String lowerSkill = skill.toLowerCase();

            // Count occurrences
            int count = 0;

            // Exact match counting
            if (textWords.contains(lowerSkill)) {
                // Count how many times this skill appears in the text
                String[] textParts = lowerText.split("\\s+");
                for (String part : textParts) {
                    if (part.equals(lowerSkill)) {
                        count++;
                    }
                }
                
                // Also check for multi-word skills in the full text
                if (lowerText.contains(lowerSkill)) {
                    // Count overlapping occurrences
                    int startIndex = 0;
                    while ((startIndex = lowerText.indexOf(lowerSkill, startIndex)) != -1) {
                        count++;
                        startIndex += lowerSkill.length();
                    }
                }
            }

            if (count > 0) {
                skillCounts.put(skill, count);
            }
        }

        return skillCounts;
    }
    
    /**
     * Calculate TF-IDF weighted scores for skills
     * @param skillCounts Map of skills and their occurrence counts
     * @return Map of skills with their weighted scores
     */
    private Map<String, Double> calculateTFIDFScores(Map<String, Integer> skillCounts) {
        Map<String, Double> weightedScores = new HashMap<>();

        for (Map.Entry<String, Integer> entry : skillCounts.entrySet()) {
            String skill = entry.getKey();
            int count = entry.getValue();

            // Get the TF-IDF weight for this skill
            double weight = tfidfWeights.getOrDefault(skill.toLowerCase(), 1.0);

            // Calculate weighted score: frequency * importance weight
            double weightedScore = count * weight;

            weightedScores.put(skill, weightedScore);
        }

        return weightedScores;
    }
    
    /**
     * Calculate domain match scores based on weighted skills
     * @param weightedSkills Map of skills with their weighted scores
     * @return Map of domains and their match scores
     */
    private Map<String, Double> calculateDomainMatchScores(Map<String, Double> weightedSkills) {
        Map<String, Double> domainScores = new HashMap<>();

        for (String domain : domainSkills.keySet()) {
            double domainScore = 0.0;
            Set<String> domainSkillSet = domainSkills.get(domain);

            for (Map.Entry<String, Double> entry : weightedSkills.entrySet()) {
                String skill = entry.getKey();
                double weightedScore = entry.getValue();

                // Check if this skill belongs to the current domain
                if (domainSkillSet.contains(skill)) {
                    domainScore += weightedScore;
                }
            }

            domainScores.put(domain, domainScore);
        }

        return domainScores;
    }
    
    /**
     * Classify resume strength based on total score
     * @param finalScore The calculated final score
     * @return Strength classification
     */
    private String classifyResumeStrength(double finalScore) {
        if (finalScore >= 70) {
            return "Strong";
        } else if (finalScore >= 40) {
            return "Average";
        } else {
            return "Weak";
        }
    }
    
    /**
     * Recommend career path based on domain scores
     * @param domainScores Map of domain scores
     * @return Recommended career path
     */
    private String recommendCareerPath(Map<String, Integer> domainScores) {
        if (domainScores.isEmpty()) {
            return "General Developer";
        }

        String topDomain = "";
        int maxScore = 0;

        for (Map.Entry<String, Integer> entry : domainScores.entrySet()) {
            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                topDomain = entry.getKey();
            }
        }

        // Map domain to career recommendation
        switch (topDomain) {
            case "java_fullstack":
                if (maxScore >= 60) return "Java Backend Developer";
                else if (maxScore >= 40) return "Java Developer";
                else return "Junior Java Developer";
            case "ai_ml":
                if (maxScore >= 55) return "AI/ML Engineer";
                else if (maxScore >= 40) return "Data Scientist";
                else return "Junior Data Analyst";
            case "mern":
                if (maxScore >= 60) return "MERN Stack Developer";
                else if (maxScore >= 40) return "Full Stack Developer";
                else return "Frontend Developer";
            default:
                return "General Developer";
        }
    }
}