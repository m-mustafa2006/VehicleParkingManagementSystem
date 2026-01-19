// Common functions
const API_BASE = 'http://localhost:8080';

function showMessage(elementId, message, type) {
    const el = document.getElementById(elementId);
    el.innerHTML = message;
    el.className = 'message ' + type;
    setTimeout(() => el.innerHTML = '', 5000);
}

function formatTime(timestamp) {
    return new Date(timestamp).toLocaleString();
}

function formatDuration(ms) {
    const hours = Math.floor(ms / 3600000);
    const minutes = Math.floor((ms % 3600000) / 60000);
    return hours + 'h ' + minutes + 'm';
}

// Highlight active navigation link
function setActiveNav() {
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll('nav a');
    
    navLinks.forEach(link => {
        const href = link.getAttribute('href');
        const linkPath = href.split('/').pop() || 'index.html';
        const currentPage = currentPath.split('/').pop() || 'index.html';
        
        if (linkPath === currentPage || 
            (currentPath.endsWith('/') && linkPath === 'index.html') ||
            (currentPage === '' && linkPath === 'index.html')) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });
}

// Call on page load
document.addEventListener('DOMContentLoaded', setActiveNav);