
let codeSent = false;

const emailVerifySectionHtml = document.getElementById("emailVerifySection");
const sendCodeBtnHtml = document.getElementById("sendCodeBtn");

const emailVerifyErrorHtml = document.getElementById("emailVerifyError");
const emailVerifySuccessHtml = document.getElementById("emailVerifySuccess");

sendCodeBtnHtml.addEventListener("click", requestVerificationCode);
let customerEmail = "";
getActiveProducts();
updateAuthUI();
document.getElementById("applyCancel").addEventListener("click", () => closeApplyModal("cancel"));
document.getElementById("applyModalClose").addEventListener("click", () => closeApplyModal("close"));

const confirmCodeBtn = document.getElementById("confirmCodeBtn");
confirmCodeBtn.addEventListener("click", () => {
    if (!codeSent) {
        emailVerifyErrorHtml.innerHTML = `<p>take first auth code</p>`;
        emailVerifyErrorHtml.classList.remove("hidden");
        return;
    }
    submitVerificationCode();
});

function updateAuthUI() {
    const loggedIn = localStorage.getItem("customerToken") !== null

    document.getElementById("logoutBtn").classList.toggle("hidden", !loggedIn);
    document.getElementById("loginLink").classList.toggle("hidden", loggedIn);
    document.getElementById("navMyInsurances").classList.toggle("hidden", !loggedIn);
    document.getElementById("navMypage").classList.toggle("hidden", !loggedIn);
}

const applyFormHtml = document.getElementById("applyForm");
applyFormHtml.addEventListener("submit", applySubmit);

async function getActiveProducts() {
    const fetchProducts = await fetch(`/product/active`);
    if (!fetchProducts.ok) {
        const errorHtml = document.getElementById("productsError");
        errorHtml.innerHTML = `<p>cant get product information</p>`;
        return;
    }
    let resultFetch = await fetchProducts.json();
    if (!resultFetch) {
        const emptyHtml = document.getElementById("productsEmpty");
        emptyHtml.classList.remove("hidden");
        return;
    }

    const productListHtml = document.getElementById("productList");
    productListHtml.innerHTML = ``;
    const template = document.getElementById("productCardTemplate");
    if (localStorage.getItem("customerToken")) {
        const customerInsurances = await getInsuranceByCustomerId();
        if (customerInsurances !== null) {
            let idToStatusMap = new Map();
            customerInsurances.forEach(ins => {
                if (!idToStatusMap.has(ins.basedOnProduct.id)) {
                    if (ins.status === "APPROVED" || ins.status === "PENDING") {
                        idToStatusMap.set(ins.basedOnProduct.id, ins.status);
                    }   
                }
            });
            resultFetch.forEach(result => {
                if (idToStatusMap.has(result.id)) {
                    result.status = idToStatusMap.get(result.id);
                }
            });
        }
    }
    
    resultFetch.forEach(result => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(`.product-card`).dataset.productId = result.id;
        clone.querySelector(`[data-field="name"]`).innerHTML = result.name;
        clone.querySelector(`[data-field="saleEndDate"]`).innerHTML = result.saleEndDate;
        clone.querySelector(`[data-field="basePremiumAmount"]`).innerHTML = result.basePremiumAmount;
        clone.querySelector(`[data-field="baseBenefitAmount"]`).innerHTML = result.baseBenefitAmount;
        clone.querySelector(`[data-field="eligibleMinAge"]`).innerHTML = result.eligibleMinAge;
        clone.querySelector(`[data-field="paymentCycleByMonths"]`).innerHTML = result.paymentCycleByMonths;
        if (result.status) {
            const badgeEl = clone.querySelector(`[data-field="statusBadge"]`);
            badgeEl.classList.add(getStatusBadge(result.status));
            badgeEl.innerHTML = result.status;
            badgeEl.classList.remove("hidden");
            clone.querySelector(`[data-action="apply"]`).classList.add("hidden");
            clone.querySelector(`[data-action="apply"]`).disabled = true;
        }
        productListHtml.appendChild(clone);
    });

    productListHtml.addEventListener("click", (event) => {
        const applyBtn = event.target.closest(`[data-action="apply"]`);
        if (!applyBtn) return;

        const card = applyBtn.closest("[data-product-id]");
        const productId = card.dataset.productId;
        const productName = card.querySelector(`[data-field="name"]`).textContent;

        openApplyModal(productId, productName);
    });

}

