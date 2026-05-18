// Redirect to auth page if user is not logged in
function requireAuth() {
    if (!isLoggedIn()) {
        window.location.href = "/auth.html";
    }
}