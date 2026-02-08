// History page JavaScript functionality

document.addEventListener('DOMContentLoaded', function() {
    // Load analysis history
    loadAnalysisHistory();
});

// Load analysis history
async function loadAnalysisHistory() {
    try {
        // Get the context path dynamically
        const contextPath = window.location.pathname.split('/')[1];
        let url = '/history';
        if (contextPath !== '' && contextPath !== 'ROOT') {
            url = '/' + contextPath + url;
        }
        
        const response = await fetch('history');
        if (response.ok) {
            const historyData = await response.json();
            displayHistory(historyData);
        }
    } catch (error) {
        console.error('Error loading history:', error);
        showError('Failed to load analysis history');
    }
}

// Display analysis history
function displayHistory(historyData) {
    const historyList = document.getElementById('historyList');
    
    if (historyData && historyData.length > 0) {
        historyList.innerHTML = historyData.map(item => `
            <div class="history-item">
                <div class="resume-info">
                    <h4>${item.resumeName}</h4>
                    <div class="resume-date">${formatDate(item.analyzedAt)}</div>
                </div>
                <div class="match-badge">${item.matchPercentage}%</div>
                <button class="delete-btn" onclick="deleteAnalysis(${item.id})">Delete</button>
            </div>
        `).join('');
    } else {
        historyList.innerHTML = '<p>No analysis records found.</p>';
    }
}

// Delete analysis
async function deleteAnalysis(analysisId) {
    if (!confirm('Are you sure you want to delete this analysis?')) {
        return;
    }
    
    try {
        const response = await fetch(`history/${analysisId}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            showSuccess('Analysis deleted successfully');
            // Reload history
            loadAnalysisHistory();
        } else {
            const data = await response.json();
            showError(data.message || 'Failed to delete analysis');
        }
    } catch (error) {
        console.error('Error deleting analysis:', error);
        showError('Network error. Please try again.');
    }
}

// Format date for display
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Show error message
function showError(message) {
    const container = document.querySelector('.history-container');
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
    const container = document.querySelector('.history-container');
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