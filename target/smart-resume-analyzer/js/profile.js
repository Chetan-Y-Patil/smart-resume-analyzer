// Profile page JavaScript functionality

document.addEventListener('DOMContentLoaded', function() {
    // Load user profile data
    loadUserProfile();
    
    // Handle profile form submission
    const profileForm = document.getElementById('profileForm');
    if (profileForm) {
        profileForm.addEventListener('submit', function(e) {
            e.preventDefault();
            updateProfile();
        });
    }
});

// Load user profile data
async function loadUserProfile() {
    try {
        // Get the context path dynamically
        const contextPath = window.location.pathname.split('/')[1];
        let url = '/profile';
        if (contextPath !== '' && contextPath !== 'ROOT') {
            url = '/' + contextPath + url;
        }
        
        const response = await fetch('profile');
        if (response.ok) {
            const userData = await response.json();
            document.getElementById('name').value = userData.name || '';
            document.getElementById('email').value = userData.email || '';
        }
    } catch (error) {
        console.error('Error loading profile:', error);
    }
}

// Update user profile
async function updateProfile() {
    const form = document.getElementById('profileForm');
    const formData = new FormData(form);
    
    const name = formData.get('name');
    const email = formData.get('email');
    const password = formData.get('password');
    const confirmPassword = formData.get('confirmPassword');
    
    // Client-side validation
    if (!name || name.trim().length < 2) {
        showError('Name must be at least 2 characters long');
        return;
    }
    
    if (!email || !isValidEmail(email)) {
        showError('Please enter a valid email address');
        return;
    }
    
    if (password && password.length > 0) {
        if (password.length < 6) {
            showError('Password must be at least 6 characters long');
            return;
        }
        
        if (password !== confirmPassword) {
            showError('Passwords do not match');
            return;
        }
    }
    
    // Show loading state
    const submitButton = form.querySelector('button[type="submit"]');
    const originalText = submitButton.textContent;
    submitButton.innerHTML = '<span class="spinner"></span> Updating...';
    submitButton.disabled = true;
    
    try {
        // Get the context path dynamically
        const contextPath = window.location.pathname.split('/')[1];
        let url = '/profile';
        if (contextPath !== '' && contextPath !== 'ROOT') {
            url = '/' + contextPath + url;
        }
        
        const response = await fetch('profile', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                name: name.trim(),
                email: email.trim(),
                password: password || undefined
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Profile updated successfully!');
            // Update session storage
            sessionStorage.setItem('userName', name);
            sessionStorage.setItem('userEmail', email);
        } else {
            showError(data.message || 'Failed to update profile');
        }
        
    } catch (error) {
        console.error('Profile update error:', error);
        showError('Network error. Please try again.');
    } finally {
        // Reset button state
        submitButton.textContent = originalText;
        submitButton.disabled = false;
    }
}

// Validate email format
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

// Show error message
function showError(message) {
    const container = document.querySelector('.profile-container');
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
    const container = document.querySelector('.profile-container');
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