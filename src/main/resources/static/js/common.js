const logoutButtonHtml = document.getElementById("logoutBtn");

if (logoutButtonHtml) {
    logoutButtonHtml.addEventListener("click", logout);
}

function logout() {
    localStorage.removeItem("customerToken");
    document.location.href = "login.html";
    return;
}

function redirectToLoginExpired() {
    localStorage.removeItem("customerToken");
    document.location.href = "login.html?reason=expired";
}