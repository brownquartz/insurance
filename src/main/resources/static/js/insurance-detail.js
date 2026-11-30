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
}

async function cancelInsurance(status) {

    let fetchUrl = "";
    let fetchMethod = "";
    let redirectHref = "";
    if (status === "PENDING") {
        fetchUrl = `/insurance/${insuranceId}`;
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