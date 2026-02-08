// Authentication JavaScript for login and signup pages

document.addEventListener('DOMContentLoaded', function() {
    // Handle signup form submission
    const signupForm = document.getElementById('signupForm');
    if (signupForm) {
        signupForm.addEventListener('submit', function(e) {
            e.preventDefault();
            handleSignup();
        });
    }
    
    // Handle login form submission
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', function(e) {
            e.preventDefault();
            handleLogin();
        });
    }
});

// Handle user signup
async function handleSignup() {
    const form = document.getElementById('signupForm');
    const formData = new FormData(form);
    
    // Get form values
    const name = formData.get('name');
    const email = formData.get('email');
    const password = formData.get('password');
    const confirmPassword = formData.get('confirmPassword');
    
    // Client-side validation
    if (!name || name.trim().length < 2) {
        showError('Name must be at least 2 characters long');
        return;
    }
    
    if (!isValidEmail(email)) {
        showError('Please enter a valid email address');
        return;
    }
    
    if (password.length < 6) {
        showError('Password must be at least 6 characters long');
        return;
    }
    
    if (password !== confirmPassword) {
        showError('Passwords do not match');
        return;
    }
    
    // Show loading state
    const submitButton = form.querySelector('button[type="submit"]');
    const originalText = submitButton.textContent;
    submitButton.innerHTML = '<span class="spinner"></span> Creating account...';
    submitButton.disabled = true;
    
    try {
        const response = await fetch('signup', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({
                name: name.trim(),
                email: email.trim(),
                password: password,
                confirmPassword: confirmPassword
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Account created successfully!');
            // Redirect to dashboard
            setTimeout(() => {
                // Ensure we use the correct context path
                const contextPath = window.location.pathname.split('/')[1];
                let redirectUrl = data.redirect;
                if (!redirectUrl.startsWith('/')) {
                    redirectUrl = '/' + redirectUrl;
                }
                if (contextPath === '' || contextPath === 'ROOT') {
                    window.location.href = redirectUrl;
                } else {
                    window.location.href = '/' + contextPath + redirectUrl;
                }
            }, 1500);
        } else {
            showError(data.message || 'Signup failed');
        }
        
    } catch (error) {
        console.error('Signup error:', error);
        showError('Network error. Please try again.');
    } finally {
        // Reset button state
        submitButton.textContent = originalText;
        submitButton.disabled = false;
    }
}

// Handle user login
async function handleLogin() {
    const form = document.getElementById('loginForm');
    const formData = new FormData(form);
    
    // Get form values
    const email = formData.get('email');
    const password = formData.get('password');
    
    // Client-side validation
    if (!email || !isValidEmail(email)) {
        showError('Please enter a valid email address');
        return;
    }
    
    if (!password) {
        showError('Please enter your password');
        return;
    }
    
    // Show loading state
    const submitButton = form.querySelector('button[type="submit"]');
    const originalText = submitButton.textContent;
    submitButton.innerHTML = '<span class="spinner"></span> Signing in...';
    submitButton.disabled = true;
    
    try {
        const response = await fetch('login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({
                email: email.trim(),
                password: password
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Login successful!');
            // Redirect to dashboard
            setTimeout(() => {
                // Ensure we use the correct context path
                const contextPath = window.location.pathname.split('/')[1];
                let redirectUrl = data.redirect;
                if (!redirectUrl.startsWith('/')) {
                    redirectUrl = '/' + redirectUrl;
                }
                if (contextPath === '' || contextPath === 'ROOT') {
                    window.location.href = redirectUrl;
                } else {
                    window.location.href = '/' + contextPath + redirectUrl;
                }
            }, 1500);
        } else {
            showError(data.message || 'Login failed');
        }
        
    } catch (error) {
        console.error('Login error:', error);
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
    removeAlerts();
    const alert = document.createElement('div');
    alert.className = 'alert alert-error';
    alert.textContent = message;
    document.querySelector('.auth-form').prepend(alert);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (alert.parentNode) {
            alert.remove();
        }
    }, 5000);
}

// Show success message
function showSuccess(message) {
    removeAlerts();
    const alert = document.createElement('div');
    alert.className = 'alert alert-success';
    alert.textContent = message;
    document.querySelector('.auth-form').prepend(alert);
}

// Remove existing alerts
function removeAlerts() {
    const existingAlerts = document.querySelectorAll('.alert');
    existingAlerts.forEach(alert => alert.remove());
}

// Handle logout
async function handleLogout() {
    if (confirm('Are you sure you want to logout?')) {
        try {
            await fetch('./logout', {
                method: 'POST'
            });
            // Ensure we use the correct context path
            const contextPath = window.location.pathname.split('/')[1];
            if (contextPath === '' || contextPath === 'ROOT') {
                window.location.href = './login.html';
            } else {
                window.location.href = '/' + contextPath + '/login.html';
            }
        } catch (error) {
            console.error('Logout error:', error);
            // Ensure we use the correct context path
            const contextPath = window.location.pathname.split('/')[1];
            if (contextPath === '' || contextPath === 'ROOT') {
                window.location.href = './login.html';
            } else {
                window.location.href = '/' + contextPath + '/login.html';
            }
        }
    }
}