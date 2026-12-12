const insuranceId = new URLSearchParams(window.location.search).get("id");

const token = localStorage.getItem("customerToken");

if (!token) {
    alert("login first");
    document.location.href = "login.html";
}

getInsuranceDetail();
async function getInsuranceDetail() {
    const fetchInsuranceDetail = await fetch(`/insurance/${insuranceId}`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + token,
            "Content-Type" : "application/json"
        }
    });
    if (!fetchInsuranceDetail.ok) {
        const errorHtml = document.getElementById("detailError");
        errorHtml.classList.remove("hidden");
        errorHtml.innerText = `cannot get insurance detail`
        return;
    }
    const insuranceDetail = await fetchInsuranceDetail.json();

    document.getElementById("productName").innerText = `${insuranceDetail.basedOnProduct.name}`;
    document.getElementById("branchName").innerText = `${insuranceDetail.branch.name}`;
    let status = "";
    let badge = "";
    let cancelBtnText = "";
    if (insuranceDetail.status === "PENDING") {
        cancelBtnText = "신청 취소";
        status = "심사중";
        badge = "badge-warning";
    } else if (insuranceDetail.status === "APPROVED") {
        cancelBtnText = "가입 해지";
        status = "가입중";
        badge = "badge-success";
    } else if (insuranceDetail.status === "REJECTED") {
        status = "거절됨";
        badge = "badge-danger";
    } else if (insuranceDetail.status === "CANCELLED") {
        status = "해지됨";
        badge = "badge-neutral";
    }
    document.getElementById("statusBadge").innerText = `${status}`;
    document.getElementById("statusBadge").classList.add(badge);
    document.getElementById("startDate").innerText = `${insuranceDetail.startDate}`;

    const fetchPayment = await fetch(`/insurance/${insuranceId}/nextPaymentDate`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + token,
            "Content-Type": "application/json"
        }
    });
    if (!fetchPayment.ok) {
        const errorHtml = document.getElementById("detailError");
        errorHtml.classList.remove("hidden");
        errorHtml.innerText = `cannot get payment`
        return;
    }
    const paymentText = await fetchPayment.text();
    const paymentDetail = paymentText ? JSON.parse(paymentText) : null;
    const nextPaymentDateHtml = document.getElementById("nextPaymentDate");
    nextPaymentDateHtml.innerText = paymentDetail ? `${paymentDetail}` : "없음";

    const btnCancelInsurance = document.getElementById("cancelInsuranceBtn");
    if (insuranceDetail.status === "REJECTED" || insuranceDetail.status === "CANCELLED") {
        document.getElementById("cancelInsuranceBtn").classList.add("hidden");
    } else {
        btnCancelInsurance.addEventListener("click", () => cancelInsurance(insuranceDetail.status));
        document.getElementById("cancelInsuranceBtn").textContent = cancelBtnText;
    }

    getPayment();
    getClaims();
}

async function cancelInsurance(status) {

    let fetchUrl = "";
    let fetchMethod = "";
    let redirectHref = "";
    if (status === "PENDING") {
        fetchUrl = `/insurance/${insuranceId}/customer`;
        fetchMethod = "DELETE";
        redirectHref = `my-insurances.html`;
    } else if (status === "APPROVED") {
        fetchUrl = `/insurance/${insuranceId}/cancel`;
        fetchMethod = "PUT";
        redirectHref = `insurance-detail.html?id=${insuranceId}`;
    } 

    const fetchCancelInsurance = await fetch(fetchUrl, {
        method: fetchMethod, 
        headers: {
            "Authorization" : "Bearer " + token,
            "Content-Type" : "application/json"
        }
    });
    if (!fetchCancelInsurance.ok) {
        document.getElementById("detailError").innerText = "cannot cancel insurance";
        document.getElementById("detailError").classList.remove("hidden");
        return;
    }
    document.location.href = redirectHref;
}

