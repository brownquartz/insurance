

const param = new URLSearchParams(window.location.search).get("reason");
if (param === "expired") {
    const errorHtml = document.getElementById("loginError");
    errorHtml.classList.remove("hidden");
    errorHtml.innerHTML = `<p> session expired. need to relogin </p>`
}

const loginFormHtml = document.getElementById("loginForm");

loginFormHtml.addEventListener("submit", loginSubmit)

async function loginSubmit(event) {
    try {
        event.preventDefault();
        const accountNameHtml = document.getElementById("accountName");
        const passwordHtml = document.getElementById("password");
        const response = await fetch("/customer/login", {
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
        localStorage.setItem("customerToken",token);
        document.location.href = "my-insurances.html";
    } catch(error) {
        const loginErrorHtml = document.getElementById("loginError");
        loginErrorHtml.innerHTML = `<p>${error.message}</p>`;
        loginErrorHtml.classList.remove("hidden");
    }
}

