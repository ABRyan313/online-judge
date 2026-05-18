/**
 * Handles OAuth redirect token once globally
 */
(function initAuth() {
    const params = new URLSearchParams(window.location.search);
    const token = params.get("token");

    if (token) {
        saveToken(token); // 🔥 from jwt.js (NOT localStorage directly)

        console.log("OAuth token saved:", getToken());

        // clean URL
        window.history.replaceState({}, document.title, window.location.pathname);
    }
})();

/**
 * Optional helper for logout button
 */
function logout() {
    clearToken();
    window.location.href = "/index.html";
}