async function getPayment() {
    const fetchGetPayment = await fetch(`/insurance/${insuranceId}/payments`, {
        headers: {
            "Authorization" : "Bearer " + token,
            "Content-Type" : "application/json"
        }
    });
    if (!fetchGetPayment.ok) {
        const detailErrorHtml = document.getElementById("detailError");
        detailErrorHtml.innerHTML += `<p>cant get payment</p>`;
        return;
    }
    const paymentInfo = await fetchGetPayment.json();
    if (paymentInfo.length === 0) {
        const paymentEmptyHtml = document.getElementById("paymentEmpty");
        paymentEmptyHtml.classList.remove("hidden");
        return;
    }

    const templateHtml = document.getElementById("paymentRowTemplate");
    const paymentTableHtml = document.getElementById("paymentTableBody");
    paymentInfo.forEach(payment => {
        const clone = templateHtml.content.cloneNode(true);
        clone.querySelector(`[data-field="paymentDate"]`).innerHTML = payment.paymentDate;
        clone.querySelector(`[data-field="actuallyPaidDate"]`).innerHTML = payment.actuallyPaidDate ?? "-";
        clone.querySelector(`[data-field="toPayAmount"]`).innerHTML = payment.toPayAmount;
        clone.querySelector(`[data-field="paidAmount"]`).innerHTML = payment.paidAmount ?? "-";
        paymentTableHtml.appendChild(clone);
    });
}

async function getClaims() {
    const fetchGetClaims = await fetch(`/insurance/${insuranceId}/claims`, {
        method : "GET",
        headers: {
            "Authorization" : "Bearer " + token,
            "Content-Type" : "application/json"
        }
    });
    if (!fetchGetClaims.ok) {
        // err
        alert("cant get claims");
        return;
    }

    const claimsInfo = await fetchGetClaims.json();
    if (claimsInfo.length === 0) {
        document.getElementById("claimEmpty").classList.remove("hidden");
        return;
    }

    const claimItemTemplate = document.getElementById("claimItemTemplate");
    const claimListHtml = document.getElementById("claimList");
    claimsInfo.forEach(claim => {
        const clone = claimItemTemplate.content.cloneNode(true);
        clone.querySelector(`.list-item`).dataset.claimId = claim.id;
        let status = "-";
        let badge = "";
        const statusBadge = clone.querySelector(`[data-field="statusBadge"]`);
        if (claim.status === "SUBMITTED") {
            status = "신청 완료"
            badge = "badge-warning";
        } else if (claim.status === "PENDING") {
            status = "보류"
            badge = "badge-warning";
        } else if (claim.status === "APPROVED") {
            status = "승인"
            badge = "badge-neutral";
        } else if (claim.status === "PAID") {
            status = "지급 완료"
            badge = "badge-success";
        } else if (claim.status === "REFUSED") {
            status = "거부"
            badge = "badge-danger";
        } 
        statusBadge.innerHTML = status;
        statusBadge.classList.add(badge);

        clone.querySelector(`[data-field="requestedAmount"]`).innerHTML = claim.requestedAmount;
        clone.querySelector(`[data-field="submittedDate"]`).innerHTML = claim.submittedDate;

        claimListHtml.appendChild(clone);
    });
    
}

const claimFormHtml = document.getElementById("claimForm");
claimFormHtml.addEventListener("submit", claimSubmit);

async function claimSubmit(event) {
    event.preventDefault();

    const requestedAmountHtml = document.getElementById("requestedAmount");
    const submittedDateHtml = document.getElementById("submittedDate");

    const fetchAddClaim = await fetch(`/insurance/${insuranceId}/customer/claim`, {
        method: "POST",
        headers: {
            "Authorization" : "Bearer " + token,
            "Content-Type" : "application/json"
        },
        body : JSON.stringify({
            requestedAmount : requestedAmountHtml.value,
            submittedDate : submittedDateHtml.value
        })
    });
    if (!fetchAddClaim.ok) {
        const claimFormErrorHtml = document.getElementById("claimFormError");
        claimFormErrorHtml.classList.remove("hidden");
        claimFormErrorHtml.innerHTML = `<p>failed add claim</p>`
        return;
    }

    requestedAmountHtml.value = "";
    submittedDateHtml.value = "";
    document.location.href = `insurance-detail.html?id=${insuranceId}`;
}