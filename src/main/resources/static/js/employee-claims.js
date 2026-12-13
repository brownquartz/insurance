const claimListErrorHtml = document.getElementById("claimListError");
const claimListHtml = document.getElementById("claimList");
const claimListEmptyHtml = document.getElementById("claimListEmpty");
document.getElementById("claimStatusFilter").addEventListener("change", displayClaims);

let allClaims;

fetchAllClaims();

async function fetchAllClaims() {
    // initialize
    claimListErrorHtml.innerHTML = ``;
    claimListErrorHtml.classList.add("hidden");

    const fetchGetAllClaims = await employeeFetch(`/claim`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetAllClaims.ok) {
        claimListErrorHtml.innerHTML = `<p>failed get claims<p>`;
        claimListErrorHtml.classList.remove("hidden");
        return;
    }
    allClaims = await fetchGetAllClaims.json();

    displayClaims();
}

function displayClaims() {

    claimListHtml.innerHTML = ``;
    claimListEmptyHtml.classList.add("hidden");

    const statusFilter = document.getElementById("claimStatusFilter").value;
    let claims = allClaims;
    if (statusFilter !== "") {
        claims = claims.filter(c => c.status === statusFilter);
    }
    if (claims.length === 0) {
        claimListEmptyHtml.classList.remove("hidden");
        return;
    }
    
    const template = document.getElementById("claimItemTemplate");
    claims.forEach(claim => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(`.list-item`).dataset.claimId = claim.id;
        clone.querySelector(`[data-field="productName"]`).textContent = claim.insurance.basedOnProduct.name;
        clone.querySelector(`[data-field="customerName"]`).textContent = claim.insurance.subscriber.name;
        clone.querySelector(`[data-field="requestedAmount"]`).textContent = claim.requestedAmount;
        clone.querySelector(`[data-field="submittedDate"]`).textContent = claim.submittedDate;
        
        const status = claim.status;
        if (status === "SUBMITTED") {
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-neutral");
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "신청 완료";            
            clone.querySelector(`[data-action="approve"]`).classList.remove("hidden");
            clone.querySelector(`[data-action="approve"]`).addEventListener("click", () => modifyClaim(claim.id, "APPROVED"));
            clone.querySelector(`[data-action="reject"]`).classList.remove("hidden");
            clone.querySelector(`[data-action="reject"]`).addEventListener("click", () => modifyClaim(claim.id, "REFUSED"));
        } else if (status === "PENDING") {
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-warning");
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "보류";
            // clone.querySelector(`[data-action="reject"]`).classList.remove("hidden");
            // clone.querySelector(`[data-action="reject"]`).addEventListener("click", () => modifyClaim(claim.id, "REFUSED"));
        } else if (status === "APPROVED") {
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-neutral");
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "승인";
            clone.querySelector(`[data-action="pay"]`).classList.remove("hidden");
            clone.querySelector(`[data-action="pay"]`).addEventListener("click", () => modifyClaim(claim.id, "PAID"));
        } else if (status === "PAID") {
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-success");
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "지급 완료";
        } else if (status === "REFUSED") {
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-danger");
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "거절";
        } 
        claimListHtml.appendChild(clone);
    });
}


async function modifyClaim(claimId, claimStatus) {
    const fetchModifyClaim = await employeeFetch(`/claim/${claimId}/status`, {
        method: "PUT", 
        headers: {
            "Content-Type": "application/json" 
        },
        body: JSON.stringify(claimStatus)
    });
    if (!fetchModifyClaim.ok) {
        const result = await fetchModifyClaim.json();
        const msg = result.message;
        alert(msg);
        return;
    }
    fetchAllClaims();
}
