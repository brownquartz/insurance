const logoutButtonHtml = document.getElementById("logoutBtn");

if (logoutButtonHtml) {
    logoutButtonHtml.addEventListener("click", logout);
}

function logout() {
    localStorage.removeItem("employeeToken");
    document.location.href = "employee-login.html";
    return;
}

function redirectToLoginExpired() {
    localStorage.removeItem("employeeToken");
    document.location.href = "employee-login.html?reason=expired";
}