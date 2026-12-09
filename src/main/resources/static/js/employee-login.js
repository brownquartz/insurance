
const param = new URLSearchParams(window.location.search).get("reason");
if (param === "expired") {
    const errorHtml = document.getElementById("loginError");
    errorHtml.classList.remove("hidden");
    errorHtml.innerHTML = `<p> session expired. need to relogin </p>`
}

const loginErrorHtml = document.getElementById("loginError");

const loginFormHtml = document.getElementById("employeeLoginForm");
loginFormHtml.addEventListener("submit", loginSubmit)

async function loginSubmit(event) {
    try {
        event.preventDefault();

        loginErrorHtml.innerHTML = ``;
        loginErrorHtml.classList.add("hidden");

        const accountNameHtml = document.getElementById("accountName");
        const passwordHtml = document.getElementById("password");
        const response = await fetch("/employeeAccount/login", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                accountName: accountNameHtml.value,
                password: passwordHtml.value
            })
        })
        if (!response.ok) {
            throw new Error("login failed");
        }
        const token = await response.text();
        localStorage.setItem("employeeToken",token);
        const isMustChangePassword = decodeJwtPayload(token).isMustChangePassword;
        if (isMustChangePassword) {
            document.location.href = "employee-change-password.html";
        } else {
            document.location.href = "employee-review.html";
        }

    } catch(error) {
        loginErrorHtml.innerHTML = `<p>${error.message}</p>`;
        loginErrorHtml.classList.remove("hidden");
        return;
    }

}

function decodeJwtPayload(token) {
    const base64Payload = token.split(".")[1];
    const base64 = base64Payload.replace(/-/g, "+").replace(/_/g, "/");
    const jsonString = atob(base64);
    return JSON.parse(jsonString);
}

