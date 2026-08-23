(function () {

    const token = getToken();

    if (!token) {
        redirectToLogin();
    }

})();

function redirectToLogin() {
    window.location.href = "/admin";
}