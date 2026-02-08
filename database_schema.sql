-- Smart Resume Analyzer Database Schema

-- Create database
CREATE DATABASE IF NOT EXISTS smart_resume_analyzer;
USE smart_resume_analyzer;

-- Users table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Resume analysis table
CREATE TABLE resume_analysis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    resume_name VARCHAR(255) NOT NULL,
    extracted_skills TEXT,
    match_percentage INT,
    resume_strength VARCHAR(20),
    recommended_career VARCHAR(100),
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert sample skills for matching
CREATE TABLE skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    skill_name VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(50)
);

-- Insert common technical skills
INSERT INTO skills (skill_name, category) VALUES
('Java', 'Programming'),
('Python', 'Programming'),
('JavaScript', 'Programming'),
('HTML', 'Web'),
('CSS', 'Web'),
('SQL', 'Database'),
('MySQL', 'Database'),
('React', 'Framework'),
('Spring', 'Framework'),
('Node.js', 'Framework'),
('Git', 'Tools'),
('Docker', 'Tools'),
('AWS', 'Cloud'),
('Machine Learning', 'AI'),
('Data Analysis', 'Analytics'),
('Project Management', 'Management'),
('Communication', 'Soft Skills'),
('Team Leadership', 'Soft Skills'),
('Problem Solving', 'Soft Skills'),
('Agile', 'Methodology');