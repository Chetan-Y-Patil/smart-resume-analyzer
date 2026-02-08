// Upload page JavaScript functionality

document.addEventListener('DOMContentLoaded', function() {
    // Setup file upload
    setupFileUpload();
});

// Setup file upload functionality
function setupFileUpload() {
    const uploadArea = document.getElementById('uploadArea');
    const fileInput = document.getElementById('resumeFile');
    const uploadBtn = document.getElementById('uploadBtn');
    
    // Click on upload area to trigger file selection
    uploadArea.addEventListener('click', function() {
        fileInput.click();
    });
    
    // Handle file selection
    fileInput.addEventListener('change', function() {
        if (this.files && this.files[0]) {
            const file = this.files[0];
            updateUploadArea(file.name, true);
        }
    });
    
    // Drag and drop functionality
    ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
        uploadArea.addEventListener(eventName, preventDefaults, false);
    });
    
    function preventDefaults(e) {
        e.preventDefault();
        e.stopPropagation();
    }
    
    ['dragenter', 'dragover'].forEach(eventName => {
        uploadArea.addEventListener(eventName, highlight, false);
    });
    
    ['dragleave', 'drop'].forEach(eventName => {
        uploadArea.addEventListener(eventName, unhighlight, false);
    });
    
    function highlight() {
        uploadArea.classList.add('active');
    }
    
    function unhighlight() {
        uploadArea.classList.remove('active');
    }
    
    uploadArea.addEventListener('drop', handleDrop, false);
    
    function handleDrop(e) {
        const dt = e.dataTransfer;
        const files = dt.files;
        
        if (files.length) {
            fileInput.files = files;
            const file = files[0];
            updateUploadArea(file.name, true);
        }
    }
    
    // Handle form submission
    document.getElementById('uploadForm').addEventListener('submit', function(e) {
        e.preventDefault();
        uploadResume();
    });
}

// Update upload area display
function updateUploadArea(fileName, hasFile) {
    const uploadText = document.querySelector('.upload-text');
    const uploadHint = document.querySelector('.upload-hint');
    
    if (hasFile) {
        uploadText.textContent = fileName;
        uploadHint.textContent = 'Click to select another file';
    } else {
        uploadText.textContent = 'Click to upload or drag & drop';
        uploadHint.textContent = 'PDF, DOC, DOCX files only (Max 5MB)';
    }
}

