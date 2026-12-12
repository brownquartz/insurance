checkTokenExpiry();

function checkTokenExpiry() {
    const token = localStorage.getItem("employeeToken");
    if (!token) return;

    const payload = decodeJwtPayload(token);
    if (payload.exp * 1000 < Date.now()) {
        redirectToLoginExpired();
    }
}

function decodeJwtPayload(token) {
    const base64Payload = token.split(".")[1];
    const base64 = base64Payload.replace(/-/g, "+").replace(/_/g, "/");
    return JSON.parse(atob(base64));
}

async function employeeFetch(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...options.headers,
            "Authorization": "Bearer " + localStorage.getItem("employeeToken")
        }
    });
    if (response.status === 401 || response.status == 403) {
        redirectToLoginExpired();
        throw new Error("unauthorized");
    }
    return response;
}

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

