
const claimPaidErrorHtml = document.getElementById("claimPaidError");
const claimPaidTableHtml = document.getElementById("claimPaidTableBody");
const claimPaidEmptyHtml = document.getElementById("claimPaidEmpty");

getPaidClaims();
async function getPaidClaims() {
    claimPaidErrorHtml.innerHTML = ``;
    claimPaidErrorHtml.classList.add("hidden");
    claimPaidTableHtml.innerHTML = ``;
    claimPaidEmptyHtml.innerHTML = ``;
    claimPaidEmptyHtml.classList.add("hidden");

    const fetchGetClaimsPaid = await employeeFetch(`/claim/paid`, {
        method: "GET", 
        headers: {
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetClaimsPaid.ok) {
        claimPaidErrorHtml.innerHTML = `<p>failed get paid claims</p>`;
        claimPaidErrorHtml.classList.remove("hidden");
        return;
    }

    const paidClaims = await fetchGetClaimsPaid.json();
    if (paidClaims.length === 0) {
        claimPaidEmptyHtml.classList.remove("hidden");
        return;
    }

    const template = document.getElementById("claimPaidRowTemplate");
    paidClaims.forEach(claim => {
        const clone = template.content.cloneNode(true);
        // clone.querySelector(".list-item").dataset.claimId = claim.id;
        clone.querySelector(`[data-field="productName"]`).textContent = claim.insurance.basedOnProduct.name;
        clone.querySelector(`[data-field="customerName"]`).textContent = claim.insurance.subscriber.name;
        clone.querySelector(`[data-field="requestedAmount"]`).textContent = claim.requestedAmount;
        clone.querySelector(`[data-field="submittedDate"]`).textContent = claim.submittedDate;
        // clone.querySelector(`[data-action="pay"]`).addEventListener("click", () => payClaim(claim.id));
        claimPaidTableHtml.appendChild(clone);
    });

}