// Upload resume and perform analysis
async function uploadResume() {
    const fileInput = document.getElementById('resumeFile');
    const uploadBtn = document.getElementById('uploadBtn');
    
    // Validate file selection
    if (!fileInput.files || !fileInput.files[0]) {
        showError('Please select a file to upload');
        return;
    }
    
    const file = fileInput.files[0];
    
    // Validate file type
    const validTypes = ['application/pdf', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
    if (!validTypes.includes(file.type)) {
        const ext = file.name.split('.').pop().toLowerCase();
        if (ext !== 'pdf' && ext !== 'doc' && ext !== 'docx') {
            showError('Invalid file type. Please upload a PDF, DOC, or DOCX file');
            return;
        }
    }
    
    // Validate file size (5MB limit)
    if (file.size > 5 * 1024 * 1024) {
        showError('File size exceeds 5MB limit');
        return;
    }
    
    // Create form data
    const formData = new FormData();
    formData.append('resumeFile', file);
    
    // Show loading state
    const originalText = uploadBtn.innerHTML;
    uploadBtn.innerHTML = '<span class="spinner"></span> Analyzing...';
    uploadBtn.disabled = true;
    
    try {
        // Get the context path dynamically
        const contextPath = window.location.pathname.split('/')[1];
        let url = '/upload';
        if (contextPath !== '' && contextPath !== 'ROOT') {
            url = '/' + contextPath + url;
        }
        
        const response = await fetch('upload', {
            method: 'POST',
            body: formData
        });
        
        const result = await response.json();
        
        if (response.ok && result.id) {
            showSuccess('Resume analyzed successfully!');
            displayAnalysisResults(result);
        } else {
            showError(result.message || 'Failed to analyze resume');
        }
        
    } catch (error) {
        console.error('Upload error:', error);
        showError('Network error. Please try again.');
    } finally {
        // Reset button state
        uploadBtn.innerHTML = originalText;
        uploadBtn.disabled = false;
    }
}

// Display analysis results
function displayAnalysisResults(analysis) {
    const resultsDiv = document.getElementById('analysisResults');
    const skillsList = document.getElementById('skillsList');
    const matchPercentage = document.getElementById('matchPercentage');
    const analysisSummary = document.getElementById('analysisSummary');
    
    // Populate skills
    if (analysis.extractedSkills) {
        const skills = analysis.extractedSkills.split(', ');
        skillsList.innerHTML = skills.map(skill => 
            `<span class="skill-tag">${skill.trim()}</span>`
        ).join('');
    } else {
        skillsList.innerHTML = '<span class="skill-tag">No skills detected</span>';
    }
    
    // Set overall match percentage
    matchPercentage.textContent = `${analysis.matchPercentage}%`;
    matchPercentage.style.color = getMatchColor(analysis.matchPercentage);
    
    // Display domain-specific matches
    displayDomainMatches(analysis.domainMatches);
    
    // Display AI-enhanced features if available
    displayAIInsights(analysis);
    
    // Set summary
    const skillsCount = analysis.extractedSkills ? analysis.extractedSkills.split(', ').length : 0;
    analysisSummary.textContent = `Your resume contains ${skillsCount} relevant skills and has a ${analysis.matchPercentage}% overall match with job requirements.`;
    
    // Show results section
    resultsDiv.style.display = 'block';
}

// Display AI-enhanced insights
function displayAIInsights(analysis) {
    const resultsDiv = document.getElementById('analysisResults');
    
    if (analysis.resumeStrength || analysis.recommendedCareer) {
        const aiSection = document.createElement('div');
        aiSection.className = 'result-section';
        aiSection.innerHTML = `
            <h3>AI-Powered Insights</h3>
            <div class="ai-insights">
                ${analysis.resumeStrength ? `<div class="insight-item">
                    <strong>Resume Strength:</strong> 
                    <span class="strength-${analysis.resumeStrength.toLowerCase()}">${analysis.resumeStrength}</span>
                </div>` : ''}
                ${analysis.recommendedCareer ? `<div class="insight-item">
                    <strong>Recommended Career Path:</strong> 
                    <span class="career-recommendation">${analysis.recommendedCareer}</span>
                </div>` : ''}
            </div>
        `;
        
        // Insert after domain matches section
        const domainSection = resultsDiv.querySelector('#domainMatches');
        if (domainSection && domainSection.parentElement) {
            domainSection.parentElement.insertAdjacentElement('afterend', aiSection);
        } else {
            resultsDiv.appendChild(aiSection);
        }
    }
}

// Display domain-specific matches
function displayDomainMatches(domainMatches) {
    const resultsDiv = document.getElementById('analysisResults');
    
    if (domainMatches && Object.keys(domainMatches).length > 0) {
        const domainSection = document.createElement('div');
        domainSection.className = 'result-section';
        domainSection.innerHTML = `
            <h3>Domain-Specific Match Percentages</h3>
            <div class="domain-matches" id="domainMatches">
                ${getDomainMatchHTML(domainMatches)}
            </div>
        `;
        
        // Insert before the summary section
        const summarySection = document.querySelector('.result-section:nth-last-child(1)');
        resultsDiv.insertBefore(domainSection, summarySection);
    }
}

// Generate HTML for domain matches
function getDomainMatchHTML(domainMatches) {
    const domainNames = {
        'java_fullstack': 'Java Full Stack Development',
        'ai_ml': 'AI/ML Development',
        'mern': 'MERN Development'
    };
    
    return Object.entries(domainMatches)
        .map(([domain, percentage]) => `
            <div class="domain-match">
                <div class="domain-name">${domainNames[domain] || domain}</div>
                <div class="domain-percentage" style="color: ${getMatchColor(percentage)}">
                    ${percentage}%
                </div>
            </div>
        `)
        .join('');
}

// Get color based on match percentage
function getMatchColor(percentage) {
    if (percentage >= 80) return '#27ae60'; // Green
    if (percentage >= 60) return '#f39c12'; // Orange
    return '#e74c3c'; // Red
}

// Show error message
function showError(message) {
    const container = document.querySelector('.upload-container');
    const alert = document.createElement('div');
    alert.className = 'alert alert-error';
    alert.textContent = message;
    container.insertBefore(alert, container.firstChild);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (alert.parentNode) {
            alert.remove();
        }
    }, 5000);
}

// Show success message
function showSuccess(message) {
    const container = document.querySelector('.upload-container');
    const alert = document.createElement('div');
    alert.className = 'alert alert-success';
    alert.textContent = message;
    container.insertBefore(alert, container.firstChild);
    
    // Auto-remove after 3 seconds
    setTimeout(() => {
        if (alert.parentNode) {
            alert.remove();
        }
    }, 3000);
}