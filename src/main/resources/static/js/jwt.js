// Token storage key
const TOKEN_KEY = "jwt_token";

// Save token
function saveToken(token) {
    if (!token) return;
    localStorage.setItem(TOKEN_KEY, token);
}

// Get token
function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

// Remove token (logout)
function clearToken() {
    localStorage.removeItem(TOKEN_KEY);
}

// Check login
function isLoggedIn() {
    return !!getToken();

}