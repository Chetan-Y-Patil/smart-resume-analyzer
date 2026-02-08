// Dashboard JavaScript functionality

document.addEventListener('DOMContentLoaded', function() {
    // Load dashboard data
    loadDashboardData();
    
    // Set up logout button
    const logoutBtn = document.querySelector('.logout-btn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', function(e) {
            e.preventDefault();
            handleLogout();
        });
    }
});

// Load dashboard data
async function loadDashboardData() {
    try {
        // Show loading state
        showLoadingState();
        
        // Fetch user stats
        const statsResponse = await fetch('api/stats');
        if (statsResponse.ok) {
            const stats = await statsResponse.json();
            updateStatsDisplay(stats);
        }
        
        // Fetch recent activity
        const activityResponse = await fetch('api/recent-activity');
        if (activityResponse.ok) {
            const activity = await activityResponse.json();
            updateActivityDisplay(activity);
        }
        
        // Update welcome message
        updateWelcomeMessage();
        
    } catch (error) {
        console.error('Error loading dashboard data:', error);
        showError('Failed to load dashboard data');
    }
}

// Update statistics display
function updateStatsDisplay(stats) {
    document.getElementById('totalAnalyses').textContent = stats.totalAnalyses || 0;
    document.getElementById('avgMatch').textContent = (stats.averageMatchPercentage || 0) + '%';
    
    if (stats.recentUpload) {
        document.getElementById('recentUpload').textContent = stats.recentUpload;
    } else {
        document.getElementById('recentUpload').textContent = 'No uploads yet';
    }
}

// Update activity display
function updateActivityDisplay(activity) {
    const activityList = document.getElementById('recentActivityList');
    
    if (activity && activity.length > 0) {
        activityList.innerHTML = activity.map(item => `
            <div class="activity-item">
                <h4>${item.resumeName}</h4>
                <p>Match: ${item.matchPercentage}% - ${formatDate(item.analyzedAt)}</p>
            </div>
        `).join('');
    } else {
        activityList.innerHTML = '<p>No recent activity</p>';
    }
}

// Update welcome message
function updateWelcomeMessage() {
    const userNameElement = document.getElementById('userName');
    const sessionName = sessionStorage.getItem('userName') || 'User';
    userNameElement.textContent = sessionName;
}

// Format date for display
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

// Show loading state
function showLoadingState() {
    const statElements = document.querySelectorAll('.stat-number, .stat-text');
    statElements.forEach(element => {
        element.innerHTML = '<span class="spinner"></span>';
    });
}

// Handle logout
async function handleLogout() {
    if (confirm('Are you sure you want to logout?')) {
        try {
            await fetch('./logout', {
                method: 'POST'
            });
            // Clear session storage
            sessionStorage.clear();
            // Ensure we use the correct context path
            const contextPath = window.location.pathname.split('/')[1];
            if (contextPath === '' || contextPath === 'ROOT') {
                window.location.href = './login.html';
            } else {
                window.location.href = '/' + contextPath + '/login.html';
            }
        } catch (error) {
            console.error('Logout error:', error);
            window.location.href = 'login.html';
        }
    }
}

// Show error message
function showError(message) {
    const main = document.querySelector('.dashboard-main');
    const alert = document.createElement('div');
    alert.className = 'alert alert-error';
    alert.textContent = message;
    main.insertBefore(alert, main.firstChild);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (alert.parentNode) {
            alert.remove();
        }
    }, 5000);
}

// Show success message
function showSuccess(message) {
    const main = document.querySelector('.dashboard-main');
    const alert = document.createElement('div');
    alert.className = 'alert alert-success';
    alert.textContent = message;
    main.insertBefore(alert, main.firstChild);
    
    // Auto-remove after 3 seconds
    setTimeout(() => {
        if (alert.parentNode) {
            alert.remove();
        }
    }, 3000);
}

// Update session storage with user data
function updateSessionStorage(userData) {
    sessionStorage.setItem('userId', userData.id);
    sessionStorage.setItem('userName', userData.name);
    sessionStorage.setItem('userEmail', userData.email);
}

// Check if user is authenticated
function isAuthenticated() {
    return sessionStorage.getItem('userId') !== null;
}

// Redirect to login if not authenticated
function requireAuth() {
    if (!isAuthenticated()) {
        // Ensure we use the correct context path
        const contextPath = window.location.pathname.split('/')[1];
        if (contextPath === '' || contextPath === 'ROOT') {
            window.location.href = './login.html';
        } else {
            window.location.href = '/' + contextPath + '/login.html';
        }
    }
}

// Initialize session data from server (if available)
async function initializeSession() {
    try {
        const response = await fetch('api/user-session');
        if (response.ok) {
            const userData = await response.json();
            updateSessionStorage(userData);
        }
    } catch (error) {
        console.error('Session initialization error:', error);
    }
}

// Call initialization
initializeSession();