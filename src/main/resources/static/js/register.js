
const registerFormhtml = document.getElementById("registerForm");

registerFormhtml.addEventListener("submit", registerSubmit);

async function registerSubmit(event) {
    try {
        event.preventDefault();

        if (document.getElementById("password").value !== document.getElementById("passwordConfirm").value) {
            throw new Error("password does not same");
        }

        const input_addLocalAccount_data = JSON.stringify({
            name : document.getElementById("name").value,
            birthDate : document.getElementById("birthDate").value,
            isPersonal: document.querySelector('input[name="isPersonal"]:checked').value === "true",
            accountName : document.getElementById("accountName").value,
            nickname : document.getElementById("nickname").value,
            password : document.getElementById("password").value,
        })
        
        const response = await fetch(`/localAccount`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: input_addLocalAccount_data
        })
        if (!response.ok) {
            throw new Error("cannot register");
        }

        document.location.href = "login.html";

    } catch (error) {
        const errorHtml = document.getElementById("registerError");
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>${error.message}</p>`;
    }
}