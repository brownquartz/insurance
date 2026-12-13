
const claimPaymentErrorHtml = document.getElementById("claimPaymentError");
const claimPaymentListHtml = document.getElementById("claimPaymentList");
const claimPaymentEmptyHtml = document.getElementById("claimPaymentEmpty");

getApprovedInsurance();
async function getApprovedInsurance() {
    claimPaymentErrorHtml.innerHTML = ``;
    claimPaymentErrorHtml.classList.add("hidden");
    claimPaymentListHtml.innerHTML = ``;
    claimPaymentEmptyHtml.innerHTML = ``;
    claimPaymentEmptyHtml.classList.add("hidden");

    const fetchGetClaimsApproved = await employeeFetch(`/claim/approved`, {
        method: "GET", 
        headers: {
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetClaimsApproved.ok) {
        claimPaymentErrorHtml.innerHTML = `<p>failed get approved claims</p>`;
        claimPaymentErrorHtml.classList.remove("hidden");
        return;
    }

    const approvedClaims = await fetchGetClaimsApproved.json();
    if (approvedClaims.length === 0) {
        claimPaymentEmptyHtml.classList.remove("hidden");
        return;
    }

    const template = document.getElementById("claimPaymentItemTemplate");
    approvedClaims.forEach(claim => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(".list-item").dataset.claimId = claim.id;
        clone.querySelector(`[data-field="productName"]`).textContent = claim.insurance.basedOnProduct.name;
        const badgeEl = clone.querySelector(`[data-field="statusBadge"]`);
        let status = "";
        let badge = "";
        // if (claim.status === "SUBMITTED") {
        //     status = "신청 완료";
        //     badge = "badge-success";
        // } else if (claim.status === "PENDING") {
        //     status = "보류";
        //     badge = "badge-neutral";
        // }  
        if (claim.status === "APPROVED") {
            status = "승인";
            badge = "badge-success";
        } 
        // else if (claim.status === "PAID") {
        //     status = "지급 완료";
        //     badge = "badge-success";
        // } else if (claim.status === "REFUSED") {
        //     status = "거부";
        //     badge = "badge-danger";
        // }  
        badgeEl.textContent = status;
        badgeEl.classList.add(badge);
        clone.querySelector(`[data-field="customerName"]`).textContent = claim.insurance.subscriber.name;
        clone.querySelector(`[data-field="requestedAmount"]`).textContent = claim.requestedAmount;
        clone.querySelector(`[data-field="submittedDate"]`).textContent = claim.submittedDate;
        clone.querySelector(`[data-action="pay"]`).addEventListener("click", () => payClaim(claim.id));
        claimPaymentListHtml.appendChild(clone);
    });

}

async function payClaim(claimId) {
    
    const fetchApproveClaim = await employeeFetch(`/claim/${claimId}/status`, {
        method: "PUT", 
        headers: {
            "Content-Type": "application/json" 
        },
        body: JSON.stringify("PAID")
    });
    if (!fetchApproveClaim.ok) {
        const result = await fetchApproveClaim.json();
        const msg = result.message;
        alert(msg);
        return;
    }

    getApprovedInsurance();

}