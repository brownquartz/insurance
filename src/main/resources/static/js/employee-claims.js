
getClaimPending();
async function getClaimPending() {
    const fetchClaimPending = await fetch(`/claim/pending`, {
        method: "GET",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        }
    });

    if (!fetchClaimPending.ok) {
        const claimReviewErrorHtml = document.getElementById("claimReviewError");
        claimReviewErrorHtml.classList.remove("hidden");
        claimReviewErrorHtml.innerHTML = `<p>failed get claim information</p>`;
        return;
    }

    const results = await fetchClaimPending.json();
    if (results.length === 0) {
        const claimReviewEmptyHtml = document.getElementById("claimReviewEmpty");
        claimReviewEmptyHtml.classList.remove("hidden");
        return;
    }
    
    const claimReviewListHtml = document.getElementById("claimReviewList");
    const claimReviewItemTemplateHtml = document.getElementById("claimReviewItemTemplate");
    results.forEach(claim => {
        const clone = claimReviewItemTemplateHtml.content.cloneNode(true);
        clone.querySelector(`[data-claim-id]`).dataset.claimId = claim.id;
        clone.querySelector(`[data-field="productName"]`).innerText = claim.insurance.basedOnProduct.name;
        clone.querySelector(`[data-field="statusBadge"]`).innerText = claim.status;
        clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-warning");
        clone.querySelector(`[data-field="customerName"]`).innerText = claim.insurance.subscriber.name;
        clone.querySelector(`[data-field="requestedAmount"]`).innerText = claim.requestedAmount;
        clone.querySelector(`[data-field="submittedDate"]`).innerText = claim.submittedDate;

        clone.querySelector(`[data-action="reject"]`).addEventListener("click", claimStatus);

        clone.querySelector(`[data-action="approve"]`).addEventListener("click", claimStatus);

        claimReviewListHtml.appendChild(clone);
    });
}

async function claimStatus(event) {
    const approveBtn = event.target.closest(`[data-action="approve"]`);
    const rejectBtn = event.target.closest(`[data-action="reject"]`);
    if (!approveBtn && !rejectBtn) {
        return;
    }
    const clickedBtn = approveBtn || rejectBtn;
    const claimId = clickedBtn.closest(`[data-claim-id]`).dataset.claimId;
    
    const fetchClaimStatus = await fetch(`/claim/${claimId}/status`, {
        method: "PUT", 
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        },
        body: JSON.stringify(approveBtn ? "APPROVED" : "REFUSED")
    });
    if (!fetchClaimStatus.ok) {
        return;
    }

    getClaimPending();
}