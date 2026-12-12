document.getElementById("changePasswordForm").addEventListener("submit", submitChangePasswordForm);

const errorHtml = document.getElementById("passwordError");

async function submitChangePasswordForm(event) {
    event.preventDefault();

    errorHtml.innerHTML = ``;
    errorHtml.classList.add("hidden");

    const newPassword = document.getElementById("newPassword");
    const newPasswordConfirm = document.getElementById("newPasswordConfirm");

    if (newPassword.value !== newPasswordConfirm.value) {
        errorHtml.innerHTML = `<p>password doesn't same</p>`;
        errorHtml.classList.remove("hidden");
        return;
    }

    const fetchChangePassword = await fetch(`/employeeAccount/password`, {
        method: "POST",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            password: newPassword.value
        })
    });
    if (!fetchChangePassword.ok) {
        errorHtml.innerHTML = `<p>cannot changed password</p>`;
        errorHtml.classList.remove("hidden");
        return;
    }
    const newToken = await fetchChangePassword.text();
    localStorage.setItem("employeeToken", newToken);

    document.location.href = "employee-review.html";

}