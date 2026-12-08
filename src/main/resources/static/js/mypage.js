getLocalAccountInfo();
async function getLocalAccountInfo() {
    const fetchLocalAccontInfo = await fetch(`/localAccount/me`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type" : "application/json"
        }
    });
    if (!fetchLocalAccontInfo.ok) {
        const errorHtml = document.getElementById("pageLoadError");
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>failed get account info</p>`;
        return;
    }
    const accountInfo = await fetchLocalAccontInfo.json();

    document.getElementById("customerId").value = accountInfo.customerId;
    document.getElementById("accountId").value = accountInfo.accountId;
    document.getElementById("name").value = accountInfo.name;
    document.getElementById("birthDate").value = accountInfo.birthDate;
    if (accountInfo.isPersonal) {
        document.querySelector(`input[name="isPersonal"][value="true"]`).checked = true;
    } else {
        document.querySelector(`input[name="isPersonal"][value="false"]`).checked = true;
    }

    document.getElementById("accountName").value = accountInfo.accountName;
    document.getElementById("nickname").value = accountInfo.nickname;
}

document.getElementById("profileForm").addEventListener("submit", profileSubmit);
document.getElementById("accountForm").addEventListener("submit", accountSubmit);
document.getElementById("passwordForm").addEventListener("submit", passwordSubmit);

async function profileSubmit(event) {
    event.preventDefault();

    const errorHtml = document.getElementById("profileError");
    const successHtml = document.getElementById("profileSuccess");

    errorHtml.classList.add("hidden");
    errorHtml.innerHTML = ``;
    successHtml.classList.add("hidden");
    successHtml.innerHTML = ``;

    const customerId = document.getElementById("customerId").value;
    const submitBody = JSON.stringify({
        id : customerId,
        name: document.getElementById("name").value,
        birthDate: document.getElementById("birthDate").value,
        isPersonal: document.querySelector(`input[name="isPersonal"]:checked`).value
    });

    const fetchModifyProfileSubmit = await fetch(`/customer/${customerId}`, {
        method: "PUT",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        },
        body: submitBody
    });

    if (!fetchModifyProfileSubmit.ok) {
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>failed modify account info</p>`;
        return;
    }

    successHtml.classList.remove("hidden");
    successHtml.innerHTML = `<p>succeed modify account info</p>`;
    
}

async function accountSubmit(event) {
    event.preventDefault();

    const errorHtml = document.getElementById("accountError");
    const successHtml = document.getElementById("accountSuccess");

    errorHtml.classList.add("hidden");
    errorHtml.innerHTML = ``;
    successHtml.classList.add("hidden");
    successHtml.innerHTML = ``;

    const accountId = document.getElementById("accountId").value;
    const submitBody = JSON.stringify({
        id : accountId,
        accountName: document.getElementById("accountName").value,
        nickname: document.getElementById("nickname").value
    });

    const fetchModifyProfileSubmit = await fetch(`/localAccount/${accountId}`, {
        method: "PUT",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        },
        body: submitBody
    });

    if (!fetchModifyProfileSubmit.ok) {
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>failed modify account info</p>`;
        return;
    }

    successHtml.classList.remove("hidden");
    successHtml.innerHTML = `<p>succeed modify account info</p>`;
    
}

async function passwordSubmit(event) {
    event.preventDefault();

    const errorHtml = document.getElementById("passwordError");
    const successHtml = document.getElementById("passwordSuccess");

    errorHtml.classList.add("hidden");
    errorHtml.innerHTML = ``;
    successHtml.classList.add("hidden");
    successHtml.innerHTML = ``;

    const newPasswordValue = document.getElementById("newPassword").value;
    const newPasswordConfirmValue = document.getElementById("newPasswordConfirm").value;

    if (newPasswordValue !== newPasswordConfirmValue) {
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>password doesn't same</p>`;
        return;
    }

    const submitBody = JSON.stringify({
        newPassword: document.getElementById("newPassword").value
    });

    const fetchModifyProfileSubmit = await fetch(`/auth/password`, {
        method: "POST",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        },
        body: submitBody
    });

    if (!fetchModifyProfileSubmit.ok) {
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>failed modify account info</p>`;
        return;
    }

    successHtml.classList.remove("hidden");
    successHtml.innerHTML = `<p>succeed modify account info</p>`;
    
}