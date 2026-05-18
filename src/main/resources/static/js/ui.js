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