async function getInsuranceByCustomerId() {
    const fetchGetMe = await fetch(`/customer/me`, {
        method: "GET", 
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetMe.ok) {
        return null;
    }
    const getMeResult = await fetchGetMe.json();
    const fetchGetInsuranceByCustomerId = await fetch(`/customer/${getMeResult.id}/insurances`, {
        method: "GET", 
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetInsuranceByCustomerId.ok) {
        alert(`failed get insurance by customer id`);
        return;
    }
    return await fetchGetInsuranceByCustomerId.json();
}

async function openApplyModal(productId, productName) {
    const applyModalHtml = document.getElementById("applyModal");
    applyModalHtml.classList.remove("hidden");

    if (await getCustomerEmail() !== "") {
        emailVerifySectionHtml.classList.add("hidden");
    }
    document.getElementById("applyProductId").value = productId;
    document.getElementById("applyProductName").value = productName;
    const now = new Date();
    const todayString = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')}`;
    document.getElementById("applyStartDate").value = todayString;
}

function closeApplyModal(param) {
    if (param === "cancel") {
        document.getElementById("verifyEmail").value = ``;
        document.getElementById("verifyCode").value = ``;
    }
    const applyModalHtml = document.getElementById("applyModal");
    document.getElementById("applyProductId").value = "";
    document.getElementById("applyProductName").value = "";
    document.getElementById("applyStartDate").value = "";
    applyModalHtml.classList.add("hidden");
}

async function applySubmit(event) {
    event.preventDefault();

    emailVerifySectionHtml.classList.add("hidden");

    if (await getCustomerEmail() === "") {
        emailVerifySectionHtml.classList.remove("hidden");
        // const verifyEmailHtml = document.getElementById("verifyEmail");
    }
    else {
        const applyRequestBody = JSON.stringify({
            productId : document.getElementById("applyProductId").value,
            subscriberId: 0,
            startDate: document.getElementById("applyStartDate").value
        })
        const fetchSubmit = await fetch(`/insurance/customer`, {
            method: "POST",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("customerToken"),
                "Content-Type": "application/json"
            },
            body: applyRequestBody
        })
        if (!fetchSubmit.ok) {
            alert("cant apply");
            return;
        }
        
        closeApplyModal();
    }
    getActiveProducts();
}

async function getCustomerEmail() {
    const fetchGetCustomerEmail = await fetch(`/customer/email`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type" : "application/json"
        }
    });
    if (!fetchGetCustomerEmail.ok) {
        alert("failed get user email");
        return;
    }
    const result = await fetchGetCustomerEmail.text();
    return result;
}

async function requestVerificationCode() {
    emailVerifyErrorHtml.innerHTML = ``;
    emailVerifyErrorHtml.classList.add("hidden");
    
    emailVerifySuccessHtml.innerHTML = ``;
    emailVerifySuccessHtml.classList.add("hidden");

    customerEmail = document.getElementById("verifyEmail").value;
    if (customerEmail === "") {
        emailVerifyErrorHtml.classList.remove("hidden");
        emailVerifyErrorHtml.innerHTML = `<p>you need to input email</p>`;
        return;
    }

    const fetchSendEmail = await fetch(`/customer/sendEmail`, {
        method: "POST",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type" : "application/json"
        },
        body: customerEmail
    })
    if (!fetchSendEmail.ok) {
        alert("failed send email");
        return;
    }
    codeSent = true;
    emailVerifySuccessHtml.innerHTML = `<p>mail sent. check your mail</p>`;
    emailVerifySuccessHtml.classList.remove("hidden"); 
}

async function submitVerificationCode() {
    emailVerifyErrorHtml.innerHTML = ``;
    emailVerifyErrorHtml.classList.add("hidden");
    
    emailVerifySuccessHtml.innerHTML = ``;
    emailVerifySuccessHtml.classList.add("hidden");

    const verifyCodeHtml = document.getElementById("verifyCode");
    const verifyEmailHtml = document.getElementById("verifyEmail");
    const fetchVerifyEmail = await fetch(`/customer/verifyCode`, {
        method: "PUT", 
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type" : "application/json"
        }, 
        body: JSON.stringify({
            email: verifyEmailHtml.value,
            inputEmailCode: verifyCodeHtml.value
        })
    });
    if (!fetchVerifyEmail.ok) {
        const result = await fetchVerifyEmail.json();
        emailVerifyErrorHtml.innerHTML = `<p>${result.message}</p>`;
        emailVerifyErrorHtml.classList.remove("hidden");
        return;
    }
    emailVerifySuccessHtml.innerHTML = `<p>verify succeed</p>`;
    emailVerifySuccessHtml.classList.remove("hidden");
    setCustomerEmail();
}

async function setCustomerEmail() {
    

    emailVerifyErrorHtml.innerHTML = ``;
    emailVerifyErrorHtml.classList.add("hidden");
    emailVerifySuccessHtml.innerHTML = ``;
    emailVerifySuccessHtml.classList.add("hidden");
    const verifyEmailHtml = document.getElementById("verifyEmail");
    const fetchSetCustomerEmail = await fetch(`/customer/email`, {
        method: "PUT",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json" 
        }, 
        body: verifyEmailHtml.value
    });
    if(!fetchSetCustomerEmail.ok) {
        const result = await fetchSetCustomerEmail.json();
        emailVerifyErrorHtml.innerHTML = `<p>${result.message}</p>`;
        emailVerifyErrorHtml.classList.remove("hidden");
        return;
    }
    emailVerifySuccessHtml.innerHTML = `<p>succeed set your email</p>`;
    emailVerifySuccessHtml.classList.remove("hidden");

}