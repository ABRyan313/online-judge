/**
 * Updates the authentication link to display either "Login" or "Logout"
 * based on the presence of a stored authentication token.
 *
 * <p>When the user is authenticated, the link is converted to a logout
 * action that clears the stored token and reloads the page.</p>
 */

function updateAuthUI() {
    const token = getToken();
    const loginLink = document.querySelector('a[href="/auth.html"]');

    if (!loginLink) return;

    if (token) {
        loginLink.innerText = "Logout";
        loginLink.href = "#";

        loginLink.onclick = (e) => {
            e.preventDefault();
            clearToken();
            window.location.reload();
        };
    }
}